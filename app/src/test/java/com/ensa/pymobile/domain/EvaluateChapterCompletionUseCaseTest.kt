package com.ensa.pymobile.domain

import com.ensa.pymobile.domain.model.Chapter
import com.ensa.pymobile.domain.model.ChapterProgress
import com.ensa.pymobile.domain.repository.Clock
import com.ensa.pymobile.domain.repository.CurriculumRepository
import com.ensa.pymobile.domain.repository.ProgressRepository
import com.ensa.pymobile.domain.usecase.EvaluateChapterCompletionUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class EvaluateChapterCompletionUseCaseTest {
    private val curriculum = mockk<CurriculumRepository>()
    private val progress = mockk<ProgressRepository>(relaxed = true)
    private val clock = mockk<Clock> { every { nowMillis() } returns 1_000L }
    private val useCase = EvaluateChapterCompletionUseCase(curriculum, progress, clock)

    private fun chapter(id: String, module: String, unlocked: Boolean) = Chapter(id, module, id, 1, 10, unlocked, false)

    @Test fun `debloque le premier chapitre du module suivant`() = runTest {
        coEvery { curriculum.hasExercise("a2") } returns true
        coEvery { curriculum.hasQuiz("a2") } returns true
        coEvery { progress.getChapterProgress("a2") } returns ChapterProgress("a2", true, true, true, 80)
        coEvery { progress.getChapterProgress("b1") } returns ChapterProgress("b1")
        coEvery { curriculum.getOrderedChapters() } returns listOf(
            chapter("a1", "A", true), chapter("a2", "A", true), chapter("b1", "B", false),
        )

        val next = useCase("a2")

        assertEquals("b1", next?.id)
        coVerify { progress.saveChapterProgress(ChapterProgress("a2", true, true, true, 80, completedAt = 1_000L)) }
        coVerify { progress.saveChapterProgress(ChapterProgress("b1", isUnlocked = true)) }
    }

    @Test fun `ne debloque rien si le QCM n'est pas reussi`() = runTest {
        coEvery { curriculum.hasExercise("a1") } returns true
        coEvery { curriculum.hasQuiz("a1") } returns true
        coEvery { progress.getChapterProgress("a1") } returns ChapterProgress("a1", true, true, true, 60)

        assertNull(useCase("a1"))
        coVerify(exactly = 0) { progress.saveChapterProgress(any()) }
    }
}
