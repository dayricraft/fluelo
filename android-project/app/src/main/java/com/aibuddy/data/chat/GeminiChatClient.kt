package com.aibuddy.data.chat

import com.aibuddy.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class GeminiChatClient(
    private val apiKeyProvider: () -> String = { BuildConfig.GEMINI_API_KEY },
    private val primaryModel: String = "gemini-3.5-flash",
    private val fallbackModels: List<String> = listOf("gemini-3.5-flash-lite", "gemini-3.1-flash-lite", "gemini-2.5-flash"),
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .callTimeout(22, TimeUnit.SECONDS)
        .build()
) {
    constructor(
        apiKey: String,
        primaryModel: String = "gemini-3.5-flash",
        fallbackModels: List<String> = listOf("gemini-3.5-flash-lite", "gemini-3.1-flash-lite", "gemini-2.5-flash")
    ) : this(
        apiKeyProvider = { apiKey },
        primaryModel = primaryModel,
        fallbackModels = fallbackModels
    )

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun sendMessage(
        history: List<ChatMessage>,
        userMessage: String,
        sessionModeState: com.aibuddy.data.mode.SessionModeState = com.aibuddy.data.mode.SessionModeState(),
        englishLevel: com.aibuddy.data.preferences.EnglishLevel = com.aibuddy.data.preferences.EnglishLevel.BEGINNER,
        learningGoal: com.aibuddy.data.preferences.LearningGoal = com.aibuddy.data.preferences.LearningGoal.EVERYDAY_CONVERSATION
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = apiKeyProvider().trim()
        if (apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Gemini API Key belum diatur. Tambahkan kunci gratis Anda di Pengaturan untuk mulai chat.")
            )
        }

        try {
            val contents = mutableListOf<GeminiContent>()

            for (msg in history) {
                if (msg.text.isNotBlank()) {
                    contents.add(
                        GeminiContent(
                            role = if (msg.isUser) "user" else "model",
                            parts = listOf(GeminiPart(text = msg.text))
                        )
                    )
                }
            }

            contents.add(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = userMessage))
                )
            )

            val promptText = com.aibuddy.data.prompt.BuddyPrompts.buildChatSystemPrompt(
                sessionState = sessionModeState,
                englishLevel = englishLevel,
                learningGoal = learningGoal
            )
            val requestBodyObj = GeminiRequest(
                system_instruction = GeminiSystemInstruction(
                    parts = listOf(GeminiPart(text = promptText))
                ),
                contents = contents
            )

            val requestJson = json.encodeToString(requestBodyObj)
            val candidateModels = listOf(primaryModel) + fallbackModels
            var lastError: Exception? = null
            var hitQuotaLimit = false

            for (currentModel in candidateModels) {
                try {
                    val url = "https://generativelanguage.googleapis.com/v1beta/models/$currentModel:generateContent?key=$apiKey"
                    val httpRequest = Request.Builder()
                        .url(url)
                        .post(requestJson.toRequestBody(mediaType))
                        .build()

                    val (success, resultOrError) = client.newCall(httpRequest).execute().use { response ->
                        val bodyString = response.body?.string() ?: ""

                        if (!response.isSuccessful) {
                            val rawMsg = try {
                                val parsed = json.decodeFromString<GeminiResponse>(bodyString)
                                parsed.error?.message ?: "HTTP ${response.code}: $bodyString"
                            } catch (e: Exception) {
                                "HTTP ${response.code}: $bodyString"
                            }

                            if (response.code == 400 || response.code == 401 || response.code == 403) {
                                return@withContext Result.failure(
                                    IOException(
                                        com.aibuddy.data.security.GeminiErrorFormatter.formatHttpError(
                                            code = response.code,
                                            fallbackDetail = rawMsg
                                        )
                                    )
                                )
                            }

                            if (response.code == 429 || response.code == 404 || response.code == 503) {
                                if (response.code == 429) hitQuotaLimit = true
                                lastError = IOException("Model $currentModel: $rawMsg")
                                return@use Pair(false, rawMsg)
                            } else {
                                return@withContext Result.failure(IOException(rawMsg))
                            }
                        }

                        val geminiResponse = json.decodeFromString<GeminiResponse>(bodyString)
                        val replyText = geminiResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                        if (!replyText.isNullOrBlank()) {
                            return@withContext Result.success(replyText.trim())
                        } else {
                            Pair(false, "Empty response from $currentModel")
                        }
                    }

                    if (success) {
                        return@withContext Result.success(resultOrError)
                    }
                } catch (e: Exception) {
                    lastError = e
                }
            }

            if (hitQuotaLimit) {
                Result.failure(
                    IOException(
                        com.aibuddy.data.security.GeminiErrorFormatter.formatHttpError(
                            code = 429,
                            fallbackDetail = lastError?.message ?: "Kuota penuh"
                        )
                    )
                )
            } else {
                Result.failure(lastError ?: IOException("Semua model Gemini sedang sibuk atau kehabisan kuota."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
