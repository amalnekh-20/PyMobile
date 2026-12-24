package com.ensa.pymobile.data.local.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "modules", indices = [Index(value = ["order_index"], unique = true)])
data class ModuleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    @ColumnInfo(name = "order_index") val orderIndex: Int,
    @ColumnInfo(name = "icon_name") val iconName: String,
)

@Entity(
    tableName = "chapters",
    foreignKeys = [ForeignKey(ModuleEntity::class, ["id"], ["module_id"], onDelete = ForeignKey.CASCADE)],
    indices = [
        Index(value = ["module_id"], name = "idx_chapters_module_id"),
        Index(value = ["module_id", "order_index"], name = "idx_chapters_module_order", unique = true),
    ],
)
data class ChapterEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "module_id") val moduleId: String,
    val title: String,
    @ColumnInfo(name = "order_index") val orderIndex: Int,
    @ColumnInfo(name = "estimated_minutes", defaultValue = "10") val estimatedMinutes: Int,
    @ColumnInfo(name = "is_unlocked_by_default", defaultValue = "0") val isUnlockedByDefault: Boolean,
)

@Entity(
    tableName = "lessons",
    foreignKeys = [ForeignKey(ChapterEntity::class, ["id"], ["chapter_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["chapter_id"], name = "idx_lessons_chapter_id")],
)
data class LessonEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chapter_id") val chapterId: String,
    val title: String,
    @ColumnInfo(name = "markdown_content") val markdownContent: String,
    @ColumnInfo(name = "code_example") val codeExample: String,
    @ColumnInfo(name = "order_index") val orderIndex: Int,
)

@Entity(
    tableName = "code_exercises",
    foreignKeys = [ForeignKey(ChapterEntity::class, ["id"], ["chapter_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["chapter_id"], name = "idx_exercises_chapter_id")],
)
data class CodeExerciseEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chapter_id") val chapterId: String,
    val title: String,
    val prompt: String,
    @ColumnInfo(name = "starter_code") val starterCode: String,
    @ColumnInfo(name = "solution_hint") val solutionHint: String,
    /** BEGINNER | INTERMEDIATE | ADVANCED */
    val difficulty: String,
    @ColumnInfo(name = "xp_reward", defaultValue = "50") val xpReward: Int,
)

@Entity(
    tableName = "test_cases",
    foreignKeys = [ForeignKey(CodeExerciseEntity::class, ["id"], ["exercise_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["exercise_id"], name = "idx_test_cases_exercise_id")],
)
data class TestCaseEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "exercise_id") val exerciseId: String,
    val description: String,
    @ColumnInfo(name = "assertion_code") val assertionCode: String,
    @ColumnInfo(name = "is_hidden", defaultValue = "1") val isHidden: Boolean,
    @ColumnInfo(name = "order_index") val orderIndex: Int,
)

@Entity(
    tableName = "quiz_questions",
    foreignKeys = [ForeignKey(ChapterEntity::class, ["id"], ["chapter_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["chapter_id"], name = "idx_quiz_chapter_id")],
)
data class QuizQuestionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "chapter_id") val chapterId: String,
    /** Énoncé ; un extrait de code éventuel est encadré par ``` (cf. mapper). */
    @ColumnInfo(name = "question_text") val questionText: String,
    /** Liste JSON des 4 propositions. */
    @ColumnInfo(name = "options_json") val optionsJson: String,
    @ColumnInfo(name = "correct_option_index") val correctOptionIndex: Int,
    val explanation: String,
    @ColumnInfo(name = "order_index") val orderIndex: Int,
)

@Entity(tableName = "badges", indices = [Index(value = ["criteria_code"], unique = true)])
data class BadgeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    @ColumnInfo(name = "icon_name") val iconName: String,
    @ColumnInfo(name = "criteria_code") val criteriaCode: String,
)
