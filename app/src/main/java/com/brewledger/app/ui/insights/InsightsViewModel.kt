package com.brewledger.app.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brewledger.app.data.repository.BrewRepository
import com.brewledger.app.domain.BrewInsightsEngine
import com.brewledger.app.domain.BrewInsightsSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    repository: BrewRepository
) : ViewModel() {

    val uiState: StateFlow<BrewInsightsSummary> = combine(
        repository.observeAllLogsWithCoffee(),
        repository.observeAllRecipes()
    ) { logs, recipes ->
        BrewInsightsEngine.compute(logs, recipes)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BrewInsightsSummary()
    )
}
