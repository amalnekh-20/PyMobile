package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.Chapter
import com.ensa.pymobile.domain.repository.Clock
import com.ensa.pymobile.domain.repository.CurriculumRepository
import com.ensa.pymobile.domain.repository.ProgressRepository
import javax.inject.Inject

/**
 * Applique [ChapterUnlockRule] : marque le chapitre terminé et débloque le chapitre suivant
 * (y compris le premier chapitre du module suivant).
 */
class EvaluateChapterCompletionUseCase @Inject constructor(
    private val curriculum: CurriculumRepository,
    private val progress: ProgressRepository,
    private val clock: Clock,
) {
    /** @return le chapitre nouvellement débloqué, ou null. */
    suspend operator fun invoke(chapterId: String): Chapter? {
        val current = progress.getChapterProgress(chapterId)
        val complete = ChapterUnlockRule.isChapterComplete(
            current, curriculum.hasExercise(chapterId), curriculum.hasQuiz(chapterId),
        )
        if (!complete) return null
        if (current.completedAt == null) {
            progress.saveChapterProgress(current.copy(isUnlocked = true, completedAt = clock.nowMillis()))
        }
        val ordered = curriculum.getOrderedChapters()
        val next = ordered.getOrNull(ordered.indexOfFirst { it.id == chapterId } + 1) ?: return null
        if (next.isUnlocked) return null
        val nextProgress = progress.getChapterProgress(next.id)
        progress.saveChapterProgress(nextProgress.copy(isUnlocked = true))
        return next.copy(isUnlocked = true)
    }
}
