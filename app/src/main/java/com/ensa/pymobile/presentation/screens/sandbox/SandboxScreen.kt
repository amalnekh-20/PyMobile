package com.ensa.pymobile.presentation.screens.sandbox

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ensa.pymobile.presentation.components.CodeEditor
import com.ensa.pymobile.presentation.components.ConsolePanel
import com.ensa.pymobile.presentation.components.LoadingBox
import com.ensa.pymobile.presentation.components.ShortcutBar
import com.ensa.pymobile.presentation.screens.editor.EditorStatus
import com.ensa.pymobile.presentation.screens.editor.EditorViewModel
import com.ensa.pymobile.presentation.theme.PyRadius

/** Sandbox Python libre (thème sombre de l'éditeur, maquette 08). */
@Composable
fun SandboxScreen(viewModel: EditorViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).imePadding().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Sandbox Python", style = MaterialTheme.typography.titleLarge)
                Text("brouillon.py · exécution hors-ligne", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OutlinedIconButton(onClick = viewModel::onResetClicked, enabled = !state.isRunning, modifier = Modifier.size(48.dp), shape = PyRadius.button) {
                Icon(Icons.Default.Refresh, contentDescription = "Réinitialiser le brouillon")
            }
        }
        if (state.status == EditorStatus.LOADING) {
            LoadingBox(Modifier.height(200.dp))
            return@Column
        }
        CodeEditor(
            value = state.code,
            onValueChange = viewModel::onCodeChanged,
            fontSizeSp = state.fontSizeSp,
            autoIndent = state.autoIndent,
            minLines = 9,
            modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp, max = 420.dp),
        )
        ShortcutBar(onKey = viewModel::insertShortcut)
        Button(
            onClick = viewModel::onRunClicked,
            enabled = !state.isRunning,
            shape = PyRadius.button,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        ) {
            if (state.isRunning) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            else Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (state.isRunning) "Exécution…" else "Exécuter", style = MaterialTheme.typography.labelLarge)
        }
        ConsolePanel(
            title = "Console",
            result = state.executionResult,
            validation = null,
            expanded = state.consoleExpanded,
            onToggle = viewModel::onToggleConsole,
            isRunning = state.isRunning,
            modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
        )
    }
}
