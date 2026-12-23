package com.ensa.pymobile.domain

import com.ensa.pymobile.domain.model.*
import com.ensa.pymobile.domain.repository.CurriculumRepository
import com.ensa.pymobile.domain.repository.ProgressRepository
import com.ensa.pymobile.domain.repository.PythonRepository
import com.ensa.pymobile.domain.usecase.CheckBadgesUseCase
import com.ensa.pymobile.domain.usecase.EvaluateChapterCompletionUseCase
import com.ensa.pymobile.domain.usecase.UpdateStreakUseCase
import com.ensa.pymobile.domain.usecase.ValidateExerciseUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ValidateExerciseUseCaseTest {
    private val curriculum = mockk<CurriculumRepository>()
    private val python = mockk<PythonRepository>()
    private val progress = mockk<ProgressRepository>(relaxed = true)
    private val streak = mockk<UpdateStreakUseCase>(relaxed = true)
    private val badges = mockk<CheckBadgesUseCase>(relaxed = true)
    private val completion = mockk<EvaluateChapterCompletionUseCase>(relaxed = true)
    private val useCase = ValidateExerciseUseCase(curriculum, python, progress, streak, badges, completion)

    private val tests = listOf(
        TestCase("t1", "ex", "visible", "assert f() == 1", isHidden = false),
        TestCase("t2", "ex", "caché", "assert f() != 2", isHidden = true),
    )
    private val exercise = CodeExercise("ex", "ch", "Défi", "…", "", "", Difficulty.BEGINNER, 60, tests)
    private val exec = ExecutionResult("", "", null, 10, isSuccess = true, isTimeout = false)

    private fun result(allPassed: Boolean) = ValidationResult(
        allPassed, if (allPassed) 2 else 1, 2,
        tests.mapIndexed { i, t -> TestCaseOutcome(t, allPassed || i == 0) }, exec,
    )

    @BeforeEach fun setUp() {
        coEvery { curriculum.getExercise("ex") } returns exercise
        coEvery { progress.getChapterProgress("ch") } returns ChapterProgress("ch", isUnlocked = true, lessonRead = true)
    }

    @Test fun `reussite - XP, defi marque reussi, deblocage evalue`() = runTest {
        coEvery { python.runTests("code", tests, any()) } returns result(true)

        val r = useCase("ex", "code")

        assertTrue(r.allPassed)
        coVerify { progress.recordAttempt("ex", "code", r) }
        coVerify { progress.saveChapterProgress(match { it.exercisePassed }) }
        coVerify(exactly = 1) { progress.addXp(60) }
        coVerify { completion("ch") }
        coVerify { badges() }
    }

    @Test fun `echec - tentative enregistree mais pas d'XP ni de deblocage`() = runTest {
        coEvery { python.runTests("code", tests, any()) } returns result(false)

        useCase("ex", "code")

        coVerify { progress.recordAttempt("ex", "code", any()) }
        coVerify(exactly = 0) { progress.addXp(any()) }
        coVerify(exactly = 0) { completion(any()) }
    }

    @Test fun `deuxieme reussite - pas d'XP en double`() = runTest {
        coEvery { progress.getChapterProgress("ch") } returns ChapterProgress("ch", lessonRead = true, exercisePassed = true)
        coEvery { python.runTests("code", tests, any()) } returns result(true)

        useCase("ex", "code")

        coVerify(exactly = 0) { progress.addXp(any()) }
    }
}
