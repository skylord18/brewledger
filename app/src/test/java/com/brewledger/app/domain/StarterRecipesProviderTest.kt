package com.brewledger.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StarterRecipesProviderTest {

    @Test
    fun allTenStarterRecipesPassStrictValidation() {
        val recipes = StarterRecipesProvider.starterRecipes()
        assertEquals(10, recipes.size)
        val byBrewer = recipes.groupBy { it.brewer }
        listOf("V60", "Origami", "AeroPress", "Switch", "Kalita").forEach { brewer ->
            assertEquals("Expected 2 starter recipes for $brewer", 2, byBrewer[brewer]?.size ?: 0)
        }
        recipes.forEach { r ->
            val res = RecipeValidator.validate(
                recipeName = r.recipeName,
                doseGrams = r.doseGrams,
                waterGrams = r.waterGrams,
                waterTempC = r.waterTempC,
                grindClicks = r.grindClicks,
                steps = r.pourSchedule
            )
            assertTrue("${r.recipeName} failed validation: ${res.errors}", res.isValid)
        }
    }
}
