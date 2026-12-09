package com.brewledger.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.brewledger.app.data.sync.SyncState
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.UUID

@Entity(
    tableName = "coffee_beans",
    indices = [Index(value = ["syncId"])]
)
data class CoffeeBean(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val roaster: String,
    val origin: String,
    val estateOrLot: String = "",
    val coffeeType: String = "Arabica",
    val varietal: String = "",
    val altitudeMasl: Int = 0,
    val process: String,
    val roastLevel: String,
    val roastDate: LocalDate,
    val estimatedRestDays: Int = 10,
    val bagWeightGrams: Float = 250f,
    val remainingGrams: Float = 250f,
    val bagPriceInr: Float = 0f,
    val bagTastingNotes: List<String> = emptyList(),
    val isArchived: Boolean = false,
    // Cloud-sync ready metadata (offline-first UUID + LWW timestamp + soft-delete tombstone)
    val syncId: String = UUID.randomUUID().toString(),
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
    val syncState: String = SyncState.LOCAL_ONLY,
    val isDeleted: Boolean = false
) {
    fun daysOffRoast(today: LocalDate = LocalDate.now()): Int =
        ChronoUnit.DAYS.between(roastDate, today).coerceAtLeast(0).toInt()

    fun restDaysRemaining(today: LocalDate = LocalDate.now()): Int =
        (estimatedRestDays - daysOffRoast(today)).coerceAtLeast(0)

    fun isResting(today: LocalDate = LocalDate.now()): Boolean =
        restDaysRemaining(today) > 0

    fun inventoryFraction(): Float =
        if (bagWeightGrams > 0f) (remainingGrams / bagWeightGrams).coerceIn(0f, 1f) else 0f
}
