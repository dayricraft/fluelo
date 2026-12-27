package com.aibuddy.domain.learn

import com.aibuddy.data.learn.PronunciationEvaluator
import com.aibuddy.ui.components.TutorCharacter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LearnCurriculumTest {

    @Test
    fun unit1StartsUnlockedWhileUnit2RequiresUnit1Completion() {
        val emptyCompleted = emptySet<String>()
        assertTrue(LearnCurriculum.isUnitUnlocked(1, emptyCompleted))
        assertTrue(LearnCurriculum.isActivityUnlocked("u1_reading", emptyCompleted))
        assertFalse(LearnCurriculum.isActivityUnlocked("u1_grammar", emptyCompleted))
        assertFalse(LearnCurriculum.isUnitUnlocked(2, emptyCompleted))

        val afterReading = setOf("u1_reading")
        assertTrue(LearnCurriculum.isActivityUnlocked("u1_grammar", afterReading))
        assertFalse(LearnCurriculum.isActivityUnlocked("u1_roleplay", afterReading))

        val afterUnit1 = setOf("u1_reading", "u1_grammar", "u1_roleplay")
        assertTrue(LearnCurriculum.isUnitCompleted(LearnCurriculum.units[0], afterUnit1))
        assertTrue(LearnCurriculum.isUnitUnlocked(2, afterUnit1))
        assertTrue(LearnCurriculum.isActivityUnlocked("u2_reading", afterUnit1))
    }

    @Test
    fun allThreeEditorialTutorsAreAssignedAcrossAllTenUnits() {
        val tutorsUsed = LearnCurriculum.units.map { it.tutor }.toSet()
        assertTrue(TutorCharacter.SHAFIA in tutorsUsed)
        assertTrue(TutorCharacter.KEVIN in tutorsUsed)
        assertTrue(TutorCharacter.OLIVE in tutorsUsed)
        assertEquals(10, LearnCurriculum.units.size)
        assertEquals(30, LearnCurriculum.allActivitiesOrdered.size)

        // Verify unique IDs, valid reading/grammar/roleplay payloads, and progressive numbering 1..10
        assertEquals((1..10).toList(), LearnCurriculum.units.map { it.number })
        val allIds = LearnCurriculum.allActivitiesOrdered.map { it.id }
        assertEquals(allIds.size, allIds.toSet().size)

        LearnCurriculum.allActivitiesOrdered.forEach { act ->
            when (act.type) {
                ActivityType.READING -> {
                    assertEquals(3, act.readingItems.size)
                    act.readingItems.forEach { item ->
                        assertTrue(item.sentence.isNotBlank())
                        assertTrue(item.focusWord.isNotBlank())
                        assertTrue(item.phoneticHint.isNotBlank())
                        assertTrue(item.translationId.isNotBlank())
                    }
                }
                ActivityType.GRAMMAR -> {
                    assertTrue(act.grammarItems.size >= 3)
                    act.grammarItems.forEach { q ->
                        assertTrue(q.options.size >= 3)
                        assertTrue(q.correctIndex in q.options.indices)
                        assertTrue(q.explanationId.isNotBlank())
                        assertTrue(q.explanationEn.isNotBlank())
                    }
                }
                ActivityType.ROLEPLAY -> {
                    assertNotNull(act.roleplayScenario)
                    assertEquals(act.tutor.id, act.roleplayScenario?.tutorId)
                    assertTrue(act.roleplayOpeningEn.isNotBlank())
                }
            }
        }

        // Verify Unit 10 unlocks only after Units 1..9 (first 27 activities) are completed
        val first27 = LearnCurriculum.allActivitiesOrdered.take(27).map { it.id }.toSet()
        assertFalse(LearnCurriculum.isUnitUnlocked(10, first27 - "u9_roleplay"))
        assertTrue(LearnCurriculum.isUnitUnlocked(10, first27))
    }

    @Test
    fun wavWrapperAddsValid44ByteRiffHeaderAndFeedbackParses() {
        val pcm = ByteArray(3200) { 1 }
        val wav = PronunciationEvaluator.wrapPcmAsWav(pcm)
        assertEquals(44 + 3200, wav.size)
        assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))

        val evaluator = PronunciationEvaluator(apiKeyProvider = { "" })
        val fb = evaluator.parseFeedbackJson(
            """{"score": 88, "heardText": "I will practice English every day", "focusWordClear": true, "tip": "Pelafalan practice sudah jelas!"}"""
        )
        assertNotNull(fb)
        assertEquals(88, fb!!.score)
        assertTrue(fb.focusWordClear)

        val silenceRms = PronunciationEvaluator.computePcm16Rms(ByteArray(3200), 3200)
        assertEquals(0f, silenceRms, 0.0001f)
    }

    @Test
    fun readingScoreEngineScoresInstantMatchAndMissingFocusWord() {
        val exact = ReadingScoreEngine.score(
            expectedSentence = "I will practice English every day",
            focusWord = "practice",
            phoneticHint = "/ˈpræk.tɪs/",
            recognizedText = "I will practice English every day",
            confidence = 0.94f,
            isIndonesian = true
        )
        assertTrue(exact.score >= 90)
        assertTrue(exact.focusWordClear)

        val missedFocus = ReadingScoreEngine.score(
            expectedSentence = "I will practice English every day",
            focusWord = "practice",
            phoneticHint = "/ˈpræk.tɪs/",
            recognizedText = "I will play English every day",
            confidence = 0.85f,
            isIndonesian = true
        )
        assertFalse(missedFocus.focusWordClear)
        assertTrue(missedFocus.score < exact.score)
    }

    @Test
    fun tutorVoicesAndPersonasAreDistinctAndSoundEffectsSynthesize() {
        assertEquals("Aoede", TutorCharacter.SHAFIA.defaultVoice)
        assertEquals("Leda", TutorCharacter.OLIVE.defaultVoice)
        assertEquals("Puck", TutorCharacter.KEVIN.defaultVoice)
        assertEquals(3, TutorCharacter.entries.map { it.defaultVoice }.toSet().size)

        val shafiaScenario = LearnCurriculum.units.first().activities.last().roleplayScenario
        val shafiaPrompt = com.aibuddy.data.prompt.BuddyPrompts.buildLiveSystemInstruction(
            activeScenario = shafiaScenario
        )
        assertTrue(shafiaPrompt.contains("You are Shafia"))
        assertTrue(shafiaPrompt.contains("female"))

        val tap = com.aibuddy.audio.UiSoundEffects.synthesizeTone(680.0, 480.0, 28, 0.22, 11.0)
        val chime = com.aibuddy.audio.UiSoundEffects.synthesizeHarmonicNote(523.25, 75, 0.30, 6.0)
        assertTrue(tap.isNotEmpty() && tap.any { it.toInt() != 0 })
        assertTrue(chime.isNotEmpty() && chime.any { it.toInt() != 0 })
    }

    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @Test
    fun liveSetupAndAudioPayloadsSerializeWithoutExplicitNulls() {
        val json = kotlinx.serialization.json.Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            explicitNulls = false
        }
        val setup = com.aibuddy.live.LiveClientSetup(
            setup = com.aibuddy.live.LiveSetupConfig(
                generationConfig = com.aibuddy.live.LiveGenerationConfig(
                    speechConfig = com.aibuddy.live.LiveSpeechConfig(
                        voiceConfig = com.aibuddy.live.LiveVoiceConfig(
                            prebuiltVoiceConfig = com.aibuddy.live.LivePrebuiltVoiceConfig(voiceName = "Aoede")
                        )
                    )
                ),
                realtimeInputConfig = com.aibuddy.live.LiveRealtimeInputConfig(
                    automaticActivityDetection = com.aibuddy.live.LiveAutomaticActivityDetection(
                        startOfSpeechSensitivity = "START_SENSITIVITY_HIGH",
                        prefixPaddingMs = 120,
                        endOfSpeechSensitivity = "END_SENSITIVITY_HIGH",
                        silenceDurationMs = 450
                    )
                ),
                contextWindowCompression = com.aibuddy.live.LiveContextWindowCompressionConfig(
                    slidingWindow = com.aibuddy.live.LiveSlidingWindow()
                )
            )
        )
        val encodedSetup = json.encodeToString(com.aibuddy.live.LiveClientSetup.serializer(), setup)
        assertTrue(encodedSetup.contains("\"voiceName\":\"Aoede\""))
        assertTrue(encodedSetup.contains("\"silenceDurationMs\":450"))
        assertTrue(encodedSetup.contains("\"slidingWindow\":{}"))
        assertFalse(encodedSetup.contains(":null"))

        val audioFrame = com.aibuddy.live.LiveRealtimeInput(
            realtimeInput = com.aibuddy.live.LiveRealtimeInputPayload(
                audio = com.aibuddy.live.LiveBlob(data = "AAAA")
            )
        )
        val encodedAudio = json.encodeToString(com.aibuddy.live.LiveRealtimeInput.serializer(), audioFrame)
        assertTrue(encodedAudio.contains("\"audio\""))
        assertFalse(encodedAudio.contains("audioStreamEnd"))
        assertFalse(encodedAudio.contains(":null"))
    }

    @Test
    fun appUpdateManagerComparesSemverTagsAccurately() {
        assertTrue(com.aibuddy.data.app.AppUpdateManager.isNewerVersion("v1.0.1", "1.0.0"))
        assertTrue(com.aibuddy.data.app.AppUpdateManager.isNewerVersion("1.1.0", "1.0.9"))
        assertTrue(com.aibuddy.data.app.AppUpdateManager.isNewerVersion("v2.0.0", "1.9.9"))
        assertFalse(com.aibuddy.data.app.AppUpdateManager.isNewerVersion("v1.0.0", "1.0.0"))
        assertFalse(com.aibuddy.data.app.AppUpdateManager.isNewerVersion("v0.9.9", "1.0.0"))
    }
}
