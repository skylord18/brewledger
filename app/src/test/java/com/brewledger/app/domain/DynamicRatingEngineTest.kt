package com.brewledger.app.domain

import org.junit.Assert.assertTrue
import org.junit.Test

class DynamicRatingEngineTest {

    private val engine = DynamicRatingEngine()

    @Test
    fun highSweetnessAndPositiveNotesWithNegatedBitterness_scoresHigh() {
        val res = engine.estimate(
            sweetness = 5,
            acidity = 4,
            bitterness = 1,
            body = 4,
            clarity = 5,
            astringency = 1,
            selectedTags = setOf("Juicy", "Balanced"),
            notes = "Syrupy and clean cup, no bitterness at all and silky finish."
        )
        assertTrue("Expected >= 4.5 but got ${res.suggestedRating}", res.suggestedRating >= 4.5f)
        assertTrue(res.matchedPositives.any { it.contains("no bitter") || it == "syrupy" })
    }

    @Test
    fun harshBitterNotesAndHighAstringency_scoresLow() {
        val res = engine.estimate(
            sweetness = 1,
            acidity = 2,
            bitterness = 5,
            body = 2,
            clarity = 2,
            astringency = 5,
            selectedTags = setOf("Bitter", "Astringent"),
            notes = "Very harsh, dry and chalky over-extracted cup."
        )
        assertTrue("Expected <= 2.0 but got ${res.suggestedRating}", res.suggestedRating <= 2.0f)
        assertTrue(res.matchedNegatives.isNotEmpty())
    }
}
