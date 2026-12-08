package com.brewledger.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "brew_recipes",
    foreignKeys = [
        ForeignKey(
            entity = CoffeeBean::class,
            parentColumns = ["id"],
            childColumns = ["coffeeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["coffeeId"])]
)
data class BrewRecipe(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val coffeeId: Long? = null,
    val recipeName: String,
    val brewer: String,
    val doseGrams: Float,
    val waterGrams: Float,
    val ratio: Float,
    val waterTempC: Float,
    val grinderName: String,
    val grindClicks: Int,
    val pourSchedule: List<PourStep> = emptyList(),
    val isDefault: Boolean = false
) {
    companion object {
        fun calculateRatio(doseGrams: Float, waterGrams: Float): Float {
            return if (doseGrams > 0f) waterGrams / doseGrams else 0f
        }
    }
}
