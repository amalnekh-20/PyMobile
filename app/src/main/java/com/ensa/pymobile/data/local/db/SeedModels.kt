package com.ensa.pymobile.data.local.db

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Structure de assets/seed_curriculum_v1.json (format de docs/database). */
@Serializable
data class SeedFile(
    val version: Int,
    val modules: List<SeedModule>,
    val chapters: List<SeedChapter>,
    val lessons: List<SeedLesson> = emptyList(),
    @SerialName("sample_exercise") val sampleExercise: SeedExercise? = null,
    val exercises: List<SeedExercise> = emptyList(),
    @SerialName("quiz_questions") val quizQuestions: List<SeedQuizQuestion> = emptyList(),
    val badges: List<SeedBadge>,
)

@Serializable
data class SeedModule(
    val id: String, val title: String, val description: String,
    @SerialName("order_index") val orderIndex: Int, @SerialName("icon_name") val iconName: String,
)

@Serializable
data class SeedChapter(
    val id: String, @SerialName("module_id") val moduleId: String, val title: String,
    @SerialName("order_index") val orderIndex: Int,
    @SerialName("estimated_minutes") val estimatedMinutes: Int = 10,
    @SerialName("is_unlocked_by_default") val isUnlockedByDefault: Boolean = false,
)

@Serializable
data class SeedLesson(
    val id: String, @SerialName("chapter_id") val chapterId: String, val title: String,
    @SerialName("markdown_content") val markdownContent: String,
    @SerialName("code_example") val codeExample: String,
    @SerialName("order_index") val orderIndex: Int,
)

@Serializable
data class SeedExercise(
    val id: String, @SerialName("chapter_id") val chapterId: String, val title: String, val prompt: String,
    @SerialName("starter_code") val starterCode: String,
    @SerialName("solution_hint") val solutionHint: String,
    val difficulty: String,
    @SerialName("xp_reward") val xpReward: Int = 50,
    @SerialName("test_cases") val testCases: List<SeedTestCase>,
)

@Serializable
data class SeedTestCase(
    val id: String, val description: String,
    @SerialName("assertion_code") val assertionCode: String,
    @SerialName("is_hidden") val isHidden: Boolean = true,
    @SerialName("order_index") val orderIndex: Int,
)

@Serializable
data class SeedQuizQuestion(
    val id: String, @SerialName("chapter_id") val chapterId: String,
    @SerialName("question_text") val questionText: String,
    val options: List<String>,
    @SerialName("correct_option_index") val correctOptionIndex: Int,
    val explanation: String,
    @SerialName("order_index") val orderIndex: Int,
)

@Serializable
data class SeedBadge(
    val id: String, val title: String, val description: String,
    @SerialName("icon_name") val iconName: String,
    @SerialName("criteria_code") val criteriaCode: String,
)
