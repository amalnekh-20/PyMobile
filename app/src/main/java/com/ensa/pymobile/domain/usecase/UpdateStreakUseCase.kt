package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.repository.Clock
import com.ensa.pymobile.domain.repository.ProgressRepository
import javax.inject.Inject

/** Enregistre une activité du jour et met à jour le streak. */
class UpdateStreakUseCase @Inject constructor(
    private val progress: ProgressRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(): StreakState {
        val profile = progress.getUserProfile()
        val state = StreakCalculator.onActivity(
            profile.currentStreak, profile.longestStreak, profile.lastActiveEpochDay, clock.todayEpochDay(),
        )
        if (state.current != profile.currentStreak || state.lastActiveEpochDay != profile.lastActiveEpochDay) {
            progress.updateStreak(state.current, state.longest, state.lastActiveEpochDay)
        }
        return state
    }
}
