package com.ensa.pymobile.data.repository

import com.ensa.pymobile.data.local.db.PyMobileDatabase.Companion.LOCAL_USER_ID
import com.ensa.pymobile.data.local.db.dao.CurriculumDao
import com.ensa.pymobile.data.mapper.toDomain
import com.ensa.pymobile.domain.model.*
import com.ensa.pymobile.domain.repository.CurriculumRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Room est la source unique de vérité : l'UI observe des Flow. */
class CurriculumRepositoryImpl @Inject constructor(private val dao: CurriculumDao) : CurriculumRepository {
    override fun observeModules(): Flow<List<LearningModule>> =
        dao.observeModulesWithProgress(LOCAL_USER_ID).map { list -> list.map { it.toDomain() } }

    override fun observeModule(moduleId: String): Flow<LearningModule?> =
        dao.observeModuleWithProgress(moduleId, LOCAL_USER_ID).map { it?.toDomain() }

    override fun observeChapters(moduleId: String): Flow<List<Chapter>> =
        dao.observeChaptersWithProgress(moduleId, LOCAL_USER_ID).map { list -> list.map { it.toDomain() } }

    override fun observeChapter(chapterId: String): Flow<Chapter?> =
        dao.observeChapterWithProgress(chapterId, LOCAL_USER_ID).map { it?.toDomain() }

    override fun getLessonByChapter(chapterId: String): Flow<List<Lesson>> =
        dao.observeLessonsByChapter(chapterId).map { list -> list.map { it.toDomain() } }

    override fun getExerciseByChapter(chapterId: String): Flow<CodeExercise?> =
        dao.observeExerciseByChapter(chapterId).map { it?.toDomain() }

    override fun getQuizByChapter(chapterId: String): Flow<List<QuizQuestion>> =
        dao.observeQuizQuestions(chapterId).map { list -> list.map { it.toDomain() } }

    override suspend fun getExercise(exerciseId: String): CodeExercise? = dao.getExercise(exerciseId)?.toDomain()

    override suspend fun getOrderedChapters(): List<Chapter> = dao.getAllChaptersOrdered(LOCAL_USER_ID).map { it.toDomain() }

    override suspend fun hasExercise(chapterId: String): Boolean = dao.countExercises(chapterId) > 0

    override suspend fun hasQuiz(chapterId: String): Boolean = dao.countQuizQuestions(chapterId) > 0
}
