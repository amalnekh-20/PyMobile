package com.ensa.pymobile.presentation.screens.modules

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ensa.pymobile.domain.model.LearningModule
import com.ensa.pymobile.presentation.components.LoadingBox
import com.ensa.pymobile.presentation.components.PyProgressBar
import com.ensa.pymobile.presentation.components.moduleGlyph
import com.ensa.pymobile.presentation.theme.CodeTextStyle
import com.ensa.pymobile.presentation.theme.PyRadius
import com.ensa.pymobile.presentation.theme.PyTheme

@Composable
fun ModulesScreen(onOpenModule: (String) -> Unit, viewModel: ModulesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    when (val s = state) {
        ModulesUiState.Loading -> LoadingBox()
        is ModulesUiState.Ready -> LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Parcours Python", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${s.modules.size} modules · déblocage progressif",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(s.modules, key = { it.id }) { module -> ModuleCard(module, onClick = { onOpenModule(module.id) }) }
        }
    }
}

@Composable
private fun ModuleCard(module: LearningModule, onClick: () -> Unit) {
    val done = module.totalChapters > 0 && module.completedChapters == module.totalChapters
    val inProgress = module.isUnlocked && !done
    val success = PyTheme.colors.success
    val border = when {
        done -> BorderStroke(1.dp, success.copy(alpha = 0.35f))
        inProgress -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }
    OutlinedCard(
        onClick = onClick,
        enabled = module.isUnlocked,
        shape = PyRadius.card,
        border = border,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface,
        ),
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = "${module.title}, " + if (module.isUnlocked) "${module.completedChapters} sur ${module.totalChapters} chapitres" else "verrouillé"
        },
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            val tileBg = when {
                done -> PyTheme.colors.successContainer
                inProgress -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceContainer
            }
            val tileFg = when {
                done -> success
                inProgress -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Box(Modifier.size(48.dp).clip(PyRadius.button).background(tileBg), contentAlignment = Alignment.Center) {
                Text(moduleGlyph(module.iconName), style = CodeTextStyle, color = tileFg)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(module.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text(
                        if (module.isUnlocked) "${module.completedChapters}/${module.totalChapters} chapitres" else "Verrouillé",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                    )
                }
                Text(module.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                PyProgressBar(module.progress, color = if (done) success else MaterialTheme.colorScheme.primary)
            }
        }
    }
}
