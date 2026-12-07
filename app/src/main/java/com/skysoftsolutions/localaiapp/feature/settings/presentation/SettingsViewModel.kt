package com.skysoftsolutions.localaiapp.feature.settings.presentation

import android.content.Context
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skysoftsolutions.localaiapp.core.common.BackupManager
import com.skysoftsolutions.localaiapp.core.common.DateUtils
import com.skysoftsolutions.localaiapp.core.database.dao.ReminderDao
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferences
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferencesDataStore
import com.skysoftsolutions.localaiapp.core.designsystem.ThemeMode
import com.skysoftsolutions.localaiapp.core.notification.ReminderScheduler
import com.skysoftsolutions.localaiapp.feature.home.domain.model.HomeDashboardStats
import com.skysoftsolutions.localaiapp.feature.home.domain.repository.SadhanaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val stats: HomeDashboardStats = HomeDashboardStats(),
    val statusMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesDataStore: UserPreferencesDataStore,
    private val sadhanaRepository: SadhanaRepository,
    private val backupManager: BackupManager,
    private val reminderDao: ReminderDao,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesDataStore.preferencesFlow,
        sadhanaRepository.observeHomeDashboardStats(),
        statusMessage
    ) { prefs, stats, status ->
        SettingsUiState(
            preferences = prefs,
            stats = stats,
            statusMessage = status
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setLanguage(code: String) {
        viewModelScope.launch {
            preferencesDataStore.setLanguageCode(code)
            withContext(Dispatchers.Main) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesDataStore.setThemeMode(mode)
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setVibrationEnabled(enabled)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setSoundEnabled(enabled)
        }
    }

    fun setKeepScreenAwake(enabled: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setKeepScreenAwake(enabled)
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesDataStore.setRemindersEnabled(enabled)
            val reminders = reminderDao.getAllRemindersOnce()
            reminderScheduler.rescheduleAll(reminders, enabled)
        }
    }

    suspend fun createExportFile(): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val json = backupManager.exportToJson()
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "radhe_radhe_backup_${DateUtils.todayKey()}.json")
            file.writeText(json)
            file
        }
    }

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val content = context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()
                        ?.use { it.readText() }
                        ?: throw IllegalStateException("Could not read backup file")
                    backupManager.importFromJson(content).getOrThrow()
                }
            }
            val isHindi = uiState.value.preferences.languageCode == "hi"
            result.onSuccess { importedRecords ->
                val reminders = reminderDao.getAllRemindersOnce()
                reminderScheduler.rescheduleAll(
                    reminders,
                    uiState.value.preferences.reminderNotificationsEnabled
                )
                statusMessage.value = if (isHindi) {
                    "बैकअप सफलतापूर्वक आयात हुआ ($importedRecords रिकॉर्ड)"
                } else {
                    "Backup restored successfully ($importedRecords records)"
                }
            }.onFailure { err ->
                statusMessage.value = if (isHindi) {
                    "बैकअप आयात विफल: ${err.localizedMessage ?: "अमान्य फ़ाइल"}"
                } else {
                    "Backup import failed: ${err.localizedMessage ?: "Invalid file"}"
                }
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            val existingReminders = reminderDao.getAllRemindersOnce()
            existingReminders.forEach { reminderScheduler.cancelReminder(it.id) }
            sadhanaRepository.resetAllSadhanaData()
            preferencesDataStore.resetDefaultsKeepOnboarding()
            val isHindi = uiState.value.preferences.languageCode == "hi"
            statusMessage.value = if (isHindi) {
                "सभी साधना डेटा सफलतापूर्वक रीसेट कर दिया गया है।"
            } else {
                "All Sadhana data has been reset."
            }
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }
}
