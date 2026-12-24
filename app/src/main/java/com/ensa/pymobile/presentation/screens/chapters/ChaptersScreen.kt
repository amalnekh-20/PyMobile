package com.ensa.pymobile.presentation.screens.chapters

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ensa.pymobile.domain.model.Chapter
import com.ensa.pymobile.domain.model.ChapterState
import com.ensa.pymobile.domain.model.QuizResult
import com.ensa.pymobile.presentation.components.*
import com.ensa.pymobile.presentation.theme.PyRadius
import com.ensa.pymobile.presentation.theme.PyTheme

@Composable
fun ChaptersScreen(onBack: () -> Unit, onOpenChapter: (moduleId: String, chapterId: String) -> Unit, viewModel: ChaptersViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        val module = (state as? ChaptersUiState.Ready)?.content?.module
        BackTopBar(title = module?.title ?: "", onBack = onBack)
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        when (val s = state) {
            ChaptersUiState.Loading -> LoadingBox()
            is ChaptersUiState.Ready -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    val m = s.content.module
                    val done = s.content.chapters.count { it.isCompleted }
                    Column(
                        Modifier.fillMaxWidth().clip(PyRadius.card).background(MaterialTheme.colorScheme.primaryContainer).padding(16.dp),
                    ) {
                        Text(
                            "Module ${m?.orderIndex ?: ""} · $done chapitre${if (done > 1) "s" else ""} terminé${if (done > 1) "s" else ""} sur ${s.content.chapters.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(Modifier.height(8.dp))
                        PyProgressBar(if (s.content.chapters.isEmpty()) 0f else done.toFloat() / s.content.chapters.size, height = 8.dp)
                    }
                }
                items(s.content.chapters, key = { it.id }) { chapter ->
                    ChapterCard(chapter, onOpen = { onOpenChapter(chapter.moduleId, chapter.id) })
                }
            }
        }
    }
}

@Composable
private fun ChapterCard(chapter: Chapter, onOpen: () -> Unit) {
    when (chapter.state) {
        ChapterState.COMPLETED -> OutlinedCard(
            onClick = onOpen,
            shape = PyRadius.card,
            border = BorderStroke(1.dp, PyTheme.colors.success.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(PyTheme.colors.success), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Check, contentDescription = "Terminé", tint = PyTheme.colors.onSuccess)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(chapter.title, style = MaterialTheme.typography.titleMedium)
                    Text("Terminé · QCM ${chapter.progress.bestQuizScore} %", style = MaterialTheme.typography.bodySmall, color = PyTheme.colors.success)
                }
            }
        }
        ChapterState.IN_PROGRESS -> OutlinedCard(
            shape = PyRadius.card,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                        Text("${chapter.orderIndex}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(chapter.title, style = MaterialTheme.typography.titleMedium)
                        Text("En cours · ${chapter.estimatedMinutes} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip("Leçon lue", chapter.progress.lessonRead)
                    StatusChip("Défi", chapter.progress.exercisePassed)
                    StatusChip("QCM ≥ ${QuizResult.PASS_THRESHOLD} %", chapter.progress.bestQuizScore >= QuizResult.PASS_THRESHOLD)
                }
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Ouvrir", onClick = onOpen)
            }
        }
        ChapterState.LOCKED -> Row(
            Modifier.fillMaxWidth().clip(PyRadius.card).background(MaterialTheme.colorScheme.surfaceContainer).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                Icon(PyIcons.Lock, contentDescription = "Verrouillé", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(chapter.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Complétez le chapitre précédent", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
