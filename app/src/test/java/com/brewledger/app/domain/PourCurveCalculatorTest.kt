package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.PourStep
import com.brewledger.app.data.local.entity.PourType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PourCurveCalculatorTest {

    @Test
    fun evaluatesCurveWaterAndPhaseAcrossStages() {
        val steps = listOf(
            PourStep(1, 0, 50f, 45, 5.0f, 35, PourType.CENTER, AgitationLevel.LOW, "Bloom"),
            PourStep(2, 45, 170f, 45, 6.0f, 25, PourType.SPIRAL, AgitationLevel.MEDIUM, "Second Pour"),
            PourStep(3, 90, 225f, 45, 5.0f, 35, PourType.CENTER, AgitationLevel.NONE, "Final Pour")
        )
        val atStart = PourCurveCalculator.evaluateAt(steps, 0)
        assertEquals(0f, atStart.waterGrams, 0.01f)
        assertEquals(0, atStart.activeStepIndex)

        val midSecondPour = PourCurveCalculator.evaluateAt(steps, 55)
        assertTrue(midSecondPour.waterGrams > 50f && midSecondPour.waterGrams <= 170f)
        assertEquals(1, midSecondPour.activeStepIndex)

        val atEnd = PourCurveCalculator.evaluateAt(steps, 200)
        assertEquals(225f, atEnd.waterGrams, 0.01f)
    }
}
