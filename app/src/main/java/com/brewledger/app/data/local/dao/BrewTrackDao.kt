package com.brewledger.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.brewledger.app.data.local.entity.BrewTrack
import kotlinx.coroutines.flow.Flow

@Dao
interface BrewTrackDao {
    @Query("SELECT * FROM brew_tracks ORDER BY id DESC")
    fun observeAllTracks(): Flow<List<BrewTrack>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(track: BrewTrack): Long

    @Query("SELECT * FROM brew_tracks ORDER BY id ASC")
    suspend fun getAllOnce(): List<BrewTrack>

    @Query("DELETE FROM brew_tracks")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(track: BrewTrack)
}
