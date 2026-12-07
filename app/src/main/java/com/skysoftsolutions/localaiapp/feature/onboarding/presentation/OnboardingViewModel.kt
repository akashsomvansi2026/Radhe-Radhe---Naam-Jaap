package com.skysoftsolutions.localaiapp.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skysoftsolutions.localaiapp.core.common.DateUtils
import com.skysoftsolutions.localaiapp.core.database.dao.ChantDao
import com.skysoftsolutions.localaiapp.core.database.dao.ReminderDao
import com.skysoftsolutions.localaiapp.core.database.dao.SankalpDao
import com.skysoftsolutions.localaiapp.core.database.entity.ReminderEntity
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferencesDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val selectedGoal: Long = 108L,
    val isCustomGoalSelected: Boolean = false,
    val customGoalInput: String = "",
    val isSaving: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val preferencesDataStore: UserPreferencesDataStore,
    private val sankalpDao: SankalpDao,
    private val chantDao: ChantDao,
    private val reminderDao: ReminderDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    val presetGoals = listOf(108L, 1_008L, 5_400L, 10_800L, 21_600L)

    fun selectPresetGoal(goal: Long) {
        _uiState.update {
            it.copy(
                selectedGoal = goal,
                isCustomGoalSelected = false
            )
        }
    }

    fun selectCustomGoalMode() {
        _uiState.update { it.copy(isCustomGoalSelected = true) }
    }

    fun updateCustomGoalInput(input: String) {
        val digits = input.filter { it.isDigit() }.take(7)
        val parsed = digits.toLongOrNull()?.coerceAtLeast(1L)
        _uiState.update {
            it.copy(
                customGoalInput = digits,
                selectedGoal = parsed ?: it.selectedGoal
            )
        }
    }

    fun completeOnboarding(onFinished: () -> Unit) {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            val goal = _uiState.value.selectedGoal.coerceAtLeast(1L)
            val todayKey = DateUtils.todayKey()
            val now = System.currentTimeMillis()

            preferencesDataStore.setDailyGoal(goal)
            sankalpDao.setActiveGoalTransaction(
                dailyTarget = goal,
                todayKey = todayKey,
                nowMillis = now,
                chantDao = chantDao
            )

            // Seed default disabled reminder presets if empty
            if (reminderDao.getAllRemindersOnce().isEmpty()) {
                reminderDao.insertReminder(
                    ReminderEntity(
                        label = "प्रातःकाल नाम जप (Morning)",
                        hour = 6,
                        minute = 0,
                        isEnabled = false,
                        soundEnabled = true,
                        type = "MORNING",
                        createdAtMillis = now
                    )
                )
                reminderDao.insertReminder(
                    ReminderEntity(
                        label = "संध्या नाम जप (Evening)",
                        hour = 19,
                        minute = 0,
                        isEnabled = false,
                        soundEnabled = true,
                        type = "EVENING",
                        createdAtMillis = now + 1L
                    )
                )
            }

            preferencesDataStore.setOnboardingCompleted(true)
            onFinished()
        }
    }
}
