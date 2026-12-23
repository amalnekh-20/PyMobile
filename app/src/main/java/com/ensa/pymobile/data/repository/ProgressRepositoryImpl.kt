package com.ensa.pymobile.data.repository

import com.ensa.pymobile.data.local.datastore.UserPreferencesDataSource
import com.ensa.pymobile.data.local.db.PyMobileDatabase.Companion.LOCAL_USER_ID
import com.ensa.pymobile.data.local.db.dao.CurriculumDao
import com.ensa.pymobile.data.local.db.dao.ProgressDao
import com.ensa.pymobile.data.local.db.entities.ExerciseAttemptEntity
import com.ensa.pymobile.data.local.db.entities.SyncStatus
import com.ensa.pymobile.data.local.db.entities.UserBadgeEntity
import com.ensa.pymobile.data.mapper.toDomain
import com.ensa.pymobile.data.mapper.toEntity
import com.ensa.pymobile.domain.model.*
import com.ensa.pymobile.domain.repository.Clock
import com.ensa.pymobile.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject

/** Progression locale ; chaque écriture passe la ligne en PENDING_SYNC pour la synchronisation. */
class ProgressRepositoryImpl @Inject constructor(
    private val dao: ProgressDao,
    private val curriculumDao: CurriculumDao,
    private val prefs: UserPreferencesDataSource,
    private val clock: Clock,
) : ProgressRepository {

    override fun observeUserProfile(): Flow<UserProfile?> = dao.observeUserProfile(LOCAL_USER_ID).map { it?.toDomain() }

    override fun observeBadges(): Flow<List<Badge>> =
        dao.observeBadgesWithStatus(LOCAL_USER_ID).map { list -> list.map { it.toDomain() } }

    override fun observeStats(): Flow<LearningStats> = combine(
        dao.observeCompletedChapterCount(LOCAL_USER_ID),
        curriculumDao.observeChapterCount(),
        dao.observePassedExerciseCount(LOCAL_USER_ID),
        prefs.totalExecutions,
    ) { completed, total, passed, executions -> LearningStats(completed, total, passed, executions) }

    override suspend fun getUserProfile(): UserProfile =
        requireNotNull(dao.getUserProfile(LOCAL_USER_ID)) { "Profil local absent" }.toDomain()

    override suspend fun getChapterProgress(chapterId: String): ChapterProgress =
        dao.getChapterProgress(LOCAL_USER_ID, chapterId)?.toDomain() ?: ChapterProgress(chapterId)

    override suspend fun saveChapterProgress(progress: ChapterProgress) =
        dao.upsertChapterProgress(progress.toEntity(LOCAL_USER_ID, clock.nowMillis()))

    override suspend fun addXp(amount: Int) = dao.addXp(LOCAL_USER_ID, amount, clock.nowMillis())

    override suspend fun updateStreak(current: Int, longest: Int, lastActiveEpochDay: Long) =
        dao.updateStreak(LOCAL_USER_ID, current, longest, lastActiveEpochDay, clock.nowMillis())

    override suspend fun recordAttempt(exerciseId: String, code: String, result: ValidationResult) =
        dao.insertAttempt(
            ExerciseAttemptEntity(
                id = UUID.randomUUID().toString(),
                userId = LOCAL_USER_ID,
                exerciseId = exerciseId,
                submittedCode = code,
                passed = result.allPassed,
                passedTests = result.passedCount,
                totalTests = result.totalCount,
                executionTimeMs = result.executionResult.executionTimeMs,
                createdAt = clock.nowMillis(),
                syncStatus = SyncStatus.PENDING_SYNC,
            ),
        )

    override suspend fun incrementExecutionCount() {
        prefs.incrementExecutions()
    }

    override suspend fun awardBadge(badgeId: String, earnedAt: Long) =
        dao.insertUserBadge(UserBadgeEntity(LOCAL_USER_ID, badgeId, earnedAt, SyncStatus.PENDING_SYNC))
}
