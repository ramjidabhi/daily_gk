package com.gujaratexam.quiz.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val WORK_NAME = "daily_quiz_reminder"
    const val KEY_HOUR = "reminder_hour"
    const val KEY_MINUTE = "reminder_minute"
    const val KEY_SLOT = "reminder_slot"

    const val SLOT_MORNING = 1
    const val SLOT_AFTERNOON = 2
    const val SLOT_NIGHT = 3

    private fun workNameForSlot(slot: Int): String = when (slot) {
        SLOT_MORNING -> "daily_quiz_reminder_morning"
        SLOT_AFTERNOON -> "daily_quiz_reminder_afternoon"
        SLOT_NIGHT -> "daily_quiz_reminder_night"
        else -> WORK_NAME
    }

    fun computeInitialDelayMillis(
        hour: Int,
        minute: Int,
        now: LocalDateTime = LocalDateTime.now()
    ): Long {
        var target = now
            .withHour(hour.coerceIn(0, 23))
            .withMinute(minute.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        return Duration.between(now, target).toMillis().coerceAtLeast(1_000L)
    }

    fun schedule(context: Context, hour: Int, minute: Int) {
        scheduleSlot(context, SLOT_AFTERNOON, hour, minute)
    }

    fun scheduleSlot(context: Context, slot: Int, hour: Int, minute: Int) {
        val delayMillis = computeInitialDelayMillis(hour, minute)
        val request = OneTimeWorkRequestBuilder<DailyReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_SLOT to slot, KEY_HOUR to hour, KEY_MINUTE to minute))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            workNameForSlot(slot),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelSlot(context: Context, slot: Int) {
        WorkManager.getInstance(context).cancelUniqueWork(workNameForSlot(slot))
    }

    fun cancel(context: Context) {
        cancelSlot(context, SLOT_MORNING)
        cancelSlot(context, SLOT_AFTERNOON)
        cancelSlot(context, SLOT_NIGHT)
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
