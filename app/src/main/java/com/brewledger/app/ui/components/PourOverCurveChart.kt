package com.brewledger.app.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.brewledger.app.data.local.entity.PourStep
import com.brewledger.app.domain.PourCurveCalculator
import com.brewledger.app.ui.theme.LocalBrewGlassTokens
import com.brewledger.app.ui.theme.LocalBrewThemeMode
import com.brewledger.app.ui.theme.MutedSand
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PourOverCurveChart(
    steps: List<PourStep>,
    elapsedMs: Long,
    modifier: Modifier = Modifier,
    fallbackWaterGrams: Float = 290f,
    chartHeight: Dp = 180.dp,
    interactive: Boolean = false,
    onScrubToMs: ((Long) -> Unit)? = null
) {
    val tokens = LocalBrewGlassTokens.current
    val isLight = LocalBrewThemeMode.current.isLight
    val points = remember(steps, fallbackWaterGrams) {
        PourCurveCalculator.buildCurvePoints(steps, fallbackWaterGrams)
    }
    val state = PourCurveCalculator.evaluateAtMillis(steps, elapsedMs, fallbackWaterGrams)

    val curveAccent = tokens.curveAccent
    val gridColor = if (isLight) Color.Black.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.08f)
    val dashedFutureColor = if (isLight) Color.Black.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.30f)

    val labelPaint = remember(isLight) {
        Paint().apply {
            color = if (isLight) {
                android.graphics.Color.argb(215, 40, 52, 46)
            } else {
                android.graphics.Color.argb(185, 200, 190, 180)
            }
            textSize = 25f
            isAntiAlias = true
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (interactive) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WaterDropletIcon(size = 15.dp, tint = curveAccent)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "CUMULATIVE WATER CURVE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSand
                    )
                }
                Text(
                    text = String.format(Locale.ROOT, "%.1fg / %.0fg · tap to scrub", state.waterGrams, state.maxWaterGrams),
                    style = MaterialTheme.typography.labelMedium,
                    color = curveAccent
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
                .then(
                    if (interactive && onScrubToMs != null) {
                        Modifier.pointerInput(state.totalDurationSec) {
                            detectTapGestures { offset ->
                                val leftPad = 72f
                                val rightPad = 20f
                                val usableW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                                val frac = ((offset.x - leftPad) / usableW).coerceIn(0f, 1f)
                                onScrubToMs((frac * state.totalDurationSec * 1000f).toLong())
                            }
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            val leftPad = if (interactive) 72f else 48f
            val rightPad = 18f
            val topPad = 14f
            val bottomPad = if (interactive) 36f else 24f
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            val totalDur = state.totalDurationSec.toFloat().coerceAtLeast(1f)
            val maxW = state.maxWaterGrams.coerceAtLeast(1f)

            fun xOf(sec: Float): Float = leftPad + (sec / totalDur).coerceIn(0f, 1f) * chartW
            fun yOf(grams: Float): Float = topPad + chartH - (grams / maxW).coerceIn(0f, 1f) * chartH

            val yTicks = if (interactive) 4 else 2
            for (i in 0..yTicks) {
                val frac = i.toFloat() / yTicks.toFloat()
                val grams = maxW * frac
                val y = yOf(grams)
                drawLine(gridColor, Offset(leftPad, y), Offset(size.width - rightPad, y), strokeWidth = 1.5f)
                drawContext.canvas.nativeCanvas.drawText("${grams.roundToInt()}", 6f, y + 8f, labelPaint)
            }

            val xTicks = if (interactive) 4 else 2
            for (i in 0..xTicks) {
                val sec = (totalDur * i / xTicks).roundToInt()
                val x = xOf(sec.toFloat())
                drawContext.canvas.nativeCanvas.drawText(
                    formatDurationMmSs(sec),
                    (x - 24f).coerceIn(leftPad, size.width - 70f),
                    size.height - 6f,
                    labelPaint
                )
            }

            val fullPath = Path().apply {
                points.forEachIndexed { idx, pt ->
                    val px = xOf(pt.timeSec)
                    val py = yOf(pt.waterGrams)
                    if (idx == 0) moveTo(px, py) else lineTo(px, py)
                }
            }
            drawPath(
                path = fullPath,
                color = if (interactive) dashedFutureColor else tokens.primaryAccent.copy(alpha = 0.85f),
                style = Stroke(
                    width = if (interactive) 3.5f else 3f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = if (interactive) PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) else null
                )
            )

            if (interactive) {
                val tSec = (elapsedMs.coerceAtLeast(0L) / 1000f).coerceIn(0f, totalDur)
                val elapsedX = xOf(tSec)
                val elapsedY = yOf(state.waterGrams)

                val elapsedPath = Path().apply {
                    moveTo(xOf(0f), yOf(0f))
                    points.forEach { pt ->
                        if (pt.timeSec < tSec) {
                            lineTo(xOf(pt.timeSec), yOf(pt.waterGrams))
                        }
                    }
                    lineTo(elapsedX, elapsedY)
                }

                val fillPath = Path().apply {
                    addPath(elapsedPath)
                    lineTo(elapsedX, topPad + chartH)
                    lineTo(xOf(0f), topPad + chartH)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(curveAccent.copy(alpha = 0.30f), curveAccent.copy(alpha = 0.02f)),
                        startY = topPad,
                        endY = topPad + chartH
                    )
                )
                drawPath(
                    path = elapsedPath,
                    color = curveAccent,
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawLine(
                    color = curveAccent.copy(alpha = 0.65f),
                    start = Offset(elapsedX, topPad),
                    end = Offset(elapsedX, topPad + chartH),
                    strokeWidth = 2.5f
                )
                drawCircle(color = curveAccent.copy(alpha = 0.28f), radius = 14f, center = Offset(elapsedX, elapsedY))
                drawCircle(color = curveAccent, radius = 7.5f, center = Offset(elapsedX, elapsedY))
            }
        }
    }
}
