package com.ensa.pymobile.domain.model

/** Résultat d'une exécution de code Python. */
data class ExecutionResult(
    val stdout: String,
    val stderrRaw: String,
    val stderrFriendly: String?,
    val executionTimeMs: Long,
    val isSuccess: Boolean,
    val isTimeout: Boolean,
)

/** Résultat d'un test unitaire d'un défi. */
data class TestCaseOutcome(
    val testCase: TestCase,
    val passed: Boolean,
    val message: String? = null,
)

/** Résultat global de la validation d'un défi. */
data class ValidationResult(
    val allPassed: Boolean,
    val passedCount: Int,
    val totalCount: Int,
    val caseResults: List<TestCaseOutcome>,
    val executionResult: ExecutionResult,
)

/** Résultat d'un QCM. */
data class QuizResult(
    val chapterId: String,
    val correctCount: Int,
    val totalCount: Int,
) {
    /** Score en pourcentage (0..100). */
    val scorePercent: Int get() = if (totalCount == 0) 0 else correctCount * 100 / totalCount
    val isPassed: Boolean get() = scorePercent >= PASS_THRESHOLD

    companion object {
        /** Seuil de réussite du QCM (%). */
        const val PASS_THRESHOLD = 70
    }
}
