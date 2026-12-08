package com.brewledger.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.brewledger.app.data.local.entity.CoffeeBean
import com.brewledger.app.data.local.entity.CoffeeWithStats
import kotlinx.coroutines.flow.Flow

@Dao
interface CoffeeBeanDao {
    @Query(
        """
        SELECT cb.*,
               COUNT(bl.id) AS brewCount,
               (SELECT bl2.overallRating FROM brew_logs bl2
                WHERE bl2.coffeeId = cb.id
                ORDER BY bl2.timestamp DESC LIMIT 1) AS latestRating,
               COALESCE(
                   (SELECT br.doseGrams FROM brew_recipes br
                    WHERE br.coffeeId = cb.id AND br.isDefault = 1
                    ORDER BY br.id DESC LIMIT 1),
                   (SELECT brg.doseGrams FROM brew_recipes brg
                    WHERE brg.coffeeId IS NULL AND brg.isDefault = 1
                    ORDER BY brg.id DESC LIMIT 1),
                   (SELECT bl3.doseGrams FROM brew_logs bl3
                    WHERE bl3.coffeeId = cb.id
                    ORDER BY bl3.timestamp DESC LIMIT 1)
               ) AS referenceDoseGrams
        FROM coffee_beans cb
        LEFT JOIN brew_logs bl ON bl.coffeeId = cb.id
        WHERE cb.isArchived = :archived
        GROUP BY cb.id
        ORDER BY cb.roastDate DESC, cb.id DESC
        """
    )
    fun observeCoffeesWithStats(archived: Boolean = false): Flow<List<CoffeeWithStats>>

    @Query("SELECT * FROM coffee_beans WHERE id = :coffeeId")
    fun observeCoffeeById(coffeeId: Long): Flow<CoffeeBean?>

    @Query("SELECT * FROM coffee_beans WHERE id = :coffeeId")
    suspend fun getCoffeeById(coffeeId: Long): CoffeeBean?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bean: CoffeeBean): Long

    @Update
    suspend fun update(bean: CoffeeBean)

    @Query("UPDATE coffee_beans SET isArchived = :archived WHERE id = :coffeeId")
    suspend fun setArchived(coffeeId: Long, archived: Boolean)

    @Query("UPDATE coffee_beans SET remainingGrams = MAX(0.0, remainingGrams - :usedGrams) WHERE id = :coffeeId")
    suspend fun deductInventory(coffeeId: Long, usedGrams: Float)

    @Query("UPDATE coffee_beans SET remainingGrams = MAX(0.0, :remainingGrams) WHERE id = :coffeeId")
    suspend fun updateRemainingGrams(coffeeId: Long, remainingGrams: Float)

    @Query("SELECT * FROM coffee_beans ORDER BY id ASC")
    suspend fun getAllOnce(): List<CoffeeBean>

    @Query("DELETE FROM coffee_beans")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(bean: CoffeeBean)
}
