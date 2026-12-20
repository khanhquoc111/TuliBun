package com.tulibun.app.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.tulibun.app.R
import com.tulibun.app.data.prefs.SettingsStore
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

fun nextReminder(now: ZonedDateTime, time: LocalTime): ZonedDateTime {
    val today = now.toLocalDate().atTime(time).atZone(now.zone)
    return if (today.isAfter(now)) today else now.toLocalDate().plusDays(1).atTime(time).atZone(now.zone)
}

class ReminderScheduler(private val context: Context, private val settings: SettingsStore) {
    private val mutex = Mutex()
    private val workManager get() = WorkManager.getInstance(context)

    fun createChannel() {
        val channel = NotificationChannel(CHANNEL_ID, context.getString(R.string.reminder_channel), NotificationManager.IMPORTANCE_DEFAULT)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun notificationsAllowed(): Boolean =
        context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()

    suspend fun setEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        mutex.withLock {
            settings.setReminderEnabled(enabled)
            replaceSchedule()
        }
    }

    suspend fun setTime(time: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            settings.setReminderTime(time)
            replaceSchedule()
        }
    }

    suspend fun ensureScheduled(afterMillis: Long? = null) = withContext(Dispatchers.IO) {
        mutex.withLock { enqueueNext(afterMillis) }
    }

    private suspend fun replaceSchedule() {
        workManager.cancelAllWorkByTag(WORK_TAG).result.get()
        enqueueNext()
    }

    private suspend fun enqueueNext(afterMillis: Long? = null) {
        val current = settings.settings.first()
        if (!current.reminderEnabled || !notificationsAllowed()) return
        val now = ZonedDateTime.now()
        val reference = afterMillis?.let { Instant.ofEpochMilli(it).atZone(now.zone) }
            ?.takeIf { it.isAfter(now) } ?: now
        val next = nextReminder(reference, LocalTime.parse(current.reminderTime))
        val delay = Duration.between(now.toInstant(), next.toInstant()).toMillis().coerceAtLeast(0)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(SCHEDULED_AT to next.toInstant().toEpochMilli()))
            .addTag(WORK_TAG)
            .build()
        // Each scheduled instant has its own name so a running worker can enqueue tomorrow.
        workManager.enqueueUniqueWork("$WORK_TAG-${next.toInstant().toEpochMilli()}", ExistingWorkPolicy.KEEP, request).result.get()
    }

    companion object {
        const val CHANNEL_ID = "daily_reminder"
        const val WORK_TAG = "daily_reminder_work"
        const val SCHEDULED_AT = "scheduled_at"
        const val OPEN_ADD = "com.tulibun.app.OPEN_ADD_TRANSACTION"
    }
}
