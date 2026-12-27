package com.aibuddy.data.security

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

sealed class ApiKeyValidationResult {
    data class Valid(val messageId: String, val messageEn: String) : ApiKeyValidationResult()
    data class InvalidKey(val messageId: String, val messageEn: String) : ApiKeyValidationResult()
    data class QuotaLimited(val messageId: String, val messageEn: String) : ApiKeyValidationResult()
    data class NetworkError(val messageId: String, val messageEn: String) : ApiKeyValidationResult()
    data object EmptyKey : ApiKeyValidationResult()
}

/**
 * Performs a lightweight read-only check against Google's Gemini models endpoint
 * so BYOK users get instant verification before starting a voice or chat session.
 */
class GeminiApiKeyValidator(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    suspend fun validate(rawApiKey: String): ApiKeyValidationResult = withContext(Dispatchers.IO) {
        val key = rawApiKey.trim()
        if (key.isEmpty()) {
            return@withContext ApiKeyValidationResult.EmptyKey
        }
        if (key.contains(" ") || key.length < 20) {
            return@withContext ApiKeyValidationResult.InvalidKey(
                messageId = "Format API Key tidak valid. Pastikan Anda menyalin seluruh kunci tanpa spasi.",
                messageEn = "Invalid API Key format. Make sure you copied the entire key without spaces."
            )
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models?pageSize=5&key=$key"
        val request = Request.Builder().url(url).get().build()

        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                when {
                    response.isSuccessful && body.contains("models") -> {
                        ApiKeyValidationResult.Valid(
                            messageId = "API Key valid dan siap digunakan untuk Voice & Chat.",
                            messageEn = "API Key is valid and ready for Voice & Chat."
                        )
                    }
                    response.code == 400 || response.code == 401 || response.code == 403 -> {
                        ApiKeyValidationResult.InvalidKey(
                            messageId = "API Key ditolak oleh Google (HTTP ${response.code}). Periksa kembali key dari Google AI Studio.",
                            messageEn = "API Key was rejected by Google (HTTP ${response.code}). Double-check your key in Google AI Studio."
                        )
                    }
                    response.code == 429 -> {
                        ApiKeyValidationResult.QuotaLimited(
                            messageId = "API Key valid, tetapi kuota gratis akun Anda sedang penuh sementara. Coba lagi beberapa saat lagi.",
                            messageEn = "API Key is valid, but your free-tier quota is temporarily full. Try again in a moment."
                        )
                    }
                    else -> {
                        ApiKeyValidationResult.NetworkError(
                            messageId = "Server Gemini merespons HTTP ${response.code}. Coba lagi sebentar lagi.",
                            messageEn = "Gemini server returned HTTP ${response.code}. Please try again shortly."
                        )
                    }
                }
            }
        } catch (e: UnknownHostException) {
            ApiKeyValidationResult.NetworkError(
                messageId = "Tidak ada koneksi internet. Periksa jaringan Anda lalu coba tes lagi.",
                messageEn = "No internet connection. Check your network and try testing again."
            )
        } catch (e: SocketTimeoutException) {
            ApiKeyValidationResult.NetworkError(
                messageId = "Koneksi ke server Google melebihi batas waktu. Coba lagi.",
                messageEn = "Connection to Google timed out. Please try again."
            )
        } catch (e: IOException) {
            ApiKeyValidationResult.NetworkError(
                messageId = "Gagal menghubungi server Gemini: ${e.localizedMessage ?: "gangguan jaringan"}.",
                messageEn = "Could not reach Gemini servers: ${e.localizedMessage ?: "network error"}."
            )
        }
    }
}

object GeminiErrorFormatter {
    fun formatHttpError(code: Int, fallbackDetail: String, isIndonesian: Boolean = true): String {
        return when (code) {
            400, 401, 403 -> if (isIndonesian) {
                "API Key tidak valid atau belum aktif (HTTP $code). Perbarui Gemini API Key Anda di Pengaturan."
            } else {
                "Invalid or inactive API Key (HTTP $code). Please update your Gemini API Key in Settings."
            }
            429 -> if (isIndonesian) {
                "Kuota gratis Gemini API Key Anda sedang mencapai batas sementara (HTTP 429). Tunggu 1 menit lalu coba lagi, atau cek kuota di Google AI Studio."
            } else {
                "Your personal Gemini free-tier quota reached a temporary limit (HTTP 429). Wait a minute and retry, or check Google AI Studio."
            }
            503 -> if (isIndonesian) {
                "Server Gemini sedang sibuk sementara (HTTP 503). Silakan coba beberapa detik lagi."
            } else {
                "Gemini servers are temporarily busy (HTTP 503). Please try again in a few seconds."
            }
            else -> fallbackDetail
        }
    }
}
