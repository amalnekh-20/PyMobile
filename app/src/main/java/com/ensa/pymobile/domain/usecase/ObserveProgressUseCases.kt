package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.Badge
import com.ensa.pymobile.domain.model.Chapter
import com.ensa.pymobile.domain.model.LearningModule
import com.ensa.pymobile.domain.model.LearningStats
import com.ensa.pymobile.domain.model.UserPreferences
import com.ensa.pymobile.domain.model.UserProfile
import com.ensa.pymobile.domain.repository.Clock
import com.ensa.pymobile.domain.repository.CurriculumRepository
import com.ensa.pymobile.domain.repository.PreferencesRepository
import com.ensa.pymobile.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Données agrégées du tableau de bord. */
data class DashboardData(
    val profile: UserProfile,
    val displayedStreak: Int,
    val stats: LearningStats,
    val badges: List<Badge>,
    val resumeChapter: Chapter?,
    val resumeModule: LearningModule?,
)

/** Observe le tableau de bord : profil, streak, progression globale, reprise, badges. */
class GetDashboardUseCase @Inject constructor(
    private val progress: ProgressRepository,
    private val curriculum: CurriculumRepository,
    private val preferences: PreferencesRepository,
    private val clock: Clock,
) {
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<DashboardData> {
        val resume = preferences.preferences.map { it.lastOpenedChapterId }
            .flatMapLatest { id -> curriculum.observeChapter(id) }
            .flatMapLatest { chapter ->
                if (chapter == null) flowOf(null to null)
                else curriculum.observeModule(chapter.moduleId).map { chapter to it }
            }
        return combine(
            progress.observeUserProfile().filterNotNull(),
            progress.observeStats(),
            progress.observeBadges(),
            resume,
        ) { profile, stats, badges, (chapter, module) ->
            DashboardData(
                profile = profile,
                displayedStreak = StreakCalculator.displayed(profile.currentStreak, profile.lastActiveEpochDay, clock.todayEpochDay()),
                stats = stats,
                badges = badges,
                resumeChapter = chapter,
                resumeModule = module,
            )
        }
    }
}

/** Données de l'écran Profil. */
data class ProfileData(
    val profile: UserProfile,
    val displayedStreak: Int,
    val stats: LearningStats,
    val badges: List<Badge>,
    val preferences: UserPreferences,
)

/** Observe le profil, les badges, les statistiques et les préférences. */
class GetProfileUseCase @Inject constructor(
    private val progress: ProgressRepository,
    private val preferences: PreferencesRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<ProfileData> = combine(
        progress.observeUserProfile().filterNotNull(),
        progress.observeStats(),
        progress.observeBadges(),
        preferences.preferences,
    ) { profile, stats, badges, prefs ->
        ProfileData(
            profile,
            StreakCalculator.displayed(profile.currentStreak, profile.lastActiveEpochDay, clock.todayEpochDay()),
            stats, badges, prefs,
        )
    }
}

/** Observe les préférences utilisateur. */
class GetPreferencesUseCase @Inject constructor(private val preferences: PreferencesRepository) {
    operator fun invoke(): Flow<UserPreferences> = preferences.preferences
}
