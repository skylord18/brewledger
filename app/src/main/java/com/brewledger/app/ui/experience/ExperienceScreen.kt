package com.brewledger.app.ui.experience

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Share
import androidx.compose.ui.platform.LocalContext
import com.brewledger.app.ui.components.BrewCardSharer
import com.brewledger.app.ui.theme.LocalBrewThemeMode
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExperienceScreen(
    onBack: () -> Unit,
    onFinished: (Long) -> Unit,
    viewModel: ExperienceViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentTheme = LocalBrewThemeMode.current
    val positiveTags = listOf("Balanced", "Juicy", "Sweet", "Syrupy", "Clean", "Fruity", "Floral", "Silky", "Bright", "Complex", "Lingering")
    val defectTags = listOf("Watery", "Hollow", "Sour", "Bitter", "Astringent", "Muted", "Muddy")
    val notePrompts = listOf("Aroma", "Hot → Warm → Cool", "Aftertaste", "Brew Anomalies")

    DailyWallpaperBackground(scrimAlpha = 0.38f) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Tasting & Notes") },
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
            ) {
                if (state.recommendation == null) {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        borderColor = CopperAccent.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Live Rating", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                            Text(
                                text = String.format(Locale.ROOT, "★ %.1f / 5.0", state.overallRating),
                                style = MaterialTheme.typography.titleLarge,
                                color = CopperAccent
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.ratingHint,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (state.isAutoRatingEnabled) PositiveSage else MutedSand,
                                modifier = Modifier.weight(1f)
                            )
                            if (!state.isAutoRatingEnabled) {
                                AssistChip(
                                    onClick = viewModel::reEnableAutoRating,
                                    label = { Text("Re-sync Auto") }
                                )
                            }
                        }
                        Slider(
                            value = state.overallRating,
                            onValueChange = { raw ->
                                val snapped = (raw * 10f).roundToInt() / 10f
                                viewModel.setRatingManual(snapped)
                            },
                            valueRange = 1.0f..5.0f
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                if (state.recommendation != null) {
                    val rec = state.recommendation!!
                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = CopperAccent.copy(alpha = 0.55f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CopperAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Next Brew Suggestion", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(rec.headline, style = MaterialTheme.typography.headlineMedium, color = SoftCream)
                            Spacer(modifier = Modifier.height(6.dp))
                            state.draft?.let { draft ->
                                Text(
                                    text = "Deducted ${draft.doseGrams}g from inventory.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PositiveSage
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            rec.actions.forEach { action ->
                                Text(
                                    text = "• $action",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = SoftCream,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Why: ${rec.explanation}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSand
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.saveAdjustedRecipe() },
                                enabled = !state.recipeSavedFromSuggestion,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = if (state.recipeSavedFromSuggestion) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (state.recipeSavedFromSuggestion) {
                                        "Saved to Recipes"
                                    } else if (rec.shouldLockInRecipe) {
                                        "Lock In as Default Recipe"
                                    } else {
                                        "Save as New Recipe"
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            state.savedLog?.let { saved ->
                                OutlinedButton(
                                    onClick = {
                                        BrewCardSharer.shareBrewCard(
                                            context = context,
                                            themeMode = currentTheme,
                                            coffeeName = state.draft?.coffeeName?.ifBlank { "Specialty Coffee" } ?: "Specialty Coffee",
                                            roaster = "BrewLedger",
                                            originMeta = "${saved.brewer} · ${saved.waterType}",
                                            log = saved
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Share Brew Card")
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            OutlinedButton(
                                onClick = { onFinished(state.draft?.coffeeId ?: 0L) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Done · View Coffee History")
                            }
                        }
                    }
                } else {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Taste Profile (1–5)", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                            Spacer(modifier = Modifier.height(8.dp))
                            TasteSliderRow("Sweetness", state.sweetness, viewModel::setSweetness)
                            TasteSliderRow("Acidity", state.acidity, viewModel::setAcidity)
                            TasteSliderRow("Bitterness", state.bitterness, viewModel::setBitterness)
                            TasteSliderRow("Body", state.body, viewModel::setBody)
                            TasteSliderRow("Clarity", state.clarity, viewModel::setClarity)
                            TasteSliderRow("Astringency", state.astringency, viewModel::setAstringency)
                        }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Quick Descriptors", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Positive Notes", style = MaterialTheme.typography.labelMedium, color = PositiveSage)
                            Spacer(modifier = Modifier.height(4.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                positiveTags.forEach { tag ->
                                    FilterChip(
                                        selected = tag in state.selectedTags,
                                        onClick = { viewModel.toggleTag(tag) },
                                        label = { Text(tag) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Defects / Issues", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                            Spacer(modifier = Modifier.height(4.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                defectTags.forEach { tag ->
                                    FilterChip(
                                        selected = tag in state.selectedTags,
                                        onClick = { viewModel.toggleTag(tag) },
                                        label = { Text(tag) }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Detailed Tasting Notes", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                notePrompts.forEach { prompt ->
                                    AssistChip(
                                        onClick = { viewModel.appendNotePrompt(prompt) },
                                        label = { Text("+ $prompt", style = MaterialTheme.typography.labelMedium) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = state.notes,
                                onValueChange = viewModel::setNotes,
                                placeholder = {
                                    Text("Log aroma, hot vs. warm vs. cool evolution, finish, or drawdown anomalies...")
                                },
                                minLines = 5,
                                maxLines = 12,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    item {
                        Button(
                            onClick = { viewModel.saveBrewAndGenerateAdvice() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text("Save Brew & Get Dial-In Advice", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun TasteSliderRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MutedSand)
            Text(
                text = "$value / 5",
                style = MaterialTheme.typography.labelMedium,
                color = if (label == "Sweetness" || label == "Clarity") PositiveSage else WarmAmber
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt().coerceIn(1, 5)) },
            valueRange = 1f..5f,
            steps = 3
        )
    }
}
