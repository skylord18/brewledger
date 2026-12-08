package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.PourStep
import kotlin.math.roundToInt

data class CurvePoint(
    val timeSec: Float,
    val waterGrams: Float
)

data class CurveStateAtTime(
    val waterGrams: Float,
    val activeStepIndex: Int,
    val isPouringNow: Boolean,
    val totalDurationSec: Int,
    val maxWaterGrams: Float
)

object PourCurveCalculator {

    fun buildCurvePoints(steps: List<PourStep>, fallbackWaterGrams: Float = 290f): List<CurvePoint> {
        if (steps.isEmpty()) {
            return listOf(
                CurvePoint(0f, 0f),
                CurvePoint(15f, fallbackWaterGrams * 0.2f),
                CurvePoint(45f, fallbackWaterGrams * 0.2f),
                CurvePoint(75f, fallbackWaterGrams),
                CurvePoint(165f, fallbackWaterGrams)
            )
        }

        val sorted = steps.sortedBy { it.targetTimeSec }
        val points = mutableListOf(CurvePoint(0f, 0f))
        var prevWeight = 0f

        sorted.forEachIndexed { idx, step ->
            val startSec = step.targetTimeSec.toFloat().coerceAtLeast(points.last().timeSec)
            if (startSec > points.last().timeSec) {
                points.add(CurvePoint(startSec, prevWeight))
            }
            val deltaGrams = (step.targetWeightGrams - prevWeight).coerceAtLeast(0f)
            val rate = step.pourRateMlPerSec.coerceIn(1.5f, 15f)
            val pourDuration = (deltaGrams / rate).coerceIn(4f, 60f)
            val drawdownWait = step.targetDrawdownSec.coerceAtLeast(5).toFloat()
            val computedEndSec = startSec + pourDuration + drawdownWait
            val nextEndSec = if (idx < sorted.lastIndex) {
                sorted[idx + 1].targetTimeSec.toFloat().coerceAtLeast(startSec + pourDuration)
            } else {
                computedEndSec
            }
            val pourEndSec = (startSec + pourDuration).coerceAtMost(nextEndSec)

            points.add(CurvePoint(pourEndSec, step.targetWeightGrams))
            if (nextEndSec > pourEndSec) {
                points.add(CurvePoint(nextEndSec, step.targetWeightGrams))
            }
            prevWeight = step.targetWeightGrams
        }
        return points
    }

    fun evaluateAt(steps: List<PourStep>, elapsedSec: Int, fallbackWaterGrams: Float = 290f): CurveStateAtTime =
        evaluateAtMillis(steps, elapsedSec * 1000L, fallbackWaterGrams)

    /**
     * Sub-second continuous interpolation called every 30ms for silky-smooth curve & water animation.
     */
    fun evaluateAtMillis(steps: List<PourStep>, elapsedMs: Long, fallbackWaterGrams: Float = 290f): CurveStateAtTime {
        val points = buildCurvePoints(steps, fallbackWaterGrams)
        val totalDurationF = (points.lastOrNull()?.timeSec ?: 165f).coerceAtLeast(1f)
        val maxWater = points.maxOfOrNull { it.waterGrams }?.coerceAtLeast(1f) ?: fallbackWaterGrams
        val t = (elapsedMs.coerceAtLeast(0L) / 1000f).coerceIn(0f, totalDurationF)

        var interpolatedWater = 0f
        var isPouring = false
        for (i in 0 until points.lastIndex) {
            val a = points[i]
            val b = points[i + 1]
            if (t >= a.timeSec && t <= b.timeSec) {
                val span = (b.timeSec - a.timeSec).coerceAtLeast(0.001f)
                val frac = ((t - a.timeSec) / span).coerceIn(0f, 1f)
                interpolatedWater = a.waterGrams + (b.waterGrams - a.waterGrams) * frac
                isPouring = b.waterGrams > a.waterGrams + 0.5f
                break
            }
        }
        if (t >= totalDurationF) {
            interpolatedWater = maxWater
            isPouring = false
        }

        val sorted = steps.sortedBy { it.targetTimeSec }
        val activeIdx = sorted.indexOfLast { t >= it.targetTimeSec.toFloat() }.coerceAtLeast(0)

        return CurveStateAtTime(
            waterGrams = interpolatedWater,
            activeStepIndex = activeIdx,
            isPouringNow = isPouring,
            totalDurationSec = totalDurationF.roundToInt(),
            maxWaterGrams = maxWater
        )
    }
}
