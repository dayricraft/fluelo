package com.aibuddy.data.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.aibuddy.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Contact links and zero-backend Rate & Feedback submission client.
 * Submits star rating, suggestion, and user/version directly into the owner's
 * published Google Form (linked to Google Sheets) in <1s, with automatic
 * WhatsApp pre-filled fallback if the device is offline.
 */
object AppFeedbackClient {

    const val WHATSAPP_NUMBER = "6281319670828"
    const val INSTAGRAM_URL = "https://www.instagram.com/hrrrl_/?hl=en"
    const val PORTFOLIO_URL = "https://hariri-portfolio.vercel.app/"

    const val GOOGLE_FORM_RESPONSE_URL =
        "https://docs.google.com/forms/d/e/1FAIpQLScfeLcWiQTsTWPZvD4_GFeqeIpLkLAAgLhRxExG-X1O8e8qpA/formResponse"

    private const val ENTRY_RATING = "entry.896229796"
    private const val ENTRY_SUGGESTION = "entry.245633749"
    private const val ENTRY_USER = "entry.907503965"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    sealed class FeedbackResult {
        data object SentToGoogleForm : FeedbackResult()
        data object FallbackToWhatsApp : FeedbackResult()
    }

    /**
     * Submits star rating (1..5), suggestion, and learner info directly to Google Forms
     * (automatically logged to Google Sheets). Falls back to WhatsApp if offline.
     */
    suspend fun submitFeedback(
        rating: Int,
        suggestion: String,
        userName: String
    ): FeedbackResult = withContext(Dispatchers.IO) {
        try {
            val safeRating = rating.coerceIn(1, 5).toString()
            val cleanSuggestion = suggestion.trim().ifBlank { "-" }
            val userInfo = "${userName.trim().ifBlank { "User" }} (Fluelo v${BuildConfig.VERSION_NAME})"

            val formBody = FormBody.Builder()
                .add(ENTRY_RATING, safeRating)
                .add(ENTRY_SUGGESTION, cleanSuggestion)
                .add(ENTRY_USER, userInfo)
                .build()

            val postReq = Request.Builder()
                .url(GOOGLE_FORM_RESPONSE_URL)
                .post(formBody)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14)")
                .build()

            client.newCall(postReq).execute().use { postResp ->
                if (postResp.isSuccessful || postResp.code in 200..302) {
                    FeedbackResult.SentToGoogleForm
                } else {
                    FeedbackResult.FallbackToWhatsApp
                }
            }
        } catch (_: Exception) {
            FeedbackResult.FallbackToWhatsApp
        }
    }

    fun openWhatsAppFeedback(context: Context, rating: Int, suggestion: String, isIndonesian: Boolean) {
        val text = if (isIndonesian) {
            "Halo, ini ulasan Fluelo v${BuildConfig.VERSION_NAME}:\nRating: $rating/5\nSaran: ${suggestion.trim().ifBlank { "-" }}"
        } else {
            "Hi, here is my Fluelo v${BuildConfig.VERSION_NAME} feedback:\nRating: $rating/5\nSuggestion: ${suggestion.trim().ifBlank { "-" }}"
        }
        val encoded = URLEncoder.encode(text, "UTF-8")
        openUrl(context, "https://wa.me/$WHATSAPP_NUMBER?text=$encoded")
    }

    fun openWhatsAppChat(context: Context) {
        openUrl(context, "https://wa.me/$WHATSAPP_NUMBER")
    }

    fun openInstagram(context: Context) {
        openUrl(context, INSTAGRAM_URL)
    }

    fun openPortfolio(context: Context) {
        openUrl(context, PORTFOLIO_URL)
    }

    fun openUrl(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Throwable) {}
    }
}
