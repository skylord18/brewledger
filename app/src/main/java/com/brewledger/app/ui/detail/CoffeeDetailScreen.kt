package com.brewledger.app.ui.detail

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.data.local.entity.PourStep
import com.brewledger.app.domain.BrewSortOrder
import com.brewledger.app.domain.TempRange
import com.brewledger.app.ui.components.DailyWallpaperBackground
import androidx.compose.material.icons.rounded.Share
import androidx.compose.ui.platform.LocalContext
import com.brewledger.app.ui.components.BrewCardSharer
import com.brewledger.app.ui.components.BrewCompareCard
import com.brewledger.app.ui.components.GlassCard
import com.brewledger.app.ui.components.PourOverCurveChart
import com.brewledger.app.ui.components.RecipeBuilderDialog
import com.brewledger.app.ui.components.RoastCurveChart
import com.brewledger.app.ui.components.formatDurationMmSs
import com.brewledger.app.ui.components.formatRatio
import com.brewledger.app.ui.theme.CopperAccent
import com.brewledger.app.ui.theme.LocalBrewThemeMode
import com.brewledger.app.ui.theme.MutedSand
import com.brewledger.app.ui.theme.PositiveSage
import com.brewledger.app.ui.theme.SoftCream
import com.brewledger.app.ui.theme.WarmAmber
import com.brewledger.app.ui.theme.WarningCoral
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CoffeeDetailScreen(
    onBack: () -> Unit,
    onBrewRecipe: (Long, Long) -> Unit,
    onNewBrew: (Long) -> Unit,
    viewModel: CoffeeDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentTheme = LocalBrewThemeMode.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddRecipeDialog by remember { mutableStateOf(false) }
    var editingRecipe by remember { mutableStateOf<BrewRecipe?>(null) }
    var showAdjustStockDialog by remember { mutableStateOf(false) }
    var showHistoryFilters by remember { mutableStateOf(false) }
    var compareIds by remember { mutableStateOf<List<Long>>(emptyList()) }

    DailyWallpaperBackground(scrimAlpha = 0.34f) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(state.coffee?.name ?: "Coffee Details", maxLines = 1) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { showAddRecipeDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add Recipe", tint = WarmAmber)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = SoftCream,
                        navigationIconContentColor = SoftCream
                    )
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { onNewBrew(viewModel.coffeeId) },
                    containerColor = CopperAccent,
                    contentColor = Color(0xFF1A110A),
                    icon = { Icon(Icons.Rounded.LocalCafe, contentDescription = null) },
                    text = { Text("Log Brew", fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                state.coffee?.let { bean ->
                    item {
                        val daysOffRoast = bean.daysOffRoast()
                        val restLeft = bean.restDaysRemaining()
                        val isResting = bean.isResting()
                        val refDose = state.recipes.firstOrNull { it.isDefault }?.doseGrams
                            ?: state.filteredLogs.firstOrNull()?.doseGrams

                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = bean.roaster.uppercase(Locale.getDefault()),
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmAmber
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val metaLine = listOfNotNull(
                                bean.coffeeType.takeIf { it.isNotBlank() },
                                bean.origin.takeIf { it.isNotBlank() },
                                bean.estateOrLot.takeIf { it.isNotBlank() },
                                bean.varietal.takeIf { it.isNotBlank() },
                                bean.altitudeMasl.takeIf { it > 0 }?.let { "${it}m" }
                            ).joinToString(" · ")
                            Text(text = metaLine, style = MaterialTheme.typography.titleMedium, color = SoftCream)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${bean.process} · ${bean.roastLevel} · Roasted ${bean.roastDate} (${daysOffRoast}d ago)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSand
                            )

                            // Resting countdown & Inventory meter
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = if (isResting) WarmAmber else PositiveSage,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isResting) {
                                            "Resting: ${restLeft}d remaining (Est. ${bean.estimatedRestDays}d)"
                                        } else {
                                            "Rested & Ready (${daysOffRoast}d / ${bean.estimatedRestDays}d)"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isResting) WarmAmber else PositiveSage
                                    )
                                }
                                TextButton(onClick = { showAdjustStockDialog = true }) {
                                    Text("Adjust Stock")
                                }
                            }
                            if (isResting) {
                                Text(
                                    text = "Early taste-test brews are allowed — expect extra CO₂ bloom.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSand
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Inventory: ${bean.remainingGrams.roundToInt()}g / ${bean.bagWeightGrams.roundToInt()}g",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (bean.remainingGrams <= 0.1f) WarningCoral else SoftCream
                                )
                                val ppg = if (bean.bagPriceInr > 0f && bean.bagWeightGrams > 0f) {
                                    bean.bagPriceInr / bean.bagWeightGrams
                                } else 0f
                                val rightLabel = when {
                                    refDose != null && refDose > 0f -> {
                                        val cupsLeft = (bean.remainingGrams / refDose).toInt()
                                        val costStr = if (ppg > 0f) " · ₹${(ppg * refDose).roundToInt()}/cup" else ""
                                        "~$cupsLeft brews (${refDose}g)$costStr"
                                    }
                                    ppg > 0f -> String.format(Locale.ROOT, "₹%.1f/g · Set default recipe for /cup", ppg)
                                    else -> "Set default recipe for cups left"
                                }
                                Text(
                                    text = rightLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedSand
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { bean.inventoryFraction() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = if (bean.remainingGrams <= 0.1f) WarningCoral else PositiveSage,
                                trackColor = Color.White.copy(alpha = 0.10f)
                            )

                            if (bean.bagTastingNotes.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    bean.bagTastingNotes.forEach { note ->
                                        AssistChip(
                                            onClick = {},
                                            label = { Text(note, style = MaterialTheme.typography.labelMedium) },
                                            colors = AssistChipDefaults.assistChipColors(
                                                containerColor = Color.White.copy(alpha = 0.06f),
                                                labelColor = SoftCream
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Black.copy(alpha = 0.35f),
                        contentColor = WarmAmber
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Recipes (${state.recipes.size})") }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Brew History (${state.allLogsCount})") }
                        )
                    }
                }

                if (selectedTab == 0) {
                    if (state.recipes.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text("No recipes saved yet", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Create a dedicated recipe for this coffee or save one automatically from a dial-in suggestion.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSand
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(onClick = { showAddRecipeDialog = true }) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Create Recipe")
                                }
                            }
                        }
                    } else {
                        items(state.recipes, key = { it.id }) { recipe ->
                            RecipeCard(
                                recipe = recipe,
                                onBrewThis = { onBrewRecipe(viewModel.coffeeId, recipe.id) },
                                onSetDefault = { viewModel.setDefaultRecipe(recipe) },
                                onEdit = { editingRecipe = recipe },
                                onDelete = { viewModel.deleteRecipe(recipe) }
                            )
                        }
                    }
                } else {
                    // Per-coffee Brew History filter bar
                    item {
                        val fc = state.filterCriteria
                        val count = fc.activeFilterCount()
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.FilterList, contentDescription = null, tint = WarmAmber, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (count > 0) "Filters ($count active · ${state.filteredLogs.size} shown)" else "Filter This Coffee's Brews",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SoftCream
                                    )
                                }
                                Row {
                                    if (count > 0) {
                                        TextButton(onClick = viewModel::clearHistoryFilters) { Text("Clear") }
                                    }
                                    IconButton(onClick = { showHistoryFilters = !showHistoryFilters }) {
                                        Icon(
                                            imageVector = if (showHistoryFilters) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = "Toggle filters",
                                            tint = MutedSand
                                        )
                                    }
                                }
                            }
                            AnimatedVisibility(visible = showHistoryFilters) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Sort", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        BrewSortOrder.entries.forEach { s ->
                                            FilterChip(selected = fc.sortOrder == s, onClick = { viewModel.setSortOrder(s) }, label = { Text(s.label) })
                                        }
                                    }
                                    Text("Water Temp", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TempRange.entries.forEach { tr ->
                                            FilterChip(selected = fc.tempRange == tr, onClick = { viewModel.setTempRangeFilter(tr) }, label = { Text(tr.label) })
                                        }
                                    }
                                    Text("Brewer", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("V60", "Origami", "AeroPress", "Switch", "Kalita").forEach { b ->
                                            FilterChip(selected = fc.brewer == b, onClick = { viewModel.toggleBrewerFilter(b) }, label = { Text(b) })
                                        }
                                    }
                                    if (state.availableGrinders.isNotEmpty()) {
                                        Text("Grinder", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            state.availableGrinders.forEach { g ->
                                                FilterChip(selected = fc.grinderName == g, onClick = { viewModel.toggleGrinderFilter(g) }, label = { Text(g) })
                                            }
                                        }
                                    }
                                    Text("Agitation & Taste", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        AgitationLevel.entries.forEach { a ->
                                            FilterChip(selected = fc.agitationLevel == a, onClick = { viewModel.toggleAgitationFilter(a) }, label = { Text(a.label) })
                                        }
                                        listOf("Balanced", "Juicy", "Watery", "Sour", "Bitter", "Muddy").forEach { t ->
                                            FilterChip(selected = fc.defectTag == t, onClick = { viewModel.toggleDefectTagFilter(t) }, label = { Text(t) })
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (state.coffee != null && state.filteredLogs.size >= 2) {
                        item {
                            RoastCurveChart(
                                roastDate = state.coffee!!.roastDate,
                                logs = state.filteredLogs
                            )
                        }
                    }

                    if (compareIds.size == 2) {
                        val brewA = state.filteredLogs.find { it.id == compareIds[0] }
                        val brewB = state.filteredLogs.find { it.id == compareIds[1] }
                        if (brewA != null && brewB != null) {
                            item {
                                val fmt = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
                                BrewCompareCard(
                                    labelA = brewA.timestamp.format(fmt),
                                    brewA = brewA,
                                    labelB = brewB.timestamp.format(fmt),
                                    brewB = brewB,
                                    onClear = { compareIds = emptyList() }
                                )
                            }
                        }
                    }

                    if (state.filteredLogs.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text("No matching brews", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Log a brew or clear active filters to see your history.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSand
                                )
                            }
                        }
                    } else {
                        items(state.filteredLogs, key = { it.id }) { log ->
                            val isSelectedForCompare = log.id in compareIds
                            BrewHistoryCard(
                                log = log,
                                isSelectedForCompare = isSelectedForCompare,
                                onToggleCompare = {
                                    compareIds = when {
                                        log.id in compareIds -> compareIds - log.id
                                        compareIds.size < 2 -> compareIds + log.id
                                        else -> listOf(compareIds.last(), log.id)
                                    }
                                },
                                onShare = {
                                    val b = state.coffee
                                    val usedRecipeName = log.recipeId?.let { rid ->
                                        state.recipes.find { it.id == rid }?.recipeName
                                    }
                                    BrewCardSharer.shareBrewCard(
                                        context = context,
                                        themeMode = currentTheme,
                                        coffeeName = b?.name ?: "Specialty Coffee",
                                        roaster = b?.roaster ?: "",
                                        originMeta = listOfNotNull(b?.coffeeType, b?.origin, b?.process, b?.roastLevel).joinToString(" · "),
                                        log = log,
                                        recipeName = usedRecipeName
                                    )
                                },
                                onDelete = { viewModel.deleteLog(log) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddRecipeDialog || editingRecipe != null) {
        val target = editingRecipe
        RecipeBuilderDialog(
            title = if (target != null) "Edit Recipe" else "New Recipe for ${state.coffee?.name ?: "Coffee"}",
            initialRecipe = target,
            onDismiss = {
                showAddRecipeDialog = false
                editingRecipe = null
            },
            onSave = { name, brewer, dose, water, temp, grinder, clicks, steps, makeDefault ->
                viewModel.saveRecipe(
                    existingId = target?.id ?: 0L,
                    existingCoffeeId = if (target != null) target.coffeeId else viewModel.coffeeId,
                    recipeName = name,
                    brewer = brewer,
                    doseGrams = dose,
                    waterGrams = water,
                    waterTempC = temp,
                    grinderName = grinder,
                    grindClicks = clicks,
                    pourSchedule = steps,
                    makeDefault = makeDefault
                )
                showAddRecipeDialog = false
                editingRecipe = null
            }
        )
    }

    if (showAdjustStockDialog && state.coffee != null) {
        var stockText by remember { mutableStateOf(state.coffee!!.remainingGrams.roundToInt().toString()) }
        AlertDialog(
            onDismissRequest = { showAdjustStockDialog = false },
            title = { Text("Adjust Remaining Inventory") },
            text = {
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it },
                    label = { Text("Remaining Coffee (grams)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    stockText.toFloatOrNull()?.let { viewModel.updateRemainingGrams(it) }
                    showAdjustStockDialog = false
                }) {
                    Text("Update")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdjustStockDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun RecipeCard(
    recipe: BrewRecipe,
    onBrewThis: () -> Unit,
    onSetDefault: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(recipe.recipeName, style = MaterialTheme.typography.titleMedium, color = SoftCream)
                    if (recipe.isDefault) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("DEFAULT", style = MaterialTheme.typography.labelMedium, color = PositiveSage)
                    } else if (recipe.coffeeId == null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("GLOBAL", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                    }
                }
                Text(
                    text = "${recipe.brewer} · ${recipe.grinderName.ifBlank { "Grinder" }} (${recipe.grindClicks}c) · ${recipe.pourSchedule.size} pours",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSand
                )
            }
            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit recipe", tint = WarmAmber, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete recipe", tint = MutedSand, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "${recipe.doseGrams}g : ${recipe.waterGrams.roundToInt()}g (${formatRatio(recipe.doseGrams, recipe.waterGrams)}) · ${recipe.waterTempC.roundToInt()}°C",
            style = MaterialTheme.typography.bodyLarge,
            color = WarmAmber
        )

        if (recipe.pourSchedule.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            PourOverCurveChart(
                steps = recipe.pourSchedule,
                elapsedMs = 0L,
                fallbackWaterGrams = recipe.waterGrams,
                chartHeight = 110.dp,
                interactive = false
            )
            Spacer(modifier = Modifier.height(6.dp))
            recipe.pourSchedule.forEach { step ->
                val noteSuffix = if (step.note.isNotBlank()) " · ${step.note}" else ""
                Text(
                    text = "${formatDurationMmSs(step.targetTimeSec)} · ${step.pourRateMlPerSec} ml/s · DD ${step.targetDrawdownSec}s → ${step.targetWeightGrams.roundToInt()}g · ${step.pourType.label}$noteSuffix",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSand
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (!recipe.isDefault) {
                OutlinedButton(onClick = onSetDefault, modifier = Modifier.weight(1f)) {
                    Text("Set Default")
                }
            }
            Button(onClick = onBrewThis, modifier = Modifier.weight(1f)) {
                Text("Brew This")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrewHistoryCard(
    log: BrewLog,
    isSelectedForCompare: Boolean,
    onToggleCompare: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val dateStr = remember(log.timestamp) {
        log.timestamp.format(DateTimeFormatter.ofPattern("d MMM · HH:mm", Locale.getDefault()))
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = { expanded = !expanded }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$dateStr · ${log.brewer}", style = MaterialTheme.typography.labelMedium, color = MutedSand)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = CopperAccent, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text(String.format(Locale.ROOT, "%.1f", log.overallRating), style = MaterialTheme.typography.titleMedium, color = SoftCream)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MutedSand
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${log.grindClicks} clicks | ${log.waterTempC.roundToInt()}°C | ${formatDurationMmSs(log.totalDrawdownSec)} | ${formatRatio(log.doseGrams, log.waterGrams)}",
            style = MaterialTheme.typography.titleMedium,
            color = WarmAmber
        )

        if (log.defectTags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                log.defectTags.forEach { tag ->
                    AssistChip(
                        onClick = { expanded = !expanded },
                        label = { Text(tag, style = MaterialTheme.typography.labelMedium) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color.White.copy(alpha = 0.06f),
                            labelColor = SoftCream
                        )
                    )
                }
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Dose ${log.doseGrams}g · Water ${log.waterGrams.roundToInt()}g · Bloom ${log.bloomTimeSec}s · ${log.pourCount} pours · ${log.agitationLevel.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSand
                )
                Text(
                    text = "Grinder: ${log.grinderName.ifBlank { "—" }} · Water: ${log.waterType} · Filter: ${log.filterPaper}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSand
                )
                Text(
                    text = "Sweet ${log.sweetness} · Acid ${log.acidity} · Bitter ${log.bitterness} · Body ${log.body} · Clarity ${log.clarity} · Astring ${log.astringency}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftCream
                )
                if (log.notes.isNotBlank()) {
                    Text("Tasting Notes", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                    Text(log.notes, style = MaterialTheme.typography.bodyMedium, color = SoftCream)
                }
                if (log.suggestedNextAdjustment.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CopperAccent, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Dial-In Advice", style = MaterialTheme.typography.labelMedium, color = CopperAccent)
                    }
                    Text(log.suggestedNextAdjustment, style = MaterialTheme.typography.bodyMedium, color = MutedSand)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    FilterChip(
                        selected = isSelectedForCompare,
                        onClick = onToggleCompare,
                        label = { Text(if (isSelectedForCompare) "Selected for Compare" else "Compare A/B") }
                    )
                    Row {
                        TextButton(onClick = onShare) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share")
                        }
                        TextButton(onClick = onDelete) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}

