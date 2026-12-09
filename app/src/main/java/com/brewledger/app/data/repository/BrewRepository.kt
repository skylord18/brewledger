package com.brewledger.app.data.repository

import androidx.room.withTransaction
import com.brewledger.app.data.local.BrewLedgerDatabase
import com.brewledger.app.data.local.dao.BrewLogDao
import com.brewledger.app.data.local.dao.BrewRecipeDao
import com.brewledger.app.data.local.dao.BrewTrackDao
import com.brewledger.app.data.local.dao.CoffeeBeanDao
import com.brewledger.app.data.local.dao.GrinderProfileDao
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.data.local.entity.BrewLogWithCoffee
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.data.local.entity.BrewTrack
import com.brewledger.app.data.local.entity.CoffeeBean
import com.brewledger.app.data.local.entity.CoffeeWithStats
import com.brewledger.app.data.local.entity.GrinderProfile
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BrewRepository @Inject constructor(
    private val database: BrewLedgerDatabase,
    private val coffeeBeanDao: CoffeeBeanDao,
    private val brewRecipeDao: BrewRecipeDao,
    private val brewLogDao: BrewLogDao,
    private val brewTrackDao: BrewTrackDao,
    private val grinderProfileDao: GrinderProfileDao
) {
    fun observeCoffees(archived: Boolean = false): Flow<List<CoffeeWithStats>> =
        coffeeBeanDao.observeCoffeesWithStats(archived)

    fun observeCoffeeById(coffeeId: Long): Flow<CoffeeBean?> =
        coffeeBeanDao.observeCoffeeById(coffeeId)

    suspend fun getCoffeeById(coffeeId: Long): CoffeeBean? =
        coffeeBeanDao.getCoffeeById(coffeeId)

    suspend fun saveCoffee(bean: CoffeeBean): Long = coffeeBeanDao.insert(bean)

    suspend fun setCoffeeArchived(coffeeId: Long, archived: Boolean) =
        coffeeBeanDao.setArchived(coffeeId, archived)

    suspend fun updateRemainingGrams(coffeeId: Long, remainingGrams: Float) =
        coffeeBeanDao.updateRemainingGrams(coffeeId, remainingGrams)

    suspend fun deleteCoffee(bean: CoffeeBean) = coffeeBeanDao.delete(bean)

    fun observeRecipes(coffeeId: Long): Flow<List<BrewRecipe>> =
        brewRecipeDao.observeRecipesForCoffee(coffeeId)

    fun observeGlobalRecipes(): Flow<List<BrewRecipe>> =
        brewRecipeDao.observeGlobalRecipes()

    fun observeAllRecipes(): Flow<List<BrewRecipe>> =
        brewRecipeDao.observeAllRecipes()

    suspend fun getRecipeById(recipeId: Long): BrewRecipe? =
        brewRecipeDao.getRecipeById(recipeId)

    suspend fun getDefaultRecipeForCoffee(coffeeId: Long): BrewRecipe? =
        brewRecipeDao.getDefaultRecipeForCoffee(coffeeId)

    suspend fun saveRecipe(recipe: BrewRecipe, makeDefault: Boolean = false): Long {
        if (makeDefault) {
            if (recipe.coffeeId != null) {
                brewRecipeDao.clearDefaultForCoffee(recipe.coffeeId)
            } else {
                brewRecipeDao.clearGlobalDefault()
            }
        }
        return brewRecipeDao.insert(recipe.copy(isDefault = makeDefault || recipe.isDefault))
    }

    suspend fun setDefaultRecipe(coffeeId: Long?, recipeId: Long) {
        if (coffeeId != null) {
            brewRecipeDao.clearDefaultForCoffee(coffeeId)
        } else {
            brewRecipeDao.clearGlobalDefault()
        }
        brewRecipeDao.markAsDefault(recipeId)
    }

    suspend fun deleteRecipe(recipe: BrewRecipe) = brewRecipeDao.delete(recipe)

    suspend fun seedStarterRecipesIfEmpty() {
        if (brewRecipeDao.getAllOnce().isEmpty()) {
            com.brewledger.app.domain.StarterRecipesProvider.starterRecipes().forEach { recipe ->
                brewRecipeDao.insert(recipe)
            }
        }
    }

    fun observeLogs(coffeeId: Long): Flow<List<BrewLog>> =
        brewLogDao.observeLogsForCoffee(coffeeId)

    fun observeAllLogsWithCoffee(): Flow<List<BrewLogWithCoffee>> =
        brewLogDao.observeAllLogsWithCoffee()

    suspend fun getLatestLog(coffeeId: Long): BrewLog? =
        brewLogDao.getLatestLogForCoffee(coffeeId)

    /**
     * Atomically saves the brew log and deducts doseGrams from the coffee's remaining inventory.
     */
    suspend fun saveLogAndDeductInventory(log: BrewLog): Long = database.withTransaction {
        val id = brewLogDao.insert(log)
        if (log.doseGrams > 0f) {
            coffeeBeanDao.deductInventory(log.coffeeId, log.doseGrams)
        }
        id
    }

    suspend fun deleteLog(log: BrewLog) = brewLogDao.delete(log)

    fun observeTracks(): Flow<List<BrewTrack>> = brewTrackDao.observeAllTracks()

    suspend fun saveTrack(track: BrewTrack): Long = brewTrackDao.insert(track)

    suspend fun deleteTrack(track: BrewTrack) = brewTrackDao.delete(track)

    fun observeGrinders(): Flow<List<GrinderProfile>> = grinderProfileDao.observeAll()

    suspend fun saveGrinder(profile: GrinderProfile): Long = grinderProfileDao.insert(profile)

    suspend fun deleteGrinder(profile: GrinderProfile) = grinderProfileDao.delete(profile)

    suspend fun exportBackupJson(): Pair<String, com.brewledger.app.domain.BackupSummary> {
        val coffees = coffeeBeanDao.getAllOnce()
        val recipes = brewRecipeDao.getAllOnce()
        val logs = brewLogDao.getAllOnce()
        val tracks = brewTrackDao.getAllOnce()
        val json = com.brewledger.app.domain.BrewBackupSerializer.toJson(coffees, recipes, logs, tracks)
        val summary = com.brewledger.app.domain.BackupSummary(
            coffeesCount = coffees.size,
            recipesCount = recipes.size,
            logsCount = logs.size,
            tracksCount = tracks.size
        )
        return json to summary
    }

    suspend fun importBackupJson(
        json: String,
        replaceExisting: Boolean
    ): com.brewledger.app.domain.BackupSummary = database.withTransaction {
        val backup = com.brewledger.app.domain.BrewBackupSerializer.fromJson(json)
        if (replaceExisting) {
            brewLogDao.deleteAll()
            brewRecipeDao.deleteAll()
            coffeeBeanDao.deleteAll()
            brewTrackDao.deleteAll()
        }

        val coffeeIdMap = mutableMapOf<Long, Long>()
        backup.coffees.forEach { dto ->
            val entity = with(com.brewledger.app.domain.BrewBackupSerializer) { dto.toEntity(newId = 0L) }
            val newId = coffeeBeanDao.insert(entity)
            coffeeIdMap[dto.id] = newId
        }

        val recipeIdMap = mutableMapOf<Long, Long>()
        var importedRecipes = 0
        backup.recipes.forEach { recipe ->
            val mappedCoffeeId = if (recipe.coffeeId == null) {
                null
            } else {
                coffeeIdMap[recipe.coffeeId] ?: return@forEach
            }
            val safeSyncId = (recipe.syncId as String?).takeIf { !it.isNullOrBlank() }
                ?: java.util.UUID.randomUUID().toString()
            val safeUpdatedAt = if (recipe.updatedAtEpochMs > 0L) recipe.updatedAtEpochMs else System.currentTimeMillis()
            val safeSyncState = (recipe.syncState as String?).takeIf { !it.isNullOrBlank() }
                ?: com.brewledger.app.data.sync.SyncState.LOCAL_ONLY
            val newId = brewRecipeDao.insert(
                recipe.copy(
                    id = 0L,
                    coffeeId = mappedCoffeeId,
                    syncId = safeSyncId,
                    updatedAtEpochMs = safeUpdatedAt,
                    syncState = safeSyncState
                )
            )
            recipeIdMap[recipe.id] = newId
            importedRecipes++
        }

        var importedLogs = 0
        backup.logs.forEach { dto ->
            val mappedCoffeeId = coffeeIdMap[dto.coffeeId] ?: return@forEach
            val mappedRecipeId = dto.recipeId?.let { recipeIdMap[it] }
            val entity = with(com.brewledger.app.domain.BrewBackupSerializer) {
                dto.toEntity(newCoffeeId = mappedCoffeeId, newRecipeId = mappedRecipeId)
            }
            brewLogDao.insert(entity)
            importedLogs++
        }

        var importedTracks = 0
        backup.tracks.forEach { track ->
            brewTrackDao.insert(track.copy(id = 0L))
            importedTracks++
        }

        com.brewledger.app.domain.BackupSummary(
            coffeesCount = backup.coffees.size,
            recipesCount = importedRecipes,
            logsCount = importedLogs,
            tracksCount = importedTracks
        )
    }
}
