package com.ensa.pymobile.presentation.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ensa.pymobile.domain.usecase.DashboardData
import com.ensa.pymobile.presentation.components.*
import com.ensa.pymobile.presentation.theme.PyRadius
import com.ensa.pymobile.presentation.theme.PyTheme
import com.ensa.pymobile.presentation.theme.PythonGold

@Composable
fun DashboardScreen(
    isDark: Boolean,
    onContinue: (moduleId: String, chapterId: String) -> Unit,
    onSeeAllBadges: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    when (val s = state) {
        DashboardUiState.Loading -> LoadingBox()
        is DashboardUiState.Ready -> DashboardContent(
            data = s.data,
            isDark = isDark,
            onToggleTheme = { viewModel.onToggleTheme(isDark) },
            onContinue = onContinue,
            onSeeAllBadges = onSeeAllBadges,
        )
    }
}

@Composable
fun DashboardContent(
    data: DashboardData,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onContinue: (String, String) -> Unit,
    onSeeAllBadges: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("Bonjour, ${data.profile.displayName}", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.clip(PyRadius.chip).background(PyTheme.colors.successContainer).padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(PyTheme.colors.success))
                    Spacer(Modifier.width(6.dp))
                    Text("Hors-ligne prêt", style = MaterialTheme.typography.labelMedium, color = PyTheme.colors.success)
                }
            }
            OutlinedIconButton(onClick = onToggleTheme, modifier = Modifier.size(48.dp), shape = PyRadius.button) {
                Icon(
                    if (isDark) PyIcons.LightMode else PyIcons.DarkMode,
                    contentDescription = if (isDark) "Passer en mode clair" else "Passer en mode sombre",
                )
            }
        }

        HeroCard(data)
        ResumeCard(data, onContinue)

        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Badges récents", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = onSeeAllBadges) { Text("Tout voir") }
            }
            val shown = (data.badges.filter { it.isEarned } + data.badges.filterNot { it.isEarned }).take(3)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                shown.forEach { BadgeTile(it, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun HeroCard(data: DashboardData) {
    Card(shape = PyRadius.card, colors = CardDefaults.cardColors(containerColor = Color(0xFF2B6CB0))) {
        Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(data.stats.globalProgress)
            Spacer(Modifier.width(20.dp))
            Column {
                Text("Avancement global", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeroStat("${data.displayedStreak} jours", "Streak", Modifier.weight(1f))
                    HeroStat("${data.profile.totalXp} XP", "Total", Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HeroStat(value: String, label: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCorner10).background(Color.Black.copy(alpha = 0.18f)).padding(10.dp)) {
        Text(value, color = PythonGold, style = MaterialTheme.typography.titleMedium)
        Text(label, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
    }
}

private val RoundedCorner10 = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)

@Composable
private fun ResumeCard(data: DashboardData, onContinue: (String, String) -> Unit) {
    val chapter = data.resumeChapter ?: return
    val module = data.resumeModule
    OutlinedCard(shape = PyRadius.card, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("REPRENDRE VOTRE PARCOURS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Text(chapter.title, style = MaterialTheme.typography.titleLarge)
            Text(
                "${module?.title ?: ""} · Chapitre ${chapter.orderIndex} · ${chapter.estimatedMinutes} min",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            val p = chapter.progress
            val steps = listOf(p.lessonRead, p.exercisePassed, p.bestQuizScore >= 70).count { it }
            PyProgressBar(steps / 3f)
            Spacer(Modifier.height(14.dp))
            PrimaryButton("Continuer", onClick = { onContinue(chapter.moduleId, chapter.id) }, trailing = Icons.AutoMirrored.Filled.ArrowForward)
        }
    }
}
