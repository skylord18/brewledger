package com.brewledger.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(
    tableName = "brew_logs",
    foreignKeys = [
        ForeignKey(
            entity = CoffeeBean::class,
            parentColumns = ["id"],
            childColumns = ["coffeeId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BrewRecipe::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["coffeeId"]),
        Index(value = ["recipeId"])
    ]
)
data class BrewLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val coffeeId: Long,
    val recipeId: Long? = null,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val brewer: String = "V60",
    val grinderName: String = "",
    val waterType: String = "Filtered",
    val filterPaper: String = "V60 White",
    val pourCount: Int = 3,
    // Actual parameters
    val doseGrams: Float,
    val waterGrams: Float,
    val waterTempC: Float,
    val grindClicks: Int,
    val bloomTimeSec: Int,
    val totalDrawdownSec: Int,
    val agitationLevel: AgitationLevel = AgitationLevel.LOW,
    val techniqueTags: List<String> = emptyList(),
    // Experience & taste profile
    val overallRating: Float,
    val sweetness: Int,
    val acidity: Int,
    val bitterness: Int,
    val body: Int,
    val clarity: Int,
    val astringency: Int,
    val defectTags: List<String> = emptyList(),
    // Detailed notes & generated suggestion
    val notes: String = "",
    val suggestedNextAdjustment: String = ""
)
