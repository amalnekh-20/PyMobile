package com.ensa.pymobile.presentation.screens.chapters

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ensa.pymobile.domain.usecase.GetChaptersUseCase
import com.ensa.pymobile.domain.usecase.ModuleChapters
import com.ensa.pymobile.presentation.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface ChaptersUiState {
    data object Loading : ChaptersUiState
    data class Ready(val content: ModuleChapters) : ChaptersUiState
}

@HiltViewModel
class ChaptersViewModel @Inject constructor(savedStateHandle: SavedStateHandle, getChapters: GetChaptersUseCase) : ViewModel() {
    private val route = savedStateHandle.toRoute<Route.Chapters>()

    val uiState: StateFlow<ChaptersUiState> = getChapters(route.moduleId)
        .map<ModuleChapters, ChaptersUiState> { ChaptersUiState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChaptersUiState.Loading)
}
