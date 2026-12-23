package com.ensa.pymobile.domain

import com.ensa.pymobile.domain.model.ChapterProgress
import com.ensa.pymobile.domain.usecase.ChapterUnlockRule
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ChapterUnlockRuleTest {
    private val done = ChapterProgress("ch", lessonRead = true, exercisePassed = true, bestQuizScore = 70)

    @Test fun `chapitre complet si lecon lue, defi reussi et QCM a 70`() =
        assertTrue(ChapterUnlockRule.isChapterComplete(done, hasExercise = true, hasQuiz = true))

    @Test fun `lecon non lue bloque le deblocage`() =
        assertFalse(ChapterUnlockRule.isChapterComplete(done.copy(lessonRead = false), true, true))

    @Test fun `defi non reussi bloque si le chapitre a un defi`() =
        assertFalse(ChapterUnlockRule.isChapterComplete(done.copy(exercisePassed = false), true, true))

    @Test fun `defi ignore si le chapitre n'en a pas`() =
        assertTrue(ChapterUnlockRule.isChapterComplete(done.copy(exercisePassed = false), hasExercise = false, hasQuiz = true))

    @Test fun `QCM a 69 pourcent insuffisant`() =
        assertFalse(ChapterUnlockRule.isChapterComplete(done.copy(bestQuizScore = 69), true, true))

    @Test fun `QCM ignore si le chapitre n'en a pas`() =
        assertTrue(ChapterUnlockRule.isChapterComplete(done.copy(bestQuizScore = 0), hasExercise = true, hasQuiz = false))
}
