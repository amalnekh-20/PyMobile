package com.ensa.pymobile.data.local.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Statut de synchronisation cloud d'une ligne de progression. */
enum class SyncStatus { LOCAL_ONLY, PENDING_SYNC, SYNCED }

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    val email: String? = null,
    @ColumnInfo(name = "total_xp", defaultValue = "0") val totalXp: Int = 0,
    @ColumnInfo(name = "current_streak", defaultValue = "0") val currentStreak: Int = 0,
    @ColumnInfo(name = "longest_streak", defaultValue = "0") val longestStreak: Int = 0,
    @ColumnInfo(name = "last_active_epoch_day", defaultValue = "0") val lastActiveEpochDay: Long = 0,
    @ColumnInfo(name = "sync_status", defaultValue = "LOCAL_ONLY") val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

@Entity(
    tableName = "chapter_progress",
    primaryKeys = ["user_id", "chapter_id"],
    foreignKeys = [
        ForeignKey(UserProfileEntity::class, ["id"], ["user_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(ChapterEntity::class, ["id"], ["chapter_id"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index(value = ["chapter_id"], name = "idx_chapter_progress_chapter_id")],
)
data class ChapterProgressEntity(
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "chapter_id") val chapterId: String,
    @ColumnInfo(name = "is_unlocked", defaultValue = "0") val isUnlocked: Boolean = false,
    @ColumnInfo(name = "lesson_read", defaultValue = "0") val lessonRead: Boolean = false,
    @ColumnInfo(name = "exercise_passed", defaultValue = "0") val exercisePassed: Boolean = false,
    @ColumnInfo(name = "best_quiz_score", defaultValue = "0") val bestQuizScore: Int = 0,
    @ColumnInfo(name = "completed_at") val completedAt: Long? = null,
    @ColumnInfo(name = "sync_status", defaultValue = "LOCAL_ONLY") val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

@Entity(
    tableName = "exercise_attempts",
    foreignKeys = [
        ForeignKey(UserProfileEntity::class, ["id"], ["user_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(CodeExerciseEntity::class, ["id"], ["exercise_id"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [
        Index(value = ["user_id", "exercise_id"], name = "idx_attempts_user_exercise"),
        Index(value = ["exercise_id"]),
    ],
)
data class ExerciseAttemptEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "exercise_id") val exerciseId: String,
    @ColumnInfo(name = "submitted_code") val submittedCode: String,
    val passed: Boolean,
    @ColumnInfo(name = "passed_tests") val passedTests: Int,
    @ColumnInfo(name = "total_tests") val totalTests: Int,
    @ColumnInfo(name = "execution_time_ms") val executionTimeMs: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "sync_status", defaultValue = "LOCAL_ONLY") val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
)

@Entity(
    tableName = "user_badges",
    primaryKeys = ["user_id", "badge_id"],
    foreignKeys = [
        ForeignKey(UserProfileEntity::class, ["id"], ["user_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(BadgeEntity::class, ["id"], ["badge_id"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index(value = ["badge_id"], name = "idx_user_badges_badge_id")],
)
data class UserBadgeEntity(
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "badge_id") val badgeId: String,
    @ColumnInfo(name = "earned_at") val earnedAt: Long,
    @ColumnInfo(name = "sync_status", defaultValue = "LOCAL_ONLY") val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
)
