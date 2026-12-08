package com.brewledger.app.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.ui.theme.CopperAccent
import com.brewledger.app.ui.theme.LocalBrewThemeMode
import com.brewledger.app.ui.theme.MutedSand
import com.brewledger.app.ui.theme.PositiveSage
import com.brewledger.app.ui.theme.SoftCream
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun RoastCurveChart(
    roastDate: LocalDate,
    logs: List<BrewLog>,
    modifier: Modifier = Modifier
) {
    val points = remember(roastDate, logs) {
        logs.map { log ->
            val day = ChronoUnit.DAYS.between(roastDate, log.timestamp.toLocalDate()).coerceAtLeast(0).toInt()
            Triple(day, log.overallRating, log.sweetness.toFloat())
        }.sortedBy { it.first }
    }
    if (points.size < 2) return

    val isLight = LocalBrewThemeMode.current.isLight
    val peak = points.maxByOrNull { it.second }
    val ratingLineColor = CopperAccent
    val gridColor = if (isLight) Color.Black.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.08f)
    val labelPaint = remember(isLight) {
        Paint().apply {
            color = if (isLight) {
                android.graphics.Color.argb(215, 40, 52, 46)
            } else {
                android.graphics.Color.argb(185, 200, 190, 180)
            }
            textSize = 24f
            isAntiAlias = true
        }
    }

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Days-Off-Roast Curve", style = MaterialTheme.typography.titleMedium, color = SoftCream)
            peak?.let {
                Text(
                    text = "Peak: Day ${it.first} (★${String.format(Locale.ROOT, "%.1f", it.second)})",
                    style = MaterialTheme.typography.labelMedium,
                    color = PositiveSage
                )
            }
        }
        Text(
            text = "Copper = Rating · Sage = Sweetness",
            style = MaterialTheme.typography.labelMedium,
            color = MutedSand
        )
        Spacer(modifier = Modifier.height(8.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val leftPad = 46f
            val rightPad = 20f
            val topPad = 14f
            val bottomPad = 30f
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            val minDay = points.minOf { it.first }
            val maxDay = (points.maxOf { it.first }).coerceAtLeast(minDay + 1)
            val daySpan = (maxDay - minDay).toFloat()

            fun xOf(day: Int): Float = leftPad + ((day - minDay) / daySpan) * chartW
            fun yOf(score: Float): Float = topPad + chartH - ((score - 1f) / 4f).coerceIn(0f, 1f) * chartH

            listOf(1f, 3f, 5f).forEach { s ->
                val y = yOf(s)
                drawLine(gridColor, Offset(leftPad, y), Offset(size.width - rightPad, y), 1.5f)
                drawContext.canvas.nativeCanvas.drawText("${s.toInt()}★", 4f, y + 8f, labelPaint)
            }

            drawContext.canvas.nativeCanvas.drawText("Day $minDay", leftPad, size.height - 4f, labelPaint)
            drawContext.canvas.nativeCanvas.drawText("Day $maxDay", size.width - rightPad - 76f, size.height - 4f, labelPaint)

            val sweetPath = Path().apply {
                points.forEachIndexed { idx, (day, _, sweet) ->
                    val px = xOf(day)
                    val py = yOf(sweet)
                    if (idx == 0) moveTo(px, py) else lineTo(px, py)
                }
            }
            drawPath(
                path = sweetPath,
                color = PositiveSage.copy(alpha = 0.65f),
                style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            val ratingPath = Path().apply {
                points.forEachIndexed { idx, (day, rating, _) ->
                    val px = xOf(day)
                    val py = yOf(rating)
                    if (idx == 0) moveTo(px, py) else lineTo(px, py)
                }
            }
            drawPath(
                path = ratingPath,
                color = ratingLineColor,
                style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            points.forEach { (day, rating, _) ->
                drawCircle(ratingLineColor, radius = 6.5f, center = Offset(xOf(day), yOf(rating)))
            }
        }
    }
}
