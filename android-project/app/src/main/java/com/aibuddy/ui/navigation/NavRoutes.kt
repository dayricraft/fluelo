package com.aibuddy.ui.navigation

sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Main : Screen("main")
    data object Home : Screen("home")
    data object Conversation : Screen("conversation?autoStart={autoStart}") {
        fun createRoute(autoStart: Boolean = false): String = "conversation?autoStart=$autoStart"
    }
    data object Chat : Screen("chat")
    data object History : Screen("history")
    data object Settings : Screen("settings")
    data object DiagnosticM0 : Screen("diagnostic_m0")
    data object Flashcards : Screen("flashcards")
    data object ReadingExercise : Screen("learn_reading/{activityId}") {
        fun createRoute(activityId: String): String = "learn_reading/$activityId"
    }
    data object GrammarBuilder : Screen("learn_grammar/{activityId}") {
        fun createRoute(activityId: String): String = "learn_grammar/$activityId"
    }
    data object SessionDetail : Screen("session_detail/{sessionId}") {
        fun createRoute(sessionId: String): String = "session_detail/$sessionId"
    }
}
