package com.ensa.pymobile.data.local.db.dao

import androidx.room.Dao
import androidx.room.Transaction
import androidx.room.Upsert
import com.ensa.pymobile.data.local.db.entities.*

/** Insertion idempotente du contenu pédagogique (Upsert : ne supprime jamais la progression). */
@Dao
interface SeedDao {
    @Upsert suspend fun upsertModules(items: List<ModuleEntity>)
    @Upsert suspend fun upsertChapters(items: List<ChapterEntity>)
    @Upsert suspend fun upsertLessons(items: List<LessonEntity>)
    @Upsert suspend fun upsertExercises(items: List<CodeExerciseEntity>)
    @Upsert suspend fun upsertTestCases(items: List<TestCaseEntity>)
    @Upsert suspend fun upsertQuizQuestions(items: List<QuizQuestionEntity>)
    @Upsert suspend fun upsertBadges(items: List<BadgeEntity>)

    @Transaction
    suspend fun upsertAll(
        modules: List<ModuleEntity>,
        chapters: List<ChapterEntity>,
        lessons: List<LessonEntity>,
        exercises: List<CodeExerciseEntity>,
        testCases: List<TestCaseEntity>,
        quiz: List<QuizQuestionEntity>,
        badges: List<BadgeEntity>,
    ) {
        upsertModules(modules)
        upsertChapters(chapters)
        upsertLessons(lessons)
        upsertExercises(exercises)
        upsertTestCases(testCases)
        upsertQuizQuestions(quiz)
        upsertBadges(badges)
    }
}
