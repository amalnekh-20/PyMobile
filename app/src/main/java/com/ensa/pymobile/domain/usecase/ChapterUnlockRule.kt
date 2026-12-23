package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.ChapterProgress
import com.ensa.pymobile.domain.model.QuizResult

/**
 * Règle de déblocage progressif (room-entities-spec.md §3).
 * Un chapitre est terminé si la leçon est lue, le défi réussi (s'il existe)
 * et le meilleur score QCM ≥ 70 % (s'il existe). Le chapitre suivant est alors débloqué.
 */
object ChapterUnlockRule {
    fun isChapterComplete(progress: ChapterProgress, hasExercise: Boolean, hasQuiz: Boolean): Boolean =
        progress.lessonRead &&
            (!hasExercise || progress.exercisePassed) &&
            (!hasQuiz || progress.bestQuizScore >= QuizResult.PASS_THRESHOLD)
}
