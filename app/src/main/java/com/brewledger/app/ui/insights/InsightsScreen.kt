package com.brewledger.app.ui.insights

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brewledger.app.ui.components.DailyWallpaperBackground
import com.brewledger.app.ui.components.GlassCard
import com.brewledger.app.ui.theme.CopperAccent
import com.brewledger.app.ui.theme.MutedSand
import com.brewledger.app.ui.theme.PositiveSage
import com.brewledger.app.ui.theme.SoftCream
import com.brewledger.app.ui.theme.WarmAmber
import com.brewledger.app.ui.theme.WarningCoral
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    onBack: () -> Unit,
    viewModel: InsightsViewModel = hiltViewModel()
) {
    val summary by viewModel.uiState.collectAsStateWithLifecycle()

    DailyWallpaperBackground(scrimAlpha = 0.36f) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Recipe × Coffee Insights") },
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
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (summary.totalBrews == 0) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("No insights yet", style = MaterialTheme.typography.titleLarge, color = SoftCream)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Log a few brews across different coffees and recipes to unlock your Best Recipe Leaderboard and Grinder Sweet-Spot click ranges.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSand
                            )
                        }
                    }
                } else {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("OVERVIEW", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${summary.totalBrews} total brews · Avg ★${String.format(Locale.ROOT, "%.2f", summary.overallAvgRating)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = SoftCream
                            )
                        }
                    }

                    item {
                        val caffFraction = (summary.todayCaffeineMg / 400f).coerceIn(0f, 1f)
                        val caffColor = when {
                            summary.todayCaffeineMg > 400 -> WarningCoral
                            summary.todayCaffeineMg >= 280 -> WarmAmber
                            else -> PositiveSage
                        }
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("TODAY'S CAFFEINE", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                                Text(
                                    text = "${summary.todayBrewCount} cups today",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MutedSand
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "~${summary.todayCaffeineMg} mg / 400 mg daily guide",
                                style = MaterialTheme.typography.titleMedium,
                                color = SoftCream
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { caffFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = caffColor,
                                trackColor = Color.Gray.copy(alpha = 0.22f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "7-day active avg: ~${summary.last7DaysAvgCaffeineMg} mg/day (adjusted for Arabica vs Robusta)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedSand
                            )
                        }
                    }

                    if (summary.bestByProcess.isNotEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Best Recipe by Process", style = MaterialTheme.typography.titleMedium, color = WarmAmber)
                                Spacer(modifier = Modifier.height(8.dp))
                                summary.bestByProcess.forEach { entry ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(entry.process, style = MaterialTheme.typography.titleMedium, color = SoftCream)
                                            Text("${entry.recipeLabel} (${entry.brewCount} brews)", style = MaterialTheme.typography.bodyMedium, color = MutedSand)
                                        }
                                        Text(
                                            text = "★ ${String.format(Locale.ROOT, "%.1f", entry.avgRating)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PositiveSage
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (summary.grinderSweetSpots.isNotEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Grinder Sweet Spots (≥ 4.5★)", style = MaterialTheme.typography.titleMedium, color = WarmAmber)
                                Spacer(modifier = Modifier.height(8.dp))
                                summary.grinderSweetSpots.forEach { spot ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(spot.grinderName, style = MaterialTheme.typography.titleMedium, color = SoftCream)
                                            Text("${spot.highRatedCount} top brews · avg ★${String.format(Locale.ROOT, "%.1f", spot.avgRating)}", style = MaterialTheme.typography.bodyMedium, color = MutedSand)
                                        }
                                        Text(
                                            text = if (spot.minClicks == spot.maxClicks) "${spot.minClicks}c" else "${spot.minClicks}–${spot.maxClicks}c",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CopperAccent
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (summary.topCoffees.isNotEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Top Coffees Leaderboard", style = MaterialTheme.typography.titleMedium, color = WarmAmber)
                                Spacer(modifier = Modifier.height(8.dp))
                                summary.topCoffees.forEachIndexed { idx, entry ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${idx + 1}. ${entry.coffeeName}", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                                            Text("${entry.roaster} · ${entry.process} · ${entry.brewCount} brews", style = MaterialTheme.typography.bodyMedium, color = MutedSand)
                                        }
                                        Text(
                                            text = "★ ${String.format(Locale.ROOT, "%.1f", entry.avgRating)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CopperAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
