package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewLogWithCoffee
import java.util.Locale

enum class AltitudeRange(val label: String) {
    ALL("All Altitudes"),
    BELOW_900("< 900m"),
    R_900_1000("900–1000m"),
    R_1000_1100("1000–1100m"),
    R_1100_1200("1100–1200m"),
    R_1200_1300("1200–1300m"),
    R_1300_1550("1300–1550m"),
    ABOVE_1550("1550m+")
}

enum class TempRange(val label: String) {
    ALL("All Temps"),
    COOL("< 88°C"),
    WARM("88–91°C"),
    HOT("92–94°C"),
    BOILING("95°C+")
}

enum class RatioRange(val label: String) {
    ALL("All Ratios"),
    CONCENTRATED("≤ 1:13.5"),
    BALANCED("1:13.6–1:15.5"),
    TEA_LIKE("> 1:15.5")
}

enum class BrewSortOrder(val label: String) {
    NEWEST("Newest"),
    HIGHEST_RATED("Highest Rated"),
    FASTEST_DRAWDOWN("Fastest Drawdown"),
    LOWEST_TEMP("Lowest Temp"),
    FINEST_GRIND("Finest Grind")
}

data class BrewFilterCriteria(
    val searchQuery: String = "",
    val coffeeName: String? = null,
    val roasterName: String? = null,
    val coffeeType: String? = null,
    val roastLevel: String? = null,
    val process: String? = null,
    val varietal: String? = null,
    val altitudeRange: AltitudeRange = AltitudeRange.ALL,
    val brewer: String? = null,
    val grinderName: String? = null,
    val tempRange: TempRange = TempRange.ALL,
    val ratioRange: RatioRange = RatioRange.ALL,
    val waterType: String? = null,
    val filterPaper: String? = null,
    val agitationLevel: AgitationLevel? = null,
    val defectTag: String? = null,
    val minRating: Float = 0f,
    val sortOrder: BrewSortOrder = BrewSortOrder.NEWEST
) {
    fun activeFilterCount(): Int {
        var count = 0
        if (searchQuery.isNotBlank()) count++
        if (coffeeName != null) count++
        if (roasterName != null) count++
        if (coffeeType != null) count++
        if (roastLevel != null) count++
        if (process != null) count++
        if (varietal != null) count++
        if (altitudeRange != AltitudeRange.ALL) count++
        if (brewer != null) count++
        if (grinderName != null) count++
        if (tempRange != TempRange.ALL) count++
        if (ratioRange != RatioRange.ALL) count++
        if (waterType != null) count++
        if (filterPaper != null) count++
        if (agitationLevel != null) count++
        if (defectTag != null) count++
        if (minRating > 0f) count++
        return count
    }
}

object BrewFilterEngine {

    fun filterAndSort(
        items: List<BrewLogWithCoffee>,
        criteria: BrewFilterCriteria
    ): List<BrewLogWithCoffee> {
        val q = criteria.searchQuery.trim().lowercase(Locale.ROOT)

        val filtered = items.filter { item ->
            val bean = item.coffee
            val log = item.log
            val ratio = if (log.doseGrams > 0f) log.waterGrams / log.doseGrams else 0f

            val matchesQuery = q.isEmpty() ||
                bean.name.lowercase(Locale.ROOT).contains(q) ||
                bean.roaster.lowercase(Locale.ROOT).contains(q) ||
                bean.origin.lowercase(Locale.ROOT).contains(q) ||
                bean.estateOrLot.lowercase(Locale.ROOT).contains(q) ||
                bean.coffeeType.lowercase(Locale.ROOT).contains(q) ||
                bean.varietal.lowercase(Locale.ROOT).contains(q) ||
                log.notes.lowercase(Locale.ROOT).contains(q) ||
                log.grinderName.lowercase(Locale.ROOT).contains(q)

            val matchesAltitude = when (criteria.altitudeRange) {
                AltitudeRange.ALL -> true
                AltitudeRange.BELOW_900 -> bean.altitudeMasl in 1..899
                AltitudeRange.R_900_1000 -> bean.altitudeMasl in 900..1000
                AltitudeRange.R_1000_1100 -> bean.altitudeMasl in 1001..1100
                AltitudeRange.R_1100_1200 -> bean.altitudeMasl in 1101..1200
                AltitudeRange.R_1200_1300 -> bean.altitudeMasl in 1201..1300
                AltitudeRange.R_1300_1550 -> bean.altitudeMasl in 1301..1550
                AltitudeRange.ABOVE_1550 -> bean.altitudeMasl > 1550
            }

            val matchesTemp = when (criteria.tempRange) {
                TempRange.ALL -> true
                TempRange.COOL -> log.waterTempC < 88f
                TempRange.WARM -> log.waterTempC >= 88f && log.waterTempC < 92f
                TempRange.HOT -> log.waterTempC >= 92f && log.waterTempC < 95f
                TempRange.BOILING -> log.waterTempC >= 95f
            }

            val matchesRatio = when (criteria.ratioRange) {
                RatioRange.ALL -> true
                RatioRange.CONCENTRATED -> ratio in 0.1f..13.5f
                RatioRange.BALANCED -> ratio > 13.5f && ratio <= 15.5f
                RatioRange.TEA_LIKE -> ratio > 15.5f
            }

            matchesQuery &&
                (criteria.coffeeName == null || bean.name.equals(criteria.coffeeName, ignoreCase = true)) &&
                (criteria.roasterName == null || bean.roaster.equals(criteria.roasterName, ignoreCase = true)) &&
                (criteria.coffeeType == null || bean.coffeeType.equals(criteria.coffeeType, ignoreCase = true)) &&
                (criteria.roastLevel == null || bean.roastLevel.equals(criteria.roastLevel, ignoreCase = true)) &&
                (criteria.process == null || bean.process.equals(criteria.process, ignoreCase = true)) &&
                (criteria.varietal == null || bean.varietal.equals(criteria.varietal, ignoreCase = true)) &&
                matchesAltitude &&
                (criteria.brewer == null || log.brewer.equals(criteria.brewer, ignoreCase = true)) &&
                (criteria.grinderName == null || log.grinderName.equals(criteria.grinderName, ignoreCase = true)) &&
                matchesTemp &&
                matchesRatio &&
                (criteria.waterType == null || log.waterType.equals(criteria.waterType, ignoreCase = true)) &&
                (criteria.filterPaper == null || log.filterPaper.equals(criteria.filterPaper, ignoreCase = true)) &&
                (criteria.agitationLevel == null || log.agitationLevel == criteria.agitationLevel) &&
                (criteria.defectTag == null || log.defectTags.any { it.equals(criteria.defectTag, ignoreCase = true) }) &&
                log.overallRating >= criteria.minRating
        }

        return when (criteria.sortOrder) {
            BrewSortOrder.NEWEST -> filtered.sortedByDescending { it.log.timestamp }
            BrewSortOrder.HIGHEST_RATED -> filtered.sortedByDescending { it.log.overallRating }
            BrewSortOrder.FASTEST_DRAWDOWN -> filtered.sortedBy { it.log.totalDrawdownSec }
            BrewSortOrder.LOWEST_TEMP -> filtered.sortedBy { it.log.waterTempC }
            BrewSortOrder.FINEST_GRIND -> filtered.sortedBy { it.log.grindClicks }
        }
    }
}
