package com.aibuddy.domain.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class ProfileStatsCalculatorTest {

    private fun epochFor(date: LocalDate): Long {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() + 3600_000L
    }

    @Test
    fun emptySessionsReturnsZeroStreak() {
        val stats = ProfileStatsCalculator.calculateStreak(
            sessionEpochMsList = emptyList(),
            today = LocalDate.of(2026, 12, 27),
            zoneId = ZoneOffset.UTC
        )
        assertEquals(0, stats.currentStreakDays)
        assertEquals(0, stats.longestStreakDays)
        assertTrue(stats.activeDates.isEmpty())
    }

    @Test
    fun consecutiveDaysEndingTodayCountsCurrentStreak() {
        val today = LocalDate.of(2026, 12, 27)
        val epochs = listOf(
            epochFor(today.minusDays(2)),
            epochFor(today.minusDays(1)),
            epochFor(today),
            epochFor(today) // Duplicate session on same day should not double count
        )
        val stats = ProfileStatsCalculator.calculateStreak(epochs, today = today, zoneId = ZoneOffset.UTC)
        assertEquals(3, stats.currentStreakDays)
        assertEquals(3, stats.longestStreakDays)
        assertEquals(3, stats.activeDates.size)
    }

    @Test
    fun streakEndingYesterdayRemainsAliveUntilTodayEnds() {
        val today = LocalDate.of(2026, 12, 27)
        val epochs = listOf(
            epochFor(today.minusDays(3)),
            epochFor(today.minusDays(2)),
            epochFor(today.minusDays(1))
        )
        val stats = ProfileStatsCalculator.calculateStreak(epochs, today = today, zoneId = ZoneOffset.UTC)
        assertEquals(3, stats.currentStreakDays)
        assertEquals(3, stats.longestStreakDays)
    }

    @Test
    fun brokenStreakResetsCurrentButPreservesLongest() {
        val today = LocalDate.of(2026, 12, 27)
        val epochs = listOf(
            epochFor(today.minusDays(10)),
            epochFor(today.minusDays(9)),
            epochFor(today.minusDays(8)),
            epochFor(today.minusDays(7)),
            epochFor(today.minusDays(3))
        )
        val stats = ProfileStatsCalculator.calculateStreak(epochs, today = today, zoneId = ZoneOffset.UTC)
        assertEquals(0, stats.currentStreakDays)
        assertEquals(4, stats.longestStreakDays)
    }
}
