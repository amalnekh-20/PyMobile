package com.ensa.pymobile.domain.repository

import com.ensa.pymobile.domain.model.*
import kotlinx.coroutines.flow.Flow

/** Lecture du contenu pédagogique (modules, chapitres, leçons, défis, QCM). */
interface CurriculumRepository {
    fun observeModules(): Flow<List<LearningModule>>
    fun observeModule(moduleId: String): Flow<LearningModule?>
    fun observeChapters(moduleId: String): Flow<List<Chapter>>
    fun observeChapter(chapterId: String): Flow<Chapter?>
    fun getLessonByChapter(chapterId: String): Flow<List<Lesson>>
    fun getExerciseByChapter(chapterId: String): Flow<CodeExercise?>
    fun getQuizByChapter(chapterId: String): Flow<List<QuizQuestion>>
    suspend fun getExercise(exerciseId: String): CodeExercise?
    /** Chapitres de tout le parcours, dans l'ordre (module puis chapitre). */
    suspend fun getOrderedChapters(): List<Chapter>
    suspend fun hasExercise(chapterId: String): Boolean
    suspend fun hasQuiz(chapterId: String): Boolean
}

/** Exécution de code Python (moteur embarqué). */
interface PythonRepository {
    suspend fun executeCode(code: String, timeoutMs: Long): ExecutionResult
    suspend fun runTests(userCode: String, testCases: List<TestCase>, timeoutMs: Long): ValidationResult
}

/** Progression, gamification et profil. */
interface ProgressRepository {
    fun observeUserProfile(): Flow<UserProfile?>
    fun observeBadges(): Flow<List<Badge>>
    fun observeStats(): Flow<LearningStats>
    suspend fun getUserProfile(): UserProfile
    suspend fun getChapterProgress(chapterId: String): ChapterProgress
    suspend fun saveChapterProgress(progress: ChapterProgress)
    suspend fun addXp(amount: Int)
    suspend fun updateStreak(current: Int, longest: Int, lastActiveEpochDay: Long)
    suspend fun recordAttempt(exerciseId: String, code: String, result: ValidationResult)
    suspend fun incrementExecutionCount()
    suspend fun awardBadge(badgeId: String, earnedAt: Long)
}

/** Préférences utilisateur (DataStore). */
interface PreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setEditorFontSize(sizeSp: Int)
    suspend fun setAutoIndent(enabled: Boolean)
    suspend fun setLastOpenedChapter(chapterId: String)
    suspend fun setLastSyncAt(epochMillis: Long)
}

/** Synchronisation cloud de la progression (optionnelle). */
interface SyncRepository {
    val isConfigured: Boolean
    suspend fun pushPending(): SyncOutcome
}

/** Horloge injectable (testabilité du streak). */
interface Clock {
    fun nowMillis(): Long
    fun todayEpochDay(): Long
}
