package com.ensa.pymobile.presentation.screens.exercise

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ensa.pymobile.presentation.components.*
import com.ensa.pymobile.presentation.screens.editor.EditorUiState
import com.ensa.pymobile.presentation.screens.editor.EditorViewModel
import com.ensa.pymobile.presentation.theme.MonoFamily
import com.ensa.pymobile.presentation.theme.PyRadius
import com.ensa.pymobile.presentation.theme.PyTheme
import com.ensa.pymobile.presentation.theme.PythonGold

/** Défi de code (toujours en thème sombre, cf. maquette 05). */
@Composable
fun ExerciseScreen(onBack: () -> Unit, onGoToQuiz: () -> Unit, viewModel: EditorViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ExerciseContent(
        state = state,
        onBack = onBack,
        onGoToQuiz = onGoToQuiz,
        onCodeChange = viewModel::onCodeChanged,
        onShortcut = viewModel::insertShortcut,
        onRun = viewModel::onRunClicked,
        onValidate = viewModel::onValidateClicked,
        onReset = viewModel::onResetClicked,
        onToggleHint = viewModel::onToggleHint,
        onTogglePrompt = viewModel::onTogglePrompt,
        onToggleConsole = viewModel::onToggleConsole,
    )
}

@Composable
fun ExerciseContent(
    state: EditorUiState,
    onBack: () -> Unit,
    onGoToQuiz: () -> Unit,
    onCodeChange: (androidx.compose.ui.text.input.TextFieldValue) -> Unit,
    onShortcut: (String) -> Unit,
    onRun: () -> Unit,
    onValidate: () -> Unit,
    onReset: () -> Unit,
    onToggleHint: () -> Unit,
    onTogglePrompt: () -> Unit,
    onToggleConsole: () -> Unit,
) {
    val exercise = state.exercise
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        BackTopBar(
            title = exercise?.let { "Défi : ${it.title.replaceFirstChar { c -> c.lowercase() }}" } ?: "Défi",
            onBack = onBack,
            actions = {
                exercise?.let {
                    Text(
                        "+${it.xpReward} XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF1E293B),
                        modifier = Modifier.clip(PyRadius.chip).background(PythonGold).padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            },
        )
        if (exercise == null) {
            LoadingBox()
            return
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Énoncé repliable
            Column(Modifier.fillMaxWidth().clip(PyRadius.card).background(MaterialTheme.colorScheme.surface).padding(14.dp)) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 32.dp).clickable(onClickLabel = "Replier l'énoncé", onClick = onTogglePrompt),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("ÉNONCÉ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Icon(if (state.promptExpanded) PyIcons.ExpandLess else PyIcons.ExpandMore, contentDescription = null)
                }
                AnimatedVisibility(state.promptExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(goldInlineCode(exercise.prompt), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        OutlinedButton(onClick = onToggleHint, shape = PyRadius.button, modifier = Modifier.heightIn(min = 44.dp)) {
                            Icon(PyIcons.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (state.showHint) "Masquer l'indice" else "Indice")
                        }
                        AnimatedVisibility(state.showHint) { TipBox(exercise.solutionHint) }
                    }
                }
            }

            CodeEditor(
                value = state.code,
                onValueChange = onCodeChange,
                fontSizeSp = state.fontSizeSp,
                autoIndent = state.autoIndent,
                minLines = 5,
                modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp, max = 360.dp),
            )
            ShortcutBar(onKey = onShortcut, keys = listOf("Tab", ":", "(", ")", "=", "\"", "[", "]", "'", "_", "#"))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedIconButton(onClick = onReset, enabled = !state.isRunning, modifier = Modifier.size(52.dp), shape = PyRadius.button) {
                    Icon(Icons.Default.Refresh, contentDescription = "Réinitialiser le code")
                }
                OutlinedButton(
                    onClick = onRun,
                    enabled = !state.isRunning,
                    shape = PyRadius.button,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Exécuter", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onValidate,
                    enabled = !state.isRunning,
                    shape = PyRadius.button,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                ) {
                    if (state.isRunning) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Valider", style = MaterialTheme.typography.labelLarge)
                }
            }

            val validation = state.validationResult
            ConsolePanel(
                title = "Sortie (stdout)",
                result = state.executionResult,
                validation = validation,
                expanded = state.consoleExpanded,
                onToggle = onToggleConsole,
                isRunning = state.isRunning,
                footer = if (validation?.allPassed == true) {
                    { SuccessBanner("${validation.passedCount}/${validation.totalCount} tests réussis · Passer au QCM →", onClick = onGoToQuiz) }
                } else null,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun goldInlineCode(text: String) = buildAnnotatedString {
    val gold = PyTheme.colors.gold
    val parts = text.split("`")
    parts.forEachIndexed { i, part ->
        if (i % 2 == 1) withStyle(SpanStyle(fontFamily = MonoFamily, color = gold)) { append(part) } else append(part)
    }
}
