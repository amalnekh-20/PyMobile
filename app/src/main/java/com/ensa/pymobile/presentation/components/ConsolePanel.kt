package com.ensa.pymobile.presentation.components

import com.ensa.pymobile.presentation.components.PyIcons
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ensa.pymobile.domain.model.ExecutionResult
import com.ensa.pymobile.domain.model.ValidationResult
import com.ensa.pymobile.presentation.theme.CodeTextStyle
import com.ensa.pymobile.presentation.theme.PyRadius
import com.ensa.pymobile.presentation.theme.PyTheme

/**
 * Console repliable : stdout, temps d'exécution, erreur traduite ou timeout, et résultats des tests.
 */
@Composable
fun ConsolePanel(
    title: String,
    result: ExecutionResult?,
    validation: ValidationResult?,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    isRunning: Boolean = false,
    footer: @Composable (() -> Unit)? = null,
) {
    Column(
        modifier
            .clip(PyRadius.card)
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 32.dp)
                .clickable(onClickLabel = if (expanded) "Replier la console" else "Déplier la console", onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            val time = when {
                isRunning -> "exécution…"
                result == null -> ""
                result.isTimeout -> "arrêté à ${result.executionTimeMs} ms"
                else -> "${result.executionTimeMs} ms"
            }
            Text(time, style = CodeTextStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Icon(
                if (expanded) PyIcons.ExpandLess else PyIcons.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        AnimatedVisibility(expanded) {
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when {
                    result == null && !isRunning -> Text(
                        "Appuie sur Exécuter pour voir le résultat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    result != null -> {
                        if (result.stdout.isNotEmpty()) {
                            Text(result.stdout.trimEnd(), style = CodeTextStyle, color = MaterialTheme.colorScheme.onSurface)
                        } else if (result.isSuccess) {
                            Text("(aucune sortie)", style = CodeTextStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        result.stderrFriendly?.let { ErrorBox(it, isTimeout = result.isTimeout) }
                    }
                }
                validation?.let { TestResults(it) }
                footer?.invoke()
            }
        }
    }
}

@Composable
private fun ErrorBox(message: String, isTimeout: Boolean) {
    val accent = if (isTimeout) PyTheme.colors.warning else MaterialTheme.colorScheme.error
    val container = if (isTimeout) PyTheme.colors.warningContainer else MaterialTheme.colorScheme.errorContainer
    val title = if (isTimeout) message.substringBefore(":") else "Erreur"
    val body = if (isTimeout) message.substringAfter(": ", message) else message
    Row(
        Modifier
            .fillMaxWidth()
            .clip(PyRadius.button)
            .background(container)
            .border(1.dp, accent.copy(alpha = 0.6f), PyRadius.button)
            .padding(12.dp),
    ) {
        Icon(
            if (isTimeout) PyIcons.Schedule else PyIcons.ErrorOutline,
            contentDescription = if (isTimeout) "Temps dépassé" else "Erreur",
            tint = accent,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = accent)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun TestResults(validation: ValidationResult) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        validation.caseResults.forEachIndexed { i, outcome ->
            val ok = outcome.passed
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (ok) Icons.Default.Check else Icons.Default.Close,
                    contentDescription = if (ok) "Réussi" else "Échoué",
                    tint = if (ok) PyTheme.colors.success else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                val label = if (outcome.testCase.isHidden) {
                    "Test ${i + 1} · ${outcome.testCase.description.substringBefore(" (test caché)")}"
                } else "Test ${i + 1} · ${outcome.testCase.description}"
                Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Text(
                    if (outcome.testCase.isHidden) "caché" else "visible",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!ok && !outcome.testCase.isHidden && outcome.message != null) {
                Text(
                    outcome.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 24.dp),
                )
            }
        }
    }
}

/** Bandeau de succès vert (ex. « 3/3 tests réussis · Passer au QCM → »). */
@Composable
fun SuccessBanner(text: String, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    val base = modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clip(PyRadius.button)
        .background(PyTheme.colors.successContainer)
    Box(if (onClick != null) base.clickable(onClick = onClick) else base, contentAlignment = Alignment.Center) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (MaterialTheme.colorScheme.background.luminanceIsDark()) Color(0xFFDCFCE7) else PyTheme.colors.success,
            modifier = Modifier.padding(12.dp),
        )
    }
}

private fun Color.luminanceIsDark(): Boolean = (0.299f * red + 0.587f * green + 0.114f * blue) < 0.5f
