package com.ensa.pymobile.presentation.screens.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ensa.pymobile.domain.usecase.GetLessonUseCase
import com.ensa.pymobile.domain.usecase.LessonContent
import com.ensa.pymobile.domain.usecase.MarkLessonReadUseCase
import com.ensa.pymobile.presentation.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface LessonUiState {
    data object Loading : LessonUiState
    data class Ready(val content: LessonContent) : LessonUiState
}

@HiltViewModel
class LessonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getLesson: GetLessonUseCase,
    private val markLessonRead: MarkLessonReadUseCase,
) : ViewModel() {
    val route = savedStateHandle.toRoute<Route.Lesson>()
    private var markedRead = false

    val uiState: StateFlow<LessonUiState> = getLesson(route.chapterId, route.moduleId)
        .map<LessonContent, LessonUiState> { LessonUiState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LessonUiState.Loading)

    /** Appelé quand l'apprenant atteint la fin de la leçon ou passe au défi. */
    fun onLessonRead() {
        if (markedRead) return
        markedRead = true
        viewModelScope.launch { markLessonRead(route.chapterId) }
    }
}
