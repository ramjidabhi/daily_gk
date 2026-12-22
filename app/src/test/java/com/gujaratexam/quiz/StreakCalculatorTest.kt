package com.gujaratexam.quiz

import com.gujaratexam.quiz.domain.logic.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {

    private val today = LocalDate.of(2026, 12, 22)

    @Test
    fun emptyHistoryGivesZeroStreak() {
        val info = StreakCalculator.calculate(emptySet(), today)
        assertEquals(0, info.currentStreak)
        assertEquals(0, info.longestStreak)
        assertFalse(info.todayDone)
    }

    @Test
    fun todayCompletedCountsAsOne() {
        val info = StreakCalculator.calculate(setOf("2026-12-22"), today)
        assertEquals(1, info.currentStreak)
        assertEquals(1, info.longestStreak)
        assertTrue(info.todayDone)
    }

    @Test
    fun yesterdayStreakStaysAliveUntilTodayEnds() {
        val info = StreakCalculator.calculate(
            setOf("2026-12-19", "2026-12-20", "2026-12-21"),
            today
        )
        assertEquals(3, info.currentStreak)
        assertEquals(3, info.longestStreak)
        assertFalse(info.todayDone)
    }

    @Test
    fun missedDayBreaksCurrentStreakButKeepsLongest() {
        val info = StreakCalculator.calculate(
            setOf("2026-12-10", "2026-12-11", "2026-12-12", "2026-12-13", "2026-12-20"),
            today
        )
        assertEquals(0, info.currentStreak)
        assertEquals(4, info.longestStreak)
        assertFalse(info.todayDone)
    }

    @Test
    fun consecutiveStreakIncludingToday() {
        val info = StreakCalculator.calculate(
            setOf("2026-12-20", "2026-12-21", "2026-12-22"),
            today
        )
        assertEquals(3, info.currentStreak)
        assertEquals(3, info.longestStreak)
        assertTrue(info.todayDone)
    }
}
