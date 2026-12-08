package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.PourStep
import kotlin.math.abs

data class RecipeValidationResult(
    val isValid: Boolean,
    val errors: List<String>
)

/**
 * Enforces physically valid, strictly sequential pour-over recipes (no parallel or overlapping pours).
 */
object RecipeValidator {

    fun validate(
        recipeName: String,
        doseGrams: Float?,
        waterGrams: Float?,
        waterTempC: Float?,
        grindClicks: Int?,
        steps: List<PourStep>
    ): RecipeValidationResult {
        val errors = mutableListOf<String>()

        if (recipeName.isBlank()) {
            errors += "Recipe name is required."
        }
        if (doseGrams == null || doseGrams < 5f || doseGrams > 60f) {
            errors += "Dose must be between 5g and 60g."
        }
        if (waterGrams == null || waterGrams < 50f || waterGrams > 1500f) {
            errors += "Total water must be between 50g and 1500g."
        }
        if (doseGrams != null && waterGrams != null && doseGrams > 0f) {
            val ratio = waterGrams / doseGrams
            if (ratio < 8f || ratio > 25f) {
                errors += "Ratio (1:${String.format(java.util.Locale.ROOT, "%.1f", ratio)}) must be between 1:8 and 1:25."
            }
        }
        if (waterTempC == null || waterTempC < 75f || waterTempC > 100f) {
            errors += "Water temp must be between 75°C and 100°C."
        }
        if (grindClicks == null || grindClicks <= 0) {
            errors += "Grind clicks must be greater than 0."
        }
        if (steps.size !in 2..10) {
            errors += "Pour schedule must have between 2 and 10 pours."
        }

        var prevWeight = 0f
        var prevEndSec = 0
        steps.forEachIndexed { idx, step ->
            val n = idx + 1
            if (step.targetWeightGrams <= prevWeight + 4.9f) {
                errors += "Pour $n target (${step.targetWeightGrams.toInt()}g) must be at least 5g above Pour ${n - 1} (${prevWeight.toInt()}g)."
            }
            if (step.pourRateMlPerSec < 1.5f || step.pourRateMlPerSec > 15f) {
                errors += "Pour $n flow rate must be between 1.5 and 15.0 ml/s."
            }
            if (step.targetDrawdownSec < 5 || step.targetDrawdownSec > 180) {
                errors += "Pour $n drawdown wait must be between 5s and 180s."
            }
            if (idx > 0 && step.targetTimeSec < prevEndSec) {
                errors += "Pour $n overlaps Pour ${n - 1} (pours cannot run in parallel)."
            }
            prevWeight = step.targetWeightGrams
            prevEndSec = step.targetTimeSec + step.durationSec.coerceAtLeast(1)
        }

        if (waterGrams != null && steps.isNotEmpty()) {
            val finalWeight = steps.last().targetWeightGrams
            if (abs(finalWeight - waterGrams) > 1.0f) {
                errors += "Final pour (${finalWeight.toInt()}g) must match Total Water (${waterGrams.toInt()}g). Tap Auto-Balance."
            }
        }

        return RecipeValidationResult(isValid = errors.isEmpty(), errors = errors)
    }
}
