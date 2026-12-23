package com.ensa.pymobile.domain

import com.ensa.pymobile.domain.usecase.BadgeContext
import com.ensa.pymobile.domain.usecase.BadgeEvaluator
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class BadgeEvaluatorTest {
    private val empty = BadgeContext(0, 0, 0, 0, emptySet(), false)

    @Test fun `premiere execution`() {
        assertFalse(BadgeEvaluator.isSatisfied("FIRST_EXECUTION", empty))
        assertTrue(BadgeEvaluator.isSatisfied("FIRST_EXECUTION", empty.copy(totalExecutions = 1)))
    }

    @ParameterizedTest
    @CsvSource("6,false", "7,true", "12,true")
    fun `streak de 7 jours`(streak: Int, expected: Boolean) =
        assertTrue(BadgeEvaluator.isSatisfied("STREAK_7_DAYS", empty.copy(currentStreak = streak)) == expected)

    @Test fun `module termine`() {
        val ctx = empty.copy(completedModuleIds = setOf("mod_functions", "mod_data_manipulation"))
        assertTrue(BadgeEvaluator.isSatisfied("MODULE_FUNCTIONS_COMPLETE", ctx))
        assertTrue(BadgeEvaluator.isSatisfied("MODULE_DATA_MANIPULATION_COMPLETE", ctx))
        assertFalse(BadgeEvaluator.isSatisfied("MODULE_OOP_COMPLETE", ctx))
    }

    @Test fun `xp, QCM parfait et critere inconnu`() {
        assertTrue(BadgeEvaluator.isSatisfied("XP_500", empty.copy(totalXp = 500)))
        assertFalse(BadgeEvaluator.isSatisfied("XP_500", empty.copy(totalXp = 499)))
        assertTrue(BadgeEvaluator.isSatisfied("PERFECT_QUIZ", empty.copy(hasPerfectQuiz = true)))
        assertFalse(BadgeEvaluator.isSatisfied("CRITERE_INCONNU", empty.copy(totalExecutions = 99)))
    }
}
