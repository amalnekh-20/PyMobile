package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.Chapter
import com.ensa.pymobile.domain.model.CodeExercise
import com.ensa.pymobile.domain.model.LearningModule
import com.ensa.pymobile.domain.model.Lesson
import com.ensa.pymobile.domain.model.QuizQuestion
import com.ensa.pymobile.domain.repository.CurriculumRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/** Observe les 5 modules avec leur progression. */
class GetModulesUseCase @Inject constructor(private val repo: CurriculumRepository) {
    operator fun invoke(): Flow<List<LearningModule>> = repo.observeModules()
}

/** Chapitres d'un module avec leur état (verrouillé / en cours / terminé). */
data class ModuleChapters(val module: LearningModule?, val chapters: List<Chapter>)

/** Observe un module et ses chapitres. */
class GetChaptersUseCase @Inject constructor(private val repo: CurriculumRepository) {
    operator fun invoke(moduleId: String): Flow<ModuleChapters> =
        combine(repo.observeModule(moduleId), repo.observeChapters(moduleId)) { m, c -> ModuleChapters(m, c) }
}

/** Contenu d'un chapitre pour le lecteur de leçon. */
data class LessonContent(val chapter: Chapter?, val module: LearningModule?, val lesson: Lesson?, val hasExercise: Boolean)

/** Observe la leçon d'un chapitre. */
class GetLessonUseCase @Inject constructor(private val repo: CurriculumRepository) {
    operator fun invoke(chapterId: String, moduleId: String): Flow<LessonContent> = combine(
        repo.observeChapter(chapterId),
        repo.observeModule(moduleId),
        repo.getLessonByChapter(chapterId),
        repo.getExerciseByChapter(chapterId),
    ) { chapter, module, lessons, exercise -> LessonContent(chapter, module, lessons.firstOrNull(), exercise != null) }
}

/** Observe le défi de code d'un chapitre. */
class GetExerciseUseCase @Inject constructor(private val repo: CurriculumRepository) {
    operator fun invoke(chapterId: String): Flow<CodeExercise?> = repo.getExerciseByChapter(chapterId)
}

/** Observe les questions du QCM d'un chapitre. */
class GetQuizUseCase @Inject constructor(private val repo: CurriculumRepository) {
    operator fun invoke(chapterId: String): Flow<List<QuizQuestion>> = repo.getQuizByChapter(chapterId)
}
