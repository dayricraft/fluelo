package com.aibuddy.data.security

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import com.aibuddy.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface ApiKeyProvider {
    fun getApiKey(): String
    fun hasApiKey(): Boolean
}

/**
 * Local encrypted storage for the user's BYOK Gemini API key using Android Keystore (AES-256-GCM).
 * In release builds, BuildConfig.GEMINI_API_KEY is always empty so no developer key is ever shipped.
 * In debug builds only, an optional local.properties key can act as fallback when no user key is saved.
 */
class SecureApiKeyStore private constructor(context: Context) : ApiKeyProvider {

    companion object {
        private const val TAG = "SecureApiKeyStore"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "fluelo_byok_gemini_key_v1"
        private const val PREFS_NAME = "fluelo_secure_keys"
        private const val PREF_CIPHERTEXT = "gemini_api_key_ct"
        private const val PREF_IV = "gemini_api_key_iv"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128

        @Volatile
        private var INSTANCE: SecureApiKeyStore? = null

        fun getInstance(context: Context): SecureApiKeyStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SecureApiKeyStore(context.applicationContext).also { INSTANCE = it }
            }
        }

        fun maskApiKey(key: String): String {
            val trimmed = key.trim()
            if (trimmed.isEmpty()) return ""
            if (trimmed.length <= 10) return "****"
            return "${trimmed.take(6)}...${trimmed.takeLast(4)}"
        }
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile
    private var cachedUserKey: String = readDecryptedUserKey()

    private val _hasUserKey = MutableStateFlow(cachedUserKey.isNotBlank())
    val hasUserKey: StateFlow<Boolean> = _hasUserKey.asStateFlow()

    private val _hasEffectiveKey = MutableStateFlow(resolveEffectiveKey().isNotBlank())
    val hasEffectiveKey: StateFlow<Boolean> = _hasEffectiveKey.asStateFlow()

    private val _maskedKey = MutableStateFlow(maskApiKey(resolveEffectiveKey()))
    val maskedKey: StateFlow<String> = _maskedKey.asStateFlow()

    private val _isUsingDebugFallback = MutableStateFlow(
        cachedUserKey.isBlank() && BuildConfig.DEBUG && BuildConfig.GEMINI_API_KEY.isNotBlank()
    )
    val isUsingDebugFallback: StateFlow<Boolean> = _isUsingDebugFallback.asStateFlow()

    private fun resolveEffectiveKey(): String {
        if (cachedUserKey.isNotBlank()) return cachedUserKey
        if (BuildConfig.DEBUG && BuildConfig.GEMINI_API_KEY.isNotBlank()) {
            return BuildConfig.GEMINI_API_KEY.trim()
        }
        return ""
    }

    override fun getApiKey(): String = resolveEffectiveKey()

    override fun hasApiKey(): Boolean = resolveEffectiveKey().isNotBlank()

    fun getUserStoredKey(): String = cachedUserKey

    fun saveApiKey(rawKey: String) {
        val cleaned = rawKey.trim()
        if (cleaned.isEmpty()) {
            clearApiKey()
            return
        }
        try {
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val encryptedBytes = cipher.doFinal(cleaned.toByteArray(Charsets.UTF_8))
            val ivBase64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            val ctBase64 = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)

            prefs.edit()
                .putString(PREF_CIPHERTEXT, ctBase64)
                .putString(PREF_IV, ivBase64)
                .apply()

            cachedUserKey = cleaned
            refreshFlows()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to encrypt API key with Android Keystore: ${e.message}", e)
            throw IllegalStateException("Gagal mengenkripsi API Key di perangkat ini.", e)
        }
    }

    fun clearApiKey() {
        prefs.edit()
            .remove(PREF_CIPHERTEXT)
            .remove(PREF_IV)
            .apply()
        cachedUserKey = ""
        refreshFlows()
    }

    private fun refreshFlows() {
        val effective = resolveEffectiveKey()
        _hasUserKey.value = cachedUserKey.isNotBlank()
        _hasEffectiveKey.value = effective.isNotBlank()
        _maskedKey.value = maskApiKey(effective)
        _isUsingDebugFallback.value =
            cachedUserKey.isBlank() && BuildConfig.DEBUG && BuildConfig.GEMINI_API_KEY.isNotBlank()
    }

    private fun readDecryptedUserKey(): String {
        val ctBase64 = prefs.getString(PREF_CIPHERTEXT, null) ?: return ""
        val ivBase64 = prefs.getString(PREF_IV, null) ?: return ""
        return try {
            val secretKey = getExistingSecretKey() ?: return ""
            val iv = Base64.decode(ivBase64, Base64.NO_WRAP)
            val ct = Base64.decode(ctBase64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(ct), Charsets.UTF_8).trim()
        } catch (e: Exception) {
            Log.w(TAG, "Stored key could not be decrypted; resetting slot: ${e.message}")
            prefs.edit().remove(PREF_CIPHERTEXT).remove(PREF_IV).apply()
            ""
        }
    }

    private fun getExistingSecretKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val entry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
        return entry?.secretKey
    }

    private fun getOrCreateSecretKey(): SecretKey {
        getExistingSecretKey()?.let { return it }
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }
}
