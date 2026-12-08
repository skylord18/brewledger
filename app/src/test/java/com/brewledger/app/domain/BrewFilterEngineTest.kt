package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.data.local.entity.BrewLogWithCoffee
import com.brewledger.app.data.local.entity.CoffeeBean
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class BrewFilterEngineTest {

    private val beanHigh = CoffeeBean(
        id = 1L,
        name = "Ethiopia Guji",
        roaster = "Fraction 9",
        origin = "Ethiopia",
        coffeeType = "Arabica",
        varietal = "Heirloom",
        altitudeMasl = 1950,
        process = "Natural",
        roastLevel = "Light",
        roastDate = LocalDate.of(2026, 11, 20)
    )

    private val beanMid = CoffeeBean(
        id = 2L,
        name = "Melkodige Estate",
        roaster = "Corridor Seven",
        origin = "Chikmagalur",
        coffeeType = "Robusta",
        varietal = "Selection 9",
        altitudeMasl = 1350,
        process = "Washed",
        roastLevel = "Medium",
        roastDate = LocalDate.of(2026, 11, 22)
    )

    private val items = listOf(
        BrewLogWithCoffee(
            log = BrewLog(
                id = 1L,
                coffeeId = 1L,
                brewer = "V60",
                grinderName = "Supvox",
                waterType = "Mineral / Third Wave",
                filterPaper = "Abaca / Cafec",
                doseGrams = 22.5f,
                waterGrams = 290f,
                waterTempC = 93f,
                grindClicks = 27,
                bloomTimeSec = 45,
                totalDrawdownSec = 165,
                agitationLevel = AgitationLevel.LOW,
                overallRating = 4.5f,
                sweetness = 5,
                acidity = 4,
                bitterness = 1,
                body = 4,
                clarity = 4,
                astringency = 1,
                defectTags = listOf("Juicy", "Balanced")
            ),
            coffee = beanHigh
        ),
        BrewLogWithCoffee(
            log = BrewLog(
                id = 2L,
                coffeeId = 2L,
                brewer = "AeroPress",
                grinderName = "Timemore C2",
                waterType = "Filtered",
                filterPaper = "AeroPress Paper",
                doseGrams = 18f,
                waterGrams = 270f,
                waterTempC = 86f,
                grindClicks = 20,
                bloomTimeSec = 30,
                totalDrawdownSec = 120,
                agitationLevel = AgitationLevel.MEDIUM,
                overallRating = 3.5f,
                sweetness = 3,
                acidity = 3,
                bitterness = 2,
                body = 3,
                clarity = 3,
                astringency = 2,
                defectTags = listOf("Muted")
            ),
            coffee = beanMid
        )
    )

    @Test
    fun filtersByAltitudeTempGrinderAndRatioTogether() {
        val result = BrewFilterEngine.filterAndSort(
            items = items,
            criteria = BrewFilterCriteria(
                coffeeType = "Arabica",
                altitudeRange = AltitudeRange.ABOVE_1550,
                tempRange = TempRange.HOT,
                grinderName = "Supvox",
                ratioRange = RatioRange.CONCENTRATED
            )
        )
        assertEquals(1, result.size)
        assertEquals("Ethiopia Guji", result.first().coffee.name)
    }
}
