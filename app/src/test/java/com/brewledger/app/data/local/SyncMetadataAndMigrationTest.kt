package com.brewledger.app.data.local

import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.data.local.entity.CoffeeBean
import com.brewledger.app.data.local.entity.GrinderProfile
import com.brewledger.app.data.sync.OfflineNoOpCloudSyncPort
import com.brewledger.app.data.sync.SyncState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SyncMetadataAndMigrationTest {

    @Test
    fun migration5To6_coversAllCoreSyncedTablesAndIndexes() {
        val sql = AppDatabaseMigrations.MIGRATION_5_6_STATEMENTS.joinToString("\n")
        val expectedTables = listOf("coffee_beans", "brew_recipes", "brew_logs", "grinder_profiles")
        expectedTables.forEach { table ->
            assertTrue("Missing syncId column on $table", sql.contains("ALTER TABLE $table ADD COLUMN syncId TEXT"))
            assertTrue("Missing updatedAtEpochMs on $table", sql.contains("ALTER TABLE $table ADD COLUMN updatedAtEpochMs INTEGER"))
            assertTrue("Missing syncState on $table", sql.contains("ALTER TABLE $table ADD COLUMN syncState TEXT"))
            assertTrue("Missing isDeleted on $table", sql.contains("ALTER TABLE $table ADD COLUMN isDeleted INTEGER"))
            assertTrue("Missing syncId index on $table", sql.contains("CREATE INDEX IF NOT EXISTS index_${table}_syncId ON $table(syncId)"))
        }
        assertEquals(5, AppDatabaseMigrations.MIGRATION_5_6.startVersion)
        assertEquals(6, AppDatabaseMigrations.MIGRATION_5_6.endVersion)
    }

    @Test
    fun entities_generateUniqueUuidSyncIdsByDefault() {
        val bean1 = CoffeeBean(name = "A", roaster = "R", origin = "O", process = "Washed", roastLevel = "Light", roastDate = LocalDate.now())
        val bean2 = CoffeeBean(name = "B", roaster = "R", origin = "O", process = "Washed", roastLevel = "Light", roastDate = LocalDate.now())
        assertTrue(bean1.syncId.isNotBlank())
        assertNotEquals(bean1.syncId, bean2.syncId)
        assertEquals(SyncState.LOCAL_ONLY, bean1.syncState)
        assertFalse(bean1.isDeleted)

        val recipe = BrewRecipe(
            recipeName = "V60",
            brewer = "V60",
            doseGrams = 15f,
            waterGrams = 250f,
            ratio = 16.67f,
            waterTempC = 93f,
            grinderName = "Timemore",
            grindClicks = 22
        )
        assertTrue(recipe.syncId.isNotBlank())

        val grinder = GrinderProfile(name = "1Zpresso JX", defaultClicks = 26)
        assertTrue(grinder.syncId.isNotBlank())

        val log = BrewLog(
            coffeeId = 1L,
            doseGrams = 15f,
            waterGrams = 250f,
            waterTempC = 93f,
            grindClicks = 22,
            bloomTimeSec = 40,
            totalDrawdownSec = 165,
            overallRating = 4.6f,
            sweetness = 5,
            acidity = 4,
            bitterness = 1,
            body = 3,
            clarity = 5,
            astringency = 1
        )
        assertTrue(log.syncId.isNotBlank())
    }

    @Test
    fun offlineNoOpCloudSyncPort_reportsOfflineAndSucceedsCleanly() = runBlocking {
        val port = OfflineNoOpCloudSyncPort()
        assertFalse(port.isConfigured)
        val push = port.pushPendingChanges()
        val pull = port.pullRemoteChanges(0L)
        assertTrue(push.isSuccess)
        assertTrue(pull.isSuccess)
        assertEquals(0, push.getOrThrow().pushedCount)
    }
}
