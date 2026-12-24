package com.ensa.pymobile.data.local.db

import android.content.Context
import com.ensa.pymobile.data.local.datastore.UserPreferencesDataSource
import com.ensa.pymobile.data.local.db.entities.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Charge `assets/seed_curriculum_v1.json` dans Room au premier lancement (ou quand la version du seed change)
 * et crée le profil local. Idempotent : Upsert du contenu, jamais de suppression de progression.
 */
@Singleton
class SeedLoader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: PyMobileDatabase,
    private val prefs: UserPreferencesDataSource,
) {
    private val _ready = MutableStateFlow(false)
    /** Passe à true quand le contenu est disponible (écran de démarrage). */
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureSeeded() {
        val seed = json.decodeFromString<SeedFile>(
            context.assets.open(ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() },
        )
        if (db.curriculumDao().countModules() == 0 || prefs.seedVersion() < seed.version) {
            insert(seed)
            prefs.setSeedVersion(seed.version)
        }
        db.progressDao().insertUserProfileIfAbsent(
            UserProfileEntity(
                id = PyMobileDatabase.LOCAL_USER_ID,
                displayName = "Étudiant",
                updatedAt = System.currentTimeMillis(),
            ),
        )
        _ready.value = true
    }

    private suspend fun insert(seed: SeedFile) {
        val exercises = (listOfNotNull(seed.sampleExercise) + seed.exercises).distinctBy { it.id }
        db.seedDao().upsertAll(
            modules = seed.modules.map { ModuleEntity(it.id, it.title, it.description, it.orderIndex, it.iconName) },
            chapters = seed.chapters.map {
                ChapterEntity(it.id, it.moduleId, it.title, it.orderIndex, it.estimatedMinutes, it.isUnlockedByDefault)
            },
            lessons = seed.lessons.map {
                LessonEntity(it.id, it.chapterId, it.title, it.markdownContent, it.codeExample, it.orderIndex)
            },
            exercises = exercises.map {
                CodeExerciseEntity(it.id, it.chapterId, it.title, it.prompt, it.starterCode, it.solutionHint, it.difficulty, it.xpReward)
            },
            testCases = exercises.flatMap { ex ->
                ex.testCases.map { TestCaseEntity(it.id, ex.id, it.description, it.assertionCode, it.isHidden, it.orderIndex) }
            },
            quiz = seed.quizQuestions.map {
                QuizQuestionEntity(
                    it.id, it.chapterId, it.questionText, json.encodeToString(it.options),
                    it.correctOptionIndex, it.explanation, it.orderIndex,
                )
            },
            badges = seed.badges.map { BadgeEntity(it.id, it.title, it.description, it.iconName, it.criteriaCode) },
        )
    }

    companion object {
        const val ASSET = "seed_curriculum_v1.json"
    }
}
