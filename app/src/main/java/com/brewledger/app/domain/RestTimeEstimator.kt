package com.brewledger.app.domain

import java.util.Locale

data class RestEstimate(
    val recommendedDays: Int,
    val minDays: Int,
    val maxDays: Int,
    val rationale: String
)

/**
 * Estimates optimal post-roast resting time based on roast development,
 * processing method, and bean density (altitude).
 */
object RestTimeEstimator {

    fun estimate(
        roastLevel: String,
        process: String,
        altitudeMasl: Int = 0
    ): RestEstimate {
        val roast = roastLevel.lowercase(Locale.ROOT)
        val proc = process.lowercase(Locale.ROOT)

        val baseDays = when {
            "light-medium" in roast -> 10
            "light" in roast -> 14
            "medium-dark" in roast -> 6
            "dark" in roast -> 4
            else -> 8 // Medium
        }

        val processBonus = when {
            "anaerobic" in proc || "carbonic" in proc || "experimental" in proc -> 4
            "natural" in proc -> 3
            "honey" in proc -> 1
            else -> 0 // Washed / Wet-hulled
        }

        val altitudeBonus = if (altitudeMasl >= 1800) 2 else 0
        val recommended = (baseDays + processBonus + altitudeBonus).coerceIn(3, 28)
        val minDays = (recommended - 2).coerceAtLeast(2)
        val maxDays = recommended + 3

        val densityNote = if (altitudeBonus > 0) " + high-density (${altitudeMasl}m)" else ""
        val rationale = "$roastLevel · $process$densityNote → ~$recommended days ($minDays–$maxDays d) for clean CO₂ degassing."

        return RestEstimate(
            recommendedDays = recommended,
            minDays = minDays,
            maxDays = maxDays,
            rationale = rationale
        )
    }
}
