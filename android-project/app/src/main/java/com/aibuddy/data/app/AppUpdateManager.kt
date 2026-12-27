package com.aibuddy.data.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.aibuddy.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

@Serializable
data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    val assets: List<GitHubAssetDto> = emptyList()
)

@Serializable
data class GitHubAssetDto(
    val name: String = "",
    val size: Long = 0L,
    @SerialName("browser_download_url") val downloadUrl: String = ""
)

data class AppReleaseInfo(
    val versionTag: String,
    val title: String,
    val changelog: String,
    val apkDownloadUrl: String?,
    val apkSizeBytes: Long,
    val releasePageUrl: String
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val release: AppReleaseInfo) : UpdateCheckResult()
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val messageId: String, val messageEn: String) : UpdateCheckResult()
}

/**
 * In-app updater powered by GitHub Releases API (dayricraft/fluelo).
 * Checks latest release tag, downloads the signed APK to cache, and invokes Android's
 * Package Installer via FileProvider for seamless in-place updates without uninstalling.
 */
object AppUpdateManager {

    const val GITHUB_RELEASES_API = "https://api.github.com/repos/dayricraft/fluelo/releases/latest"
    const val GITHUB_RELEASES_PAGE = "https://github.com/dayricraft/fluelo/releases"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun checkForUpdates(
        currentVersion: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(GITHUB_RELEASES_API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "Fluelo-Android/$currentVersion")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    return@withContext UpdateCheckResult.UpToDate(currentVersion)
                }
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckResult.Error(
                        messageId = "Gagal memeriksa pembaruan (HTTP ${response.code}).",
                        messageEn = "Could not check updates (HTTP ${response.code})."
                    )
                }

                val bodyStr = response.body?.string().orEmpty()
                if (bodyStr.isBlank()) {
                    return@withContext UpdateCheckResult.UpToDate(currentVersion)
                }

                val dto = json.decodeFromString<GitHubReleaseDto>(bodyStr)
                val latestTag = dto.tagName.trim()
                if (latestTag.isBlank() || !isNewerVersion(latestTag, currentVersion)) {
                    return@withContext UpdateCheckResult.UpToDate(currentVersion)
                }

                val apkAsset = dto.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
                UpdateCheckResult.UpdateAvailable(
                    AppReleaseInfo(
                        versionTag = latestTag,
                        title = dto.name.ifBlank { "Fluelo $latestTag" },
                        changelog = dto.body.trim(),
                        apkDownloadUrl = apkAsset?.downloadUrl,
                        apkSizeBytes = apkAsset?.size ?: 0L,
                        releasePageUrl = dto.htmlUrl.ifBlank { GITHUB_RELEASES_PAGE }
                    )
                )
            }
        } catch (_: Exception) {
            UpdateCheckResult.Error(
                messageId = "Tidak dapat terhubung ke server pembaruan. Periksa koneksi internet.",
                messageEn = "Unable to reach update server. Check your internet connection."
            )
        }
    }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val outFile = File(updatesDir, "fluelo-update.apk")
            if (outFile.exists()) outFile.delete()

            val request = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "Fluelo-Android/${BuildConfig.VERSION_NAME}")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${response.code}"))
                }
                val body = response.body ?: return@withContext Result.failure(IllegalStateException("Empty body"))
                val totalBytes = body.contentLength()
                var downloaded = 0L

                body.byteStream().use { input ->
                    FileOutputStream(outFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0L) {
                                onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                            }
                        }
                        output.flush()
                    }
                }
            }
            onProgress(1f)
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Launches Android's system Package Installer for in-place upgrade.
     * Returns false if the user first needs to grant "Install unknown apps" permission.
     */
    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(permIntent)
            return false
        }

        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
        return true
    }

    internal fun isNewerVersion(latestTag: String, currentVersion: String): Boolean {
        val latestParts = parseSemver(latestTag)
        val currentParts = parseSemver(currentVersion)
        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    private fun parseSemver(raw: String): List<Int> {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V").substringBefore("-")
        return cleaned.split(".").mapNotNull { it.toIntOrNull() }
    }
}
