package com.brewledger.app.ui.explorer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewLogWithCoffee
import com.brewledger.app.domain.AltitudeRange
import com.brewledger.app.domain.BrewSortOrder
import com.brewledger.app.domain.RatioRange
import com.brewledger.app.domain.TempRange
import com.brewledger.app.ui.components.DailyWallpaperBackground
import com.brewledger.app.ui.components.GlassCard
import com.brewledger.app.ui.components.formatDurationMmSs
import com.brewledger.app.ui.components.formatRatio
import com.brewledger.app.ui.theme.CopperAccent
import com.brewledger.app.ui.theme.MutedSand
import com.brewledger.app.ui.theme.SoftCream
import com.brewledger.app.ui.theme.WarmAmber
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BrewExplorerScreen(
    onBack: () -> Unit,
    onOpenCoffee: (Long) -> Unit,
    viewModel: BrewExplorerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val c = state.criteria
    val activeCount = c.activeFilterCount()
    var filtersExpanded by remember { mutableStateOf(true) }

    val coffeeTypes = listOf("Arabica", "Robusta", "Excelsa", "Liberica", "Blend")
    val roastLevels = listOf("Light", "Light-Medium", "Medium", "Medium-Dark", "Dark")
    val processes = listOf("Natural", "Washed", "Honey", "Anaerobic", "Carbonic")
    val brewers = listOf("V60", "Origami", "AeroPress", "Switch", "Kalita")
    val waterTypes = listOf("Filtered", "Mineral / Third Wave", "RO + Remineralized", "Soft Tap", "Hard Tap")
    val filterPapers = listOf("V60 White", "V60 Unbleached", "Abaca / Cafec", "Sibarist", "AeroPress Paper", "Metal")
    val defectTags = listOf("Balanced", "Juicy", "Sweet", "Syrupy", "Clean", "Fruity", "Floral", "Silky", "Bright", "Complex", "Lingering", "Watery", "Hollow", "Sour", "Bitter", "Astringent", "Muted", "Muddy")

    DailyWallpaperBackground(scrimAlpha = 0.36f) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Brew Explorer")
                            Text(
                                text = "${state.results.size} of ${state.totalCount} brews",
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmAmber
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (activeCount > 0) {
                            TextButton(onClick = viewModel::clearAll) {
                                Text("Clear ($activeCount)")
                            }
                        }
                        IconButton(onClick = { filtersExpanded = !filtersExpanded }) {
                            Icon(
                                imageVector = if (filtersExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.FilterList,
                                contentDescription = "Toggle Filters",
                                tint = WarmAmber
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = SoftCream,
                        navigationIconContentColor = SoftCream
                    )
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Search Bar
                item {
                    OutlinedTextField(
                        value = c.searchQuery,
                        onValueChange = viewModel::updateSearch,
                        label = { Text("Search coffee, roaster, origin, varietal, notes...") },
                        singleLine = true,
                        trailingIcon = {
                            if (c.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearch("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Multi-variable Filter Panel
                item {
                    AnimatedVisibility(visible = filtersExpanded) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Sort By", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                BrewSortOrder.entries.forEach { order ->
                                    FilterChip(
                                        selected = c.sortOrder == order,
                                        onClick = { viewModel.setSortOrder(order) },
                                        label = { Text(order.label) }
                                    )
                                }
                            }

                            if (state.availableCoffees.isNotEmpty()) {
                                FilterSectionTitle("Coffee Name")
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    state.availableCoffees.forEach { coffee ->
                                        FilterChip(
                                            selected = c.coffeeName == coffee,
                                            onClick = { viewModel.toggleCoffee(coffee) },
                                            label = { Text(coffee) }
                                        )
                                    }
                                }
                            }

                            if (state.availableRoasters.isNotEmpty()) {
                                FilterSectionTitle("Roaster")
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    state.availableRoasters.forEach { roaster ->
                                        FilterChip(
                                            selected = c.roasterName == roaster,
                                            onClick = { viewModel.toggleRoaster(roaster) },
                                            label = { Text(roaster) }
                                        )
                                    }
                                }
                            }

                            FilterSectionTitle("Coffee Type / Species")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                coffeeTypes.forEach { t ->
                                    FilterChip(selected = c.coffeeType == t, onClick = { viewModel.toggleCoffeeType(t) }, label = { Text(t) })
                                }
                            }

                            FilterSectionTitle("Roast Type")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                roastLevels.forEach { r ->
                                    FilterChip(selected = c.roastLevel == r, onClick = { viewModel.toggleRoastLevel(r) }, label = { Text(r) })
                                }
                            }

                            FilterSectionTitle("Process")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                processes.forEach { p ->
                                    FilterChip(selected = c.process == p, onClick = { viewModel.toggleProcess(p) }, label = { Text(p) })
                                }
                            }

                            FilterSectionTitle("Altitude Range")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AltitudeRange.entries.forEach { range ->
                                    FilterChip(
                                        selected = c.altitudeRange == range,
                                        onClick = { viewModel.setAltitudeRange(range) },
                                        label = { Text(range.label) }
                                    )
                                }
                            }

                            if (state.availableVarietals.isNotEmpty()) {
                                FilterSectionTitle("Varietal")
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    state.availableVarietals.forEach { v ->
                                        FilterChip(selected = c.varietal == v, onClick = { viewModel.toggleVarietal(v) }, label = { Text(v) })
                                    }
                                }
                            }

                            FilterSectionTitle("Water Temperature")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TempRange.entries.forEach { range ->
                                    FilterChip(
                                        selected = c.tempRange == range,
                                        onClick = { viewModel.setTempRange(range) },
                                        label = { Text(range.label) }
                                    )
                                }
                            }

                            FilterSectionTitle("Brew Ratio")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                RatioRange.entries.forEach { range ->
                                    FilterChip(
                                        selected = c.ratioRange == range,
                                        onClick = { viewModel.setRatioRange(range) },
                                        label = { Text(range.label) }
                                    )
                                }
                            }

                            FilterSectionTitle("Brewer")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                brewers.forEach { b ->
                                    FilterChip(selected = c.brewer == b, onClick = { viewModel.toggleBrewer(b) }, label = { Text(b) })
                                }
                            }

                            if (state.availableGrinders.isNotEmpty()) {
                                FilterSectionTitle("Grinder")
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    state.availableGrinders.forEach { g ->
                                        FilterChip(selected = c.grinderName == g, onClick = { viewModel.toggleGrinder(g) }, label = { Text(g) })
                                    }
                                }
                            }

                            FilterSectionTitle("Water Chemistry")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                waterTypes.forEach { w ->
                                    FilterChip(selected = c.waterType == w, onClick = { viewModel.toggleWaterType(w) }, label = { Text(w) })
                                }
                            }

                            FilterSectionTitle("Filter Paper")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                filterPapers.forEach { fp ->
                                    FilterChip(selected = c.filterPaper == fp, onClick = { viewModel.toggleFilterPaper(fp) }, label = { Text(fp) })
                                }
                            }

                            FilterSectionTitle("Agitation")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AgitationLevel.entries.forEach { lvl ->
                                    FilterChip(selected = c.agitationLevel == lvl, onClick = { viewModel.toggleAgitation(lvl) }, label = { Text(lvl.label) })
                                }
                            }

                            FilterSectionTitle("Taste Descriptor & Min Rating")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(3.5f, 4.0f, 4.5f).forEach { rating ->
                                    FilterChip(
                                        selected = c.minRating == rating,
                                        onClick = { viewModel.setMinRating(rating) },
                                        label = { Text("★ ${rating}+") }
                                    )
                                }
                                defectTags.forEach { tag ->
                                    FilterChip(selected = c.defectTag == tag, onClick = { viewModel.toggleDefectTag(tag) }, label = { Text(tag) })
                                }
                            }
                        }
                    }
                }

                if (state.results.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("No matching brews", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Try clearing one or more filters or log a new brew.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSand
                            )
                        }
                    }
                } else {
                    items(state.results, key = { it.log.id }) { item ->
                        ExplorerBrewCard(item = item, onOpenCoffee = { onOpenCoffee(item.coffee.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSectionTitle(title: String) {
    Spacer(modifier = Modifier.height(8.dp))
    Text(title, style = MaterialTheme.typography.labelMedium, color = WarmAmber)
}

@Composable
private fun ExplorerBrewCard(
    item: BrewLogWithCoffee,
    onOpenCoffee: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val log = item.log
    val bean = item.coffee
    val dateStr = remember(log.timestamp) {
        log.timestamp.format(DateTimeFormatter.ofPattern("d MMM · HH:mm", Locale.getDefault()))
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), onClick = { expanded = !expanded }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${bean.roaster} · ${bean.coffeeType} · ${bean.roastLevel} · ${bean.process}" +
                        if (bean.altitudeMasl > 0) " · ${bean.altitudeMasl}m" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmAmber
                )
                Text(bean.name, style = MaterialTheme.typography.titleMedium, color = SoftCream)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = CopperAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(String.format(Locale.ROOT, "%.1f", log.overallRating), color = SoftCream)
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MutedSand
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${log.brewer} · ${log.grindClicks}c (${log.grinderName.ifBlank { "Grinder" }}) · ${log.waterTempC.roundToInt()}°C · ${formatDurationMmSs(log.totalDrawdownSec)} · ${formatRatio(log.doseGrams, log.waterGrams)}",
            style = MaterialTheme.typography.bodyMedium,
            color = SoftCream
        )
        Text(
            text = "$dateStr · ${log.waterType} · ${log.filterPaper}",
            style = MaterialTheme.typography.labelMedium,
            color = MutedSand
        )
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (log.defectTags.isNotEmpty()) {
                    Text("Tags: ${log.defectTags.joinToString(", ")}", style = MaterialTheme.typography.bodyMedium, color = WarmAmber)
                }
                if (log.notes.isNotBlank()) {
                    Text(log.notes, style = MaterialTheme.typography.bodyMedium, color = SoftCream)
                }
                if (log.suggestedNextAdjustment.isNotBlank()) {
                    Text(log.suggestedNextAdjustment, style = MaterialTheme.typography.bodyMedium, color = MutedSand)
                }
                TextButton(onClick = onOpenCoffee) {
                    Text("Open Coffee Details")
                }
            }
        }
    }
}
