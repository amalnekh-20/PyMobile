package com.ensa.pymobile.domain.usecase

/** Données nécessaires à l'évaluation des critères de badges. */
data class BadgeContext(
    val totalExecutions: Int,
    val passedExercises: Int,
    val currentStreak: Int,
    val totalXp: Int,
    val completedModuleIds: Set<String>,
    val hasPerfectQuiz: Boolean,
)

/**
 * Évalue les `criteria_code` des badges du seed.
 * `MODULE_<NOM>_COMPLETE` correspond au module `mod_<nom>` (ex. MODULE_FUNCTIONS_COMPLETE → mod_functions).
 */
object BadgeEvaluator {
    private val streakRegex = Regex("STREAK_(\\d+)_DAYS")
    private val xpRegex = Regex("XP_(\\d+)")
    private val moduleRegex = Regex("MODULE_(.+)_COMPLETE")

    fun isSatisfied(criteriaCode: String, ctx: BadgeContext): Boolean {
        streakRegex.matchEntire(criteriaCode)?.let { return ctx.currentStreak >= it.groupValues[1].toInt() }
        xpRegex.matchEntire(criteriaCode)?.let { return ctx.totalXp >= it.groupValues[1].toInt() }
        moduleRegex.matchEntire(criteriaCode)?.let {
            return "mod_${it.groupValues[1].lowercase()}" in ctx.completedModuleIds
        }
        return when (criteriaCode) {
            "FIRST_EXECUTION" -> ctx.totalExecutions >= 1
            "FIRST_EXERCISE" -> ctx.passedExercises >= 1
            "PERFECT_QUIZ" -> ctx.hasPerfectQuiz
            else -> false
        }
    }
}
