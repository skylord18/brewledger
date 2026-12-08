package com.brewledger.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.brewledger.app.data.local.entity.BrewRecipe
import kotlinx.coroutines.flow.Flow

@Dao
interface BrewRecipeDao {
    @Query(
        """
        SELECT * FROM brew_recipes
        WHERE coffeeId = :coffeeId OR coffeeId IS NULL
        ORDER BY (coffeeId IS NULL) ASC, isDefault DESC, id DESC
        """
    )
    fun observeRecipesForCoffee(coffeeId: Long): Flow<List<BrewRecipe>>

    @Query("SELECT * FROM brew_recipes WHERE coffeeId IS NULL ORDER BY isDefault DESC, id DESC")
    fun observeGlobalRecipes(): Flow<List<BrewRecipe>>

    @Query("SELECT * FROM brew_recipes ORDER BY id DESC")
    fun observeAllRecipes(): Flow<List<BrewRecipe>>

    @Query("SELECT * FROM brew_recipes WHERE id = :recipeId")
    suspend fun getRecipeById(recipeId: Long): BrewRecipe?

    @Query(
        """
        SELECT * FROM brew_recipes
        WHERE isDefault = 1 AND (coffeeId = :coffeeId OR coffeeId IS NULL)
        ORDER BY (coffeeId IS NULL) ASC
        LIMIT 1
        """
    )
    suspend fun getDefaultRecipeForCoffee(coffeeId: Long): BrewRecipe?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: BrewRecipe): Long

    @Update
    suspend fun update(recipe: BrewRecipe)

    @Query("UPDATE brew_recipes SET isDefault = 0 WHERE coffeeId = :coffeeId")
    suspend fun clearDefaultForCoffee(coffeeId: Long)

    @Query("UPDATE brew_recipes SET isDefault = 0 WHERE coffeeId IS NULL")
    suspend fun clearGlobalDefault()

    @Query("UPDATE brew_recipes SET isDefault = 1 WHERE id = :recipeId")
    suspend fun markAsDefault(recipeId: Long)

    @Query("SELECT * FROM brew_recipes ORDER BY id ASC")
    suspend fun getAllOnce(): List<BrewRecipe>

    @Query("DELETE FROM brew_recipes")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(recipe: BrewRecipe)
}
