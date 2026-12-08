package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.data.local.entity.BrewTrack
import com.brewledger.app.data.local.entity.CoffeeBean
import com.brewledger.app.data.local.entity.PourStep
import com.brewledger.app.domain.BrewBackupSerializer.toEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class BrewBackupSerializerTest {

    @Test
    fun roundTripsFullBackupCleanly() {
        val bean = CoffeeBean(
            id = 5L,
            name = "Udayagiri Fruit Theory",
            roaster = "Fraction 9",
            origin = "Chikmagalur",
            coffeeType = "Arabica",
            altitudeMasl = 1350,
            process = "Natural",
            roastLevel = "Light-Medium",
            roastDate = LocalDate.of(2026, 11, 25),
            estimatedRestDays = 13,
            bagWeightGrams = 250f,
            remainingGrams = 205f,
            bagTastingNotes = listOf("Mango", "Berry")
        )
        val recipe = BrewRecipe(
            id = 9L,
            coffeeId = 5L,
            recipeName = "V60 1:13",
            brewer = "V60",
            doseGrams = 22.5f,
            waterGrams = 290f,
            ratio = 12.88f,
            waterTempC = 92f,
            grinderName = "Supvox",
            grindClicks = 27,
            pourSchedule = listOf(PourStep(stepNumber = 1, targetTimeSec = 0, targetWeightGrams = 55f, durationSec = 45, note = "Bloom"))
        )
        val log = BrewLog(
            id = 12L,
            coffeeId = 5L,
            recipeId = 9L,
            timestamp = LocalDateTime.of(2026, 12, 1, 8, 30),
            doseGrams = 22.5f,
            waterGrams = 290f,
            waterTempC = 92f,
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
            defectTags = listOf("Juicy", "Balanced"),
            notes = "Syrupy sweetness."
        )
        val track = BrewTrack(id = 1L, title = "Morning Jazz", youtubeUrl = "https://youtu.be/dQw4w9WgXcQ")

        val json = BrewBackupSerializer.toJson(listOf(bean), listOf(recipe), listOf(log), listOf(track))
        val parsed = BrewBackupSerializer.fromJson(json)

        assertEquals(1, parsed.coffees.size)
        assertEquals("Arabica", parsed.coffees.first().toEntity().coffeeType)
        assertEquals(LocalDate.of(2026, 11, 25), parsed.coffees.first().toEntity().roastDate)
        assertEquals(1, parsed.recipes.size)
        assertEquals(1, parsed.logs.size)
        assertEquals("Syrupy sweetness.", parsed.logs.first().toEntity(1L, 1L).notes)
        assertEquals(1, parsed.tracks.size)
    }
}
