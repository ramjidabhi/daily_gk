package com.gujaratexam.quiz.domain.logic

import com.gujaratexam.quiz.domain.model.StreakInfo
import java.time.LocalDate

/**
 * Calculates daily study streak.
 * A day counts as complete when at least ONE full daily set (25 questions) is finished.
 */
object StreakCalculator {
    fun calculate(completedDateStrings: Set<String>, today: LocalDate): StreakInfo {
        val dates = completedDateStrings
            .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
            .toSet()

        if (dates.isEmpty()) {
            return StreakInfo(currentStreak = 0, longestStreak = 0, todayDone = false)
        }

        val todayDone = today in dates
        val startDay = when {
            todayDone -> today
            today.minusDays(1) in dates -> today.minusDays(1)
            else -> null
        }

        var current = 0
        if (startDay != null) {
            var cursor: LocalDate = startDay
            while (cursor in dates) {
                current++
                cursor = cursor.minusDays(1)
            }
        }

        val sorted = dates.sorted()
        var longest = 1
        var run = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1].plusDays(1)) {
                run++
                if (run > longest) longest = run
            } else if (sorted[i] != sorted[i - 1]) {
                run = 1
            }
        }

        val recent7 = (0L..6L)
            .map { today.minusDays(it) }
            .filter { it in dates }
            .map { it.toString() }
            .toSet()

        return StreakInfo(
            currentStreak = current,
            longestStreak = maxOf(longest, current),
            todayDone = todayDone,
            recentActiveDates = recent7
        )
    }
}
