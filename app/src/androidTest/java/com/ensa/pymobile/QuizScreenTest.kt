package com.ensa.pymobile

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ensa.pymobile.domain.model.QuizQuestion
import com.ensa.pymobile.presentation.screens.quiz.QuizContent
import com.ensa.pymobile.presentation.screens.quiz.QuizUiState
import com.ensa.pymobile.presentation.theme.PyMobileTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Test Compose UI : sélection d'une réponse et affichage du retour immédiat. */
@RunWith(AndroidJUnit4::class)
class QuizScreenTest {
    @get:Rule val compose = createComposeRule()

    private val question = QuizQuestion(
        id = "q1", chapterId = "ch", questionText = "Qu'affiche ce code ?", codeSnippet = "print(2 * 3)",
        options = listOf("5", "6", "23", "TypeError"), correctOptionIndex = 1, explanation = "2 × 3 = 6.",
    )

    private fun setContent() {
        compose.setContent {
            var state by mutableStateOf(QuizUiState(isLoading = false, chapterTitle = "Test", questions = listOf(question)))
            PyMobileTheme(darkTheme = false) {
                QuizContent(
                    state = state,
                    onClose = {},
                    onSelect = { i -> state = state.copy(selectedOption = i, answers = mapOf("q1" to i)) },
                    onNext = {},
                    onRetry = {},
                    onReviewLesson = {},
                )
            }
        }
    }

    @Test fun bonneReponseAfficheBravoEtExplication() {
        setContent()
        compose.onNodeWithTag("quiz_option_1").performClick()
        compose.onNodeWithTag("quiz_feedback").assertTextContains("Bravo !", substring = true)
        compose.onNodeWithText("Bonne réponse").assertExists()
        compose.onNodeWithText("2 × 3 = 6.").assertExists()
        compose.onNodeWithTag("quiz_option_2").assertIsNotEnabled()
    }

    @Test fun mauvaiseReponseMontreLaBonneEnVert() {
        setContent()
        compose.onNodeWithTag("quiz_option_3").performClick()
        compose.onNodeWithText("Mauvaise réponse").assertExists()
        compose.onNodeWithText("Bonne réponse").assertExists()
        compose.onNodeWithTag("quiz_feedback").assertTextContains("Pas tout à fait", substring = true)
    }
}
