package com.skysoftsolutions.localaiapp.feature.sankalp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skysoftsolutions.localaiapp.core.database.entity.DailyChantSummaryEntity
import com.skysoftsolutions.localaiapp.core.database.entity.SankalpEntity
import com.skysoftsolutions.localaiapp.feature.home.domain.model.HomeDashboardStats
import com.skysoftsolutions.localaiapp.feature.home.domain.repository.SadhanaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SankalpUiState(
    val stats: HomeDashboardStats = HomeDashboardStats(),
    val activeSankalp: SankalpEntity? = null,
    val sankalpHistory: List<SankalpEntity> = emptyList(),
    val dailyGoalRecords: List<DailyChantSummaryEntity> = emptyList(),
    val selectedDraftGoal: Long = 108L,
    val customGoalInput: String = "",
    val isCustomMode: Boolean = false,
    val goalUpdatedBanner: Boolean = false
)

@HiltViewModel
class SankalpViewModel @Inject constructor(
    private val sadhanaRepository: SadhanaRepository
) : ViewModel() {

    val presetGoals = listOf(108L, 1_008L, 5_400L, 10_800L, 21_600L)

    private val _editorState = MutableStateFlow(EditorDraft())

    val uiState: StateFlow<SankalpUiState> = combine(
        sadhanaRepository.observeHomeDashboardStats(),
        sadhanaRepository.observeActiveSankalp(),
        sadhanaRepository.observeAllSankalps(),
        sadhanaRepository.observeAllDailySummaries(),
        _editorState
    ) { stats, active, history, dailyList, draft ->
        val selectedGoal = draft.draftGoal ?: stats.dailyGoal
        SankalpUiState(
            stats = stats,
            activeSankalp = active,
            sankalpHistory = history.take(15),
            dailyGoalRecords = dailyList.take(30),
            selectedDraftGoal = selectedGoal,
            customGoalInput = draft.customInput,
            isCustomMode = draft.isCustom,
            goalUpdatedBanner = draft.savedBanner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SankalpUiState()
    )

    fun selectPresetGoal(goal: Long) {
        _editorState.update {
            it.copy(draftGoal = goal, isCustom = false, savedBanner = false)
        }
    }

    fun selectCustomMode() {
        _editorState.update {
            it.copy(isCustom = true, savedBanner = false)
        }
    }

    fun updateCustomInput(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(7)
        val parsed = digits.toLongOrNull()?.coerceAtLeast(1L)
        _editorState.update {
            it.copy(
                customInput = digits,
                draftGoal = parsed ?: it.draftGoal,
                savedBanner = false
            )
        }
    }

    fun saveDailySankalp() {
        val target = uiState.value.selectedDraftGoal.coerceAtLeast(1L)
        viewModelScope.launch {
            sadhanaRepository.updateDailySankalp(target)
            _editorState.update {
                it.copy(draftGoal = target, savedBanner = true)
            }
        }
    }
}

private data class EditorDraft(
    val draftGoal: Long? = null,
    val customInput: String = "",
    val isCustom: Boolean = false,
    val savedBanner: Boolean = false
)
