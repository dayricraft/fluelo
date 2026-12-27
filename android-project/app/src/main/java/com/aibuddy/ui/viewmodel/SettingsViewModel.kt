package com.aibuddy.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aibuddy.data.db.FlueloDatabase
import com.aibuddy.data.history.SessionHistoryRepository
import com.aibuddy.data.mode.CorrectionPolicy
import com.aibuddy.data.preferences.AppLanguage
import com.aibuddy.data.preferences.EnglishLevel
import com.aibuddy.data.preferences.LearningGoal
import com.aibuddy.data.preferences.ThemeMode
import com.aibuddy.data.preferences.UserPreferences
import com.aibuddy.data.preferences.UserPreferencesRepository
import com.aibuddy.data.security.ApiKeyValidationResult
import com.aibuddy.data.security.GeminiApiKeyValidator
import com.aibuddy.data.security.SecureApiKeyStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class ApiKeyTestUiState {
    data object Idle : ApiKeyTestUiState()
    data object Testing : ApiKeyTestUiState()
    data class Completed(val result: ApiKeyValidationResult) : ApiKeyTestUiState()
}

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserPreferencesRepository(application.applicationContext)
    private val secureApiKeyStore = SecureApiKeyStore.getInstance(application.applicationContext)
    private val keyValidator = GeminiApiKeyValidator()
    private val sessionHistoryRepository = SessionHistoryRepository.getInstance(application.applicationContext)
    private val vocabularyDao = FlueloDatabase.getInstance(application.applicationContext).vocabularyDao()
    private val learnProgressRepository = com.aibuddy.data.learn.LearnProgressRepository.getInstance(application.applicationContext)

    private val _isPreferencesLoaded = MutableStateFlow(false)
    val isPreferencesLoaded: StateFlow<Boolean> = _isPreferencesLoaded.asStateFlow()

    val userPreferences: StateFlow<UserPreferences> = repository.userPreferencesFlow
        .map { prefs ->
            _isPreferencesLoaded.value = true
            prefs
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserPreferences()
        )

    val hasApiKey: StateFlow<Boolean> = secureApiKeyStore.hasEffectiveKey
    val hasUserStoredApiKey: StateFlow<Boolean> = secureApiKeyStore.hasUserKey
    val maskedApiKey: StateFlow<String> = secureApiKeyStore.maskedKey
    val isUsingDebugFallback: StateFlow<Boolean> = secureApiKeyStore.isUsingDebugFallback

    private val _apiKeyTestState = MutableStateFlow<ApiKeyTestUiState>(ApiKeyTestUiState.Idle)
    val apiKeyTestState: StateFlow<ApiKeyTestUiState> = _apiKeyTestState.asStateFlow()

    val bookmarkedWordsCount: StateFlow<Int> = vocabularyDao.getBookmarkedCount()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val allSessions = sessionHistoryRepository.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val completedLearnActivities: StateFlow<Set<String>> = learnProgressRepository.completedActivityIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    val learnActivityTimestamps: StateFlow<List<Long>> = learnProgressRepository.activityTimestampsMs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun markLearnActivityCompleted(activityId: String) {
        viewModelScope.launch {
            learnProgressRepository.markActivityCompleted(activityId)
        }
    }

    init {
        viewModelScope.launch {
            repository.ensureJoinedTimestamp()
        }
    }

    fun getCurrentStoredUserKey(): String = secureApiKeyStore.getUserStoredKey()

    fun saveApiKey(rawKey: String) {
        secureApiKeyStore.saveApiKey(rawKey)
    }

    fun clearApiKey() {
        secureApiKeyStore.clearApiKey()
        _apiKeyTestState.value = ApiKeyTestUiState.Idle
    }

    fun testAndSaveApiKey(rawKey: String, autoSaveOnValid: Boolean = true) {
        viewModelScope.launch {
            _apiKeyTestState.value = ApiKeyTestUiState.Testing
            val result = keyValidator.validate(rawKey)
            if (autoSaveOnValid && (result is ApiKeyValidationResult.Valid || result is ApiKeyValidationResult.QuotaLimited)) {
                secureApiKeyStore.saveApiKey(rawKey)
            }
            _apiKeyTestState.value = ApiKeyTestUiState.Completed(result)
        }
    }

    fun resetApiKeyTestState() {
        _apiKeyTestState.value = ApiKeyTestUiState.Idle
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setAiVoice(voice: String) {
        viewModelScope.launch { repository.setAiVoice(voice) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { repository.setUserName(name) }
    }

    fun setEnglishLevel(level: EnglishLevel) {
        viewModelScope.launch { repository.setEnglishLevel(level) }
    }

    fun setLearningGoal(goal: LearningGoal) {
        viewModelScope.launch { repository.setLearningGoal(goal) }
    }

    fun setAvatarMascotId(mascotId: String?) {
        viewModelScope.launch { repository.setAvatarMascotId(mascotId) }
    }

    fun setCorrectionPolicy(policy: CorrectionPolicy) {
        viewModelScope.launch { repository.setCorrectionPolicy(policy) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repository.setReducedMotion(enabled) }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticFeedback(enabled) }
    }

    fun completeOnboarding(
        userName: String,
        language: AppLanguage,
        level: EnglishLevel,
        goal: LearningGoal,
        avatarMascotId: String? = null
    ) {
        viewModelScope.launch {
            repository.completeOnboarding(
                userName = userName,
                language = language,
                level = level,
                goal = goal,
                avatarMascotId = avatarMascotId
            )
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            sessionHistoryRepository.deleteSession(sessionId)
        }
    }

    fun clearAllLocalHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            sessionHistoryRepository.clearAllHistory()
            learnProgressRepository.clearActivityTimestamps()
        }
    }
}
