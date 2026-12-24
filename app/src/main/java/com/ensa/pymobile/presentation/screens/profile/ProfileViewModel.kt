package com.ensa.pymobile.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ensa.pymobile.domain.model.SyncOutcome
import com.ensa.pymobile.domain.model.ThemeMode
import com.ensa.pymobile.domain.usecase.GetProfileUseCase
import com.ensa.pymobile.domain.usecase.ProfileData
import com.ensa.pymobile.domain.usecase.SyncProgressUseCase
import com.ensa.pymobile.domain.usecase.UpdatePreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** État de la synchronisation manuelle. */
sealed interface SyncUiState {
    data object Idle : SyncUiState
    data object Running : SyncUiState
    data class Done(val outcome: SyncOutcome) : SyncUiState
}

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Ready(val data: ProfileData, val sync: SyncUiState) : ProfileUiState
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    getProfile: GetProfileUseCase,
    private val updatePreferences: UpdatePreferencesUseCase,
    private val syncProgress: SyncProgressUseCase,
) : ViewModel() {
    private val sync = MutableStateFlow<SyncUiState>(SyncUiState.Idle)

    val uiState: StateFlow<ProfileUiState> = combine(getProfile(), sync) { data, s -> ProfileUiState.Ready(data, s) as ProfileUiState }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState.Loading)

    fun onThemeModeSelected(mode: ThemeMode) = viewModelScope.launch { updatePreferences.setThemeMode(mode) }
    fun onAutoIndentChanged(enabled: Boolean) = viewModelScope.launch { updatePreferences.setAutoIndent(enabled) }
    fun onFontSizeChanged(size: Int) = viewModelScope.launch { updatePreferences.setEditorFontSize(size) }

    fun onSyncClicked() {
        if (sync.value == SyncUiState.Running) return
        sync.value = SyncUiState.Running
        viewModelScope.launch { sync.value = SyncUiState.Done(syncProgress()) }
    }
}
