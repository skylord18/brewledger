package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.PourStep
import com.brewledger.app.data.local.entity.PourType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipeValidatorTest {

    @Test
    fun rejectsParallelOrNonIncreasingPours() {
        val parallelSteps = listOf(
            PourStep(1, 0, 100f, 40, 5f, 20, PourType.CENTER, AgitationLevel.LOW, "Bloom"),
            PourStep(2, 10, 100f, 40, 5f, 20, PourType.SPIRAL, AgitationLevel.LOW, "Overlapping")
        )
        val res = RecipeValidator.validate("Bad Recipe", 20f, 260f, 92f, 27, parallelSteps)
        assertFalse(res.isValid)
        assertTrue(res.errors.any { it.contains("parallel", ignoreCase = true) || it.contains("above", ignoreCase = true) })
    }

    @Test
    fun acceptsValidSequentialRecipe() {
        val validSteps = listOf(
            PourStep(1, 0, 60f, 42, 5.0f, 30, PourType.CENTER, AgitationLevel.LOW, "Bloom"),
            PourStep(2, 42, 160f, 42, 6.0f, 25, PourType.SPIRAL, AgitationLevel.MEDIUM, "Main"),
            PourStep(3, 84, 260f, 50, 5.0f, 30, PourType.CENTER, AgitationLevel.NONE, "Final")
        )
        val res = RecipeValidator.validate("V60 1:13", 20f, 260f, 92f, 27, validSteps)
        assertTrue("Expected valid but got: ${res.errors}", res.isValid)
    }
}
