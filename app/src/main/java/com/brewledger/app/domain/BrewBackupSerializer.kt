package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.data.local.entity.BrewTrack
import com.brewledger.app.data.local.entity.CoffeeBean
import com.google.gson.GsonBuilder
import java.time.LocalDate
import java.time.LocalDateTime

data class CoffeeBeanBackupDto(
    val id: Long,
    val name: String,
    val roaster: String,
    val origin: String,
    val estateOrLot: String = "",
    val coffeeType: String = "Arabica",
    val varietal: String = "",
    val altitudeMasl: Int = 0,
    val process: String,
    val roastLevel: String,
    val roastDate: String,
    val estimatedRestDays: Int = 10,
    val bagWeightGrams: Float = 250f,
    val remainingGrams: Float = 250f,
    val bagPriceInr: Float = 0f,
    val bagTastingNotes: List<String> = emptyList(),
    val isArchived: Boolean = false
)

data class BrewLogBackupDto(
    val id: Long,
    val coffeeId: Long,
    val recipeId: Long? = null,
    val timestamp: String,
    val brewer: String = "V60",
    val grinderName: String = "",
    val waterType: String = "Filtered",
    val filterPaper: String = "V60 White",
    val pourCount: Int = 3,
    val doseGrams: Float,
    val waterGrams: Float,
    val waterTempC: Float,
    val grindClicks: Int,
    val bloomTimeSec: Int,
    val totalDrawdownSec: Int,
    val agitationLevel: String = AgitationLevel.LOW.name,
    val techniqueTags: List<String> = emptyList(),
    val overallRating: Float,
    val sweetness: Int,
    val acidity: Int,
    val bitterness: Int,
    val body: Int,
    val clarity: Int,
    val astringency: Int,
    val defectTags: List<String> = emptyList(),
    val notes: String = "",
    val suggestedNextAdjustment: String = ""
)

data class BrewLedgerBackup(
    val schemaVersion: Int = 1,
    val exportedAt: String = LocalDateTime.now().toString(),
    val coffees: List<CoffeeBeanBackupDto> = emptyList(),
    val recipes: List<BrewRecipe> = emptyList(),
    val logs: List<BrewLogBackupDto> = emptyList(),
    val tracks: List<BrewTrack> = emptyList()
)

data class BackupSummary(
    val coffeesCount: Int,
    val recipesCount: Int,
    val logsCount: Int,
    val tracksCount: Int
)

object BrewBackupSerializer {
    private val gson = GsonBuilder().setPrettyPrinting().create()

    fun toJson(
        coffees: List<CoffeeBean>,
        recipes: List<BrewRecipe>,
        logs: List<BrewLog>,
        tracks: List<BrewTrack>
    ): String {
        val payload = BrewLedgerBackup(
            coffees = coffees.map { it.toDto() },
            recipes = recipes,
            logs = logs.map { it.toDto() },
            tracks = tracks
        )
        return gson.toJson(payload)
    }

    fun fromJson(json: String): BrewLedgerBackup {
        return gson.fromJson(json, BrewLedgerBackup::class.java)
            ?: throw IllegalArgumentException("Empty or invalid BrewLedger backup JSON")
    }

    fun CoffeeBean.toDto() = CoffeeBeanBackupDto(
        id = id,
        name = name,
        roaster = roaster,
        origin = origin,
        estateOrLot = estateOrLot,
        coffeeType = coffeeType,
        varietal = varietal,
        altitudeMasl = altitudeMasl,
        process = process,
        roastLevel = roastLevel,
        roastDate = roastDate.toString(),
        estimatedRestDays = estimatedRestDays,
        bagWeightGrams = bagWeightGrams,
        remainingGrams = remainingGrams,
        bagPriceInr = bagPriceInr,
        bagTastingNotes = bagTastingNotes,
        isArchived = isArchived
    )

    fun CoffeeBeanBackupDto.toEntity(newId: Long = 0L) = CoffeeBean(
        id = newId,
        name = name,
        roaster = roaster,
        origin = origin,
        estateOrLot = estateOrLot,
        coffeeType = coffeeType.ifBlank { "Arabica" },
        varietal = varietal,
        altitudeMasl = altitudeMasl,
        process = process,
        roastLevel = roastLevel,
        roastDate = runCatching { LocalDate.parse(roastDate) }.getOrDefault(LocalDate.now()),
        estimatedRestDays = estimatedRestDays,
        bagWeightGrams = bagWeightGrams,
        remainingGrams = remainingGrams,
        bagPriceInr = bagPriceInr,
        bagTastingNotes = bagTastingNotes,
        isArchived = isArchived
    )

    fun BrewLog.toDto() = BrewLogBackupDto(
        id = id,
        coffeeId = coffeeId,
        recipeId = recipeId,
        timestamp = timestamp.toString(),
        brewer = brewer,
        grinderName = grinderName,
        waterType = waterType,
        filterPaper = filterPaper,
        pourCount = pourCount,
        doseGrams = doseGrams,
        waterGrams = waterGrams,
        waterTempC = waterTempC,
        grindClicks = grindClicks,
        bloomTimeSec = bloomTimeSec,
        totalDrawdownSec = totalDrawdownSec,
        agitationLevel = agitationLevel.name,
        techniqueTags = techniqueTags,
        overallRating = overallRating,
        sweetness = sweetness,
        acidity = acidity,
        bitterness = bitterness,
        body = body,
        clarity = clarity,
        astringency = astringency,
        defectTags = defectTags,
        notes = notes,
        suggestedNextAdjustment = suggestedNextAdjustment
    )

    fun BrewLogBackupDto.toEntity(newCoffeeId: Long, newRecipeId: Long?) = BrewLog(
        id = 0L,
        coffeeId = newCoffeeId,
        recipeId = newRecipeId,
        timestamp = runCatching { LocalDateTime.parse(timestamp) }.getOrDefault(LocalDateTime.now()),
        brewer = brewer,
        grinderName = grinderName,
        waterType = waterType,
        filterPaper = filterPaper,
        pourCount = pourCount,
        doseGrams = doseGrams,
        waterGrams = waterGrams,
        waterTempC = waterTempC,
        grindClicks = grindClicks,
        bloomTimeSec = bloomTimeSec,
        totalDrawdownSec = totalDrawdownSec,
        agitationLevel = runCatching { AgitationLevel.valueOf(agitationLevel) }.getOrDefault(AgitationLevel.LOW),
        techniqueTags = techniqueTags,
        overallRating = overallRating,
        sweetness = sweetness,
        acidity = acidity,
        bitterness = bitterness,
        body = body,
        clarity = clarity,
        astringency = astringency,
        defectTags = defectTags,
        notes = notes,
        suggestedNextAdjustment = suggestedNextAdjustment
    )
}
