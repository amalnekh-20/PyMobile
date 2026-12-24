package com.ensa.pymobile.presentation.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ensa.pymobile.domain.model.ThemeMode
import com.ensa.pymobile.domain.usecase.DashboardData
import com.ensa.pymobile.domain.usecase.GetDashboardUseCase
import com.ensa.pymobile.domain.usecase.UpdatePreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Ready(val data: DashboardData) : DashboardUiState
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    getDashboard: GetDashboardUseCase,
    private val updatePreferences: UpdatePreferencesUseCase,
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = getDashboard()
        .map<DashboardData, DashboardUiState> { DashboardUiState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState.Loading)

    /** Bascule rapide clair ↔ sombre depuis l'en-tête. */
    fun onToggleTheme(currentlyDark: Boolean) {
        viewModelScope.launch { updatePreferences.setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK) }
    }
}
