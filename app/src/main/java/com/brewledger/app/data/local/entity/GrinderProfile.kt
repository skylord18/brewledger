package com.brewledger.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.brewledger.app.data.sync.SyncState
import java.util.UUID

@Entity(
    tableName = "grinder_profiles",
    indices = [Index(value = ["syncId"])]
)
data class GrinderProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val defaultClicks: Int = 27,
    // Cloud-sync ready metadata
    val syncId: String = UUID.randomUUID().toString(),
    val updatedAtEpochMs: Long = System.currentTimeMillis(),
    val syncState: String = SyncState.LOCAL_ONLY,
    val isDeleted: Boolean = false
)
