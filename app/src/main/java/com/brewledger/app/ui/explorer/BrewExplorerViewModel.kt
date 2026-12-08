package com.brewledger.app.ui.explorer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewLogWithCoffee
import com.brewledger.app.data.repository.BrewRepository
import com.brewledger.app.domain.AltitudeRange
import com.brewledger.app.domain.BrewFilterCriteria
import com.brewledger.app.domain.BrewFilterEngine
import com.brewledger.app.domain.BrewSortOrder
import com.brewledger.app.domain.RatioRange
import com.brewledger.app.domain.TempRange
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class BrewExplorerUiState(
    val criteria: BrewFilterCriteria = BrewFilterCriteria(),
    val results: List<BrewLogWithCoffee> = emptyList(),
    val totalCount: Int = 0,
    val availableCoffees: List<String> = emptyList(),
    val availableRoasters: List<String> = emptyList(),
    val availableGrinders: List<String> = emptyList(),
    val availableVarietals: List<String> = emptyList()
)

@HiltViewModel
class BrewExplorerViewModel @Inject constructor(
    repository: BrewRepository
) : ViewModel() {

    private val criteriaFlow = MutableStateFlow(BrewFilterCriteria())

    val uiState: StateFlow<BrewExplorerUiState> = combine(
        repository.observeAllLogsWithCoffee(),
        criteriaFlow
    ) { allLogs, criteria ->
        BrewExplorerUiState(
            criteria = criteria,
            results = BrewFilterEngine.filterAndSort(allLogs, criteria),
            totalCount = allLogs.size,
            availableCoffees = allLogs.map { it.coffee.name }.distinct().sorted(),
            availableRoasters = allLogs.map { it.coffee.roaster }.distinct().sorted(),
            availableGrinders = allLogs.map { it.log.grinderName }.filter { it.isNotBlank() }.distinct().sorted(),
            availableVarietals = allLogs.map { it.coffee.varietal }.filter { it.isNotBlank() }.distinct().sorted()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BrewExplorerUiState()
    )

    fun updateSearch(q: String) = criteriaFlow.update { it.copy(searchQuery = q) }
    fun toggleCoffee(name: String) = criteriaFlow.update { it.copy(coffeeName = if (it.coffeeName == name) null else name) }
    fun toggleRoaster(name: String) = criteriaFlow.update { it.copy(roasterName = if (it.roasterName == name) null else name) }
    fun toggleCoffeeType(v: String) = criteriaFlow.update { it.copy(coffeeType = if (it.coffeeType == v) null else v) }
    fun toggleRoastLevel(v: String) = criteriaFlow.update { it.copy(roastLevel = if (it.roastLevel == v) null else v) }
    fun toggleProcess(v: String) = criteriaFlow.update { it.copy(process = if (it.process == v) null else v) }
    fun toggleVarietal(v: String) = criteriaFlow.update { it.copy(varietal = if (it.varietal == v) null else v) }
    fun setAltitudeRange(r: AltitudeRange) = criteriaFlow.update { it.copy(altitudeRange = r) }
    fun toggleBrewer(v: String) = criteriaFlow.update { it.copy(brewer = if (it.brewer == v) null else v) }
    fun toggleGrinder(v: String) = criteriaFlow.update { it.copy(grinderName = if (it.grinderName == v) null else v) }
    fun setTempRange(r: TempRange) = criteriaFlow.update { it.copy(tempRange = r) }
    fun setRatioRange(r: RatioRange) = criteriaFlow.update { it.copy(ratioRange = r) }
    fun toggleWaterType(v: String) = criteriaFlow.update { it.copy(waterType = if (it.waterType == v) null else v) }
    fun toggleFilterPaper(v: String) = criteriaFlow.update { it.copy(filterPaper = if (it.filterPaper == v) null else v) }
    fun toggleAgitation(v: AgitationLevel) = criteriaFlow.update { it.copy(agitationLevel = if (it.agitationLevel == v) null else v) }
    fun toggleDefectTag(v: String) = criteriaFlow.update { it.copy(defectTag = if (it.defectTag == v) null else v) }
    fun setMinRating(r: Float) = criteriaFlow.update { it.copy(minRating = if (it.minRating == r) 0f else r) }
    fun setSortOrder(s: BrewSortOrder) = criteriaFlow.update { it.copy(sortOrder = s) }
    fun clearAll() { criteriaFlow.value = BrewFilterCriteria() }
}
