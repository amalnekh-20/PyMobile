package com.ensa.pymobile.domain.usecase

import com.ensa.pymobile.domain.model.Chapter
import com.ensa.pymobile.domain.repository.CurriculumRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Observe un chapitre et sa progression. */
class GetChapterUseCase @Inject constructor(private val repo: CurriculumRepository) {
    operator fun invoke(chapterId: String): Flow<Chapter?> = repo.observeChapter(chapterId)
}
