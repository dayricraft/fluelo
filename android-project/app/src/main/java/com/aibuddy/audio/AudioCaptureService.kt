package com.aibuddy.audio

import android.annotation.SuppressLint
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

/**
 * Low-latency microphone capture service (16kHz 16-bit mono PCM, 40ms frames).
 * Uses VOICE_COMMUNICATION + hardware AcousticEchoCanceler & NoiseSuppressor for
 * clean speech capture, low latency, and reliable echo suppression during barge-in.
 */
class AudioCaptureService {

    private var audioRecord: AudioRecord? = null
    private var echoCanceler: AcousticEchoCanceler? = null
    private var noiseSuppressor: NoiseSuppressor? = null
    private val isRecording = AtomicBoolean(false)
    private var captureJob: Job? = null

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val isBuddySpeaking = AtomicBoolean(false)

    fun setMuted(muted: Boolean) {
        _isMuted.value = muted
    }

    fun setIsBuddySpeaking(speaking: Boolean) {
        isBuddySpeaking.set(speaking)
    }

    @SuppressLint("MissingPermission")
    fun startCapture(
        scope: CoroutineScope,
        onSpeechStateChanged: (Boolean) -> Unit = {},
        onAudioChunk: (ByteArray) -> Unit
    ): Boolean {
        if (isRecording.get()) return true

        val minBufferSize = AudioRecord.getMinBufferSize(
            AudioConfig.INPUT_SAMPLE_RATE,
            AudioConfig.INPUT_CHANNEL_CONFIG,
            AudioConfig.AUDIO_FORMAT
        )

        if (minBufferSize == AudioRecord.ERROR || minBufferSize == AudioRecord.ERROR_BAD_VALUE) {
            return false
        }

        val bufferSize = maxOf(minBufferSize * 2, AudioConfig.CHUNK_SIZE_BYTES * 4)

        try {
            val record = AudioRecord(
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                AudioConfig.INPUT_SAMPLE_RATE,
                AudioConfig.INPUT_CHANNEL_CONFIG,
                AudioConfig.AUDIO_FORMAT,
                bufferSize
            )

            if (record.state != AudioRecord.STATE_INITIALIZED) {
                android.util.Log.e("AudioCapture", "AudioRecord failed to initialize, state: ${record.state}")
                record.release()
                return false
            }

            audioRecord = record
            attachAudioEffects(record.audioSessionId)
            record.startRecording()
            isRecording.set(true)
            android.util.Log.d("AudioCapture", "AudioRecord started (40ms frames, hw AEC=${echoCanceler?.enabled}, NS=${noiseSuppressor?.enabled})")

            captureJob = scope.launch(Dispatchers.IO) {
                val buffer = ByteArray(AudioConfig.CHUNK_SIZE_BYTES)
                var isUserSpeaking = false
                var silenceChunksCount = 0
                val speechThreshold = 0.028f
                val bargeInThreshold = 0.11f
                // 13 * 40ms = 520ms trailing silence -> snappy turn handoff without clipping mid-sentence pauses
                val silenceChunksLimit = 13

                while (isActive && isRecording.get()) {
                    val readBytes = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                    if (readBytes > 0) {
                        val rms = calculateRms(buffer, readBytes)
                        val amp = (rms / 32767f).coerceIn(0f, 1f)
                        _amplitude.value = amp

                        if (!_isMuted.value) {
                            val buddyActive = isBuddySpeaking.get()
                            // Suppress ambient speaker bleed when tutor speaks unless user intentionally interrupts
                            val isSpeakerEcho = buddyActive && amp < bargeInThreshold

                            if (!isSpeakerEcho) {
                                val chunk = buffer.copyOf(readBytes)
                                onAudioChunk(chunk)

                                val effectiveThreshold = if (buddyActive) bargeInThreshold else speechThreshold
                                if (amp >= effectiveThreshold) {
                                    silenceChunksCount = 0
                                    if (!isUserSpeaking) {
                                        isUserSpeaking = true
                                        onSpeechStateChanged(true)
                                    }
                                } else if (isUserSpeaking) {
                                    silenceChunksCount++
                                    if (silenceChunksCount >= silenceChunksLimit) {
                                        isUserSpeaking = false
                                        silenceChunksCount = 0
                                        onSpeechStateChanged(false)
                                    }
                                }
                            } else if (isUserSpeaking) {
                                isUserSpeaking = false
                                silenceChunksCount = 0
                            }
                        } else if (isUserSpeaking) {
                            isUserSpeaking = false
                            silenceChunksCount = 0
                        }
                    } else if (readBytes < 0) {
                        android.util.Log.w("AudioCapture", "AudioRecord read error: $readBytes")
                    }
                }
            }
            return true
        } catch (e: Exception) {
            android.util.Log.e("AudioCapture", "Exception in startCapture", e)
            stopCapture()
            return false
        }
    }

    private fun attachAudioEffects(sessionId: Int) {
        try {
            if (AcousticEchoCanceler.isAvailable()) {
                echoCanceler = AcousticEchoCanceler.create(sessionId)?.apply { enabled = true }
            }
        } catch (_: Throwable) {}
        try {
            if (NoiseSuppressor.isAvailable()) {
                noiseSuppressor = NoiseSuppressor.create(sessionId)?.apply { enabled = true }
            }
        } catch (_: Throwable) {}
    }

    fun stopCapture() {
        isRecording.set(false)
        captureJob?.cancel()
        captureJob = null
        try {
            echoCanceler?.release()
        } catch (_: Exception) {}
        echoCanceler = null
        try {
            noiseSuppressor?.release()
        } catch (_: Exception) {}
        noiseSuppressor = null
        try {
            if (audioRecord?.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                audioRecord?.stop()
            }
            audioRecord?.release()
        } catch (_: Exception) {}
        audioRecord = null
        _amplitude.value = 0f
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
