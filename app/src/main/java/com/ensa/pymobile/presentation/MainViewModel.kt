package com.ensa.pymobile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ensa.pymobile.data.local.db.SeedLoader
import com.ensa.pymobile.domain.model.ThemeMode
import com.ensa.pymobile.domain.usecase.GetPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MainUiState(val isReady: Boolean = false, val themeMode: ThemeMode = ThemeMode.SYSTEM)

/** État global : contenu prêt (seed chargé) et thème choisi. */
@HiltViewModel
class MainViewModel @Inject constructor(seedLoader: SeedLoader, getPreferences: GetPreferencesUseCase) : ViewModel() {
    val uiState: StateFlow<MainUiState> = combine(seedLoader.ready, getPreferences()) { ready, prefs ->
        MainUiState(ready, prefs.themeMode)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MainUiState())
}
