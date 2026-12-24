package com.ensa.pymobile.presentation.screens.modules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ensa.pymobile.domain.model.LearningModule
import com.ensa.pymobile.domain.usecase.GetModulesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface ModulesUiState {
    data object Loading : ModulesUiState
    data class Ready(val modules: List<LearningModule>) : ModulesUiState
}

@HiltViewModel
class ModulesViewModel @Inject constructor(getModules: GetModulesUseCase) : ViewModel() {
    val uiState: StateFlow<ModulesUiState> = getModules()
        .map<List<LearningModule>, ModulesUiState> { ModulesUiState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ModulesUiState.Loading)
}
