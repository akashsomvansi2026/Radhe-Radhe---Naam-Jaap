package com.skysoftsolutions.localaiapp.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.skysoftsolutions.localaiapp.R
import com.skysoftsolutions.localaiapp.core.database.dao.ReminderDao
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferencesDataStore
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ReminderBroadcastReceiver : BroadcastReceiver() {

    @Inject
    lateinit var notificationHelper: ReminderNotificationHelper

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    @Inject
    lateinit var reminderDao: ReminderDao

    @Inject
    lateinit var preferencesDataStore: UserPreferencesDataStore

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ReminderScheduler.ACTION_TRIGGER_REMINDER -> {
                val reminderId = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L)
                val pendingResult = goAsync()
                CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                    try {
                        val prefs = preferencesDataStore.preferencesFlow.first()
                        val reminder = if (reminderId > 0L) {
                            reminderDao.getReminderById(reminderId)
                        } else {
                            null
                        }
                        if (prefs.reminderNotificationsEnabled && (reminder == null || reminder.isEnabled)) {
                            val title = context.getString(R.string.notification_title)
                            val msg = context.getString(R.string.notification_default_message)
                            val sound = reminder?.soundEnabled ?: intent.getBooleanExtra(
                                ReminderScheduler.EXTRA_SOUND_ENABLED,
                                true
                            )
                            notificationHelper.showReminderNotification(
                                reminderId = if (reminderId > 0) reminderId else 1L,
                                title = title,
                                message = msg,
                                soundEnabled = sound
                            )
                        }
                        if (reminder != null && reminder.isEnabled && prefs.reminderNotificationsEnabled) {
                            reminderScheduler.scheduleReminder(reminder)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                val request = OneTimeWorkRequestBuilder<ReminderRescheduleWorker>().build()
                WorkManager.getInstance(context).enqueueUniqueWork(
                    "reschedule_reminders_work",
                    ExistingWorkPolicy.REPLACE,
                    request
                )
            }
        }
    }
}
