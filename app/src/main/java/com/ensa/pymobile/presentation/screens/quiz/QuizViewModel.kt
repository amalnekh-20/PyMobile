package com.ensa.pymobile.presentation.screens.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ensa.pymobile.domain.model.QuizQuestion
import com.ensa.pymobile.domain.usecase.GetChapterUseCase
import com.ensa.pymobile.domain.usecase.GetQuizUseCase
import com.ensa.pymobile.domain.usecase.QuizSubmission
import com.ensa.pymobile.domain.usecase.SubmitQuizUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizUiState(
    val isLoading: Boolean = true,
    val chapterTitle: String = "",
    val moduleId: String = "",
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val answers: Map<String, Int> = emptyMap(),
    val isSubmitting: Boolean = false,
    val submission: QuizSubmission? = null,
) {
    val current: QuizQuestion? get() = questions.getOrNull(currentIndex)
    val isAnswered: Boolean get() = selectedOption != null
    val isLast: Boolean get() = currentIndex == questions.lastIndex
    val isCorrect: Boolean get() = current != null && selectedOption == current?.correctOptionIndex
}

/** QCM : une question par écran, retour immédiat, soumission à la fin. */
@HiltViewModel
class QuizViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getQuiz: GetQuizUseCase,
    private val getChapter: GetChapterUseCase,
    private val submitQuiz: SubmitQuizUseCase,
) : ViewModel() {
    /** Argument de Route.Quiz (lu directement : testable sans Android). */
    val chapterId: String = checkNotNull(savedStateHandle["chapterId"])
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init { load() }

    private fun load() = viewModelScope.launch {
        val questions = getQuiz(chapterId).first()
        val chapter = getChapter(chapterId).first()
        _uiState.value = QuizUiState(
            isLoading = false,
            chapterTitle = chapter?.title.orEmpty(),
            moduleId = chapter?.moduleId.orEmpty(),
            questions = questions,
        )
    }

    fun onOptionSelected(index: Int) {
        val state = _uiState.value
        val question = state.current ?: return
        if (state.isAnswered) return
        _uiState.update { it.copy(selectedOption = index, answers = it.answers + (question.id to index)) }
    }

    fun onNext() {
        val state = _uiState.value
        if (!state.isAnswered || state.isSubmitting) return
        if (!state.isLast) {
            _uiState.update { it.copy(currentIndex = it.currentIndex + 1, selectedOption = null) }
            return
        }
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val submission = submitQuiz(chapterId, state.answers)
            _uiState.update { it.copy(isSubmitting = false, submission = submission) }
        }
    }

    fun onRetry() {
        _uiState.update { QuizUiState(isLoading = false, chapterTitle = it.chapterTitle, moduleId = it.moduleId, questions = it.questions) }
    }
}
