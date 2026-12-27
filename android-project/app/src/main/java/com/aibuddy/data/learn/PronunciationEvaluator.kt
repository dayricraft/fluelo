package com.aibuddy.data.learn

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Base64
import com.aibuddy.data.security.GeminiErrorFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

@Serializable
data class PronunciationFeedback(
    val score: Int = 0,
    val heardText: String = "",
    val focusWordClear: Boolean = false,
    val tip: String = ""
)

@Serializable
private data class MultimodalInlineData(
    val mimeType: String,
    val data: String
)

@Serializable
private data class MultimodalPart(
    val text: String? = null,
    val inlineData: MultimodalInlineData? = null
)

@Serializable
private data class MultimodalContent(
    val role: String = "user",
    val parts: List<MultimodalPart>
)

@Serializable
private data class MultimodalGenConfig(
    val responseMimeType: String = "application/json"
)

@Serializable
private data class MultimodalRequest(
    val contents: List<MultimodalContent>,
    val generationConfig: MultimodalGenConfig = MultimodalGenConfig()
)

@Serializable
private data class MultimodalResponse(
    val candidates: List<MultimodalCandidate>? = null
)

@Serializable
private data class MultimodalCandidate(
    val content: MultimodalContent? = null
)

/**
 * Auto-stopping VAD PCM recorder + Gemini Flash multimodal audio evaluator for Reading Exercises.
 */
class PronunciationEvaluator(
    private val apiKeyProvider: () -> String,
    private val candidateModels: List<String> = listOf(
        "gemini-3.5-flash-lite",
        "gemini-3.5-flash",
        "gemini-2.5-flash"
    ),
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = false
    }

    private val isRecordingFlag = AtomicBoolean(false)

    fun stopRecording() {
        isRecordingFlag.set(false)
    }

    /**
     * Records 16kHz 16-bit mono PCM and automatically stops once the user finishes speaking
     * (detected via client-side RMS VAD silence after speech), or when [maxDurationMs] elapses.
     */
    @SuppressLint("MissingPermission")
    suspend fun recordWithAutoStop(
        maxDurationMs: Long = 8000L,
        noSpeechTimeoutMs: Long = 4500L,
        trailingSilenceMs: Long = 950L,
        onAmplitude: (Float) -> Unit = {}
    ): ByteArray = withContext(Dispatchers.IO) {
        val sampleRate = 16000
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val minBuf = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat).coerceAtLeast(3200)
        // Read in ~100ms frames (3200 bytes at 16kHz 16-bit mono) for responsive VAD
        val chunkSize = 3200

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            sampleRate,
            channelConfig,
            audioFormat,
            maxOf(minBuf * 2, chunkSize * 4)
        )

        val out = ByteArrayOutputStream()
        val buffer = ByteArray(chunkSize)
        isRecordingFlag.set(true)
        val startedAt = System.currentTimeMillis()
        var speechDetectedAt = 0L
        var lastSpeechAt = 0L

        // Thresholds tuned for normal handheld phone distance
        val speechStartRms = 0.022f
        val speechContinueRms = 0.014f

        try {
            recorder.startRecording()
            while (isActive && isRecordingFlag.get()) {
                val now = System.currentTimeMillis()
                val elapsed = now - startedAt
                if (elapsed >= maxDurationMs) break

                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    out.write(buffer, 0, read)
                    val rms = computePcm16Rms(buffer, read)
                    onAmplitude((rms * 4.5f).coerceIn(0f, 1f))

                    if (speechDetectedAt == 0L) {
                        if (rms >= speechStartRms) {
                            speechDetectedAt = now
                            lastSpeechAt = now
                        } else if (elapsed >= noSpeechTimeoutMs) {
                            break
                        }
                    } else {
                        if (rms >= speechContinueRms) {
                            lastSpeechAt = now
                        } else {
                            val spokeForMs = lastSpeechAt - speechDetectedAt
                            val silentForMs = now - lastSpeechAt
                            if (spokeForMs >= 350L && silentForMs >= trailingSilenceMs) {
                                break
                            }
                        }
                    }
                }
            }
        } finally {
            isRecordingFlag.set(false)
            onAmplitude(0f)
            runCatching { recorder.stop() }
            runCatching { recorder.release() }
        }
        out.toByteArray()
    }

    suspend fun evaluateReading(
        pcmBytes: ByteArray,
        expectedSentence: String,
        focusWord: String,
        isIndonesian: Boolean
    ): Result<PronunciationFeedback> = withContext(Dispatchers.IO) {
        val apiKey = apiKeyProvider().trim()
        if (apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException(
                    if (isIndonesian) "Tambahkan Gemini API Key di Pengaturan." else "Add your Gemini API Key in Settings."
                )
            )
        }
        if (pcmBytes.size < 3200) {
            return@withContext Result.failure(
                IllegalArgumentException(
                    if (isIndonesian) "Suara belum terdengar. Coba ucapkan kalimatnya lebih dekat." else "No voice detected. Try speaking closer to the mic."
                )
            )
        }

        val wavBytes = wrapPcmAsWav(pcmBytes, sampleRate = 16000, channels = 1, bitsPerSample = 16)
        val audioBase64 = Base64.encodeToString(wavBytes, Base64.NO_WRAP)

        val langInstruction = if (isIndonesian) {
            "Write the 'tip' field in brief, warm Indonesian (max 1 sentence, no em dash)."
        } else {
            "Write the 'tip' field in brief, encouraging English (max 1 sentence, no em dash)."
        }

        val prompt = """
You are an encouraging English pronunciation coach evaluating a short learner audio clip.
Target sentence: "$expectedSentence"
Focus word: "$focusWord"

Listen carefully to the audio and return ONLY valid JSON matching:
{
  "score": <integer 0 to 100 based on clarity and accuracy>,
  "heardText": "<what you actually heard>",
  "focusWordClear": <true or false>,
  "tip": "<one short constructive pronunciation tip>"
}
Rules:
- If the audio is mostly silence or unintelligible, give score <= 30 and explain clearly.
- $langInstruction
""".trimIndent()

        val reqObj = MultimodalRequest(
            contents = listOf(
                MultimodalContent(
                    role = "user",
                    parts = listOf(
                        MultimodalPart(text = prompt),
                        MultimodalPart(
                            inlineData = MultimodalInlineData(
                                mimeType = "audio/wav",
                                data = audioBase64
                            )
                        )
                    )
                )
            )
        )

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val reqJson = json.encodeToString(reqObj)
        var lastError: Exception? = null

        for ((idx, model) in candidateModels.withIndex()) {
            try {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
                val request = Request.Builder()
                    .url(url)
                    .post(reqJson.toRequestBody(mediaType))
                    .build()

                var shouldRetryNext = false
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        if (response.code == 401 || response.code == 403) {
                            return@withContext Result.failure(
                                IOException(GeminiErrorFormatter.formatHttpError(response.code, body, isIndonesian))
                            )
                        }
                        if (response.code == 400 && body.contains("API_KEY_INVALID", ignoreCase = true)) {
                            return@withContext Result.failure(
                                IOException(GeminiErrorFormatter.formatHttpError(401, body, isIndonesian))
                            )
                        }
                        // Retry next model on 404, 429, 503, or model-specific 400
                        lastError = IOException(GeminiErrorFormatter.formatHttpError(response.code, body, isIndonesian))
                        shouldRetryNext = true
                        return@use
                    }

                    val parsed = json.decodeFromString<MultimodalResponse>(body)
                    val replyText = parsed.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text.orEmpty()
                    val feedback = parseFeedbackJson(replyText)
                    if (feedback != null) {
                        return@withContext Result.success(feedback)
                    } else {
                        shouldRetryNext = true
                    }
                }
                if (shouldRetryNext && idx < candidateModels.lastIndex) {
                    delay(350L)
                }
            } catch (e: Exception) {
                lastError = e
            }
        }

        Result.failure(lastError ?: IOException(if (isIndonesian) "Gagal menilai rekaman." else "Failed to evaluate audio."))
    }

    internal fun parseFeedbackJson(raw: String): PronunciationFeedback? {
        if (raw.isBlank()) return null
        return try {
            val cleaned = raw.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val parsed = json.decodeFromString<PronunciationFeedback>(cleaned)
            parsed.copy(score = parsed.score.coerceIn(0, 100))
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        fun computePcm16Rms(buffer: ByteArray, length: Int): Float {
            if (length < 2) return 0f
            var sumSq = 0.0
            val sampleCount = length / 2
            var i = 0
            while (i + 1 < length) {
                val lo = buffer[i].toInt() and 0xFF
                val hi = buffer[i + 1].toInt() shl 8
                val sample = (hi or lo).toShort().toDouble() / 32768.0
                sumSq += sample * sample
                i += 2
            }
            return sqrt(sumSq / sampleCount).toFloat()
        }

        /**
         * Wraps raw little-endian PCM bytes with a canonical 44-byte RIFF/WAVE header.
         */
        fun wrapPcmAsWav(
            pcmData: ByteArray,
            sampleRate: Int = 16000,
            channels: Int = 1,
            bitsPerSample: Int = 16
        ): ByteArray {
            val byteRate = sampleRate * channels * (bitsPerSample / 8)
            val blockAlign = (channels * (bitsPerSample / 8)).toShort()
            val totalDataLen = pcmData.size + 36

            val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            header.put("RIFF".toByteArray(Charsets.US_ASCII))
            header.putInt(totalDataLen)
            header.put("WAVE".toByteArray(Charsets.US_ASCII))
            header.put("fmt ".toByteArray(Charsets.US_ASCII))
            header.putInt(16)
            header.putShort(1)
            header.putShort(channels.toShort())
            header.putInt(sampleRate)
            header.putInt(byteRate)
            header.putShort(blockAlign)
            header.putShort(bitsPerSample.toShort())
            header.put("data".toByteArray(Charsets.US_ASCII))
            header.putInt(pcmData.size)

            val result = ByteArray(44 + pcmData.size)
            System.arraycopy(header.array(), 0, result, 0, 44)
            System.arraycopy(pcmData, 0, result, 44, pcmData.size)
            return result
        }
    }
}
