package com.skysoftsolutions.localaiapp.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.skysoftsolutions.localaiapp.core.designsystem.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.radheDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "radhe_radhe_preferences"
)

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val dailyGoal: Long = 108L,
    val languageCode: String = "hi",
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val keepScreenAwake: Boolean = false,
    val reminderNotificationsEnabled: Boolean = true
)

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DAILY_GOAL = longPreferencesKey("daily_goal")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val KEEP_SCREEN_AWAKE = booleanPreferencesKey("keep_screen_awake")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.radheDataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            dailyGoal = prefs[Keys.DAILY_GOAL] ?: 108L,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "hi",
            themeMode = prefs[Keys.THEME_MODE]?.let { raw ->
                runCatching { ThemeMode.valueOf(raw) }.getOrNull()
            } ?: ThemeMode.LIGHT,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            keepScreenAwake = prefs[Keys.KEEP_SCREEN_AWAKE] ?: false,
            reminderNotificationsEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.radheDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setDailyGoal(goal: Long) {
        context.radheDataStore.edit { it[Keys.DAILY_GOAL] = goal.coerceAtLeast(1L) }
    }

    suspend fun setLanguageCode(code: String) {
        context.radheDataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.radheDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.radheDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.radheDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setKeepScreenAwake(enabled: Boolean) {
        context.radheDataStore.edit { it[Keys.KEEP_SCREEN_AWAKE] = enabled }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.radheDataStore.edit { it[Keys.REMINDERS_ENABLED] = enabled }
    }

    suspend fun resetDefaultsKeepOnboarding() {
        context.radheDataStore.edit { prefs ->
            prefs[Keys.DAILY_GOAL] = 108L
            prefs[Keys.VIBRATION_ENABLED] = true
            prefs[Keys.SOUND_ENABLED] = true
            prefs[Keys.KEEP_SCREEN_AWAKE] = false
        }
    }
}
