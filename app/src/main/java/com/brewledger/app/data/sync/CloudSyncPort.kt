package com.brewledger.app.data.sync

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sync lifecycle state stored on every local Room entity so BrewLedger can connect
 * to a global cloud database (e.g., Supabase, Firestore, or a custom REST/Postgres API)
 * without changing local schema primary keys or rewriting UI/ViewModel layers.
 */
object SyncState {
    const val LOCAL_ONLY = "LOCAL_ONLY"
    const val PENDING_SYNC = "PENDING_SYNC"
    const val SYNCED = "SYNCED"
}

data class SyncResult(
    val pushedCount: Int = 0,
    val pulledCount: Int = 0,
    val syncedAtEpochMs: Long = System.currentTimeMillis()
)

/**
 * Hexagonal port for future remote database synchronization.
 * Swap the Hilt binding in DatabaseModule when enabling cloud sync.
 */
interface CloudSyncPort {
    val providerName: String
    val isConfigured: Boolean
    suspend fun pushPendingChanges(): Result<SyncResult>
    suspend fun pullRemoteChanges(sinceEpochMs: Long): Result<SyncResult>
}

@Singleton
class OfflineNoOpCloudSyncPort @Inject constructor() : CloudSyncPort {
    override val providerName: String = "Offline Local Only"
    override val isConfigured: Boolean = false

    override suspend fun pushPendingChanges(): Result<SyncResult> =
        Result.success(SyncResult(pushedCount = 0, pulledCount = 0))

    override suspend fun pullRemoteChanges(sinceEpochMs: Long): Result<SyncResult> =
        Result.success(SyncResult(pushedCount = 0, pulledCount = 0))
}
