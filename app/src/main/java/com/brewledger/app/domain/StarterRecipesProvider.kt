package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.data.local.entity.PourStep
import com.brewledger.app.data.local.entity.PourType
import kotlin.math.roundToInt

/**
 * Curated global starter recipes (2 each for V60, Origami, AeroPress, Switch, Kalita)
 * pre-seeded on first launch so new users can start brewing immediately.
 */
object StarterRecipesProvider {

    private fun buildSequentialSteps(
        rawSteps: List<TupleStep>
    ): List<PourStep> {
        var cumSec = 0
        var prevW = 0f
        return rawSteps.mapIndexed { idx, s ->
            val pourSec = ((s.targetG - prevW).coerceAtLeast(0f) / s.rate).roundToInt().coerceIn(4, 60)
            val dur = pourSec + s.ddSec
            val step = PourStep(
                stepNumber = idx + 1,
                targetTimeSec = cumSec,
                targetWeightGrams = s.targetG,
                durationSec = dur,
                pourRateMlPerSec = s.rate,
                targetDrawdownSec = s.ddSec,
                pourType = s.type,
                agitation = s.agitation,
                note = s.note
            )
            cumSec += dur
            prevW = s.targetG
            step
        }
    }

    private data class TupleStep(
        val targetG: Float,
        val rate: Float,
        val ddSec: Int,
        val type: PourType,
        val agitation: AgitationLevel,
        val note: String
    )

    fun starterRecipes(): List<BrewRecipe> = listOf(
        // --- V60 (2) ---
        BrewRecipe(
            coffeeId = null,
            recipeName = "Hoffmann 1-Cup V60 (5-Pour)",
            brewer = "V60",
            doseGrams = 15f,
            waterGrams = 250f,
            ratio = BrewRecipe.calculateRatio(15f, 250f),
            waterTempC = 94f,
            grinderName = "Hand Grinder",
            grindClicks = 25,
            pourSchedule = buildSequentialSteps(
                listOf(
                    TupleStep(50f, 5.0f, 35, PourType.SPIRAL, AgitationLevel.LOW, "Bloom + gentle swirl"),
                    TupleStep(100f, 5.0f, 15, PourType.SPIRAL, AgitationLevel.MEDIUM, "Second pour"),
                    TupleStep(150f, 5.0f, 15, PourType.SPIRAL, AgitationLevel.MEDIUM, "Third pour"),
                    TupleStep(200f, 5.0f, 15, PourType.SPIRAL, AgitationLevel.LOW, "Fourth pour"),
                    TupleStep(250f, 5.0f, 45, PourType.CENTER, AgitationLevel.LOW, "Final pour + gentle swirl")
                )
            ),
            isDefault = true
        ),
        BrewRecipe(
            coffeeId = null,
            recipeName = "Tetsu Kasuya 4:6 Method",
            brewer = "V60",
            doseGrams = 20f,
            waterGrams = 300f,
            ratio = BrewRecipe.calculateRatio(20f, 300f),
            waterTempC = 92f,
            grinderName = "Hand Grinder",
            grindClicks = 30,
            pourSchedule = buildSequentialSteps(
                listOf(
                    TupleStep(60f, 5.0f, 33, PourType.SPIRAL, AgitationLevel.LOW, "Sweetness / acidity balance 1"),
                    TupleStep(120f, 5.0f, 33, PourType.SPIRAL, AgitationLevel.LOW, "Sweetness / acidity balance 2"),
                    TupleStep(180f, 5.5f, 32, PourType.CIRCLE, AgitationLevel.LOW, "Strength pour 1"),
                    TupleStep(240f, 5.5f, 32, PourType.CIRCLE, AgitationLevel.LOW, "Strength pour 2"),
                    TupleStep(300f, 5.0f, 40, PourType.CENTER, AgitationLevel.NONE, "Final strength pour")
                )
            ),
            isDefault = false
        ),

        // --- ORIGAMI (2) ---
        BrewRecipe(
            coffeeId = null,
            recipeName = "Origami Ribbed 3-Pour Clarity",
            brewer = "Origami",
            doseGrams = 18f,
            waterGrams = 288f,
            ratio = BrewRecipe.calculateRatio(18f, 288f),
            waterTempC = 93f,
            grinderName = "Hand Grinder",
            grindClicks = 26,
            pourSchedule = buildSequentialSteps(
                listOf(
                    TupleStep(50f, 5.0f, 35, PourType.CENTER, AgitationLevel.LOW, "Bloom"),
                    TupleStep(170f, 6.0f, 25, PourType.SPIRAL, AgitationLevel.MEDIUM, "Main high-clarity pour"),
                    TupleStep(288f, 5.5f, 40, PourType.CENTER, AgitationLevel.NONE, "Gentle center finish")
                )
            ),
            isDefault = false
        ),
        BrewRecipe(
            coffeeId = null,
            recipeName = "Origami Sweet 4-Pour",
            brewer = "Origami",
            doseGrams = 15f,
            waterGrams = 240f,
            ratio = BrewRecipe.calculateRatio(15f, 240f),
            waterTempC = 92f,
            grinderName = "Hand Grinder",
            grindClicks = 27,
            pourSchedule = buildSequentialSteps(
                listOf(
                    TupleStep(45f, 5.0f, 35, PourType.SPIRAL, AgitationLevel.LOW, "Bloom"),
                    TupleStep(110f, 5.5f, 20, PourType.SPIRAL, AgitationLevel.LOW, "Build sweetness"),
                    TupleStep(175f, 5.5f, 20, PourType.CIRCLE, AgitationLevel.LOW, "Mid pulse"),
                    TupleStep(240f, 5.0f, 35, PourType.CENTER, AgitationLevel.NONE, "Clean finish")
                )
            ),
            isDefault = false
        ),

        // --- AEROPRESS (2) ---
        BrewRecipe(
            coffeeId = null,
            recipeName = "Hoffmann Ultimate AeroPress",
            brewer = "AeroPress",
            doseGrams = 11f,
            waterGrams = 200f,
            ratio = BrewRecipe.calculateRatio(11f, 200f),
            waterTempC = 95f,
            grinderName = "Hand Grinder",
            grindClicks = 22,
            pourSchedule = buildSequentialSteps(
                listOf(
                    TupleStep(100f, 10.0f, 10, PourType.CENTER, AgitationLevel.LOW, "Pour & seal plunger"),
                    TupleStep(200f, 10.0f, 110, PourType.CIRCLE, AgitationLevel.LOW, "Steep 2:00, gentle swirl, slow 30s press")
                )
            ),
            isDefault = false
        ),
        BrewRecipe(
            coffeeId = null,
            recipeName = "AeroPress Rich 1:12 Bypass",
            brewer = "AeroPress",
            doseGrams = 18f,
            waterGrams = 220f,
            ratio = BrewRecipe.calculateRatio(18f, 220f),
            waterTempC = 89f,
            grinderName = "Hand Grinder",
            grindClicks = 24,
            pourSchedule = buildSequentialSteps(
                listOf(
                    TupleStep(60f, 8.0f, 25, PourType.CENTER, AgitationLevel.MEDIUM, "Bloom + 3 gentle stirs"),
                    TupleStep(220f, 9.0f, 65, PourType.CIRCLE, AgitationLevel.LOW, "Steep 1:05 then steady press")
                )
            ),
            isDefault = false
        ),

        // --- HARIO SWITCH (2) ---
        BrewRecipe(
            coffeeId = null,
            recipeName = "Coffee Chronicler Hybrid Switch",
            brewer = "Switch",
            doseGrams = 20f,
            waterGrams = 320f,
            ratio = BrewRecipe.calculateRatio(20f, 320f),
            waterTempC = 93f,
            grinderName = "Hand Grinder",
            grindClicks = 27,
            pourSchedule = buildSequentialSteps(
                listOf(
                    TupleStep(160f, 6.0f, 20, PourType.SPIRAL, AgitationLevel.LOW, "Valve OPEN · percolation half"),
                    TupleStep(320f, 6.5f, 75, PourType.CIRCLE, AgitationLevel.LOW, "Close valve · steep 1:15 then release")
                )
            ),
            isDefault = false
        ),
        BrewRecipe(
            coffeeId = null,
            recipeName = "Tetsu Devil Recipe (Switch)",
            brewer = "Switch",
            doseGrams = 20f,
            waterGrams = 280f,
            ratio = BrewRecipe.calculateRatio(20f, 280f),
            waterTempC = 92f,
            grinderName = "Hand Grinder",
            grindClicks = 28,
            pourSchedule = buildSequentialSteps(
                listOf(
                    TupleStep(60f, 5.5f, 30, PourType.SPIRAL, AgitationLevel.LOW, "Valve OPEN · hot bloom"),
                    TupleStep(120f, 5.5f, 25, PourType.SPIRAL, AgitationLevel.LOW, "Valve OPEN · second pour"),
                    TupleStep(280f, 6.0f, 45, PourType.CIRCLE, AgitationLevel.LOW, "Close valve · 70°C immersion steep & release")
                )
            ),
            isDefault = false
        ),

        // --- KALITA WAVE (2) ---
        BrewRecipe(
            coffeeId = null,
            recipeName = "Kalita Wave 185 Pulse Pour",
            brewer = "Kalita",
            doseGrams = 20f,
            waterGrams = 320f,
            ratio = BrewRecipe.calculateRatio(20f, 320f),
            waterTempC = 93f,
            grinderName = "Hand Grinder",
            grindClicks = 28,
            pourSchedule = buildSequentialSteps(
                listOf(
                    TupleStep(50f, 5.0f, 35, PourType.CIRCLE, AgitationLevel.LOW, "Flat-bed bloom"),
                    TupleStep(140f, 5.5f, 20, PourType.CIRCLE, AgitationLevel.LOW, "Pulse 1 · maintain bed level"),
                    TupleStep(230f, 5.5f, 20, PourType.CIRCLE, AgitationLevel.LOW, "Pulse 2 · gentle concentric"),
                    TupleStep(320f, 5.0f, 40, PourType.CENTER, AgitationLevel.NONE, "Final pulse & drawdown")
                )
            ),
            isDefault = false
        ),
        BrewRecipe(
            coffeeId = null,
            recipeName = "Kalita Balanced 3-Pour",
            brewer = "Kalita",
            doseGrams = 18f,
            waterGrams = 270f,
            ratio = BrewRecipe.calculateRatio(18f, 270f),
            waterTempC = 92f,
            grinderName = "Hand Grinder",
            grindClicks = 27,
            pourSchedule = buildSequentialSteps(
                listOf(
                    TupleStep(50f, 5.0f, 35, PourType.CIRCLE, AgitationLevel.LOW, "Bloom"),
                    TupleStep(160f, 5.5f, 25, PourType.CIRCLE, AgitationLevel.MEDIUM, "Main flat-bed pour"),
                    TupleStep(270f, 5.0f, 40, PourType.CENTER, AgitationLevel.NONE, "Sweetness finish")
                )
            ),
            isDefault = false
        )
    )
}
