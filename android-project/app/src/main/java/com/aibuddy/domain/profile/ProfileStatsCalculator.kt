package com.aibuddy.domain.profile

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class StreakStats(
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val activeDates: Set<LocalDate>
)

/**
 * Computes real learning streak statistics purely from persisted session timestamps.
 * Never fabricates numbers: returns 0 when no local sessions exist.
 */
object ProfileStatsCalculator {

    fun calculateStreak(
        sessionEpochMsList: List<Long>,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): StreakStats {
        if (sessionEpochMsList.isEmpty()) {
            return StreakStats(0, 0, emptySet())
        }

        val activeDates = sessionEpochMsList
            .filter { it > 0L }
            .map { Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate() }
            .toSet()

        if (activeDates.isEmpty()) {
            return StreakStats(0, 0, emptySet())
        }

        // Current streak counts consecutive days ending today, or yesterday if user hasn't practiced yet today
        val currentStreak = when {
            today in activeDates -> countConsecutiveBackward(activeDates, today)
            today.minusDays(1) in activeDates -> countConsecutiveBackward(activeDates, today.minusDays(1))
            else -> 0
        }

        // Longest streak across all recorded dates
        val sortedDates = activeDates.sorted()
        var longest = 1
        var run = 1
        for (i in 1 until sortedDates.size) {
            if (sortedDates[i] == sortedDates[i - 1].plusDays(1)) {
                run++
                if (run > longest) longest = run
            } else {
                run = 1
            }
        }

        return StreakStats(
            currentStreakDays = currentStreak,
            longestStreakDays = longest,
            activeDates = activeDates
        )
    }

    private fun countConsecutiveBackward(dates: Set<LocalDate>, startDate: LocalDate): Int {
        var count = 0
        var cursor = startDate
        while (cursor in dates) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }
}
