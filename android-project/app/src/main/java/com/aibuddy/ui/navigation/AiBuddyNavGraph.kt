package com.aibuddy.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aibuddy.domain.learn.LearnCurriculum
import com.aibuddy.ui.M0FeasibilityScreen
import com.aibuddy.ui.chat.ChatScreen
import com.aibuddy.ui.components.FlueloSplashOverlay
import com.aibuddy.ui.conversation.ConversationScreen
import com.aibuddy.ui.flashcard.FlashcardScreen
import com.aibuddy.ui.flashcard.FlashcardViewModel
import com.aibuddy.ui.history.HistoryScreen
import com.aibuddy.ui.history.SessionDetailScreen
import com.aibuddy.ui.learn.GrammarBuilderScreen
import com.aibuddy.ui.learn.ReadingExerciseScreen
import com.aibuddy.ui.onboarding.OnboardingScreen
import com.aibuddy.ui.settings.SettingsScreen
import com.aibuddy.ui.shell.MainShellScreen
import com.aibuddy.ui.viewmodel.ChatViewModel
import com.aibuddy.ui.viewmodel.LiveSessionViewModel
import com.aibuddy.ui.viewmodel.SettingsViewModel

@Composable
fun AiBuddyNavGraph(
    navController: NavHostController = rememberNavController(),
    liveSessionViewModel: LiveSessionViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel()
) {
    val context = LocalContext.current
    val isPreferencesLoaded by settingsViewModel.isPreferencesLoaded.collectAsState()
    val userPreferences by settingsViewModel.userPreferences.collectAsState()
    val hasApiKey by settingsViewModel.hasApiKey.collectAsState()
    val maskedApiKey by settingsViewModel.maskedApiKey.collectAsState()
    val apiKeyTestState by settingsViewModel.apiKeyTestState.collectAsState()
    val bookmarkedWordsCount by settingsViewModel.bookmarkedWordsCount.collectAsState()
    val allSessions by settingsViewModel.allSessions.collectAsState()
    val completedLearnActivities by settingsViewModel.completedLearnActivities.collectAsState()
    val learnActivityTimestamps by settingsViewModel.learnActivityTimestamps.collectAsState()

    val sessionState by liveSessionViewModel.sessionState.collectAsState()
    val transcripts by liveSessionViewModel.transcripts.collectAsState()
    val metrics by liveSessionViewModel.metrics.collectAsState()
    val errorMessage by liveSessionViewModel.errorMessage.collectAsState()
    val micAmplitude by liveSessionViewModel.micAmplitude.collectAsState()
    val speakerAmplitude by liveSessionViewModel.speakerAmplitude.collectAsState()
    val isMuted by liveSessionViewModel.isMuted.collectAsState()
    val transcriptSheetState by liveSessionViewModel.transcriptSheetState.collectAsState()

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasMicPermission = isGranted
    }

    var showSplash by rememberSaveable { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isPreferencesLoaded) {
            val initialDestination = remember {
                if (userPreferences.onboardingCompleted) Screen.Main.route else Screen.Onboarding.route
            }

            NavHost(
        navController = navController,
        startDestination = initialDestination,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth / 5 },
                animationSpec = tween(280, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(200))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -fullWidth / 5 },
                animationSpec = tween(240, easing = FastOutLinearInEasing)
            ) + fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -fullWidth / 5 },
                animationSpec = tween(280, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(200))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth / 5 },
                animationSpec = tween(240, easing = FastOutLinearInEasing)
            ) + fadeOut(animationSpec = tween(180))
        }
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                initialName = userPreferences.userName,
                initialLanguage = userPreferences.language,
                initialLevel = userPreferences.englishLevel,
                initialGoal = userPreferences.learningGoal,
                hasSavedKey = hasApiKey,
                maskedKey = maskedApiKey,
                apiKeyTestState = apiKeyTestState,
                onTestAndSaveKey = { key ->
                    settingsViewModel.testAndSaveApiKey(key, autoSaveOnValid = true)
                },
                onComplete = { name, lang, level, goal ->
                    settingsViewModel.resetApiKeyTestState()
                    settingsViewModel.completeOnboarding(
                        userName = name,
                        language = lang,
                        level = level,
                        goal = goal
                    )
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Main.route) {
            MainShellScreen(
                userPreferences = userPreferences,
                sessionState = sessionState,
                sessions = allSessions,
                bookmarkedWordsCount = bookmarkedWordsCount,
                completedLearnActivities = completedLearnActivities,
                learnActivityTimestamps = learnActivityTimestamps,
                hasApiKey = hasApiKey,
                onStartFreeCall = {
                    liveSessionViewModel.prepareFreeCall()
                    navController.navigate(Screen.Conversation.createRoute(autoStart = true))
                },
                onReturnToActiveCall = {
                    navController.navigate(Screen.Conversation.createRoute(autoStart = false))
                },
                onStartFreeChat = {
                    chatViewModel.startFreeChat()
                    navController.navigate(Screen.Chat.route)
                },
                onStartScenarioVoice = { scenario ->
                    liveSessionViewModel.prepareScenarioForVoice(scenario)
                    navController.navigate(Screen.Conversation.createRoute(autoStart = true))
                },
                onStartScenarioChat = { scenario ->
                    chatViewModel.startScenarioChat(scenario)
                    navController.navigate(Screen.Chat.route)
                },
                onOpenLearnReading = { activity ->
                    navController.navigate(Screen.ReadingExercise.createRoute(activity.id))
                },
                onOpenLearnGrammar = { activity ->
                    navController.navigate(Screen.GrammarBuilder.createRoute(activity.id))
                },
                onStartLearnRoleplayVoice = { activity ->
                    settingsViewModel.markLearnActivityCompleted(activity.id)
                    liveSessionViewModel.prepareUnitRoleplayForVoice(activity)
                    navController.navigate(Screen.Conversation.createRoute(autoStart = true))
                },
                onStartLearnRoleplayChat = { activity ->
                    settingsViewModel.markLearnActivityCompleted(activity.id)
                    chatViewModel.startUnitRoleplayChat(activity)
                    navController.navigate(Screen.Chat.route)
                },
                onNavigateToFlashcards = {
                    navController.navigate(Screen.Flashcards.route)
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route)
                },
                onNavigateToSettings = {
                    settingsViewModel.resetApiKeyTestState()
                    navController.navigate(Screen.Settings.route)
                },
                onUpdateUserName = { name ->
                    settingsViewModel.setUserName(name)
                },
                onUpdateAvatarMascot = { mascotId ->
                    settingsViewModel.setAvatarMascotId(mascotId)
                },
                onAiVoiceChange = { voice ->
                    settingsViewModel.setAiVoice(voice)
                }
            )
        }

        composable(
            route = Screen.ReadingExercise.route,
            arguments = listOf(androidx.navigation.navArgument("activityId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val activityId = backStackEntry.arguments?.getString("activityId").orEmpty()
            val activity = LearnCurriculum.findActivity(activityId)
            if (activity != null) {
                ReadingExerciseScreen(
                    activity = activity,
                    isIndonesian = userPreferences.language == com.aibuddy.data.preferences.AppLanguage.INDONESIAN,
                    hasApiKey = hasApiKey,
                    onCompleted = { settingsViewModel.markLearnActivityCompleted(activity.id) },
                    onOpenSettings = {
                        settingsViewModel.resetApiKeyTestState()
                        navController.navigate(Screen.Settings.route)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = Screen.GrammarBuilder.route,
            arguments = listOf(androidx.navigation.navArgument("activityId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val activityId = backStackEntry.arguments?.getString("activityId").orEmpty()
            val activity = LearnCurriculum.findActivity(activityId)
            if (activity != null) {
                GrammarBuilderScreen(
                    activity = activity,
                    isIndonesian = userPreferences.language == com.aibuddy.data.preferences.AppLanguage.INDONESIAN,
                    onCompleted = { settingsViewModel.markLearnActivityCompleted(activity.id) },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.History.route) {
            HistoryScreen(
                sessions = allSessions,
                isIndonesian = userPreferences.language == com.aibuddy.data.preferences.AppLanguage.INDONESIAN,
                onOpenSessionDetail = { sessionId ->
                    navController.navigate(Screen.SessionDetail.createRoute(sessionId))
                },
                onDeleteSession = { sessionId ->
                    settingsViewModel.deleteSession(sessionId)
                },
                onClearAll = {
                    settingsViewModel.clearAllLocalHistory()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Chat.route) {
            val chatMessages by chatViewModel.messages.collectAsState()
            val isChatLoading by chatViewModel.isLoading.collectAsState()
            val chatError by chatViewModel.errorMessage.collectAsState()
            val chatFeedbacks by chatViewModel.feedbacks.collectAsState()
            val sessionModeState by chatViewModel.sessionModeState.collectAsState()

            ChatScreen(
                messages = chatMessages,
                isLoading = isChatLoading,
                errorMessage = chatError,
                feedbacks = chatFeedbacks,
                sessionModeState = sessionModeState,
                isIndonesian = userPreferences.language == com.aibuddy.data.preferences.AppLanguage.INDONESIAN,
                hapticFeedbackEnabled = userPreferences.hapticFeedbackEnabled,
                onSendMessage = { text -> chatViewModel.sendMessage(text) },
                onClearChat = { chatViewModel.clearChat() },
                onSelectMode = { mode -> chatViewModel.setLearningMode(mode) },
                onSkipExercise = { chatViewModel.skipCurrentQuestion() },
                onRepeatExercise = { chatViewModel.repeatCurrentQuestion() },
                onStopExercise = { chatViewModel.stopCurrentExercise() },
                onResumeExercise = { chatViewModel.resumePreviousExercise() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Conversation.route,
            arguments = listOf(
                androidx.navigation.navArgument("autoStart") {
                    type = androidx.navigation.NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val autoStart = backStackEntry.arguments?.getBoolean("autoStart") ?: false
            val liveFeedbacks by liveSessionViewModel.feedbacks.collectAsState()
            val liveModeState by liveSessionViewModel.sessionModeState.collectAsState()

            ConversationScreen(
                sessionState = sessionState,
                transcripts = transcripts,
                micAmplitude = micAmplitude,
                speakerAmplitude = speakerAmplitude,
                isMuted = isMuted,
                errorMessage = errorMessage,
                transcriptSheetState = transcriptSheetState,
                userPreferences = userPreferences,
                feedbacks = liveFeedbacks,
                sessionModeState = liveModeState,
                onSkipExercise = { liveSessionViewModel.skipCurrentQuestion() },
                onRepeatExercise = { liveSessionViewModel.repeatCurrentQuestion() },
                onStopExercise = { liveSessionViewModel.stopCurrentExercise() },
                onResumeExercise = { liveSessionViewModel.resumePreviousExercise() },
                onSelectMode = { mode -> liveSessionViewModel.setLearningMode(mode) },
                onToggleCall = { voiceName -> liveSessionViewModel.toggleCall(voiceName) },
                onToggleMute = { liveSessionViewModel.toggleMute() },
                onManualInterrupt = { liveSessionViewModel.manualBargeIn() },
                onToggleTranscript = { liveSessionViewModel.toggleTranscript() },
                onSetTranscriptSheetState = { state -> liveSessionViewModel.setTranscriptSheetState(state) },
                onSendTextMessage = { text -> liveSessionViewModel.sendTextMessage(text) },
                autoStartCall = autoStart,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                userPreferences = userPreferences,
                hasSavedApiKey = hasApiKey,
                maskedApiKey = maskedApiKey,
                initialUserKey = settingsViewModel.getCurrentStoredUserKey(),
                apiKeyTestState = apiKeyTestState,
                onTestAndSaveApiKey = { key ->
                    settingsViewModel.testAndSaveApiKey(key, autoSaveOnValid = true)
                },
                onClearApiKey = { settingsViewModel.clearApiKey() },
                onEnglishLevelChange = { settingsViewModel.setEnglishLevel(it) },
                onLearningGoalChange = { settingsViewModel.setLearningGoal(it) },
                onCorrectionPolicyChange = { settingsViewModel.setCorrectionPolicy(it) },
                onThemeModeChange = { settingsViewModel.setThemeMode(it) },
                onLanguageChange = { settingsViewModel.setLanguage(it) },
                onAiVoiceChange = { settingsViewModel.setAiVoice(it) },
                onClearAllHistory = { settingsViewModel.clearAllLocalHistory() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.DiagnosticM0.route) {
            M0FeasibilityScreen(
                sessionState = sessionState,
                metrics = metrics,
                transcripts = transcripts,
                micAmplitude = micAmplitude,
                speakerAmplitude = speakerAmplitude,
                isMuted = isMuted,
                errorMessage = errorMessage,
                hasMicPermission = hasMicPermission,
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                onToggleCall = { liveSessionViewModel.toggleCall(userPreferences.aiVoice) },
                onToggleMute = { liveSessionViewModel.toggleMute() },
                onManualInterrupt = { liveSessionViewModel.manualBargeIn() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Flashcards.route) {
            val flashcardViewModel: FlashcardViewModel = viewModel(
                factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        return FlashcardViewModel(
                            application = context.applicationContext as android.app.Application,
                            getAudioSessionState = { liveSessionViewModel.sessionState.value }
                        ) as T
                    }
                }
            )
            FlashcardScreen(
                viewModel = flashcardViewModel,
                userPreferences = userPreferences,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.SessionDetail.route,
            arguments = listOf(androidx.navigation.navArgument("sessionId") { type = androidx.navigation.NavType.StringType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
            SessionDetailScreen(
                sessionId = sessionId,
                isIndonesian = userPreferences.language == com.aibuddy.data.preferences.AppLanguage.INDONESIAN,
                onBack = { navController.popBackStack() }
            )
        }
    }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0912))
            )
        }

        if (showSplash) {
            FlueloSplashOverlay(
                isIndonesian = userPreferences.language == com.aibuddy.data.preferences.AppLanguage.INDONESIAN,
                onFinished = { showSplash = false }
            )
        }
    }
}
