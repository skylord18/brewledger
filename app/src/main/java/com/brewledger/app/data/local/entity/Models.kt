package com.brewledger.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class AgitationLevel(val label: String) {
    NONE("None"),
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}

enum class PourType(val label: String) {
    CENTER("Center"),
    CIRCLE("Circle"),
    SPIRAL("Spiral")
}

data class PourStep(
    val stepNumber: Int,
    val targetTimeSec: Int,
    val targetWeightGrams: Float,
    val durationSec: Int = 35,
    val pourRateMlPerSec: Float = 6.0f,
    val targetDrawdownSec: Int = 30,
    val pourType: PourType = PourType.SPIRAL,
    val agitation: AgitationLevel = AgitationLevel.LOW,
    val note: String = ""
)

data class CoffeeWithStats(
    val id: Long,
    val name: String,
    val roaster: String,
    val origin: String,
    val estateOrLot: String,
    val coffeeType: String,
    val varietal: String,
    val altitudeMasl: Int,
    val process: String,
    val roastLevel: String,
    val roastDate: LocalDate,
    val estimatedRestDays: Int,
    val bagWeightGrams: Float,
    val remainingGrams: Float,
    val bagPriceInr: Float,
    val bagTastingNotes: List<String>,
    val isArchived: Boolean,
    val brewCount: Int,
    val latestRating: Float?,
    val referenceDoseGrams: Float? = null
) {
    fun daysOffRoast(today: LocalDate = LocalDate.now()): Int =
        ChronoUnit.DAYS.between(roastDate, today).coerceAtLeast(0).toInt()

    fun restDaysRemaining(today: LocalDate = LocalDate.now()): Int =
        (estimatedRestDays - daysOffRoast(today)).coerceAtLeast(0)

    fun isResting(today: LocalDate = LocalDate.now()): Boolean =
        restDaysRemaining(today) > 0

    fun inventoryFraction(): Float =
        if (bagWeightGrams > 0f) (remainingGrams / bagWeightGrams).coerceIn(0f, 1f) else 0f

    fun pricePerGram(): Float =
        if (bagWeightGrams > 0f && bagPriceInr > 0f) bagPriceInr / bagWeightGrams else 0f

    fun costPerCup(doseGrams: Float): Float = pricePerGram() * doseGrams

    /**
     * Uses the coffee's default recipe dose (or global default / latest brew dose).
     * Falls back to exact ₹/g if no default recipe or brew exists yet.
     */
    fun formattedCostTag(): String {
        val ppg = pricePerGram()
        if (ppg <= 0f) return ""
        val dose = referenceDoseGrams
        return if (dose != null && dose > 0f) {
            val perCup = kotlin.math.round(ppg * dose).toInt()
            val doseStr = if (kotlin.math.abs(dose - kotlin.math.round(dose)) < 0.05f) {
                "${kotlin.math.round(dose).toInt()}g"
            } else {
                String.format(java.util.Locale.ROOT, "%.1fg", dose)
            }
            " · ₹$perCup/cup ($doseStr)"
        } else {
            String.format(java.util.Locale.ROOT, " · ₹%.1f/g", ppg)
        }
    }
}

data class BrewLogWithCoffee(
    @Embedded val log: BrewLog,
    @Relation(
        parentColumn = "coffeeId",
        entityColumn = "id"
    )
    val coffee: CoffeeBean
)
