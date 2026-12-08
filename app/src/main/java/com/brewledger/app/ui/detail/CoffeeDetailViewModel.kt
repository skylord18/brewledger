package com.brewledger.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.data.local.entity.BrewLogWithCoffee
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.data.local.entity.CoffeeBean
import com.brewledger.app.data.local.entity.PourStep
import com.brewledger.app.data.repository.BrewRepository
import com.brewledger.app.domain.BrewFilterCriteria
import com.brewledger.app.domain.BrewFilterEngine
import com.brewledger.app.domain.BrewSortOrder
import com.brewledger.app.domain.TempRange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CoffeeDetailUiState(
    val coffee: CoffeeBean? = null,
    val recipes: List<BrewRecipe> = emptyList(),
    val allLogsCount: Int = 0,
    val filteredLogs: List<BrewLog> = emptyList(),
    val availableGrinders: List<String> = emptyList(),
    val filterCriteria: BrewFilterCriteria = BrewFilterCriteria()
)

@HiltViewModel
class CoffeeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BrewRepository
) : ViewModel() {

    val coffeeId: Long = checkNotNull(savedStateHandle["coffeeId"])
    private val filterCriteria = MutableStateFlow(BrewFilterCriteria())

    val uiState: StateFlow<CoffeeDetailUiState> = combine(
        repository.observeCoffeeById(coffeeId),
        repository.observeRecipes(coffeeId),
        repository.observeLogs(coffeeId),
        filterCriteria
    ) { coffee, recipes, logs, criteria ->
        val filtered = if (coffee != null) {
            BrewFilterEngine.filterAndSort(
                items = logs.map { BrewLogWithCoffee(log = it, coffee = coffee) },
                criteria = criteria
            ).map { it.log }
        } else {
            logs
        }
        CoffeeDetailUiState(
            coffee = coffee,
            recipes = recipes,
            allLogsCount = logs.size,
            filteredLogs = filtered,
            availableGrinders = logs.map { it.grinderName }.filter { it.isNotBlank() }.distinct().sorted(),
            filterCriteria = criteria
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CoffeeDetailUiState()
    )

    fun toggleBrewerFilter(v: String) = filterCriteria.update { it.copy(brewer = if (it.brewer == v) null else v) }
    fun toggleGrinderFilter(v: String) = filterCriteria.update { it.copy(grinderName = if (it.grinderName == v) null else v) }
    fun setTempRangeFilter(r: TempRange) = filterCriteria.update { it.copy(tempRange = r) }
    fun toggleAgitationFilter(a: AgitationLevel) = filterCriteria.update { it.copy(agitationLevel = if (it.agitationLevel == a) null else a) }
    fun toggleDefectTagFilter(t: String) = filterCriteria.update { it.copy(defectTag = if (it.defectTag == t) null else t) }
    fun setSortOrder(s: BrewSortOrder) = filterCriteria.update { it.copy(sortOrder = s) }
    fun clearHistoryFilters() { filterCriteria.value = BrewFilterCriteria() }

    fun updateRemainingGrams(grams: Float) {
        viewModelScope.launch {
            repository.updateRemainingGrams(coffeeId, grams.coerceAtLeast(0f))
        }
    }

    fun saveRecipe(
        existingId: Long = 0L,
        existingCoffeeId: Long? = coffeeId,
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
                    coffeeId = existingCoffeeId,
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

    fun setDefaultRecipe(recipe: BrewRecipe) {
        viewModelScope.launch {
            repository.setDefaultRecipe(recipe.coffeeId, recipe.id)
        }
    }

    fun deleteRecipe(recipe: BrewRecipe) {
        viewModelScope.launch { repository.deleteRecipe(recipe) }
    }

    fun deleteLog(log: BrewLog) {
        viewModelScope.launch { repository.deleteLog(log) }
    }
}
