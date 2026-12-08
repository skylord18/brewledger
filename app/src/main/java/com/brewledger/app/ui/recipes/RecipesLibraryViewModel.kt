package com.brewledger.app.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.data.local.entity.CoffeeWithStats
import com.brewledger.app.data.local.entity.PourStep
import com.brewledger.app.data.repository.BrewRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipesLibraryUiState(
    val globalRecipes: List<BrewRecipe> = emptyList(),
    val activeCoffees: List<CoffeeWithStats> = emptyList()
)

@HiltViewModel
class RecipesLibraryViewModel @Inject constructor(
    private val repository: BrewRepository
) : ViewModel() {

    init {
        viewModelScope.launch { repository.seedStarterRecipesIfEmpty() }
    }

    val uiState: StateFlow<RecipesLibraryUiState> = combine(
        repository.observeGlobalRecipes(),
        repository.observeCoffees(archived = false)
    ) { recipes, coffees ->
        RecipesLibraryUiState(globalRecipes = recipes, activeCoffees = coffees)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecipesLibraryUiState()
    )

    fun saveGlobalRecipe(
        existingId: Long = 0L,
        recipeName: String,
        brewer: String,
        doseGrams: Float,
        waterGrams: Float,
        waterTempC: Float,
        grinderName: String,
        grindClicks: Int,
        pourSchedule: List<PourStep>,
        makeDefault: Boolean
    ) {
        if (recipeName.isBlank() || doseGrams <= 0f || waterGrams <= 0f) return
        viewModelScope.launch {
            repository.saveRecipe(
                BrewRecipe(
                    id = existingId,
                    coffeeId = null,
                    recipeName = recipeName.trim(),
                    brewer = brewer.trim().ifBlank { "V60" },
                    doseGrams = doseGrams,
                    waterGrams = waterGrams,
                    ratio = BrewRecipe.calculateRatio(doseGrams, waterGrams),
                    waterTempC = waterTempC,
                    grinderName = grinderName.trim(),
                    grindClicks = grindClicks,
                    pourSchedule = pourSchedule,
                    isDefault = makeDefault
                ),
                makeDefault = makeDefault
            )
        }
    }

    fun setAsDefault(recipeId: Long) {
        viewModelScope.launch {
            repository.setDefaultRecipe(coffeeId = null, recipeId = recipeId)
        }
    }

    fun setDefaultRecipe(recipe: BrewRecipe) {
        viewModelScope.launch {
            repository.setDefaultRecipe(recipe.coffeeId, recipe.id)
        }
    }

    fun deleteRecipe(recipe: BrewRecipe) {
        viewModelScope.launch { repository.deleteRecipe(recipe) }
    }
}
