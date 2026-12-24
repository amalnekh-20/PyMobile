package com.ensa.pymobile.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.ensa.pymobile.MainDispatcherExtension
import com.ensa.pymobile.domain.model.Chapter
import com.ensa.pymobile.domain.model.QuizQuestion
import com.ensa.pymobile.domain.model.QuizResult
import com.ensa.pymobile.domain.usecase.GetChapterUseCase
import com.ensa.pymobile.domain.usecase.GetQuizUseCase
import com.ensa.pymobile.domain.usecase.QuizSubmission
import com.ensa.pymobile.domain.usecase.SubmitQuizUseCase
import com.ensa.pymobile.presentation.screens.quiz.QuizViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension

class QuizViewModelTest {
    @JvmField @RegisterExtension val main = MainDispatcherExtension()

    private val questions = listOf(
        QuizQuestion("q1", "ch", "?", null, listOf("a", "b", "c", "d"), 1, "car b"),
        QuizQuestion("q2", "ch", "?", null, listOf("a", "b", "c", "d"), 0, "car a"),
    )
    private val getQuiz = mockk<GetQuizUseCase> { every { this@mockk("ch") } returns flowOf(questions) }
    private val getChapter = mockk<GetChapterUseCase> {
        every { this@mockk("ch") } returns flowOf(Chapter("ch", "mod", "Paramètres", 2, 12, true, false))
    }
    private val submit = mockk<SubmitQuizUseCase>()

    private fun vm() = QuizViewModel(SavedStateHandle(mapOf("chapterId" to "ch")), getQuiz, getChapter, submit)

    @Test fun `charge les questions et le titre du chapitre`() = runTest {
        val s = vm().uiState.value
        assertFalse(s.isLoading)
        assertEquals("Paramètres", s.chapterTitle)
        assertEquals("q1", s.current?.id)
    }

    @Test fun `retour immediat et reponse verrouillee`() = runTest {
        val vm = vm()
        vm.onOptionSelected(1)
        assertTrue(vm.uiState.value.isCorrect)
        vm.onOptionSelected(2) // ignoré : déjà répondu
        assertEquals(1, vm.uiState.value.selectedOption)
    }

    @Test fun `la derniere question soumet les reponses`() = runTest {
        val submission = QuizSubmission(QuizResult("ch", 1, 2), 0, emptyList(), null)
        coEvery { submit("ch", mapOf("q1" to 1, "q2" to 3)) } returns submission
        val vm = vm()
        vm.uiState.test {
            skipItems(1)
            vm.onOptionSelected(1); vm.onNext()
            vm.onOptionSelected(3); vm.onNext()
            cancelAndConsumeRemainingEvents()
        }
        assertEquals(submission, vm.uiState.value.submission)
        coVerify(exactly = 1) { submit("ch", mapOf("q1" to 1, "q2" to 3)) }
    }

    @Test fun `suivant impossible sans reponse`() = runTest {
        val vm = vm()
        vm.onNext()
        assertEquals(0, vm.uiState.value.currentIndex)
    }
}
