package com.brewledger.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.ui.theme.CopperAccent
import com.brewledger.app.ui.theme.MutedSand
import com.brewledger.app.ui.theme.PositiveSage
import com.brewledger.app.ui.theme.SoftCream
import com.brewledger.app.ui.theme.WarmAmber
import com.brewledger.app.ui.theme.WarningCoral
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BrewCompareCard(
    labelA: String,
    brewA: BrewLog,
    labelB: String,
    brewB: BrewLog,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clicksDiff = brewB.grindClicks - brewA.grindClicks
    val tempDiff = (brewB.waterTempC - brewA.waterTempC).roundToInt()
    val drawdownDiff = brewB.totalDrawdownSec - brewA.totalDrawdownSec
    val ratingDiff = brewB.overallRating - brewA.overallRating

    fun signed(v: Int, suffix: String): String =
        if (v > 0) "+$v$suffix" else "$v$suffix"

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = CopperAccent.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("A/B Brew Comparison", style = MaterialTheme.typography.titleMedium, color = WarmAmber)
            TextButton(onClick = onClear) { Text("Close") }
        }
        Text(
            text = "A: $labelA (★${String.format(Locale.ROOT, "%.1f", brewA.overallRating)})  vs  B: $labelB (★${String.format(Locale.ROOT, "%.1f", brewB.overallRating)})",
            style = MaterialTheme.typography.bodyMedium,
            color = SoftCream
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DeltaPill(signed(clicksDiff, " clicks"), WarmAmber)
            DeltaPill(signed(tempDiff, "°C"), WarmAmber)
            DeltaPill(signed(drawdownDiff, "s drawdown"), MutedSand)
            val rStr = String.format(Locale.ROOT, "%+.1f★", ratingDiff)
            DeltaPill(rStr, if (ratingDiff >= 0f) PositiveSage else WarningCoral)
            DeltaPill("${formatRatio(brewA.doseGrams, brewA.waterGrams)} → ${formatRatio(brewB.doseGrams, brewB.waterGrams)}", SoftCream)
        }

        Spacer(modifier = Modifier.height(12.dp))
        CompareBarRow("Sweetness", brewA.sweetness, brewB.sweetness)
        CompareBarRow("Acidity", brewA.acidity, brewB.acidity)
        CompareBarRow("Bitterness", brewA.bitterness, brewB.bitterness)
        CompareBarRow("Body", brewA.body, brewB.body)
        CompareBarRow("Clarity", brewA.clarity, brewB.clarity)
        CompareBarRow("Astringency", brewA.astringency, brewB.astringency)
    }
}

@Composable
private fun DeltaPill(text: String, color: Color) {
    AssistChip(
        onClick = {},
        label = { Text(text, style = MaterialTheme.typography.labelMedium, color = color) },
        colors = AssistChipDefaults.assistChipColors(containerColor = Color.White.copy(alpha = 0.07f))
    )
}

@Composable
private fun CompareBarRow(label: String, a: Int, b: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MutedSand)
            Text("A: $a  ·  B: $b", style = MaterialTheme.typography.labelMedium, color = SoftCream)
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LinearProgressIndicator(
                progress = { (a / 5f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp),
                color = WarmAmber,
                trackColor = Color.White.copy(alpha = 0.10f)
            )
            LinearProgressIndicator(
                progress = { (b / 5f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp),
                color = PositiveSage,
                trackColor = Color.White.copy(alpha = 0.10f)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}
