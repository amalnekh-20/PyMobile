package com.ensa.pymobile.presentation.screens.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ensa.pymobile.domain.model.QuizResult
import com.ensa.pymobile.domain.usecase.QuizSubmission
import com.ensa.pymobile.presentation.components.*
import com.ensa.pymobile.presentation.theme.CodeTextStyle
import com.ensa.pymobile.presentation.theme.PyRadius
import com.ensa.pymobile.presentation.theme.PyTheme

@Composable
fun QuizScreen(
    onClose: () -> Unit,
    onPassed: (QuizSubmission) -> Unit,
    onReviewLesson: (moduleId: String, chapterId: String) -> Unit,
    viewModel: QuizViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.submission) {
        state.submission?.takeIf { it.result.isPassed }?.let(onPassed)
    }
    QuizContent(
        state = state,
        onClose = onClose,
        onSelect = viewModel::onOptionSelected,
        onNext = viewModel::onNext,
        onRetry = viewModel::onRetry,
        onReviewLesson = { onReviewLesson(state.moduleId, viewModel.chapterId) },
    )
}

/** Contenu sans état (testé par QuizScreenTest). */
@Composable
fun QuizContent(
    state: QuizUiState,
    onClose: () -> Unit,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit,
    onRetry: () -> Unit,
    onReviewLesson: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        BackTopBar(
            title = "QCM · ${state.chapterTitle}",
            onBack = onClose,
            backIcon = Icons.Default.Close,
            backDescription = "Quitter le QCM",
            actions = {
                if (state.questions.isNotEmpty() && state.submission == null) {
                    Text("Question ${state.currentIndex + 1}/${state.questions.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            state.questions.indices.forEach { i ->
                Box(
                    Modifier.weight(1f).height(5.dp).clip(PyRadius.chip)
                        .background(if (i <= state.currentIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        val submission = state.submission
        val question = state.current
        when {
            state.isLoading -> LoadingBox()
            submission != null && !submission.result.isPassed -> FailedResult(submission.result, onRetry, onReviewLesson)
            question == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Aucune question pour ce chapitre.") }
            else -> {
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Card(shape = PyRadius.card, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(inlineMarkdown(question.questionText), style = MaterialTheme.typography.titleLarge)
                            question.codeSnippet?.let { CodeBlock(it, onTry = null) }
                        }
                    }
                    question.options.forEachIndexed { i, option ->
                        OptionRow(
                            letter = "ABCD"[i].toString(),
                            text = option,
                            index = i,
                            selected = state.selectedOption,
                            correctIndex = question.correctOptionIndex,
                            onClick = { onSelect(i) },
                        )
                    }
                    if (state.isAnswered) {
                        val ok = state.isCorrect
                        Column(
                            Modifier.fillMaxWidth().clip(PyRadius.button)
                                .background(if (ok) PyTheme.colors.successContainer else MaterialTheme.colorScheme.errorContainer)
                                .padding(14.dp)
                                .testTag("quiz_feedback"),
                        ) {
                            Text(
                                if (ok) "Bravo !" else "Pas tout à fait…",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (ok) PyTheme.colors.success else MaterialTheme.colorScheme.error,
                            )
                            Text(question.explanation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                Surface(color = MaterialTheme.colorScheme.surface) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        PrimaryButton(
                            text = when {
                                state.isSubmitting -> "Correction…"
                                state.isLast -> "Voir mon score"
                                else -> "Question suivante"
                            },
                            onClick = onNext,
                            enabled = state.isAnswered && !state.isSubmitting,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionRow(letter: String, text: String, index: Int, selected: Int?, correctIndex: Int, onClick: () -> Unit) {
    val answered = selected != null
    val isCorrect = answered && index == correctIndex
    val isWrongChoice = answered && index == selected && index != correctIndex
    val success = PyTheme.colors.success
    val error = MaterialTheme.colorScheme.error
    val border = when {
        isCorrect -> BorderStroke(2.dp, success)
        isWrongChoice -> BorderStroke(2.dp, error)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }
    OutlinedCard(
        onClick = onClick,
        enabled = !answered,
        shape = PyRadius.button,
        border = border,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = when {
                isCorrect -> PyTheme.colors.successContainer
                isWrongChoice -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surface
            },
        ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).semantics {
            role = Role.RadioButton
            this.selected = selected == index
        }.testTag("quiz_option_$index"),
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(32.dp).clip(PyRadius.small).background(
                    when {
                        isCorrect -> success
                        isWrongChoice -> error
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    },
                ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    letter,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isCorrect || isWrongChoice) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(text, style = CodeTextStyle, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            when {
                isCorrect -> Text("Bonne réponse", style = MaterialTheme.typography.labelMedium, color = success)
                isWrongChoice -> Text("Mauvaise réponse", style = MaterialTheme.typography.labelMedium, color = error)
            }
        }
    }
}

@Composable
private fun FailedResult(result: QuizResult, onRetry: () -> Unit, onReviewLesson: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("${result.scorePercent} %", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.error)
        Text(
            "${result.correctCount}/${result.totalCount} bonnes réponses. Il faut au moins ${QuizResult.PASS_THRESHOLD} % pour débloquer le chapitre suivant.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PrimaryButton("Réessayer le QCM", onClick = onRetry)
        OutlinedButton(onClick = onReviewLesson, shape = PyRadius.button, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text("Revoir la leçon")
        }
    }
}
