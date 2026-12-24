package com.ensa.pymobile.presentation.components

import com.ensa.pymobile.presentation.components.PyIcons
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ensa.pymobile.domain.model.Badge
import com.ensa.pymobile.presentation.theme.PyRadius
import com.ensa.pymobile.presentation.theme.PyTheme
import com.ensa.pymobile.presentation.theme.PythonGold

/** Barre de titre avec retour (écrans hors onglets). */
@Composable
fun BackTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    backIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    backDescription: String = "Retour",
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(backIcon, contentDescription = backDescription) }
        Column(Modifier.weight(1f).padding(start = 4.dp)) {
            subtitle?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
        }
        actions()
        Spacer(Modifier.width(8.dp))
    }
}

/** Barre de progression arrondie. */
@Composable
fun PyProgressBar(progress: Float, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary, height: Dp = 6.dp) {
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier.fillMaxWidth().height(height).clip(PyRadius.chip),
        color = color,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        drawStopIndicator = {},
        gapSize = 0.dp,
    )
}

/** Jauge circulaire du Dashboard. */
@Composable
fun ProgressRing(progress: Float, modifier: Modifier = Modifier, size: Dp = 96.dp, stroke: Dp = 12.dp) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = Stroke(width = stroke.toPx(), cap = StrokeCap.Round)
            drawArc(Color.Black.copy(alpha = 0.22f), 0f, 360f, false, style = s)
            drawArc(PythonGold, -90f, 360f * progress.coerceIn(0f, 1f), false, style = s)
        }
        Text("${(progress * 100).toInt()}%", color = Color.White, style = MaterialTheme.typography.titleLarge)
    }
}

/** Petite pastille (chip) d'état. */
@Composable
fun StatusChip(text: String, active: Boolean, modifier: Modifier = Modifier) {
    val bg = if (active) PyTheme.colors.successContainer else MaterialTheme.colorScheme.surfaceContainer
    val fg = if (active) PyTheme.colors.success else MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        modifier = modifier.clip(PyRadius.chip).background(bg).padding(horizontal = 10.dp, vertical = 5.dp),
    )
}

/** Symbole de code affiché sur la tuile d'un module (maquette Parcours). */
fun moduleGlyph(iconName: String): String = when (iconName) {
    "data_object" -> "x="
    "alt_route" -> "if"
    "functions" -> "def"
    "category" -> "{ }"
    "table_chart" -> "[ ]"
    else -> "py"
}

/** Tuile de badge : obtenu en couleur, verrouillé en gris avec cadenas et bordure pointillée visuelle. */
@Composable
fun BadgeTile(badge: Badge, modifier: Modifier = Modifier) {
    val earned = badge.isEarned
    OutlinedCard(
        modifier = modifier.heightIn(min = 104.dp),
        shape = PyRadius.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (earned) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape)
                    .background(if (earned) PyTheme.colors.goldContainer else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (earned) badgeIcon(badge.iconName) else PyIcons.Lock,
                    contentDescription = if (earned) "Badge obtenu" else "Badge verrouillé",
                    tint = if (earned) PyTheme.colors.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                badge.title,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                color = if (earned) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Indicateur de chargement plein écran. */
@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

/** Bouton principal pleine largeur, 52 dp. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, trailing: ImageVector? = null) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = PyRadius.button,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
        trailing?.let {
            Spacer(Modifier.width(8.dp))
            Icon(it, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}
