package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.Badge
import com.ensa.pymobile.domain.model.Chapter
import com.ensa.pymobile.domain.model.UserProfile
import com.ensa.pymobile.domain.repository.Clock
import com.ensa.pymobile.domain.repository.CurriculumRepository
import com.ensa.pymobile.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/** Données de l'écran Récompense. */
data class RewardData(
    val profile: UserProfile,
    val displayedStreak: Int,
    val newBadges: List<Badge>,
    /** Chapitre débloqué à l'instant, ou null s'il l'était déjà. */
    val unlockedChapter: Chapter?,
    /** Chapitre suivant dans le parcours (pour le bouton « Chapitre suivant »). */
    val nextChapter: Chapter?,
)

/** Assemble le bilan de fin de chapitre : XP total, streak, badges obtenus, chapitre suivant. */
class GetRewardUseCase @Inject constructor(
    private val progress: ProgressRepository,
    private val curriculum: CurriculumRepository,
    private val clock: Clock,
) {
    operator fun invoke(chapterId: String, newBadgeIds: Set<String>, unlockedChapterId: String?): Flow<RewardData> {
        val next = flow {
            val ordered = curriculum.getOrderedChapters()
            emit(ordered.getOrNull(ordered.indexOfFirst { it.id == chapterId } + 1))
        }
        return combine(progress.observeUserProfile().filterNotNull(), progress.observeBadges(), next) { profile, badges, nextChapter ->
            RewardData(
                profile = profile,
                displayedStreak = StreakCalculator.displayed(profile.currentStreak, profile.lastActiveEpochDay, clock.todayEpochDay()),
                newBadges = badges.filter { it.id in newBadgeIds },
                unlockedChapter = nextChapter?.takeIf { it.id == unlockedChapterId },
                nextChapter = nextChapter,
            )
        }
    }
}
