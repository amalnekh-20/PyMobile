package com.ensa.pymobile.presentation.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ensa.pymobile.presentation.theme.CodeTextStyle
import com.ensa.pymobile.presentation.theme.PyRadius

/** Touches de la barre de raccourcis (design-system.md §3). */
val DefaultShortcuts = listOf("Tab", ":", "(", ")", "=", "\"", "'", "[", "]", "_", "#")

/** Barre de raccourcis : touches 44 × 44 dp minimum, insertion à la position du curseur. */
@Composable
fun ShortcutBar(onKey: (String) -> Unit, modifier: Modifier = Modifier, keys: List<String> = DefaultShortcuts) {
    Row(
        modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        keys.forEach { key ->
            Surface(
                onClick = { onKey(key) },
                shape = PyRadius.small,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .defaultMinSize(minWidth = 44.dp)
                    .height(44.dp)
                    .semantics { contentDescription = if (key == "Tab") "Insérer 4 espaces" else "Insérer $key" },
            ) {
                Text(
                    key,
                    style = CodeTextStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                )
            }
        }
    }
}
