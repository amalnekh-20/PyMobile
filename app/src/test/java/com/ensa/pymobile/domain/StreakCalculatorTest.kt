package com.ensa.pymobile.domain

import com.ensa.pymobile.domain.usecase.StreakCalculator
import com.ensa.pymobile.domain.usecase.StreakState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class StreakCalculatorTest {
    private val today = 20_000L

    @Test fun `premiere activite demarre le streak a 1`() =
        assertEquals(StreakState(1, 1, today), StreakCalculator.onActivity(0, 0, 0, today))

    @Test fun `meme jour ne change rien`() =
        assertEquals(StreakState(5, 9, today), StreakCalculator.onActivity(5, 9, today, today))

    @Test fun `activite le lendemain incremente`() =
        assertEquals(StreakState(6, 9, today), StreakCalculator.onActivity(5, 9, today - 1, today))

    @Test fun `jour manque remet a 1`() =
        assertEquals(StreakState(1, 9, today), StreakCalculator.onActivity(5, 9, today - 2, today))

    @Test fun `record mis a jour quand le streak le depasse`() =
        assertEquals(StreakState(10, 10, today), StreakCalculator.onActivity(9, 9, today - 1, today))

    @Test fun `streak affiche retombe a 0 apres un jour manque`() {
        assertEquals(4, StreakCalculator.displayed(4, today - 1, today))
        assertEquals(0, StreakCalculator.displayed(4, today - 2, today))
    }
}
