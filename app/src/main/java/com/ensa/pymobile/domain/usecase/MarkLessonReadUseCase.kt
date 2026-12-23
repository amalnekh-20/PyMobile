package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.repository.PreferencesRepository
import com.ensa.pymobile.domain.repository.ProgressRepository
import javax.inject.Inject

/** Marque la leçon d'un chapitre comme lue et mémorise le chapitre pour « Reprendre ». */
class MarkLessonReadUseCase @Inject constructor(
    private val progress: ProgressRepository,
    private val preferences: PreferencesRepository,
    private val updateStreak: UpdateStreakUseCase,
    private val evaluateCompletion: EvaluateChapterCompletionUseCase,
) {
    suspend operator fun invoke(chapterId: String) {
        preferences.setLastOpenedChapter(chapterId)
        val current = progress.getChapterProgress(chapterId)
        if (!current.lessonRead) {
            progress.saveChapterProgress(current.copy(isUnlocked = true, lessonRead = true))
            updateStreak()
        }
        evaluateCompletion(chapterId)
    }
}
