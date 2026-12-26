package com.gujaratexam.quiz.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.gujaratexam.quiz.MainActivity
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.data.db.QuizDatabase
import com.gujaratexam.quiz.data.prefs.UserPreferences
import com.gujaratexam.quiz.data.repository.QuizRepository
import com.gujaratexam.quiz.ui.LocaleContextWrapper

class DailyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = UserPreferences(applicationContext)
        val settings = prefs.getSettingsSnapshot()
        if (!settings.reminderEnabled) {
            return Result.success()
        }

        val slot = inputData.getInt(ReminderScheduler.KEY_SLOT, ReminderScheduler.SLOT_AFTERNOON)
        val slotEnabled = when (slot) {
            ReminderScheduler.SLOT_MORNING -> settings.morningReminderEnabled
            ReminderScheduler.SLOT_NIGHT -> settings.nightReminderEnabled
            else -> settings.afternoonReminderEnabled
        }
        val hour = when (slot) {
            ReminderScheduler.SLOT_MORNING -> settings.morningHour
            ReminderScheduler.SLOT_NIGHT -> settings.nightHour
            else -> settings.reminderHour
        }
        val minute = when (slot) {
            ReminderScheduler.SLOT_MORNING -> settings.morningMinute
            ReminderScheduler.SLOT_NIGHT -> settings.nightMinute
            else -> settings.reminderMinute
        }
        if (!slotEnabled) return Result.success()

        val (titleRes, bodyRes) = when (slot) {
            ReminderScheduler.SLOT_MORNING -> R.string.notif_morning_title to R.string.notif_morning_body
            ReminderScheduler.SLOT_NIGHT -> R.string.notif_night_title to R.string.notif_night_body
            else -> R.string.notif_title to R.string.notif_body
        }

        val repo = QuizRepository(QuizDatabase.getInstance(applicationContext))
        val shouldNotify = if (slot == ReminderScheduler.SLOT_AFTERNOON) {
            !repo.isTodayAnySetCompleted()
        } else {
            true
        }

        if (shouldNotify) {
            showNotification(slot, titleRes, bodyRes, settings.appLanguage.tag)
        }

        ReminderScheduler.scheduleSlot(applicationContext, slot, hour, minute)
        return Result.success()
    }

    private fun showNotification(slot: Int, titleRes: Int, bodyRes: Int, languageTag: String) {
        val localizedCtx = LocaleContextWrapper(applicationContext, languageTag)
        createChannel(localizedCtx)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            slot,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_quiz)
            .setContentTitle(localizedCtx.getString(titleRes))
            .setContentText(localizedCtx.getString(bodyRes))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_BASE_ID + slot, notification)
    }

    private fun createChannel(localizedCtx: Context) {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            localizedCtx.getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = localizedCtx.getString(R.string.notif_channel_desc)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "daily_study_reminder"
        const val NOTIFICATION_BASE_ID = 1000
    }
}
