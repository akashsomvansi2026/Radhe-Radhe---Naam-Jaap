package com.skysoftsolutions.localaiapp.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skysoftsolutions.localaiapp.core.common.DevotionalMessage
import com.skysoftsolutions.localaiapp.core.common.DevotionalMessages
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferencesDataStore
import com.skysoftsolutions.localaiapp.feature.home.domain.model.HomeDashboardStats
import com.skysoftsolutions.localaiapp.feature.home.domain.repository.SadhanaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HomeUiState(
    val stats: HomeDashboardStats = HomeDashboardStats(),
    val languageCode: String = "hi",
    val dailyMessage: DevotionalMessage = DevotionalMessages.dailyMessage()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    sadhanaRepository: SadhanaRepository,
    preferencesDataStore: UserPreferencesDataStore
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        sadhanaRepository.observeHomeDashboardStats(),
        preferencesDataStore.preferencesFlow
    ) { stats, prefs ->
        HomeUiState(
            stats = stats,
            languageCode = prefs.languageCode,
            dailyMessage = DevotionalMessages.dailyMessage()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )
}
