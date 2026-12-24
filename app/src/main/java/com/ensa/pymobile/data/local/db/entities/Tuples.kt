package com.ensa.pymobile.data.local.db.entities

import androidx.room.ColumnInfo
import androidx.room.Embedded

/** Module + compteurs de progression. */
data class ModuleWithProgressTuple(
    @Embedded val module: ModuleEntity,
    @ColumnInfo(name = "total_chapters") val totalChapters: Int,
    @ColumnInfo(name = "completed_chapters") val completedChapters: Int,
    @ColumnInfo(name = "unlocked_chapters") val unlockedChapters: Int,
)

/** Chapitre + progression effective de l'utilisateur (cf. room-entities-spec.md). */
data class ChapterWithProgressTuple(
    @Embedded val chapter: ChapterEntity,
    @ColumnInfo(name = "effective_unlocked") val effectiveUnlocked: Boolean,
    @ColumnInfo(name = "lesson_read") val lessonRead: Boolean,
    @ColumnInfo(name = "exercise_passed") val exercisePassed: Boolean,
    @ColumnInfo(name = "best_quiz_score") val bestQuizScore: Int,
    @ColumnInfo(name = "completed_at") val completedAt: Long?,
)

/** Badge + date d'obtention (null si verrouillé). */
data class BadgeWithEarnedTuple(
    @Embedded val badge: BadgeEntity,
    @ColumnInfo(name = "earned_at") val earnedAt: Long?,
)

/** Exercice + ses tests. */
data class ExerciseWithTests(
    @Embedded val exercise: CodeExerciseEntity,
    @androidx.room.Relation(parentColumn = "id", entityColumn = "exercise_id")
    val testCases: List<TestCaseEntity>,
)
