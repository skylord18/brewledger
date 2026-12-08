package com.brewledger.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.PourStep
import com.brewledger.app.data.local.entity.PourType
import com.brewledger.app.domain.RecipeValidator
import com.brewledger.app.ui.theme.MutedSand
import com.brewledger.app.ui.theme.SoftCream
import com.brewledger.app.ui.theme.WarmAmber
import com.brewledger.app.ui.theme.WarningCoral
import kotlin.math.roundToInt

private data class EditablePourStep(
    val pourRateText: String,
    val targetDrawdownText: String,
    val targetWeightText: String,
    val pourType: PourType,
    val agitation: AgitationLevel,
    val note: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecipeBuilderDialog(
    title: String = "New Pour-Over Recipe",
    initialRecipe: com.brewledger.app.data.local.entity.BrewRecipe? = null,
    onDismiss: () -> Unit,
    onSave: (
        recipeName: String,
        brewer: String,
        doseGrams: Float,
        waterGrams: Float,
        waterTempC: Float,
        grinderName: String,
        grindClicks: Int,
        pourSchedule: List<PourStep>,
        makeDefault: Boolean
    ) -> Unit
) {
    var name by remember(initialRecipe) { mutableStateOf(initialRecipe?.recipeName ?: "V60 1:13 Custom") }
    var brewer by remember(initialRecipe) { mutableStateOf(initialRecipe?.brewer ?: "V60") }
    var dose by remember(initialRecipe) { mutableStateOf(initialRecipe?.doseGrams?.toString() ?: "22.5") }
    var water by remember(initialRecipe) { mutableStateOf(initialRecipe?.waterGrams?.roundToInt()?.toString() ?: "290") }
    var temp by remember(initialRecipe) { mutableStateOf(initialRecipe?.waterTempC?.roundToInt()?.toString() ?: "92") }
    var grinder by remember(initialRecipe) { mutableStateOf(initialRecipe?.grinderName ?: "Hand Grinder") }
    var clicks by remember(initialRecipe) { mutableStateOf(initialRecipe?.grindClicks?.toString() ?: "27") }
    var makeDefault by remember(initialRecipe) { mutableStateOf(initialRecipe?.isDefault ?: true) }
    val initialSteps = remember(initialRecipe) {
        val fromRecipe = initialRecipe?.pourSchedule.orEmpty()
        if (fromRecipe.size in 2..10) {
            fromRecipe.map { s ->
                EditablePourStep(
                    pourRateText = s.pourRateMlPerSec.toString(),
                    targetDrawdownText = s.targetDrawdownSec.toString(),
                    targetWeightText = s.targetWeightGrams.roundToInt().toString(),
                    pourType = s.pourType,
                    agitation = s.agitation,
                    note = s.note
                )
            }
        } else {
            listOf(
                EditablePourStep("5.5", "35", "55", PourType.CENTER, AgitationLevel.LOW, "Bloom"),
                EditablePourStep("6.0", "25", "175", PourType.SPIRAL, AgitationLevel.MEDIUM, "Main pour"),
                EditablePourStep("5.0", "35", "290", PourType.CENTER, AgitationLevel.NONE, "Final pour")
            )
        }
    }
    var pourCount by remember(initialRecipe) { mutableIntStateOf(initialSteps.size) }
    val steps = remember(initialRecipe) { mutableStateListOf<EditablePourStep>().apply { addAll(initialSteps) } }

    fun autoBalanceWeights() {
        val totalWater = water.toFloatOrNull()?.coerceIn(50f, 1500f) ?: 290f
        val doseVal = dose.toFloatOrNull()?.coerceIn(5f, 60f) ?: 20f
        val bloomWeight = (doseVal * 2.5f).coerceIn(25f, totalWater * 0.35f)
        val count = steps.size.coerceIn(2, 10)
        val remaining = (totalWater - bloomWeight).coerceAtLeast(10f)
        for (i in 0 until count) {
            val target = if (i == 0) {
                bloomWeight.roundToInt()
            } else if (i == count - 1) {
                totalWater.roundToInt()
            } else {
                (bloomWeight + remaining * (i.toFloat() / (count - 1).toFloat())).roundToInt()
            }
            steps[i] = steps[i].copy(targetWeightText = target.toString())
        }
    }

    fun resizeSteps(newCount: Int) {
        val clamped = newCount.coerceIn(2, 10)
        pourCount = clamped
        while (steps.size < clamped) {
            val idx = steps.size + 1
            steps.add(
                EditablePourStep(
                    pourRateText = "6.0",
                    targetDrawdownText = "25",
                    targetWeightText = "0",
                    pourType = if (idx == clamped) PourType.CENTER else PourType.SPIRAL,
                    agitation = AgitationLevel.LOW,
                    note = "Pour $idx"
                )
            )
        }
        while (steps.size > clamped) {
            steps.removeAt(steps.lastIndex)
        }
        autoBalanceWeights()
    }

    // Build sequential PourSteps for live validation & curve preview
    val candidateSteps = buildList {
        var cumSec = 0
        var prevW = 0f
        steps.forEachIndexed { idx, s ->
            val targetW = s.targetWeightText.toFloatOrNull() ?: 0f
            val rate = s.pourRateText.toFloatOrNull() ?: 0f
            val ddSec = s.targetDrawdownText.toIntOrNull() ?: 0
            val safeRate = rate.coerceIn(1.5f, 15f)
            val pourSec = ((targetW - prevW).coerceAtLeast(0f) / safeRate).roundToInt().coerceIn(4, 60)
            val dur = pourSec + ddSec.coerceAtLeast(5)
            add(
                PourStep(
                    stepNumber = idx + 1,
                    targetTimeSec = cumSec,
                    targetWeightGrams = targetW,
                    durationSec = dur,
                    pourRateMlPerSec = rate,
                    targetDrawdownSec = ddSec,
                    pourType = s.pourType,
                    agitation = s.agitation,
                    note = s.note.trim()
                )
            )
            cumSec += dur
            prevW = targetW
        }
    }

    val validation = RecipeValidator.validate(
        recipeName = name,
        doseGrams = dose.toFloatOrNull(),
        waterGrams = water.toFloatOrNull(),
        waterTempC = temp.toFloatOrNull(),
        grindClicks = clicks.toIntOrNull(),
        steps = candidateSteps
    )

    val brewers = listOf("V60", "Origami", "AeroPress", "Switch", "Kalita")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f),
            cornerRadius = 24.dp
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    V60DripperIcon(size = 22.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(title, style = MaterialTheme.typography.titleLarge, color = SoftCream)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = MutedSand)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Recipe Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    brewers.forEach { b ->
                        FilterChip(selected = brewer == b, onClick = { brewer = b }, label = { Text(b) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dose,
                        onValueChange = { dose = it },
                        label = { Text("Dose (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = water,
                        onValueChange = { water = it },
                        label = { Text("Water (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = "Ratio: ${formatRatio(dose.toFloatOrNull() ?: 0f, water.toFloatOrNull() ?: 0f)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmAmber
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = temp,
                        onValueChange = { temp = it },
                        label = { Text("Temp (°C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = clicks,
                        onValueChange = { clicks = it },
                        label = { Text("Clicks") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = grinder,
                    onValueChange = { grinder = it },
                    label = { Text("Grinder Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Pour Count Stepper (2 to 10) — both - and + icons always visible!
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pour Schedule ($pourCount pours)",
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftCream
                        )
                        Text(
                            text = "Strictly sequential · 2 to 10 pours",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSand
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalIconButton(
                            onClick = { resizeSteps(pourCount - 1) },
                            enabled = pourCount > 2
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Remove pour")
                        }
                        Text(
                            text = "$pourCount",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = SoftCream
                        )
                        FilledTonalIconButton(
                            onClick = { resizeSteps(pourCount + 1) },
                            enabled = pourCount < 10
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add pour")
                        }
                    }
                }

                // 1-tap Auto-Balance button
                OutlinedButton(
                    onClick = { autoBalanceWeights() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Auto-Balance Sequential Weights")
                }

                // Per-Pour Config Cards
                steps.forEachIndexed { idx, step ->
                    val built = candidateSteps[idx]
                    val stageEnd = built.targetTimeSec + built.durationSec
                    val pourSec = (built.durationSec - built.targetDrawdownSec.coerceAtLeast(0)).coerceAtLeast(4)

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp
                    ) {
                        Text(
                            text = "Pour ${idx + 1} · ${formatDurationMmSs(built.targetTimeSec)} → ${formatDurationMmSs(stageEnd)} (${pourSec}s pour + ${built.targetDrawdownSec}s DD)",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmAmber
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = step.targetWeightText,
                                onValueChange = { v -> steps[idx] = step.copy(targetWeightText = v) },
                                label = { Text("Target (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = step.targetDrawdownText,
                                onValueChange = { v -> steps[idx] = step.copy(targetDrawdownText = v) },
                                label = { Text("Drawdown (s)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = step.pourRateText,
                            onValueChange = { v -> steps[idx] = step.copy(pourRateText = v) },
                            label = { Text("Flow Rate (ml/s)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("4.0" to "Slow 4 ml/s", "6.0" to "Std 6 ml/s", "8.0" to "Fast 8 ml/s").forEach { (rateVal, rateLabel) ->
                                FilterChip(
                                    selected = step.pourRateText == rateVal,
                                    onClick = { steps[idx] = step.copy(pourRateText = rateVal) },
                                    label = { Text(rateLabel) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Pour Type", style = MaterialTheme.typography.labelMedium, color = MutedSand)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PourType.entries.forEach { pt ->
                                FilterChip(
                                    selected = step.pourType == pt,
                                    onClick = { steps[idx] = step.copy(pourType = pt) },
                                    label = { Text(pt.label) }
                                )
                            }
                        }
                        Text("Agitation", style = MaterialTheme.typography.labelMedium, color = MutedSand)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AgitationLevel.entries.forEach { ag ->
                                FilterChip(
                                    selected = step.agitation == ag,
                                    onClick = { steps[idx] = step.copy(agitation = ag) },
                                    label = { Text(ag.label) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = step.note,
                            onValueChange = { v -> steps[idx] = step.copy(note = v) },
                            label = { Text("Note (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                FilterChip(
                    selected = makeDefault,
                    onClick = { makeDefault = !makeDefault },
                    label = { Text("Set as Default Recipe") }
                )

                // Strict Inline Validation Errors
                if (!validation.isValid) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        borderColor = WarningCoral.copy(alpha = 0.7f)
                    ) {
                        Text("Fix before saving:", style = MaterialTheme.typography.labelMedium, color = WarningCoral)
                        Spacer(modifier = Modifier.height(4.dp))
                        validation.errors.forEach { err ->
                            Text("• $err", style = MaterialTheme.typography.bodyMedium, color = WarningCoral)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        onSave(
                            name.trim(),
                            brewer,
                            dose.toFloat(),
                            water.toFloat(),
                            temp.toFloat(),
                            grinder.trim(),
                            clicks.toInt(),
                            candidateSteps,
                            makeDefault
                        )
                    },
                    enabled = validation.isValid,
                    modifier = Modifier.weight(1.4f)
                ) {
                    Text("Save Recipe", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
