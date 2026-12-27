package com.aibuddy.data.security

import com.aibuddy.data.mode.SessionModeState
import com.aibuddy.data.preferences.EnglishLevel
import com.aibuddy.data.preferences.LearningGoal
import com.aibuddy.data.prompt.BuddyPrompts
import com.aibuddy.ui.components.MascotId
import com.aibuddy.ui.components.computeGreetingName
import com.aibuddy.ui.components.computeInitials
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ByokAndProfileHelpersTest {

    @Test
    fun maskApiKeyHidesMiddleCharacters() {
        assertEquals("", SecureApiKeyStore.maskApiKey(""))
        assertEquals("****", SecureApiKeyStore.maskApiKey("short"))
        assertEquals("AIzaSy...9xKf", SecureApiKeyStore.maskApiKey("AIzaSyDUMMYTESTKEY1234569xKf"))
    }

    @Test
    fun errorFormatterExplainsInvalidKeyAndQuota429() {
        val authErr = GeminiErrorFormatter.formatHttpError(401, "Unauthorized", isIndonesian = true)
        assertTrue(authErr.contains("API Key"))

        val quotaErr = GeminiErrorFormatter.formatHttpError(429, "Quota exceeded", isIndonesian = true)
        assertTrue(quotaErr.contains("429"))
        assertTrue(quotaErr.contains("Google AI Studio"))
    }

    @Test
    fun promptsIncludeSelectedLevelAndGoal() {
        val livePrompt = BuddyPrompts.buildLiveSystemInstruction(
            englishLevel = EnglishLevel.ADVANCED,
            learningGoal = LearningGoal.CAREER_INTERVIEW,
            userName = "Ahmad"
        )
        assertTrue(livePrompt.contains("ADVANCED"))
        assertTrue(livePrompt.contains("interviews"))
        assertTrue(livePrompt.contains("Ahmad"))

        val chatPrompt = BuddyPrompts.buildChatSystemPrompt(
            sessionState = SessionModeState(),
            englishLevel = EnglishLevel.INTERMEDIATE,
            learningGoal = LearningGoal.TRAVEL_ABROAD
        )
        assertTrue(chatPrompt.contains("INTERMEDIATE"))
        assertTrue(chatPrompt.contains("travel"))
    }

    @Test
    fun mascotCastHasAllElevenCharactersAndInitialsWork() {
        assertEquals(11, MascotId.entries.size)
        assertEquals(MascotId.BRAM, MascotId.fromId("bram"))
        assertEquals("AH", computeInitials("Ahmad Hariri"))
        assertEquals("BU", computeInitials("Buddy"))
        assertEquals("FL", computeInitials("   "))
        assertEquals("Hariri", computeGreetingName("Ahmad Hariri"))
        assertEquals("Santoso", computeGreetingName("Budi Agung Santoso"))
        assertEquals("Ahmad", computeGreetingName("Ahmad"))
        assertEquals("Teman", computeGreetingName("   "))
    }
}
