package com.ensa.pymobile.presentation.screens.reward

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ensa.pymobile.domain.usecase.GetRewardUseCase
import com.ensa.pymobile.domain.usecase.RewardData
import com.ensa.pymobile.presentation.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface RewardUiState {
    data object Loading : RewardUiState
    data class Ready(val route: Route.Reward, val data: RewardData) : RewardUiState
}

@HiltViewModel
class RewardViewModel @Inject constructor(savedStateHandle: SavedStateHandle, getReward: GetRewardUseCase) : ViewModel() {
    private val route = savedStateHandle.toRoute<Route.Reward>()

    val uiState: StateFlow<RewardUiState> = getReward(
        route.chapterId,
        route.badgeIds.split(',').filter { it.isNotBlank() }.toSet(),
        route.unlockedChapterId,
    ).map<RewardData, RewardUiState> { RewardUiState.Ready(route, it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RewardUiState.Loading)
}
