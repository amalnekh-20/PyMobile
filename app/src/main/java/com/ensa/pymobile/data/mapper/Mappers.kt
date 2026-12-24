package com.ensa.pymobile.data.mapper

import com.ensa.pymobile.data.local.db.entities.*
import com.ensa.pymobile.domain.model.*
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }
private val codeBlock = Regex("```(?:python)?\\n([\\s\\S]*?)\\n?```")

fun ModuleWithProgressTuple.toDomain() = LearningModule(
    id = module.id,
    title = module.title,
    description = module.description,
    orderIndex = module.orderIndex,
    iconName = module.iconName,
    totalChapters = totalChapters,
    completedChapters = completedChapters,
    isUnlocked = unlockedChapters > 0,
)

fun ChapterWithProgressTuple.toDomain() = Chapter(
    id = chapter.id,
    moduleId = chapter.moduleId,
    title = chapter.title,
    orderIndex = chapter.orderIndex,
    estimatedMinutes = chapter.estimatedMinutes,
    isUnlocked = effectiveUnlocked,
    isCompleted = completedAt != null,
    progress = ChapterProgress(chapter.id, effectiveUnlocked, lessonRead, exercisePassed, bestQuizScore, completedAt),
)

fun LessonEntity.toDomain() = Lesson(id, chapterId, title, markdownContent, codeExample, orderIndex)

fun TestCaseEntity.toDomain() = TestCase(id, exerciseId, description, assertionCode, isHidden, orderIndex)

fun ExerciseWithTests.toDomain() = CodeExercise(
    id = exercise.id,
    chapterId = exercise.chapterId,
    title = exercise.title,
    prompt = exercise.prompt,
    starterCode = exercise.starterCode,
    solutionHint = exercise.solutionHint,
    difficulty = runCatching { Difficulty.valueOf(exercise.difficulty) }.getOrDefault(Difficulty.BEGINNER),
    xpReward = exercise.xpReward,
    testCases = testCases.sortedBy { it.orderIndex }.map { it.toDomain() },
)

/** L'extrait de code éventuel est stocké dans `question_text` entre ``` (schéma v1 inchangé). */
fun QuizQuestionEntity.toDomain(): QuizQuestion {
    val match = codeBlock.find(questionText)
    return QuizQuestion(
        id = id,
        chapterId = chapterId,
        questionText = (match?.let { questionText.removeRange(it.range) } ?: questionText).trim(),
        codeSnippet = match?.groupValues?.get(1),
        options = json.decodeFromString<List<String>>(optionsJson),
        correctOptionIndex = correctOptionIndex,
        explanation = explanation,
        orderIndex = orderIndex,
    )
}

fun UserProfileEntity.toDomain() = UserProfile(id, displayName, totalXp, currentStreak, longestStreak, lastActiveEpochDay)

fun BadgeWithEarnedTuple.toDomain() = Badge(badge.id, badge.title, badge.description, badge.iconName, badge.criteriaCode, earnedAt)

fun ChapterProgressEntity.toDomain() = ChapterProgress(chapterId, isUnlocked, lessonRead, exercisePassed, bestQuizScore, completedAt)

fun ChapterProgress.toEntity(userId: String, now: Long) = ChapterProgressEntity(
    userId = userId,
    chapterId = chapterId,
    isUnlocked = isUnlocked,
    lessonRead = lessonRead,
    exercisePassed = exercisePassed,
    bestQuizScore = bestQuizScore,
    completedAt = completedAt,
    syncStatus = SyncStatus.PENDING_SYNC,
    updatedAt = now,
)
