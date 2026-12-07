package com.skysoftsolutions.localaiapp.feature.reminder.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skysoftsolutions.localaiapp.core.database.dao.ReminderDao
import com.skysoftsolutions.localaiapp.core.database.entity.ReminderEntity
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferencesDataStore
import com.skysoftsolutions.localaiapp.core.notification.ReminderNotificationHelper
import com.skysoftsolutions.localaiapp.core.notification.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReminderUiState(
    val reminders: List<ReminderEntity> = emptyList(),
    val globalRemindersEnabled: Boolean = true,
    val hasNotificationPermission: Boolean = true,
    val canScheduleExactAlarms: Boolean = true,
    val languageCode: String = "hi"
)

@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val reminderDao: ReminderDao,
    private val preferencesDataStore: UserPreferencesDataStore,
    private val reminderScheduler: ReminderScheduler,
    private val notificationHelper: ReminderNotificationHelper
) : ViewModel() {

    private val permissionRefreshTrigger = MutableStateFlow(0)

    val uiState: StateFlow<ReminderUiState> = combine(
        reminderDao.observeReminders(),
        preferencesDataStore.preferencesFlow,
        permissionRefreshTrigger
    ) { reminders, prefs, _ ->
        ReminderUiState(
            reminders = reminders,
            globalRemindersEnabled = prefs.reminderNotificationsEnabled,
            hasNotificationPermission = notificationHelper.hasNotificationPermission(),
            canScheduleExactAlarms = reminderScheduler.canScheduleExactAlarms(),
            languageCode = prefs.languageCode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReminderUiState(
            hasNotificationPermission = notificationHelper.hasNotificationPermission(),
            canScheduleExactAlarms = reminderScheduler.canScheduleExactAlarms()
        )
    )

    init {
        ensureDefaultPresetsIfEmpty()
    }

    private fun ensureDefaultPresetsIfEmpty() {
        viewModelScope.launch {
            val existing = reminderDao.getAllRemindersOnce()
            if (existing.isEmpty()) {
                val morningId = reminderDao.insertReminder(
                    ReminderEntity(
                        label = "प्रातः नाम जप (Morning)",
                        hour = 6,
                        minute = 0,
                        isEnabled = false,
                        soundEnabled = true,
                        type = "MORNING"
                    )
                )
                val eveningId = reminderDao.insertReminder(
                    ReminderEntity(
                        label = "सायं नाम जप (Evening)",
                        hour = 19,
                        minute = 0,
                        isEnabled = false,
                        soundEnabled = true,
                        type = "EVENING"
                    )
                )
                // Both default disabled until user opts in or enables
                reminderScheduler.cancelReminder(morningId)
                reminderScheduler.cancelReminder(eveningId)
            }
        }
    }

    fun refreshPermissionStates() {
        permissionRefreshTrigger.value += 1
    }

    fun setGlobalRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setRemindersEnabled(enabled)
            val all = reminderDao.getAllRemindersOnce()
            reminderScheduler.rescheduleAll(all, enabled)
        }
    }

    fun toggleReminder(reminder: ReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(isEnabled = enabled)
            reminderDao.updateReminder(updated)
            val globalEnabled = uiState.value.globalRemindersEnabled
            if (enabled && globalEnabled) {
                reminderScheduler.scheduleReminder(updated)
            } else {
                reminderScheduler.cancelReminder(updated.id)
            }
        }
    }

    fun toggleReminderSound(reminder: ReminderEntity, soundEnabled: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(soundEnabled = soundEnabled)
            reminderDao.updateReminder(updated)
            if (updated.isEnabled && uiState.value.globalRemindersEnabled) {
                reminderScheduler.scheduleReminder(updated)
            }
        }
    }

    fun saveReminder(
        existing: ReminderEntity?,
        label: String,
        hour: Int,
        minute: Int,
        soundEnabled: Boolean,
        type: String
    ) {
        viewModelScope.launch {
            val cleanLabel = label.trim().ifBlank { "नाम जप रिमाइंडर" }
            if (existing == null) {
                val entity = ReminderEntity(
                    label = cleanLabel,
                    hour = hour.coerceIn(0, 23),
                    minute = minute.coerceIn(0, 59),
                    isEnabled = true,
                    soundEnabled = soundEnabled,
                    type = type
                )
                val id = reminderDao.insertReminder(entity)
                if (uiState.value.globalRemindersEnabled) {
                    reminderScheduler.scheduleReminder(entity.copy(id = id))
                }
            } else {
                val updated = existing.copy(
                    label = cleanLabel,
                    hour = hour.coerceIn(0, 23),
                    minute = minute.coerceIn(0, 59),
                    soundEnabled = soundEnabled,
                    type = type
                )
                reminderDao.updateReminder(updated)
                if (updated.isEnabled && uiState.value.globalRemindersEnabled) {
                    reminderScheduler.scheduleReminder(updated)
                } else {
                    reminderScheduler.cancelReminder(updated.id)
                }
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            reminderScheduler.cancelReminder(reminder.id)
            reminderDao.deleteReminder(reminder.id)
        }
    }

    fun sendTestNotification() {
        notificationHelper.showReminderNotification(
            reminderId = 9999L,
            soundEnabled = true
        )
    }
}
