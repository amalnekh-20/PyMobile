package com.ensa.pymobile.presentation.screens.reward

import com.ensa.pymobile.presentation.components.PyIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ensa.pymobile.domain.model.Chapter
import com.ensa.pymobile.presentation.components.LoadingBox
import com.ensa.pymobile.presentation.components.badgeIcon
import com.ensa.pymobile.presentation.theme.PyRadius
import com.ensa.pymobile.presentation.theme.PythonGold

private val RewardBlue = Color(0xFF2B6CB0)
private val RewardDeep = Color(0xFF1E4E8C)

/** Écran Récompense (maquette 07). */
@Composable
fun RewardScreen(
    onNextChapter: (Chapter) -> Unit,
    onHome: () -> Unit,
    viewModel: RewardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().background(RewardBlue)) {
        when (val s = state) {
            RewardUiState.Loading -> LoadingBox()
            is RewardUiState.Ready -> {
                val r = s.route
                val d = s.data
                val percent = if (r.total == 0) 0 else r.correct * 100 / r.total
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Spacer(Modifier.height(40.dp))
                    Box(Modifier.size(128.dp).clip(CircleShape).background(RewardDeep), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(96.dp).clip(CircleShape).background(PythonGold), contentAlignment = Alignment.Center) {
                            Icon(PyIcons.Trophy, contentDescription = "Trophée", tint = Color.White, modifier = Modifier.size(52.dp))
                        }
                    }
                    Text("Chapitre terminé · QCM ${r.correct}/${r.total} ($percent %)", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                    Text("Bravo, défi relevé !", color = Color.White, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RewardStat("+${r.xpGained} XP", "Total : ${d.profile.totalXp} XP", Modifier.weight(1f))
                        RewardStat("${d.displayedStreak} jour${if (d.displayedStreak > 1) "s" else ""}", "Streak en cours", Modifier.weight(1f))
                    }
                    d.newBadges.forEach { badge ->
                        Row(
                            Modifier.fillMaxWidth().clip(PyRadius.button).background(Color.White).padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFFEF3C7)), contentAlignment = Alignment.Center) {
                                Icon(badgeIcon(badge.iconName), contentDescription = null, tint = Color(0xFFB45309))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Nouveau badge débloqué", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
                                Text(badge.title, style = MaterialTheme.typography.titleMedium, color = Color(0xFF0F172A))
                            }
                        }
                    }
                    d.unlockedChapter?.let { ch ->
                        Row(
                            Modifier.fillMaxWidth().clip(PyRadius.button).border(1.dp, Color.White.copy(alpha = 0.5f), PyRadius.button).padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(PyIcons.LockOpen, contentDescription = null, tint = PythonGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                buildAnnotatedString {
                                    append("Chapitre suivant débloqué : ")
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(ch.title) }
                                },
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    d.nextChapter?.let { next ->
                        Button(
                            onClick = { onNextChapter(next) },
                            shape = PyRadius.button,
                            colors = ButtonDefaults.buttonColors(containerColor = PythonGold, contentColor = Color(0xFF1E293B)),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        ) { Text("Chapitre suivant", style = MaterialTheme.typography.labelLarge) }
                    }
                    OutlinedButton(
                        onClick = onHome,
                        shape = PyRadius.button,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    ) { Text("Retour à l'accueil", style = MaterialTheme.typography.labelLarge) }
                }
            }
        }
    }
}

@Composable
private fun RewardStat(value: String, label: String, modifier: Modifier) {
    Column(
        modifier.clip(PyRadius.button).background(RewardDeep).padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, color = PythonGold, style = MaterialTheme.typography.headlineSmall)
        Text(label, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
    }
}
