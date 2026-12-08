package com.brewledger.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.brewledger.app.data.local.entity.GrinderProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface GrinderProfileDao {
    @Query("SELECT * FROM grinder_profiles ORDER BY name ASC")
    fun observeAll(): Flow<List<GrinderProfile>>

    @Query("SELECT * FROM grinder_profiles ORDER BY id ASC")
    suspend fun getAllOnce(): List<GrinderProfile>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: GrinderProfile): Long

    @Query("DELETE FROM grinder_profiles")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(profile: GrinderProfile)
}
