package com.gujaratexam.quiz

import com.gujaratexam.quiz.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class ReminderSchedulerTest {

    @Test
    fun futureTimeTodaySchedulesToday() {
        val now = LocalDateTime.of(2026, 12, 22, 6, 0, 0)
        val delay = ReminderScheduler.computeInitialDelayMillis(7, 30, now)
        assertEquals(90L * 60L * 1000L, delay)
    }

    @Test
    fun pastTimeTodaySchedulesTomorrow() {
        val now = LocalDateTime.of(2026, 12, 22, 8, 0, 0)
        val delay = ReminderScheduler.computeInitialDelayMillis(7, 30, now)
        assertEquals(23L * 60L * 60L * 1000L + 30L * 60L * 1000L, delay)
    }

    @Test
    fun exactCurrentTimeSchedulesTomorrow() {
        val now = LocalDateTime.of(2026, 12, 22, 7, 30, 0)
        val delay = ReminderScheduler.computeInitialDelayMillis(7, 30, now)
        assertEquals(24L * 60L * 60L * 1000L, delay)
    }
}
