package com.ensa.pymobile.domain.model

/** Module thématique du parcours (ex. « Variables & Types »). */
data class LearningModule(
    val id: String,
    val title: String,
    val description: String,
    val orderIndex: Int,
    val iconName: String,
    val totalChapters: Int,
    val completedChapters: Int = 0,
    val isUnlocked: Boolean = false,
) {
    /** Progression du module entre 0 et 1. */
    val progress: Float get() = if (totalChapters == 0) 0f else completedChapters.toFloat() / totalChapters
}

/** État visuel d'un chapitre dans la liste. */
enum class ChapterState { LOCKED, IN_PROGRESS, COMPLETED }

/** Chapitre d'un module, enrichi de la progression de l'utilisateur. */
data class Chapter(
    val id: String,
    val moduleId: String,
    val title: String,
    val orderIndex: Int,
    val estimatedMinutes: Int,
    val isUnlocked: Boolean,
    val isCompleted: Boolean,
    val progress: ChapterProgress = ChapterProgress(id),
) {
    val state: ChapterState
        get() = when {
            isCompleted -> ChapterState.COMPLETED
            isUnlocked -> ChapterState.IN_PROGRESS
            else -> ChapterState.LOCKED
        }
}

/** Avancement d'un utilisateur dans un chapitre. */
data class ChapterProgress(
    val chapterId: String,
    val isUnlocked: Boolean = false,
    val lessonRead: Boolean = false,
    val exercisePassed: Boolean = false,
    val bestQuizScore: Int = 0,
    val completedAt: Long? = null,
)

/** Leçon Markdown d'un chapitre. */
data class Lesson(
    val id: String,
    val chapterId: String,
    val title: String,
    val markdownContent: String,
    val codeExample: String,
    val orderIndex: Int,
)

/** Niveau de difficulté d'un défi. */
enum class Difficulty { BEGINNER, INTERMEDIATE, ADVANCED }

/** Défi de code validé par des tests (visibles et cachés). */
data class CodeExercise(
    val id: String,
    val chapterId: String,
    val title: String,
    val prompt: String,
    val starterCode: String,
    val solutionHint: String,
    val difficulty: Difficulty,
    val xpReward: Int,
    val testCases: List<TestCase> = emptyList(),
)

/** Assertion Python exécutée après le code de l'apprenant. */
data class TestCase(
    val id: String,
    val exerciseId: String,
    val description: String,
    val assertionCode: String,
    val isHidden: Boolean,
    val orderIndex: Int = 0,
)

/** Question à choix multiple (4 options) de fin de chapitre. */
data class QuizQuestion(
    val id: String,
    val chapterId: String,
    val questionText: String,
    val codeSnippet: String?,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
    val orderIndex: Int = 0,
)
