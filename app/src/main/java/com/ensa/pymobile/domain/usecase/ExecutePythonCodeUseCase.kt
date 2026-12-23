package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.ExecutionResult
import com.ensa.pymobile.domain.repository.ProgressRepository
import com.ensa.pymobile.domain.repository.PythonRepository
import javax.inject.Inject

/** Exécute du code Python avec un timeout (3 s par défaut) et met à jour streak et badges. */
class ExecutePythonCodeUseCase @Inject constructor(
    private val python: PythonRepository,
    private val progress: ProgressRepository,
    private val updateStreak: UpdateStreakUseCase,
    private val checkBadges: CheckBadgesUseCase,
) {
    suspend operator fun invoke(code: String, timeoutMs: Long = DEFAULT_TIMEOUT_MS): ExecutionResult {
        val result = python.executeCode(code, timeoutMs)
        progress.incrementExecutionCount()
        updateStreak()
        checkBadges()
        return result
    }

    companion object {
        const val DEFAULT_TIMEOUT_MS = 3_000L
    }
}
