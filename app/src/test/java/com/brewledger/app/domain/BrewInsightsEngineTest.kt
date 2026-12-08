package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.data.local.entity.BrewLogWithCoffee
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.data.local.entity.CoffeeBean
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class BrewInsightsEngineTest {

    @Test
    fun computesBestProcessRecipeAndGrinderSweetSpot() {
        val bean = CoffeeBean(
            id = 1L, name = "Fruit Theory", roaster = "Fraction 9", origin = "Chikmagalur",
            process = "Natural", roastLevel = "Light-Medium", roastDate = LocalDate.of(2026, 11, 20)
        )
        val recipe = BrewRecipe(
            id = 10L, coffeeId = null, recipeName = "1:13 Low-Agitation", brewer = "V60",
            doseGrams = 22.5f, waterGrams = 290f, ratio = 12.9f, waterTempC = 92f,
            grinderName = "Supvox", grindClicks = 27
        )
        val logs = listOf(
            BrewLogWithCoffee(
                log = BrewLog(
                    id = 1L, coffeeId = 1L, recipeId = 10L, grinderName = "Supvox",
                    doseGrams = 22.5f, waterGrams = 290f, waterTempC = 92f, grindClicks = 26,
                    bloomTimeSec = 45, totalDrawdownSec = 165, agitationLevel = AgitationLevel.LOW,
                    overallRating = 4.5f, sweetness = 5, acidity = 4, bitterness = 1, body = 4, clarity = 4, astringency = 1
                ),
                coffee = bean
            ),
            BrewLogWithCoffee(
                log = BrewLog(
                    id = 2L, coffeeId = 1L, recipeId = 10L, grinderName = "Supvox",
                    doseGrams = 22.5f, waterGrams = 290f, waterTempC = 92f, grindClicks = 28,
                    bloomTimeSec = 45, totalDrawdownSec = 170, agitationLevel = AgitationLevel.LOW,
                    overallRating = 5.0f, sweetness = 5, acidity = 4, bitterness = 1, body = 5, clarity = 4, astringency = 1
                ),
                coffee = bean
            )
        )

        val summary = BrewInsightsEngine.compute(logs, listOf(recipe))
        assertEquals(2, summary.totalBrews)
        assertEquals("1:13 Low-Agitation", summary.bestByProcess.first().recipeLabel)
        assertEquals(26, summary.grinderSweetSpots.first().minClicks)
        assertEquals(28, summary.grinderSweetSpots.first().maxClicks)
    }
}
