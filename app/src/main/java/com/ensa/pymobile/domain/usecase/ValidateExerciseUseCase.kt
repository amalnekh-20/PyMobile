package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.ValidationResult
import com.ensa.pymobile.domain.repository.CurriculumRepository
import com.ensa.pymobile.domain.repository.ProgressRepository
import com.ensa.pymobile.domain.repository.PythonRepository
import javax.inject.Inject

/**
 * Exécute le code de l'apprenant puis chaque test (visibles et cachés), enregistre la tentative,
 * et en cas de première réussite : XP, défi marqué réussi, streak, badges, déblocage.
 */
class ValidateExerciseUseCase @Inject constructor(
    private val curriculum: CurriculumRepository,
    private val python: PythonRepository,
    private val progress: ProgressRepository,
    private val updateStreak: UpdateStreakUseCase,
    private val checkBadges: CheckBadgesUseCase,
    private val evaluateCompletion: EvaluateChapterCompletionUseCase,
) {
    suspend operator fun invoke(
        exerciseId: String,
        userCode: String,
        timeoutMs: Long = ExecutePythonCodeUseCase.DEFAULT_TIMEOUT_MS,
    ): ValidationResult {
        val exercise = requireNotNull(curriculum.getExercise(exerciseId)) { "Défi introuvable : $exerciseId" }
        val result = python.runTests(userCode, exercise.testCases, timeoutMs)
        progress.recordAttempt(exerciseId, userCode, result)
        progress.incrementExecutionCount()
        if (result.allPassed) {
            val chapterProgress = progress.getChapterProgress(exercise.chapterId)
            if (!chapterProgress.exercisePassed) {
                progress.saveChapterProgress(chapterProgress.copy(exercisePassed = true))
                progress.addXp(exercise.xpReward)
            }
            evaluateCompletion(exercise.chapterId)
        }
        updateStreak()
        checkBadges()
        return result
    }
}
