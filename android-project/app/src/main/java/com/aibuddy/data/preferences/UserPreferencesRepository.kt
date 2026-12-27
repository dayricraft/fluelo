package com.aibuddy.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.aibuddy.data.mode.CorrectionPolicy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM
}

enum class AppLanguage(val code: String, val displayName: String) {
    INDONESIAN("ID", "Bahasa Indonesia"),
    ENGLISH("EN", "English")
}

enum class EnglishLevel(
    val labelId: String,
    val labelEn: String,
    val descriptionId: String,
    val descriptionEn: String,
    val promptGuidance: String
) {
    BEGINNER(
        labelId = "Pemula",
        labelEn = "Beginner",
        descriptionId = "Kalimat pendek, kosakata harian, lebih banyak bantuan bahasa Indonesia",
        descriptionEn = "Short sentences, daily words, extra Indonesian support",
        promptGuidance = "User is a BEGINNER (A1-A2). Use simple everyday English words, short clear sentences, and freely support explanations in Indonesian."
    ),
    INTERMEDIATE(
        labelId = "Menengah",
        labelEn = "Intermediate",
        descriptionId = "Percakapan natural, idiom umum, koreksi struktur kalimat",
        descriptionEn = "Natural conversations, common idioms, sentence structure tips",
        promptGuidance = "User is INTERMEDIATE (B1-B2). Speak in natural conversational English, introduce useful everyday idioms, and give concise corrections."
    ),
    ADVANCED(
        labelId = "Mahir",
        labelEn = "Advanced",
        descriptionId = "Nuansa alami, diskusi mendalam, kosakata ekspresif",
        descriptionEn = "Natural nuance, deeper topics, expressive vocabulary",
        promptGuidance = "User is ADVANCED (C1+). Keep English fluent, nuanced, and challenging; focus feedback on natural phrasing, tone, and precision."
    )
}

enum class LearningGoal(
    val labelId: String,
    val labelEn: String,
    val promptGuidance: String
) {
    EVERYDAY_CONVERSATION(
        labelId = "Percakapan Sehari-hari",
        labelEn = "Everyday Conversation",
        promptGuidance = "Primary goal: casual daily speaking fluency and confidence."
    ),
    CAREER_INTERVIEW(
        labelId = "Karier & Wawancara Kerja",
        labelEn = "Career & Job Interviews",
        promptGuidance = "Primary goal: workplace communication, interviews, and professional clarity."
    ),
    TRAVEL_ABROAD(
        labelId = "Traveling & Kehidupan Global",
        labelEn = "Travel & Living Abroad",
        promptGuidance = "Primary goal: practical travel, dining, directions, and making friends abroad."
    ),
    STUDY_EXAMS(
        labelId = "Studi & Persiapan Tes",
        labelEn = "Study & Exam Prep",
        promptGuidance = "Primary goal: structured arguments, academic vocabulary, and accurate grammar."
    ),
    CONFIDENCE_FLUENCY(
        labelId = "Lancar & Percaya Diri Bicara",
        labelEn = "Speaking Confidence",
        promptGuidance = "Primary goal: overcoming hesitation and speaking smoothly without overthinking."
    )
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.INDONESIAN,
    val aiVoice: String = "Puck",
    val userName: String = "Teman",
    val reducedMotion: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val englishLevel: EnglishLevel = EnglishLevel.BEGINNER,
    val learningGoal: LearningGoal = LearningGoal.EVERYDAY_CONVERSATION,
    val onboardingCompleted: Boolean = false,
    val joinedEpochMs: Long = 0L,
    val avatarMascotId: String? = null,
    val correctionPolicy: CorrectionPolicy = CorrectionPolicy.AFTER_SELECTIVE_HYBRID
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val AI_VOICE = stringPreferencesKey("ai_voice")
        val USER_NAME = stringPreferencesKey("user_name")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val ENGLISH_LEVEL = stringPreferencesKey("english_level")
        val LEARNING_GOAL = stringPreferencesKey("learning_goal")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val JOINED_EPOCH_MS = longPreferencesKey("joined_epoch_ms")
        val AVATAR_MASCOT_ID = stringPreferencesKey("avatar_mascot_id")
        val CORRECTION_POLICY = stringPreferencesKey("correction_policy")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val themeMode = parseEnum(preferences[PreferencesKeys.THEME_MODE], ThemeMode.DARK)
            val language = parseEnum(preferences[PreferencesKeys.APP_LANGUAGE], AppLanguage.INDONESIAN)
            val aiVoice = preferences[PreferencesKeys.AI_VOICE] ?: "Puck"
            val userName = preferences[PreferencesKeys.USER_NAME] ?: "Teman"
            // Always apply optimal fluid motion and tactile haptic feedback defaults
            val reducedMotion = false
            val hapticFeedback = true
            val englishLevel = parseEnum(preferences[PreferencesKeys.ENGLISH_LEVEL], EnglishLevel.BEGINNER)
            val learningGoal = parseEnum(preferences[PreferencesKeys.LEARNING_GOAL], LearningGoal.EVERYDAY_CONVERSATION)
            val onboardingCompleted = preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false
            val joinedEpochMs = preferences[PreferencesKeys.JOINED_EPOCH_MS] ?: 0L
            val avatarMascotId = preferences[PreferencesKeys.AVATAR_MASCOT_ID]?.ifBlank { null }
            val correctionPolicy = parseEnum(
                preferences[PreferencesKeys.CORRECTION_POLICY],
                CorrectionPolicy.AFTER_SELECTIVE_HYBRID
            )

            UserPreferences(
                themeMode = themeMode,
                language = language,
                aiVoice = aiVoice,
                userName = userName,
                reducedMotion = reducedMotion,
                hapticFeedbackEnabled = hapticFeedback,
                englishLevel = englishLevel,
                learningGoal = learningGoal,
                onboardingCompleted = onboardingCompleted,
                joinedEpochMs = joinedEpochMs,
                avatarMascotId = avatarMascotId,
                correctionPolicy = correctionPolicy
            )
        }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return try {
            enumValueOf<T>(raw)
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[PreferencesKeys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[PreferencesKeys.APP_LANGUAGE] = language.name }
    }

    suspend fun setAiVoice(voice: String) {
        context.dataStore.edit { it[PreferencesKeys.AI_VOICE] = voice }
    }

    suspend fun setUserName(name: String) {
        val trimmed = name.trim().ifBlank { "Teman" }
        context.dataStore.edit { it[PreferencesKeys.USER_NAME] = trimmed }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.REDUCED_MOTION] = enabled }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setEnglishLevel(level: EnglishLevel) {
        context.dataStore.edit { it[PreferencesKeys.ENGLISH_LEVEL] = level.name }
    }

    suspend fun setLearningGoal(goal: LearningGoal) {
        context.dataStore.edit { it[PreferencesKeys.LEARNING_GOAL] = goal.name }
    }

    suspend fun setAvatarMascotId(mascotId: String?) {
        context.dataStore.edit { prefs ->
            if (mascotId.isNullOrBlank()) {
                prefs.remove(PreferencesKeys.AVATAR_MASCOT_ID)
            } else {
                prefs[PreferencesKeys.AVATAR_MASCOT_ID] = mascotId
            }
        }
    }

    suspend fun setCorrectionPolicy(policy: CorrectionPolicy) {
        context.dataStore.edit { it[PreferencesKeys.CORRECTION_POLICY] = policy.name }
    }

    suspend fun completeOnboarding(
        userName: String,
        language: AppLanguage,
        level: EnglishLevel,
        goal: LearningGoal,
        avatarMascotId: String? = null
    ) {
        val now = System.currentTimeMillis()
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.USER_NAME] = userName.trim().ifBlank { "Teman" }
            prefs[PreferencesKeys.APP_LANGUAGE] = language.name
            prefs[PreferencesKeys.ENGLISH_LEVEL] = level.name
            prefs[PreferencesKeys.LEARNING_GOAL] = goal.name
            if (avatarMascotId.isNullOrBlank()) {
                prefs.remove(PreferencesKeys.AVATAR_MASCOT_ID)
            } else {
                prefs[PreferencesKeys.AVATAR_MASCOT_ID] = avatarMascotId
            }
            if ((prefs[PreferencesKeys.JOINED_EPOCH_MS] ?: 0L) == 0L) {
                prefs[PreferencesKeys.JOINED_EPOCH_MS] = now
            }
            prefs[PreferencesKeys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun ensureJoinedTimestamp() {
        val now = System.currentTimeMillis()
        context.dataStore.edit { prefs ->
            if ((prefs[PreferencesKeys.JOINED_EPOCH_MS] ?: 0L) == 0L) {
                prefs[PreferencesKeys.JOINED_EPOCH_MS] = now
            }
        }
    }
}
