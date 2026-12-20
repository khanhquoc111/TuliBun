package com.tulibun.app.reminder

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tulibun.app.MainActivity
import com.tulibun.app.R
import com.tulibun.app.TulibunApp
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as TulibunApp
        val container = app.container
        val scheduler = container.reminderScheduler
        return try {
            val settings = container.settingsStore.settings.first()
            if (!settings.reminderEnabled || !scheduler.notificationsAllowed()) return Result.success()
            val scheduledAt = inputData.getLong(ReminderScheduler.SCHEDULED_AT, 0)
            val zone = ZoneId.systemDefault()
            val date = Instant.ofEpochMilli(scheduledAt).atZone(zone).toLocalDate()
            if (scheduledAt > 0 && date == java.time.LocalDate.now(zone)) {
                val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
                if (!container.transactionRepository.hasInRange(start, scheduledAt)) showReminder()
            }
            scheduler.ensureScheduled(scheduledAt)
            Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.retry()
        }
    }

    @SuppressLint("MissingPermission")
    private fun showReminder() {
        val intent = Intent(applicationContext, MainActivity::class.java)
            .setAction(ReminderScheduler.OPEN_ADD)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val pending = PendingIntent.getActivity(applicationContext, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(applicationContext, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_reminder_notification)
            .setContentTitle(applicationContext.getString(R.string.reminder_notification_title))
            .setContentText(applicationContext.getString(R.string.reminder_notification_body))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        applicationContext.getSystemService(NotificationManager::class.java).notify(REMINDER_ID, notification)
    }

    companion object {
        private const val REMINDER_ID = 20
    }
}
