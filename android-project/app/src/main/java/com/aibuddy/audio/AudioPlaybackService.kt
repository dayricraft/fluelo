package com.aibuddy.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

/**
 * Low-latency 24kHz 16-bit mono PCM playback stream for Gemini Live API.
 * Uses PERFORMANCE_MODE_LOW_LATENCY, smart headset/Bluetooth/speaker routing,
 * proper AudioFocus lifecycle, and instant buffer flushing for crisp barge-in.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AudioPlaybackService(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var audioTrack: AudioTrack? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private val isPlaying = AtomicBoolean(false)
    private var playbackJob: Job? = null
    private val audioChannel = Channel<ByteArray>(Channel.UNLIMITED)

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    fun startPlayback(scope: CoroutineScope): Boolean {
        if (isPlaying.get()) return true

        val minBufferSize = AudioTrack.getMinBufferSize(
            AudioConfig.OUTPUT_SAMPLE_RATE,
            AudioConfig.OUTPUT_CHANNEL_CONFIG,
            AudioConfig.AUDIO_FORMAT
        )

        if (minBufferSize == AudioTrack.ERROR || minBufferSize == AudioTrack.ERROR_BAD_VALUE) {
            Log.e("AudioPlayback", "Invalid AudioTrack minBufferSize: $minBufferSize")
            return false
        }

        try {
            requestVoiceAudioFocus()
            setupSmartAudioRouting()

            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioConfig.AUDIO_FORMAT)
                        .setSampleRate(AudioConfig.OUTPUT_SAMPLE_RATE)
                        .setChannelMask(AudioConfig.OUTPUT_CHANNEL_CONFIG)
                        .build()
                )
                .setBufferSizeInBytes(minBufferSize * 3)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build()

            if (audioTrack?.state != AudioTrack.STATE_INITIALIZED) {
                Log.e("AudioPlayback", "AudioTrack failed to initialize, state: ${audioTrack?.state}")
                audioTrack?.release()
                audioTrack = null
                return false
            }

            isPlaying.set(true)
            Log.d("AudioPlayback", "AudioTrack initialized (LOW_LATENCY, 24kHz mono)")

            playbackJob = scope.launch(Dispatchers.IO) {
                var bufferedInBurst = 0
                // 40ms prebuffer at 24kHz 16-bit mono (1920 bytes) -> ultra-fast first-audio start without crackles
                val prebufferThresholdBytes = 1920

                while (isActive && isPlaying.get()) {
                    val chunk = withTimeoutOrNull(300) {
                        audioChannel.receiveCatching().getOrNull()
                    }

                    if (chunk != null) {
                        _isSpeaking.value = true
                        val rms = calculateRms(chunk, chunk.size)
                        _amplitude.value = (rms / 32767f).coerceIn(0f, 1f)

                        val written = audioTrack?.write(chunk, 0, chunk.size, AudioTrack.WRITE_BLOCKING) ?: 0
                        if (written < 0) {
                            Log.w("AudioPlayback", "AudioTrack write error: $written")
                        } else {
                            bufferedInBurst += written
                        }

                        if (bufferedInBurst >= prebufferThresholdBytes || audioChannel.isEmpty) {
                            if (audioTrack?.playState != AudioTrack.PLAYSTATE_PLAYING) {
                                audioTrack?.play()
                            }
                        }
                    } else {
                        if (_isSpeaking.value) {
                            _isSpeaking.value = false
                            _amplitude.value = 0f
                            bufferedInBurst = 0
                        }
                    }
                }
                _isSpeaking.value = false
                _amplitude.value = 0f
            }
            return true
        } catch (e: Exception) {
            Log.e("AudioPlayback", "Exception in startPlayback", e)
            stopPlayback()
            return false
        }
    }

    private fun requestVoiceAudioFocus() {
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener { change ->
                    if (change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT || change == AudioManager.AUDIOFOCUS_LOSS) {
                        clearAndInterrupt()
                    }
                }
                .build()
            audioFocusRequest = req
            audioManager.requestAudioFocus(req)
        } catch (e: Exception) {
            Log.w("AudioPlayback", "AudioFocus request failed", e)
        }
    }

    private fun abandonVoiceAudioFocus() {
        try {
            audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
            audioFocusRequest = null
        } catch (_: Exception) {}
    }

    private fun setupSmartAudioRouting() {
        try {
            audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val devices = audioManager.availableCommunicationDevices
                // Prefer connected Bluetooth/wired headset if present; otherwise crisp built-in speakerphone
                val preferredHeadset = devices.firstOrNull { d ->
                    d.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                        d.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                        d.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                        d.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                        d.type == AudioDeviceInfo.TYPE_USB_HEADSET
                }
                val targetDevice = preferredHeadset ?: devices.firstOrNull {
                    it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
                }
                if (targetDevice != null) {
                    val ok = audioManager.setCommunicationDevice(targetDevice)
                    Log.d("AudioPlayback", "setCommunicationDevice(${targetDevice.type}): $ok")
                } else {
                    @Suppress("DEPRECATION")
                    audioManager.isSpeakerphoneOn = true
                }
            } else {
                val hasExternal = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any { d ->
                    d.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                        d.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                        d.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                        d.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                }
                @Suppress("DEPRECATION")
                audioManager.isSpeakerphoneOn = !hasExternal
            }
        } catch (e: Exception) {
            Log.w("AudioPlayback", "Failed to configure smart audio routing", e)
        }
    }

    private fun resetAudioRouting() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                audioManager.clearCommunicationDevice()
            } else {
                @Suppress("DEPRECATION")
                audioManager.isSpeakerphoneOn = false
            }
            audioManager.mode = AudioManager.MODE_NORMAL
            Log.d("AudioPlayback", "Reset audio routing to MODE_NORMAL")
        } catch (e: Exception) {
            Log.w("AudioPlayback", "Failed to reset audio routing", e)
        }
    }

    fun enqueueAudio(pcmChunk: ByteArray) {
        if (isPlaying.get()) {
            audioChannel.trySend(pcmChunk)
        }
    }

    fun clearAndInterrupt() {
        while (audioChannel.tryReceive().isSuccess) {}

        try {
            audioTrack?.pause()
            audioTrack?.flush()
            Log.d("AudioPlayback", "clearAndInterrupt: flushed audio buffer")
        } catch (e: Exception) {
            Log.w("AudioPlayback", "Error in clearAndInterrupt", e)
        }

        _isSpeaking.value = false
        _amplitude.value = 0f
    }

    fun stopPlayback() {
        isPlaying.set(false)
        playbackJob?.cancel()
        playbackJob = null

        while (audioChannel.tryReceive().isSuccess) {}

        try {
            if (audioTrack?.playState == AudioTrack.PLAYSTATE_PLAYING) {
                audioTrack?.pause()
                audioTrack?.flush()
                audioTrack?.stop()
            }
            audioTrack?.release()
        } catch (e: Exception) {
            Log.w("AudioPlayback", "Error releasing AudioTrack", e)
        }

        audioTrack = null
        resetAudioRouting()
        abandonVoiceAudioFocus()
        _isSpeaking.value = false
        _amplitude.value = 0f
        Log.d("AudioPlayback", "Playback stopped")
    }

    private fun calculateRms(buffer: ByteArray, length: Int): Float {
        var sum = 0.0
        val sampleCount = length / 2
        if (sampleCount == 0) return 0f

        for (i in 0 until length - 1 step 2) {
            val sample = (buffer[i].toInt() and 0xFF) or (buffer[i + 1].toInt() shl 8)
            val shortSample = sample.toShort()
            sum += shortSample * shortSample
        }
        return sqrt(sum / sampleCount).toFloat()
    }
}
