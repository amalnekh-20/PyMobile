package com.ensa.pymobile.presentation.screens.profile

import android.text.format.DateUtils
import com.ensa.pymobile.presentation.components.PyIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ensa.pymobile.domain.model.SyncOutcome
import com.ensa.pymobile.domain.model.ThemeMode
import com.ensa.pymobile.domain.model.UserPreferences
import com.ensa.pymobile.presentation.components.BadgeTile
import com.ensa.pymobile.presentation.components.LoadingBox
import com.ensa.pymobile.presentation.theme.CodeTextStyle
import com.ensa.pymobile.presentation.theme.PyRadius
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val s = state as? ProfileUiState.Ready ?: return LoadingBox()
    val d = s.data
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).clip(CircleShape).background(Color(0xFF2B6CB0)), contentAlignment = Alignment.Center) {
                Text(d.profile.displayName.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall, color = Color.White)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(d.profile.displayName, style = MaterialTheme.typography.headlineSmall)
                Text("GI3-TALIS · niveau ${level(d.profile.totalXp)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatBox("${d.displayedStreak}", "Streak", Modifier.weight(1f))
            StatBox("${d.profile.longestStreak}", "Record", Modifier.weight(1f))
            StatBox("${d.profile.totalXp}", "XP", Modifier.weight(1f))
            StatBox("${d.stats.passedExercises}", "Défis", Modifier.weight(1f))
        }

        Text("Badges de compétences", style = MaterialTheme.typography.titleMedium)
        d.badges.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { BadgeTile(it, Modifier.weight(1f)) }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }

        SettingsCard(
            prefs = d.preferences,
            sync = s.sync,
            onTheme = viewModel::onThemeModeSelected,
            onAutoIndent = viewModel::onAutoIndentChanged,
            onFontSize = viewModel::onFontSizeChanged,
            onSync = viewModel::onSyncClicked,
        )
    }
}

private fun level(xp: Int) = when {
    xp < 300 -> "débutant"
    xp < 900 -> "intermédiaire"
    else -> "avancé"
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier) {
    OutlinedCard(modifier = modifier, shape = PyRadius.button) {
        Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsCard(
    prefs: UserPreferences,
    sync: SyncUiState,
    onTheme: (ThemeMode) -> Unit,
    onAutoIndent: (Boolean) -> Unit,
    onFontSize: (Int) -> Unit,
    onSync: () -> Unit,
) {
    OutlinedCard(shape = PyRadius.card, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Mode sombre", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                val modes = listOf(ThemeMode.LIGHT to "Clair", ThemeMode.DARK to "Sombre", ThemeMode.SYSTEM to "Système")
                modes.forEachIndexed { i, (mode, label) ->
                    SegmentedButton(
                        selected = prefs.themeMode == mode,
                        onClick = { onTheme(mode) },
                        shape = SegmentedButtonDefaults.itemShape(i, modes.size),
                    ) { Text(label) }
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
            Row(Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Indentation automatique", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Switch(checked = prefs.autoIndentEnabled, onCheckedChange = onAutoIndent)
            }
            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
            var slider by remember(prefs.editorFontSizeSp) { mutableFloatStateOf(prefs.editorFontSizeSp.toFloat()) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Taille police éditeur", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Text("${slider.roundToInt()} sp", style = CodeTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Slider(
                value = slider,
                onValueChange = { slider = it },
                onValueChangeFinished = { onFontSize(slider.roundToInt()) },
                valueRange = UserPreferences.MIN_FONT_SIZE.toFloat()..UserPreferences.MAX_FONT_SIZE.toFloat(),
                steps = UserPreferences.MAX_FONT_SIZE - UserPreferences.MIN_FONT_SIZE - 1,
                modifier = Modifier.semantics { contentDescription = "Taille de police de l'éditeur" },
            )
            HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onSync, enabled = sync != SyncUiState.Running, modifier = Modifier.heightIn(min = 48.dp)) {
                    if (sync == SyncUiState.Running) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Icon(PyIcons.Sync, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Synchroniser maintenant", style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.weight(1f))
                Text(syncLabel(sync, prefs.lastSyncAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun syncLabel(sync: SyncUiState, lastSyncAt: Long?): String = when {
    sync is SyncUiState.Done && sync.outcome is SyncOutcome.NotConfigured -> "Cloud non configuré"
    sync is SyncUiState.Done && sync.outcome is SyncOutcome.Failure -> "Échec : hors-ligne ?"
    lastSyncAt != null -> DateUtils.getRelativeTimeSpanString(lastSyncAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()
    else -> "Jamais"
}
