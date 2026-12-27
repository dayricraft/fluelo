package com.aibuddy.domain.practice

import com.aibuddy.data.preferences.EnglishLevel
import com.aibuddy.data.preferences.LearningGoal
import com.aibuddy.data.prompt.BuddyPrompts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeCatalogTest {

    @Test
    fun catalogHasUniqueIdsAndCoversEveryCategory() {
        val all = PracticeCatalog.allScenarios
        assertTrue(all.size >= 20)
        assertEquals(all.size, all.map { it.id }.toSet().size)

        val grouped = PracticeCatalog.groupedByCategory()
        PracticeCategory.entries.forEach { category ->
            val items = grouped[category].orEmpty()
            assertTrue("Category $category should not be empty", items.isNotEmpty())
        }
    }

    @Test
    fun scenarioConvertsToRoleplayAndInjectsIntoLivePrompt() {
        val interview = PracticeCatalog.findById("career_interview")
        assertNotNull(interview)

        val roleplay = interview!!.toRoleplayScenario(isIndonesian = false)
        assertEquals("Job Interview", roleplay.title)
        assertTrue(roleplay.buddyRole.isNotBlank())
        assertTrue(roleplay.userRole.isNotBlank())

        val livePrompt = BuddyPrompts.buildLiveSystemInstruction(
            englishLevel = EnglishLevel.INTERMEDIATE,
            learningGoal = LearningGoal.CAREER_INTERVIEW,
            userName = "Hariri",
            activeScenario = roleplay
        )
        assertTrue(livePrompt.contains("ACTIVE ROLEPLAY SCENARIO"))
        assertTrue(livePrompt.contains("Job Interview"))
        assertTrue(livePrompt.contains(roleplay.buddyRole))
    }

    @Test
    fun noScenarioTitleOrOpeningContainsEmDash() {
        PracticeCatalog.allScenarios.forEach { item ->
            assertTrue(!item.titleId.contains('\u2014'))
            assertTrue(!item.titleEn.contains('\u2014'))
            assertTrue(!item.openingLineEn.contains('\u2014'))
        }
    }
}
