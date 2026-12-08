package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.BrewLogWithCoffee
import com.brewledger.app.data.local.entity.BrewRecipe
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

data class ProcessBestRecipe(
    val process: String,
    val recipeLabel: String,
    val avgRating: Float,
    val brewCount: Int
)

data class GrinderSweetSpot(
    val grinderName: String,
    val minClicks: Int,
    val maxClicks: Int,
    val avgRating: Float,
    val highRatedCount: Int
)

data class CoffeeLeaderboardEntry(
    val coffeeName: String,
    val roaster: String,
    val process: String,
    val avgRating: Float,
    val bestRating: Float,
    val brewCount: Int
)

data class BrewInsightsSummary(
    val totalBrews: Int = 0,
    val overallAvgRating: Float = 0f,
    val todayBrewCount: Int = 0,
    val todayCaffeineMg: Int = 0,
    val last7DaysAvgCaffeineMg: Int = 0,
    val bestByProcess: List<ProcessBestRecipe> = emptyList(),
    val grinderSweetSpots: List<GrinderSweetSpot> = emptyList(),
    val topCoffees: List<CoffeeLeaderboardEntry> = emptyList()
)

object BrewInsightsEngine {

    fun estimateCaffeineMg(doseGrams: Float, coffeeType: String): Int {
        val mgPerGram = when (coffeeType.lowercase(Locale.ROOT)) {
            "robusta" -> 22f
            "blend" -> 17f
            "excelsa", "liberica" -> 13f
            else -> 12f // Arabica
        }
        return (doseGrams.coerceAtLeast(0f) * mgPerGram).roundToInt()
    }

    fun compute(
        logsWithCoffee: List<BrewLogWithCoffee>,
        recipes: List<BrewRecipe>,
        today: LocalDate = LocalDate.now()
    ): BrewInsightsSummary {
        if (logsWithCoffee.isEmpty()) return BrewInsightsSummary()

        val recipeNameById = recipes.associate { it.id to it.recipeName }

        val bestByProcess = logsWithCoffee
            .groupBy { it.coffee.process.ifBlank { "Other" } }
            .mapNotNull { (process, processLogs) ->
                val bySetup = processLogs.groupBy { item ->
                    val rName = item.log.recipeId?.let { recipeNameById[it] }
                    rName ?: "${item.log.brewer} · ${item.log.pourCount}-pour"
                }
                val bestEntry = bySetup.maxByOrNull { (_, group) ->
                    group.map { it.log.overallRating }.average()
                } ?: return@mapNotNull null

                ProcessBestRecipe(
                    process = process,
                    recipeLabel = bestEntry.key,
                    avgRating = bestEntry.value.map { it.log.overallRating }.average().toFloat(),
                    brewCount = bestEntry.value.size
                )
            }
            .sortedByDescending { it.avgRating }

        val grinderSweetSpots = logsWithCoffee
            .filter { it.log.overallRating >= 4.5f && it.log.grinderName.isNotBlank() }
            .groupBy { it.log.grinderName.trim() }
            .map { (grinder, highLogs) ->
                val clicks = highLogs.map { it.log.grindClicks }
                GrinderSweetSpot(
                    grinderName = grinder,
                    minClicks = clicks.minOrNull() ?: 0,
                    maxClicks = clicks.maxOrNull() ?: 0,
                    avgRating = highLogs.map { it.log.overallRating }.average().toFloat(),
                    highRatedCount = highLogs.size
                )
            }
            .sortedByDescending { it.highRatedCount }

        val topCoffees = logsWithCoffee
            .groupBy { it.coffee.id }
            .values
            .map { group ->
                val bean = group.first().coffee
                CoffeeLeaderboardEntry(
                    coffeeName = bean.name,
                    roaster = bean.roaster,
                    process = bean.process,
                    avgRating = group.map { it.log.overallRating }.average().toFloat(),
                    bestRating = group.maxOf { it.log.overallRating },
                    brewCount = group.size
                )
            }
            .sortedByDescending { it.avgRating }
            .take(5)

        val todayLogs = logsWithCoffee.filter { it.log.timestamp.toLocalDate() == today }
        val todayCaffeine = todayLogs.sumOf { estimateCaffeineMg(it.log.doseGrams, it.coffee.coffeeType) }
        val weekStart = today.minusDays(6)
        val last7DaysLogs = logsWithCoffee.filter { !it.log.timestamp.toLocalDate().isBefore(weekStart) }
        val weekTotalCaffeine = last7DaysLogs.sumOf { estimateCaffeineMg(it.log.doseGrams, it.coffee.coffeeType) }
        val activeDays = last7DaysLogs.map { it.log.timestamp.toLocalDate() }.distinct().size.coerceAtLeast(1)

        return BrewInsightsSummary(
            totalBrews = logsWithCoffee.size,
            overallAvgRating = logsWithCoffee.map { it.log.overallRating }.average().toFloat(),
            todayBrewCount = todayLogs.size,
            todayCaffeineMg = todayCaffeine,
            last7DaysAvgCaffeineMg = weekTotalCaffeine / activeDays,
            bestByProcess = bestByProcess,
            grinderSweetSpots = grinderSweetSpots,
            topCoffees = topCoffees
        )
    }
}
