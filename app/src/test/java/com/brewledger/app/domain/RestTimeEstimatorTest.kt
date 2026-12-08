package com.brewledger.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RestTimeEstimatorTest {

    @Test
    fun lightAnaerobicHighAltitude_needsLongerRest() {
        val est = RestTimeEstimator.estimate(
            roastLevel = "Light",
            process = "Anaerobic",
            altitudeMasl = 1950
        )
        assertEquals(20, est.recommendedDays)
        assertTrue(est.rationale.contains("1950m"))
    }

    @Test
    fun darkWashed_needsShortRest() {
        val est = RestTimeEstimator.estimate(
            roastLevel = "Dark",
            process = "Washed",
            altitudeMasl = 1100
        )
        assertEquals(4, est.recommendedDays)
    }
}
