package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.Badge
import com.ensa.pymobile.domain.repository.Clock
import com.ensa.pymobile.domain.repository.CurriculumRepository
import com.ensa.pymobile.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Vérifie les critères de tous les badges non obtenus et attribue ceux qui sont remplis. */
class CheckBadgesUseCase @Inject constructor(
    private val progress: ProgressRepository,
    private val curriculum: CurriculumRepository,
    private val clock: Clock,
) {
    /** @return les badges nouvellement obtenus. */
    suspend operator fun invoke(): List<Badge> {
        val pending = progress.observeBadges().first().filterNot { it.isEarned }
        if (pending.isEmpty()) return emptyList()
        val profile = progress.getUserProfile()
        val stats = progress.observeStats().first()
        val chapters = curriculum.getOrderedChapters()
        val ctx = BadgeContext(
            totalExecutions = stats.totalExecutions,
            passedExercises = stats.passedExercises,
            currentStreak = profile.currentStreak,
            totalXp = profile.totalXp,
            completedModuleIds = chapters.groupBy { it.moduleId }
                .filterValues { list -> list.all { it.isCompleted } }.keys,
            hasPerfectQuiz = chapters.any { it.progress.bestQuizScore == 100 },
        )
        val now = clock.nowMillis()
        return pending.filter { BadgeEvaluator.isSatisfied(it.criteriaCode, ctx) }
            .onEach { progress.awardBadge(it.id, now) }
            .map { it.copy(earnedAt = now) }
    }
}
