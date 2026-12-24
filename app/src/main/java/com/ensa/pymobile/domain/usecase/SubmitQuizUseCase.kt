package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.Badge
import com.ensa.pymobile.domain.model.Chapter
import com.ensa.pymobile.domain.model.QuizResult
import com.ensa.pymobile.domain.repository.CurriculumRepository
import com.ensa.pymobile.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Bilan d'un QCM soumis, utilisé par l'écran Récompense. */
data class QuizSubmission(
    val result: QuizResult,
    val xpGained: Int,
    val newBadges: List<Badge>,
    val unlockedChapter: Chapter?,
)

/** Corrige le QCM, conserve le meilleur score, attribue l'XP et applique la règle de déblocage. */
class SubmitQuizUseCase @Inject constructor(
    private val curriculum: CurriculumRepository,
    private val progress: ProgressRepository,
    private val updateStreak: UpdateStreakUseCase,
    private val checkBadges: CheckBadgesUseCase,
    private val evaluateCompletion: EvaluateChapterCompletionUseCase,
) {
    /** @param answers id de question → index de l'option choisie. */
    suspend operator fun invoke(chapterId: String, answers: Map<String, Int>): QuizSubmission {
        val questions = curriculum.getQuizByChapter(chapterId).first()
        val correct = questions.count { answers[it.id] == it.correctOptionIndex }
        val result = QuizResult(chapterId, correct, questions.size)

        val current = progress.getChapterProgress(chapterId)
        val firstPass = result.isPassed && current.bestQuizScore < QuizResult.PASS_THRESHOLD
        if (result.scorePercent > current.bestQuizScore) {
            progress.saveChapterProgress(current.copy(bestQuizScore = result.scorePercent))
        }
        val xp = if (firstPass) correct * XP_PER_CORRECT_ANSWER else 0
        if (xp > 0) progress.addXp(xp)

        val unlocked = evaluateCompletion(chapterId)
        updateStreak()
        val badges = checkBadges()
        return QuizSubmission(result, xp, badges, unlocked)
    }

    companion object {
        const val XP_PER_CORRECT_ANSWER = 10
    }
}
