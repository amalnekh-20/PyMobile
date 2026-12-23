package com.ensa.pymobile.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.ensa.pymobile.data.local.db.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_profiles WHERE id = :userId")
    fun observeUserProfile(userId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE id = :userId")
    suspend fun getUserProfile(userId: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUserProfileIfAbsent(profile: UserProfileEntity)

    @Query(
        """UPDATE user_profiles SET total_xp = total_xp + :amount,
           sync_status = 'PENDING_SYNC', updated_at = :now WHERE id = :userId""",
    )
    suspend fun addXp(userId: String, amount: Int, now: Long)

    @Query(
        """UPDATE user_profiles SET current_streak = :current, longest_streak = :longest,
           last_active_epoch_day = :day, sync_status = 'PENDING_SYNC', updated_at = :now WHERE id = :userId""",
    )
    suspend fun updateStreak(userId: String, current: Int, longest: Int, day: Long, now: Long)

    @Query("SELECT * FROM chapter_progress WHERE user_id = :userId AND chapter_id = :chapterId")
    suspend fun getChapterProgress(userId: String, chapterId: String): ChapterProgressEntity?

    @Upsert
    suspend fun upsertChapterProgress(progress: ChapterProgressEntity)

    @Insert
    suspend fun insertAttempt(attempt: ExerciseAttemptEntity)

    @Query("SELECT * FROM exercise_attempts WHERE user_id = :userId AND exercise_id = :exerciseId ORDER BY created_at DESC")
    suspend fun getAttempts(userId: String, exerciseId: String): List<ExerciseAttemptEntity>

    @Query(
        """SELECT b.*, ub.earned_at AS earned_at FROM badges b
           LEFT JOIN user_badges ub ON ub.badge_id = b.id AND ub.user_id = :userId
           ORDER BY ub.earned_at IS NULL, ub.earned_at DESC, b.rowid""",
    )
    fun observeBadgesWithStatus(userId: String): Flow<List<BadgeWithEarnedTuple>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUserBadge(userBadge: UserBadgeEntity)

    @Query("SELECT COUNT(*) FROM chapter_progress WHERE user_id = :userId AND completed_at IS NOT NULL")
    fun observeCompletedChapterCount(userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM chapter_progress WHERE user_id = :userId AND exercise_passed = 1")
    fun observePassedExerciseCount(userId: String): Flow<Int>

    // --- Synchronisation ---
    @Query("SELECT * FROM user_profiles WHERE sync_status = 'PENDING_SYNC'")
    suspend fun getPendingProfiles(): List<UserProfileEntity>

    @Query("SELECT * FROM chapter_progress WHERE sync_status = 'PENDING_SYNC'")
    suspend fun getPendingProgressForSync(): List<ChapterProgressEntity>

    @Query("SELECT * FROM exercise_attempts WHERE sync_status = 'PENDING_SYNC'")
    suspend fun getPendingAttempts(): List<ExerciseAttemptEntity>

    @Query("SELECT * FROM user_badges WHERE sync_status = 'PENDING_SYNC'")
    suspend fun getPendingUserBadges(): List<UserBadgeEntity>

    @Query("UPDATE user_profiles SET sync_status = 'SYNCED' WHERE id IN (:ids)")
    suspend fun markProfilesSynced(ids: List<String>)

    @Query("UPDATE chapter_progress SET sync_status = 'SYNCED' WHERE user_id = :userId AND chapter_id IN (:chapterIds)")
    suspend fun markProgressSynced(userId: String, chapterIds: List<String>)

    @Query("UPDATE exercise_attempts SET sync_status = 'SYNCED' WHERE id IN (:ids)")
    suspend fun markAttemptsSynced(ids: List<String>)

    @Query("UPDATE user_badges SET sync_status = 'SYNCED' WHERE user_id = :userId AND badge_id IN (:badgeIds)")
    suspend fun markUserBadgesSynced(userId: String, badgeIds: List<String>)
}
