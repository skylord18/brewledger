package com.brewledger.app.ui.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.ui.components.DailyWallpaperBackground
import com.brewledger.app.ui.components.GlassCard
import com.brewledger.app.ui.components.PourOverCurveChart
import com.brewledger.app.ui.components.RecipeBuilderDialog
import com.brewledger.app.ui.components.formatDurationMmSs
import com.brewledger.app.ui.components.formatRatio
import com.brewledger.app.ui.theme.CopperAccent
import com.brewledger.app.ui.theme.MutedSand
import com.brewledger.app.ui.theme.PositiveSage
import com.brewledger.app.ui.theme.SoftCream
import com.brewledger.app.ui.theme.WarmAmber
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesLibraryScreen(
    onBack: () -> Unit,
    onBrewWithCoffee: (Long, Long) -> Unit,
    viewModel: RecipesLibraryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingRecipe by remember { mutableStateOf<BrewRecipe?>(null) }
    var pendingRecipeForCoffeePick by remember { mutableStateOf<BrewRecipe?>(null) }

    DailyWallpaperBackground(scrimAlpha = 0.34f) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Pour-Over Recipes") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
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
                    onClick = { showCreateDialog = true },
                    containerColor = CopperAccent,
                    contentColor = Color(0xFF1A110A),
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("New Recipe", fontWeight = FontWeight.SemiBold) },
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
                if (state.globalRecipes.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Build your reusable recipe library", style = MaterialTheme.typography.titleLarge, color = SoftCream)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Define 2–10 pours with custom wait intervals, pour types (Center, Circle, Spiral), and agitation levels. Set one as your default to test across different coffees.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSand
                            )
                        }
                    }
                } else {
                    items(state.globalRecipes, key = { it.id }) { recipe ->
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
                                        }
                                    }
                                    Text(
                                        text = "${recipe.brewer} · ${recipe.grinderName.ifBlank { "Grinder" }} (${recipe.grindClicks}c) · ${recipe.pourSchedule.size} pours",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSand
                                    )
                                }
                                Row {
                                    if (!recipe.isDefault) {
                                        IconButton(onClick = { viewModel.setAsDefault(recipe.id) }) {
                                            Icon(Icons.Rounded.Star, contentDescription = "Set Default", tint = MutedSand, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    IconButton(onClick = { editingRecipe = recipe }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Recipe", tint = WarmAmber, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { viewModel.deleteRecipe(recipe) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = MutedSand, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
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
                                    Text(
                                        text = "${formatDurationMmSs(step.targetTimeSec)} · ${step.pourRateMlPerSec} ml/s · DD ${step.targetDrawdownSec}s → ${step.targetWeightGrams.roundToInt()}g · ${step.pourType.label}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSand
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                if (!recipe.isDefault) {
                                    OutlinedButton(
                                        onClick = { viewModel.setAsDefault(recipe.id) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Set Default")
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (state.activeCoffees.size == 1) {
                                            onBrewWithCoffee(state.activeCoffees.first().id, recipe.id)
                                        } else {
                                            pendingRecipeForCoffeePick = recipe
                                        }
                                    },
                                    enabled = state.activeCoffees.isNotEmpty(),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Brew With Coffee")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog || editingRecipe != null) {
        val target = editingRecipe
        RecipeBuilderDialog(
            title = if (target != null) "Edit Recipe" else "New Reusable Recipe",
            initialRecipe = target,
            onDismiss = {
                showCreateDialog = false
                editingRecipe = null
            },
            onSave = { name, brewer, dose, water, temp, grinder, clicks, steps, makeDefault ->
                viewModel.saveGlobalRecipe(
                    existingId = target?.id ?: 0L,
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
                showCreateDialog = false
                editingRecipe = null
            }
        )
    }

    pendingRecipeForCoffeePick?.let { chosenRecipe ->
        AlertDialog(
            onDismissRequest = { pendingRecipeForCoffeePick = null },
            title = { Text("Pick Coffee for ${chosenRecipe.recipeName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.activeCoffees.forEach { coffee ->
                        OutlinedButton(
                            onClick = {
                                pendingRecipeForCoffeePick = null
                                onBrewWithCoffee(coffee.id, chosenRecipe.id)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${coffee.name} · ${coffee.roaster}")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pendingRecipeForCoffeePick = null }) { Text("Cancel") }
            }
        )
    }
}
