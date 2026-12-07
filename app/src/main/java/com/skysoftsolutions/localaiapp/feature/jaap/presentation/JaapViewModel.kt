package com.skysoftsolutions.localaiapp.feature.jaap.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skysoftsolutions.localaiapp.core.common.ChantFeedbackHelper
import com.skysoftsolutions.localaiapp.core.common.DevotionalMessages
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferencesDataStore
import com.skysoftsolutions.localaiapp.feature.home.domain.model.JaapLiveState
import com.skysoftsolutions.localaiapp.feature.home.domain.repository.SadhanaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JaapUiState(
    val liveState: JaapLiveState = JaapLiveState(),
    val displayBeads: Int = 0,
    val justCompletedMala: Boolean = false,
    val sessionTargetReached: Boolean = false,
    val canUndo: Boolean = false,
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val keepScreenAwake: Boolean = false,
    val languageCode: String = "hi",
    val quoteText: String = DevotionalMessages.dailyMessage().hindi,
    val showResetDialog: Boolean = false,
    val showCustomTargetDialog: Boolean = false,
    val sessionSavedBanner: Boolean = false
)

private sealed interface JaapCommand {
    data class Delta(val amount: Long, val recordUndo: Boolean = true) : JaapCommand
    data object ResetSession : JaapCommand
    data object NewSession : JaapCommand
    data class UpdateTarget(val target: Int) : JaapCommand
}

@HiltViewModel
class JaapViewModel @Inject constructor(
    private val sadhanaRepository: SadhanaRepository,
    private val preferencesDataStore: UserPreferencesDataStore,
    private val feedbackHelper: ChantFeedbackHelper
) : ViewModel() {

    private val commandChannel = Channel<JaapCommand>(Channel.UNLIMITED)
    private val undoStack = ArrayDeque<Long>()

    private val _transientState = MutableStateFlow(TransientJaapFlags())

    val presetTargets = listOf(27, 54, 108, 1008)

    val uiState: StateFlow<JaapUiState> = combine(
        sadhanaRepository.observeJaapLiveState(),
        preferencesDataStore.preferencesFlow,
        _transientState
    ) { live, prefs, transient ->
        val show108Complete = transient.justCompletedMala &&
            live.currentMalaBeads == 0 &&
            live.sessionChantCount > 0L
        val displayBeads = if (show108Complete) 108 else live.currentMalaBeads

        val isHindi = prefs.languageCode == "hi"
        val dailyMsg = DevotionalMessages.dailyMessage()

        JaapUiState(
            liveState = live,
            displayBeads = displayBeads,
            justCompletedMala = transient.justCompletedMala,
            sessionTargetReached = live.sessionTarget > 0 && live.sessionChantCount >= live.sessionTarget,
            canUndo = transient.undoAvailable,
            vibrationEnabled = prefs.vibrationEnabled,
            soundEnabled = prefs.soundEnabled,
            keepScreenAwake = prefs.keepScreenAwake,
            languageCode = prefs.languageCode,
            quoteText = if (isHindi) dailyMsg.hindi else dailyMsg.english,
            showResetDialog = transient.showResetDialog,
            showCustomTargetDialog = transient.showCustomTargetDialog,
            sessionSavedBanner = transient.sessionSavedBanner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = JaapUiState()
    )

    init {
        viewModelScope.launch {
            for (cmd in commandChannel) {
                when (cmd) {
                    is JaapCommand.Delta -> processDelta(cmd.amount, cmd.recordUndo)
                    JaapCommand.ResetSession -> {
                        undoStack.clear()
                        _transientState.update {
                            it.copy(
                                justCompletedMala = false,
                                undoAvailable = false,
                                showResetDialog = false
                            )
                        }
                        sadhanaRepository.resetCurrentSession()
                    }
                    JaapCommand.NewSession -> {
                        undoStack.clear()
                        _transientState.update {
                            it.copy(
                                justCompletedMala = false,
                                undoAvailable = false,
                                sessionSavedBanner = true
                            )
                        }
                        sadhanaRepository.startNewSession()
                        delay(1800L)
                        _transientState.update { it.copy(sessionSavedBanner = false) }
                    }
                    is JaapCommand.UpdateTarget -> {
                        sadhanaRepository.updateSessionTarget(cmd.target)
                    }
                }
            }
        }
    }

    fun onIncrementTap() {
        val current = uiState.value
        feedbackHelper.onChantTap(current.vibrationEnabled, current.soundEnabled)
        commandChannel.trySend(JaapCommand.Delta(1L, recordUndo = true))
    }

    fun onDecrementTap() {
        val current = uiState.value
        if (current.liveState.todayTotalChants <= 0L && current.liveState.sessionChantCount <= 0L) return
        commandChannel.trySend(JaapCommand.Delta(-1L, recordUndo = true))
    }

    fun onUndoTap() {
        val lastDelta = undoStack.removeLastOrNull() ?: return
        _transientState.update { it.copy(undoAvailable = undoStack.isNotEmpty()) }
        commandChannel.trySend(JaapCommand.Delta(-lastDelta, recordUndo = false))
    }

    fun onSelectTarget(target: Int) {
        commandChannel.trySend(JaapCommand.UpdateTarget(target))
    }

    fun onRequestReset() {
        _transientState.update { it.copy(showResetDialog = true) }
    }

    fun onDismissReset() {
        _transientState.update { it.copy(showResetDialog = false) }
    }

    fun onConfirmReset() {
        commandChannel.trySend(JaapCommand.ResetSession)
    }

    fun onSaveAndNewSession() {
        commandChannel.trySend(JaapCommand.NewSession)
    }

    fun onOpenCustomTargetDialog() {
        _transientState.update { it.copy(showCustomTargetDialog = true) }
    }

    fun onDismissCustomTargetDialog() {
        _transientState.update { it.copy(showCustomTargetDialog = false) }
    }

    fun onConfirmCustomTarget(target: Int) {
        _transientState.update { it.copy(showCustomTargetDialog = false) }
        if (target > 0) {
            commandChannel.trySend(JaapCommand.UpdateTarget(target))
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val prefs = preferencesDataStore.preferencesFlow.first()
            preferencesDataStore.setSoundEnabled(!prefs.soundEnabled)
        }
    }

    fun toggleVibration() {
        viewModelScope.launch {
            val prefs = preferencesDataStore.preferencesFlow.first()
            preferencesDataStore.setVibrationEnabled(!prefs.vibrationEnabled)
        }
    }

    fun toggleKeepScreenAwake() {
        viewModelScope.launch {
            val prefs = preferencesDataStore.preferencesFlow.first()
            preferencesDataStore.setKeepScreenAwake(!prefs.keepScreenAwake)
        }
    }

    private suspend fun processDelta(amount: Long, recordUndo: Boolean) {
        val result = sadhanaRepository.applyChantDelta(amount)
        if (recordUndo) {
            undoStack.addLast(amount)
            if (undoStack.size > 50) undoStack.removeFirst()
            _transientState.update { it.copy(undoAvailable = true) }
        }
        if (result.completedMalaIncremented) {
            val prefs = preferencesDataStore.preferencesFlow.first()
            feedbackHelper.onMalaComplete(prefs.vibrationEnabled, prefs.soundEnabled)
            _transientState.update { it.copy(justCompletedMala = true) }
        } else if (amount > 0 && result.newMalaBeads > 0) {
            _transientState.update { it.copy(justCompletedMala = false) }
        }
    }
}

private data class TransientJaapFlags(
    val justCompletedMala: Boolean = false,
    val undoAvailable: Boolean = false,
    val showResetDialog: Boolean = false,
    val showCustomTargetDialog: Boolean = false,
    val sessionSavedBanner: Boolean = false
)
