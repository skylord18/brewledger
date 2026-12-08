package com.brewledger.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.data.local.entity.BrewLogWithCoffee
import kotlinx.coroutines.flow.Flow

@Dao
interface BrewLogDao {
    @Query("SELECT * FROM brew_logs WHERE coffeeId = :coffeeId ORDER BY timestamp DESC")
    fun observeLogsForCoffee(coffeeId: Long): Flow<List<BrewLog>>

    @Transaction
    @Query("SELECT * FROM brew_logs ORDER BY timestamp DESC")
    fun observeAllLogsWithCoffee(): Flow<List<BrewLogWithCoffee>>

    @Query("SELECT * FROM brew_logs WHERE coffeeId = :coffeeId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestLogForCoffee(coffeeId: Long): BrewLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: BrewLog): Long

    @Query("SELECT * FROM brew_logs ORDER BY id ASC")
    suspend fun getAllOnce(): List<BrewLog>

    @Query("DELETE FROM brew_logs")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(log: BrewLog)
}
