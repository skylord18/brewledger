package com.brewledger.app.ui.logger

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.brewledger.app.data.local.entity.AgitationLevel
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import com.brewledger.app.ui.components.BrewCuePlayer
import com.brewledger.app.ui.components.DailyWallpaperBackground
import com.brewledger.app.domain.PourCurveCalculator
import com.brewledger.app.ui.components.GlassCard
import com.brewledger.app.ui.components.GooseneckKettleIcon
import com.brewledger.app.ui.components.PourOverCurveChart
import com.brewledger.app.ui.components.ThermometerMiniIcon
import com.brewledger.app.ui.components.formatDurationMmSs
import com.brewledger.app.ui.components.formatRatio
import com.brewledger.app.ui.theme.CopperAccent
import com.brewledger.app.ui.theme.MutedSand
import com.brewledger.app.ui.theme.PositiveSage
import com.brewledger.app.ui.theme.SoftCream
import com.brewledger.app.ui.theme.WarmAmber
import com.brewledger.app.ui.theme.WarningCoral
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BrewLoggerScreen(
    onBack: () -> Unit,
    onProceedToExperience: () -> Unit,
    viewModel: BrewLoggerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    val cuePlayer = remember(context) { BrewCuePlayer(context) }

    // Keep screen awake while pouring so hands stay free for the kettle
    DisposableEffect(state.timerRunning) {
        view.keepScreenOn = state.timerRunning
        onDispose { view.keepScreenOn = false }
    }

    val wholeElapsedSec = (state.elapsedMs / 1000L).toInt()
    LaunchedEffect(wholeElapsedSec, state.timerRunning, state.audioHapticCuesEnabled) {
        if (state.timerRunning && state.audioHapticCuesEnabled && wholeElapsedSec > 0) {
            val preCueHit = state.pourSchedule.any { it.targetTimeSec > 3 && wholeElapsedSec == it.targetTimeSec - 3 }
            val startCueHit = state.pourSchedule.any { it.targetTimeSec > 0 && wholeElapsedSec == it.targetTimeSec }
            when {
                startCueHit -> cuePlayer.playPourStartCue()
                preCueHit -> cuePlayer.playPrePourCue()
            }
        }
    }

    val brewers = listOf("V60", "Origami", "AeroPress", "Switch", "Kalita")
    val waterTypes = listOf("Filtered", "Mineral / Third Wave", "RO + Remineralized", "Soft Tap", "Hard Tap")
    val filterPapers = listOf("V60 White", "V60 Unbleached", "Abaca / Cafec", "Sibarist", "AeroPress Paper", "Metal")
    val techniques = listOf("Slow-fed", "Paper sifted", "Swirled", "Center pour", "No swirl", "Pulse pour")

    val currentStepIndex = state.pourSchedule.indexOfLast { wholeElapsedSec >= it.targetTimeSec }
    val doseVal = state.doseText.toFloatOrNull() ?: 0f
    val projectedRemaining = (state.remainingGrams - doseVal).coerceAtLeast(0f)

    DailyWallpaperBackground(scrimAlpha = 0.36f) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Brew Logger", style = MaterialTheme.typography.titleLarge)
                            if (state.coffeeName.isNotBlank()) {
                                Text(state.coffeeName, style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                            }
                        }
                    },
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Early taste-test resting warning + live inventory preview
                if (state.restDaysRemaining > 0 || state.remainingGrams > 0f) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (state.restDaysRemaining > 0) WarmAmber.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.10f)
                        ) {
                            if (state.restDaysRemaining > 0) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = WarmAmber, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Still resting (${state.restDaysRemaining}d left) — early taste-test brew",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmAmber
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            val cupCost = if (state.bagPriceInr > 0f && state.bagWeightGrams > 0f) {
                                ((state.bagPriceInr / state.bagWeightGrams) * doseVal).roundToInt()
                            } else 0
                            val costSuffix = if (cupCost > 0) " · ~₹$cupCost/cup" else ""
                            Text(
                                text = "Inventory: ${state.remainingGrams.roundToInt()}g → ${projectedRemaining.roundToInt()}g$costSuffix",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (projectedRemaining <= 0.1f) WarningCoral else MutedSand
                            )
                        }
                }

                // Built-in Pour-Over Timer Card
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GooseneckKettleIcon(size = 22.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Pour-Over Timer", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                            }
                            FilterChip(
                                selected = state.audioHapticCuesEnabled,
                                onClick = viewModel::toggleAudioHapticCues,
                                label = { Text(if (state.audioHapticCuesEnabled) "3s Cue ON" else "Cue OFF") }
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val targetTotalSec = state.pourSchedule.sumOf { it.durationSec }.coerceAtLeast(1)
                            val actualSec = state.drawdownSecText.toIntOrNull() ?: 0
                            Column {
                                Text(
                                    text = formatDurationMmSs(wholeElapsedSec),
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SoftCream
                                )
                                val delta = actualSec - targetTotalSec
                                val deltaLabel = if (!state.timerRunning && state.elapsedMs > 0L) {
                                    val sign = if (delta >= 0) "+" else ""
                                    "Target ${formatDurationMmSs(targetTotalSec)} · Actual ${formatDurationMmSs(actualSec)} (${sign}${delta}s)"
                                } else {
                                    "Target drawdown: ${formatDurationMmSs(targetTotalSec)}"
                                }
                                Text(
                                    text = deltaLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmAmber
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { viewModel.toggleTimer() }) {
                                    Icon(
                                        imageVector = if (state.timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (state.timerRunning) "Stop" else "Start")
                                }
                                OutlinedButton(onClick = { viewModel.resetTimer() }) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset")
                                }
                            }
                        }

                        if (state.pourSchedule.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            val liveCurve = PourCurveCalculator.evaluateAtMillis(
                                steps = state.pourSchedule,
                                elapsedMs = state.elapsedMs,
                                fallbackWaterGrams = state.waterText.toFloatOrNull() ?: 290f
                            )
                            val activeStep = state.pourSchedule.getOrNull(liveCurve.activeStepIndex)
                            if (activeStep != null) {
                                val phaseBanner = if (liveCurve.isPouringNow) {
                                    "POURING · Phase ${activeStep.stepNumber} at ${activeStep.pourRateMlPerSec} ml/s (${activeStep.pourType.label}) → ${activeStep.targetWeightGrams.roundToInt()}g"
                                } else {
                                    "DRAWDOWN & WAIT · Phase ${activeStep.stepNumber} (Target DD ${activeStep.targetDrawdownSec}s · ${String.format(java.util.Locale.ROOT, "%.1f", liveCurve.waterGrams)}g)"
                                }
                                Text(
                                    text = phaseBanner,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (liveCurve.isPouringNow) PositiveSage else WarmAmber
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            PourOverCurveChart(
                                steps = state.pourSchedule,
                                elapsedMs = state.elapsedMs,
                                fallbackWaterGrams = state.waterText.toFloatOrNull() ?: 290f,
                                chartHeight = 180.dp,
                                interactive = true,
                                onScrubToMs = viewModel::scrubTimerToMs
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            state.pourSchedule.forEachIndexed { idx, step ->
                                val isActive = state.timerRunning && idx == currentStepIndex
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val stepNote = if (step.note.isNotBlank()) " · ${step.note}" else ""
                                    Text(
                                        text = "${formatDurationMmSs(step.targetTimeSec)} · ${step.pourRateMlPerSec}ml/s · DD ${step.targetDrawdownSec}s · ${step.pourType.label} · ${step.agitation.label}$stepNote",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isActive) PositiveSage else MutedSand,
                                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${step.targetWeightGrams.roundToInt()}g",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isActive) PositiveSage else WarmAmber,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                // Core Brew Parameters Card
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Brew Parameters", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            brewers.forEach { b ->
                                FilterChip(
                                    selected = state.brewer == b,
                                    onClick = { viewModel.updateBrewer(b) },
                                    label = { Text(b) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = state.doseText,
                                onValueChange = viewModel::updateDose,
                                label = { Text("Dose (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = state.waterText,
                                onValueChange = viewModel::updateWater,
                                label = { Text("Water (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val ratioStr = formatRatio(
                            state.doseText.toFloatOrNull() ?: 0f,
                            state.waterText.toFloatOrNull() ?: 0f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Ratio: $ratioStr", style = MaterialTheme.typography.labelMedium, color = WarmAmber)
                            TextButton(onClick = viewModel::scaleRecipeToCurrentDose) {
                                Text("Scale Recipe to Dose")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = state.tempText,
                                onValueChange = viewModel::updateTemp,
                                label = { Text("Temp (°C)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = state.clicksText,
                                onValueChange = viewModel::updateClicks,
                                label = { Text("Grind Clicks") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = state.grinderName,
                                onValueChange = viewModel::updateGrinder,
                                label = { Text("Grinder Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1.4f)
                            )
                            OutlinedTextField(
                                value = state.pourCountText,
                                onValueChange = viewModel::updatePourCount,
                                label = { Text("Pours") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.6f)
                            )
                        }
                        if (state.savedGrinders.isNotEmpty() || state.grinderName.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                state.savedGrinders.forEach { g ->
                                    FilterChip(
                                        selected = state.grinderName.equals(g.name, ignoreCase = true),
                                        onClick = { viewModel.selectGrinderProfile(g) },
                                        label = { Text("${g.name} (${g.defaultClicks}c)") }
                                    )
                                }
                                if (state.grinderName.isNotBlank() && state.savedGrinders.none { it.name.equals(state.grinderName.trim(), ignoreCase = true) }) {
                                    TextButton(onClick = viewModel::saveCurrentGrinderProfile) {
                                        Text("+ Save Grinder")
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = state.bloomSecText,
                                onValueChange = viewModel::updateBloomSec,
                                label = { Text("Bloom (sec)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = state.drawdownSecText,
                                onValueChange = viewModel::updateDrawdownSec,
                                label = { Text("Drawdown (sec)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                // Water, Filter Paper, Agitation & Technique Tags
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Water Chemistry", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            waterTypes.forEach { w ->
                                FilterChip(selected = state.waterType == w, onClick = { viewModel.updateWaterType(w) }, label = { Text(w) })
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Filter Paper", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            filterPapers.forEach { fp ->
                                FilterChip(selected = state.filterPaper == fp, onClick = { viewModel.updateFilterPaper(fp) }, label = { Text(fp) })
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Agitation Level", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AgitationLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = state.agitationLevel == level,
                                    onClick = { viewModel.updateAgitation(level) },
                                    label = { Text(level.label) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Technique Tags", style = MaterialTheme.typography.titleMedium, color = SoftCream)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            techniques.forEach { tag ->
                                FilterChip(
                                    selected = tag in state.techniqueTags,
                                    onClick = { viewModel.toggleTechnique(tag) },
                                    label = { Text(tag) }
                                )
                            }
                        }
                    }

                Button(
                    onClick = {
                        viewModel.commitDraftForExperience()
                        onProceedToExperience()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Next: Taste & Notes", fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

}

