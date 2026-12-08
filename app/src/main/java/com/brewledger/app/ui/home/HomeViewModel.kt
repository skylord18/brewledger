package com.brewledger.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brewledger.app.data.local.entity.CoffeeBean
import com.brewledger.app.data.local.entity.CoffeeWithStats
import com.brewledger.app.data.repository.BrewRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class ShelfFilter(val label: String) {
    ALL("Active"),
    READY("Ready"),
    RESTING("Resting"),
    ARCHIVED("Archived")
}

data class HomeUiState(
    val coffees: List<CoffeeWithStats> = emptyList(),
    val shelfFilter: ShelfFilter = ShelfFilter.ALL,
    val backupStatusMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: BrewRepository
) : ViewModel() {

    init {
        viewModelScope.launch { repository.seedStarterRecipesIfEmpty() }
    }

    private val shelfFilter = MutableStateFlow(ShelfFilter.ALL)
    private val backupStatus = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = shelfFilter
        .flatMapLatest { filter ->
            val archived = filter == ShelfFilter.ARCHIVED
            combine(repository.observeCoffees(archived), shelfFilter, backupStatus) { list, activeFilter, msg ->
                val filtered = when (activeFilter) {
                    ShelfFilter.ALL, ShelfFilter.ARCHIVED -> list
                    ShelfFilter.READY -> list.filter { !it.isResting() }
                    ShelfFilter.RESTING -> list.filter { it.isResting() }
                }
                HomeUiState(coffees = filtered, shelfFilter = activeFilter, backupStatusMessage = msg)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    fun setShelfFilter(filter: ShelfFilter) {
        shelfFilter.value = filter
    }

    fun addCoffee(
        name: String,
        roaster: String,
        origin: String,
        estateOrLot: String,
        coffeeType: String,
        varietal: String,
        altitudeMasl: Int,
        process: String,
        roastLevel: String,
        roastDate: LocalDate,
        estimatedRestDays: Int,
        bagWeightGrams: Float,
        bagPriceInr: Float,
        tastingNotesRaw: String
    ) {
        if (name.isBlank() || roaster.isBlank()) return
        val notes = tastingNotesRaw
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val safeWeight = bagWeightGrams.coerceAtLeast(10f)
        viewModelScope.launch {
            repository.saveCoffee(
                CoffeeBean(
                    name = name.trim(),
                    roaster = roaster.trim(),
                    origin = origin.trim().ifBlank { "Single Origin" },
                    estateOrLot = estateOrLot.trim(),
                    coffeeType = coffeeType.trim().ifBlank { "Arabica" },
                    varietal = varietal.trim(),
                    altitudeMasl = altitudeMasl.coerceAtLeast(0),
                    process = process.trim().ifBlank { "Washed" },
                    roastLevel = roastLevel.trim().ifBlank { "Light-Medium" },
                    roastDate = roastDate,
                    estimatedRestDays = estimatedRestDays.coerceAtLeast(0),
                    bagWeightGrams = safeWeight,
                    remainingGrams = safeWeight,
                    bagPriceInr = bagPriceInr.coerceAtLeast(0f),
                    bagTastingNotes = notes
                )
            )
        }
    }

    fun toggleArchive(coffeeId: Long, archive: Boolean) {
        viewModelScope.launch {
            repository.setCoffeeArchived(coffeeId, archive)
        }
    }

    fun clearBackupStatus() {
        backupStatus.value = null
    }

    fun exportBackup(onReady: (String) -> Unit) {
        viewModelScope.launch {
            runCatching { repository.exportBackupJson() }
                .onSuccess { (json, summary) ->
                    onReady(json)
                    backupStatus.value = "Exported ${summary.coffeesCount} coffees, ${summary.recipesCount} recipes, ${summary.logsCount} brews."
                }
                .onFailure { err ->
                    backupStatus.value = "Export failed: ${err.message ?: "Unknown error"}"
                }
        }
    }

    fun importBackup(json: String, replaceExisting: Boolean) {
        viewModelScope.launch {
            runCatching { repository.importBackupJson(json, replaceExisting) }
                .onSuccess { summary ->
                    backupStatus.value = "Imported ${summary.coffeesCount} coffees, ${summary.recipesCount} recipes, ${summary.logsCount} brews."
                }
                .onFailure { err ->
                    backupStatus.value = "Import failed: ${err.message ?: "Invalid backup file"}"
                }
        }
    }
}
