package com.ensa.pymobile.domain.usecase

/** Nouvel état du streak après une activité. */
data class StreakState(val current: Int, val longest: Int, val lastActiveEpochDay: Long)

/**
 * Calcul du streak quotidien basé sur `last_active_epoch_day` :
 * même jour → inchangé ; lendemain → +1 ; jour manqué (ou premier jour) → 1.
 */
object StreakCalculator {
    fun onActivity(current: Int, longest: Int, lastActiveEpochDay: Long, today: Long): StreakState {
        val newCurrent = when {
            lastActiveEpochDay == today && current > 0 -> current
            lastActiveEpochDay == today - 1 -> current + 1
            else -> 1
        }
        return StreakState(newCurrent, maxOf(longest, newCurrent), today)
    }

    /** Streak affichable : retombe à 0 si l'apprenant n'a pas été actif hier ni aujourd'hui. */
    fun displayed(current: Int, lastActiveEpochDay: Long, today: Long): Int =
        if (lastActiveEpochDay >= today - 1) current else 0
}
