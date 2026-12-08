package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DialInAdvisorTest {

    private val advisor = DialInAdvisor()

    private fun baseLog(
        doseGrams: Float = 20f,
        waterGrams: Float = 300f,
        waterTempC: Float = 92f,
        grindClicks: Int = 30,
        totalDrawdownSec: Int = 165,
        agitationLevel: AgitationLevel = AgitationLevel.LOW,
        overallRating: Float = 3.5f,
        sweetness: Int = 3,
        acidity: Int = 3,
        bitterness: Int = 3,
        body: Int = 3,
        clarity: Int = 3,
        astringency: Int = 2,
        defectTags: List<String> = emptyList(),
        notes: String = ""
    ) = BrewLog(
        coffeeId = 1L,
        doseGrams = doseGrams,
        waterGrams = waterGrams,
        waterTempC = waterTempC,
        grindClicks = grindClicks,
        bloomTimeSec = 45,
        totalDrawdownSec = totalDrawdownSec,
        agitationLevel = agitationLevel,
        overallRating = overallRating,
        sweetness = sweetness,
        acidity = acidity,
        bitterness = bitterness,
        body = body,
        clarity = clarity,
        astringency = astringency,
        defectTags = defectTags,
        notes = notes
    )

    @Test
    fun wateryAndFastDrawdown_suggestsFinerGrindAndTighterRatio() {
        val rec = advisor.analyze(
            baseLog(
                totalDrawdownSec = 115,
                defectTags = listOf("Watery", "Hollow")
            )
        )
        assertTrue(rec.grindClicksDelta < 0)
        assertTrue(rec.waterDeltaGrams < 0f)
        assertTrue(rec.explanation.contains("under-extraction", ignoreCase = true))
    }

    @Test
    fun sourNotes_suggestsFinerGrindAndHigherTemp() {
        val rec = advisor.analyze(
            baseLog(
                notes = "Very sharp and sour on the finish, felt under-extracted."
            )
        )
        assertEquals(-2, rec.grindClicksDelta)
        assertEquals(2f, rec.tempDeltaC, 0.01f)
    }

    @Test
    fun bitterAndSlowDrawdown_suggestsCoarserGrindAndLowerAgitation() {
        val rec = advisor.analyze(
            baseLog(
                totalDrawdownSec = 220,
                agitationLevel = AgitationLevel.HIGH,
                defectTags = listOf("Bitter", "Astringent")
            )
        )
        assertTrue(rec.grindClicksDelta > 0)
        assertEquals(AgitationLevel.LOW, rec.suggestedAgitation)
        assertTrue(rec.explanation.contains("over-extraction", ignoreCase = true))
    }

    @Test
    fun muddyFinesIssue_suggestsCoarserGrindAndLowAgitation() {
        val rec = advisor.analyze(
            baseLog(
                clarity = 2,
                notes = "Bed stalled with lots of fines and tasted muted."
            )
        )
        assertEquals(2, rec.grindClicksDelta)
        assertEquals(AgitationLevel.LOW, rec.suggestedAgitation)
    }

    @Test
    fun highRatingBalanced_suggestsLockingInRecipe() {
        val rec = advisor.analyze(
            baseLog(
                overallRating = 4.5f,
                defectTags = listOf("Balanced", "Juicy")
            )
        )
        assertTrue(rec.shouldLockInRecipe)
        assertEquals(0, rec.grindClicksDelta)
    }
}
