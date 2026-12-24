package com.ensa.pymobile.presentation.screens.lesson

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ensa.pymobile.presentation.components.*

@Composable
fun LessonScreen(
    onBack: () -> Unit,
    onTryCode: (String) -> Unit,
    onGoToExercise: (chapterId: String) -> Unit,
    onGoToQuiz: (chapterId: String) -> Unit,
    viewModel: LessonViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val content = (state as? LessonUiState.Ready)?.content
    val scroll = rememberScrollState()
    val readFraction by remember { derivedStateOf { if (scroll.maxValue == 0) 1f else scroll.value.toFloat() / scroll.maxValue } }

    LaunchedEffect(readFraction, content) {
        if (content != null && readFraction >= 0.98f) viewModel.onLessonRead()
    }

    Column(Modifier.fillMaxSize()) {
        BackTopBar(
            title = content?.lesson?.title ?: content?.chapter?.title ?: "",
            subtitle = content?.let { "${it.module?.title ?: ""} · Chapitre ${it.chapter?.orderIndex ?: ""}" },
            onBack = onBack,
        )
        PyProgressBar(readFraction, height = 3.dp)
        if (content == null) {
            LoadingBox(Modifier.weight(1f))
        } else {
            Column(Modifier.weight(1f).verticalScroll(scroll).padding(16.dp)) {
                MarkdownContent(content.lesson?.markdownContent ?: "Leçon indisponible.", onTryCode = onTryCode)
                Spacer(Modifier.height(24.dp))
            }
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    val chapterId = viewModel.route.chapterId
                    PrimaryButton(
                        text = if (content.hasExercise) "Passer au défi de code" else "Passer au QCM",
                        trailing = Icons.AutoMirrored.Filled.ArrowForward,
                        onClick = {
                            viewModel.onLessonRead()
                            if (content.hasExercise) onGoToExercise(chapterId) else onGoToQuiz(chapterId)
                        },
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
    }
}
