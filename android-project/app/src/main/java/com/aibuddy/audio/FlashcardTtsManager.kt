package com.aibuddy.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.aibuddy.live.AudioSessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class FlashcardTtsManager(
    private val context: Context,
    private val getCurrentSessionState: () -> AudioSessionState = { AudioSessionState.IDLE }
) : TextToSpeech.OnInitListener {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var textToSpeech: TextToSpeech? = null

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private var audioFocusRequest: AudioFocusRequest? = null

    init {
        textToSpeech = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = textToSpeech?.setLanguage(Locale.US)
            val isSupported = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            _isReady.value = isSupported

            textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                    releaseAudioFocus()
                }

                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                    releaseAudioFocus()
                }
            })
        } else {
            _isReady.value = false
        }
    }

    /**
     * Speaks the target English text, optionally personalized to Kevin (male), Shafia (warm female),
     * or Olive (lively female) using available en-US Android TTS voices + subtle pitch/rate calibration.
     */
    fun speak(
        text: String,
        tutorId: String? = null,
        onBlockedByCall: () -> Unit = {}
    ): Boolean {
        if (getCurrentSessionState() != AudioSessionState.IDLE) {
            onBlockedByCall()
            return false
        }

        val tts = textToSpeech
        if (!_isReady.value || tts == null) {
            return false
        }

        applyTutorVoiceProfile(tts, tutorId)
        requestAudioFocus()
        val utteranceId = "flashcard_${System.currentTimeMillis()}"
        val result = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        return result == TextToSpeech.SUCCESS
    }

    private fun applyTutorVoiceProfile(tts: TextToSpeech, tutorId: String?) {
        val wantMale = tutorId.equals("kevin", ignoreCase = true)
        val wantWarmFemale = tutorId.equals("shafia", ignoreCase = true)
        val wantBrightFemale = tutorId.equals("olive", ignoreCase = true)

        try {
            val usVoices = tts.voices
                ?.filter { it.locale.language == "en" && it.locale.country.equals("US", ignoreCase = true) && !it.isNetworkConnectionRequired }
                .orEmpty()

            if (usVoices.isNotEmpty() && tutorId != null) {
                // Google Android TTS en-US local voice IDs follow predictable patterns (e.g., iob/iom/tpd/sfg)
                val preferred = when {
                    wantMale -> usVoices.firstOrNull { v ->
                        val n = v.name.lowercase()
                        n.contains("male") || n.contains("-iom-") || n.contains("-tpd-") || n.contains("-iol-") || n.contains("en-us-x-iol")
                    }
                    wantWarmFemale -> usVoices.firstOrNull { v ->
                        val n = v.name.lowercase()
                        n.contains("female") || n.contains("-sfg-") || n.contains("-iob-") || n.contains("-tpc-")
                    }
                    wantBrightFemale -> usVoices.firstOrNull { v ->
                        val n = v.name.lowercase()
                        n.contains("-tpf-") || n.contains("-iog-") || n.contains("-sfg-") || n.contains("female")
                    }
                    else -> null
                }
                if (preferred != null) {
                    tts.voice = preferred
                }
            }
        } catch (_: Throwable) {
            // Safe fallback to pitch/rate tuning if TTS engine restricts voice enumeration
        }

        when {
            wantMale -> {
                tts.setPitch(0.86f)
                tts.setSpeechRate(0.96f)
            }
            wantWarmFemale -> {
                tts.setPitch(1.04f)
                tts.setSpeechRate(0.93f)
            }
            wantBrightFemale -> {
                tts.setPitch(1.12f)
                tts.setSpeechRate(1.00f)
            }
            else -> {
                tts.setPitch(1.0f)
                tts.setSpeechRate(0.96f)
            }
        }
    }

    fun stop() {
        textToSpeech?.stop()
        _isSpeaking.value = false
        releaseAudioFocus()
    }

    fun release() {
        stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        _isReady.value = false
    }

    private fun requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val playbackAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()

            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(playbackAttributes)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener { focusChange ->
                    if (focusChange == AudioManager.AUDIOFOCUS_LOSS ||
                        focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
                    ) {
                        stop()
                    }
                }
                .build()

            audioFocusRequest = request
            audioManager.requestAudioFocus(request)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                { focusChange ->
                    if (focusChange == AudioManager.AUDIOFOCUS_LOSS ||
                        focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
                    ) {
                        stop()
                    }
                },
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            )
        }
    }

    private fun releaseAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
            audioFocusRequest = null
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(null)
        }
    }
}
