package com.brewledger.app.domain

import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewLog
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

data class DialInRecommendation(
    val headline: String,
    val explanation: String,
    val actions: List<String>,
    val grindClicksDelta: Int = 0,
    val tempDeltaC: Float = 0f,
    val waterDeltaGrams: Float = 0f,
    val suggestedAgitation: AgitationLevel? = null,
    val shouldLockInRecipe: Boolean = false
) {
    fun toFormattedString(): String {
        val bullets = actions.joinToString(separator = "\n") { "• $it" }
        return "$headline\n$bullets\nWhy: $explanation"
    }
}

@Singleton
class DialInAdvisor @Inject constructor() {

    fun analyze(log: BrewLog): DialInRecommendation {
        val tags = log.defectTags.map { it.lowercase(Locale.ROOT) }.toSet()
        val notesLower = log.notes.lowercase(Locale.ROOT)
        val ratio = if (log.doseGrams > 0f) log.waterGrams / log.doseGrams else 15f

        val hasFastDrawdown = log.totalDrawdownSec in 1..134 // < 2:15
        val hasSlowDrawdown = log.totalDrawdownSec > 195    // > 3:15

        val isBalancedOrJuicy = ("balanced" in tags || "juicy" in tags ||
            containsAny(notesLower, listOf("balanced", "juicy", "syrupy", "spot on", "dialed in", "sweet finish")))
        val hasMajorDefect = tags.any {
            it in setOf("watery", "hollow", "sour", "bitter", "astringent", "muted", "muddy")
        }

        // 1. Balanced / Juicy with high rating -> lock in recipe
        if (log.overallRating >= 4.5f && (isBalancedOrJuicy || !hasMajorDefect)) {
            return DialInRecommendation(
                headline = "Lock in this recipe",
                explanation = "High rating (${formatOneDecimal(log.overallRating)}★) with balanced extraction means you have hit the sweet spot for this coffee.",
                actions = listOf(
                    "Save these exact parameters as your default recipe for this bean",
                    "Keep grind (${log.grindClicks} clicks) and temp (${log.waterTempC.roundToInt()}°C) locked; only tweak ±1 click as the beans age"
                ),
                shouldLockInRecipe = true
            )
        }

        val isWateryOrHollow = "watery" in tags || "hollow" in tags ||
            log.body <= 2 ||
            containsAny(notesLower, listOf("watery", "hollow", "thin", "weak", "tea-like", "diluted"))

        val isSour = "sour" in tags ||
            (log.acidity >= 4 && log.sweetness <= 2) ||
            containsAny(notesLower, listOf("sour", "sharp", "lemony", "grassy", "under-extracted", "underextracted", "salty", "vinegar"))

        val isBitterOrAstringent = "bitter" in tags || "astringent" in tags ||
            log.bitterness >= 4 || log.astringency >= 4 ||
            containsAny(notesLower, listOf("bitter", "astringent", "dry", "harsh", "chalky", "over-extracted", "overextracted", "roasty", "burnt"))

        val isMuddyOrMuted = "muddy" in tags || "muted" in tags ||
            log.clarity <= 2 ||
            containsAny(notesLower, listOf("muddy", "muted", "fines", "clogged", "stalled", "sludge", "flat", "dull", "choked"))

        // 2. Watery / Hollow + Fast Drawdown (< 2:15)
        if (isWateryOrHollow && hasFastDrawdown) {
            val targetRatio = if (ratio >= 14.5f) 13f else (ratio - 1f).coerceAtLeast(12f)
            val waterDelta = if (ratio >= 14.2f) (log.doseGrams * targetRatio) - log.waterGrams else 0f
            val actions = mutableListOf(
                "Grind 2–3 clicks finer (try ${(log.grindClicks - 2).coerceAtLeast(1)} clicks)"
            )
            if (waterDelta < -10f) {
                actions += "Tighten ratio from 1:${formatOneDecimal(ratio)} to 1:${formatOneDecimal(targetRatio)} (${(log.waterGrams + waterDelta).roundToInt()}g water)"
            } else {
                actions += "Raise water temperature by 2°C (to ${(log.waterTempC + 2f).coerceAtMost(98f).roundToInt()}°C)"
            }
            return DialInRecommendation(
                headline = "Increase extraction & body",
                explanation = "Fast drawdown (${formatSeconds(log.totalDrawdownSec)}) combined with watery/hollow body indicates under-extraction and low brew strength.",
                actions = actions,
                grindClicksDelta = -2,
                tempDeltaC = if (waterDelta < -10f) 0f else 2f,
                waterDeltaGrams = waterDelta
            )
        }

        // 3. Bitter / Astringent + Slow Drawdown (> 3:15)
        if (isBitterOrAstringent && hasSlowDrawdown) {
            val lowerTemp = (log.waterTempC - 2f).coerceAtLeast(85f)
            val reduceAgitation = log.agitationLevel == AgitationLevel.MEDIUM || log.agitationLevel == AgitationLevel.HIGH
            val actions = mutableListOf(
                "Grind 2–3 clicks coarser (try ${log.grindClicks + 3} clicks)",
                if (reduceAgitation) {
                    "Drop agitation to Low (skip the swirl and pour gently in the center)"
                } else {
                    "Lower water temperature by 2°C (to ${lowerTemp.roundToInt()}°C)"
                }
            )
            return DialInRecommendation(
                headline = "Dial back extraction",
                explanation = "Slow drawdown (${formatSeconds(log.totalDrawdownSec)}) with bitterness or astringency points to over-extraction and prolonged contact time.",
                actions = actions,
                grindClicksDelta = 3,
                tempDeltaC = if (reduceAgitation) 0f else -2f,
                suggestedAgitation = if (reduceAgitation) AgitationLevel.LOW else null
            )
        }

        // 4. Muddy / Muted (fines / clogging)
        if (isMuddyOrMuted) {
            return DialInRecommendation(
                headline = "Reduce fines & boost clarity",
                explanation = "Muddy or muted notes typically come from excess fines migrating into the filter bed and choking flow.",
                actions = listOf(
                    "Grind 2 clicks coarser (try ${log.grindClicks + 2} clicks) to reduce fines",
                    "Use fewer pours with low-agitation center pouring (no swirl)"
                ),
                grindClicksDelta = 2,
                suggestedAgitation = AgitationLevel.LOW
            )
        }

        // 5. Sour / Under-extracted
        if (isSour) {
            val nextTemp = (log.waterTempC + 2f).coerceAtMost(98f)
            return DialInRecommendation(
                headline = "Push extraction higher",
                explanation = "Prominent sourness with low sweetness signals under-extracted acids that need more thermal energy or surface area.",
                actions = listOf(
                    "Grind 2 clicks finer (try ${(log.grindClicks - 2).coerceAtLeast(1)} clicks)",
                    "Raise water temp to ${nextTemp.roundToInt()}°C or add a gentle swirl during bloom"
                ),
                grindClicksDelta = -2,
                tempDeltaC = 2f,
                suggestedAgitation = if (log.agitationLevel == AgitationLevel.NONE) AgitationLevel.LOW else null
            )
        }

        // 6. Bitter / Astringent (normal drawdown)
        if (isBitterOrAstringent) {
            val nextTemp = (log.waterTempC - 2f).coerceAtLeast(85f)
            return DialInRecommendation(
                headline = "Soften bitterness & astringency",
                explanation = "Dryness or bitterness without a slow drawdown usually comes from water that is too hot or localized channeling.",
                actions = listOf(
                    "Lower water temperature by 2°C (to ${nextTemp.roundToInt()}°C)",
                    "Grind 1–2 clicks coarser (try ${log.grindClicks + 2} clicks) and keep pours gentle"
                ),
                grindClicksDelta = 2,
                tempDeltaC = -2f,
                suggestedAgitation = AgitationLevel.LOW
            )
        }

        // 7. Watery / Hollow (normal drawdown)
        if (isWateryOrHollow) {
            val targetRatio = (ratio - 1.5f).coerceAtLeast(12f)
            val waterDelta = (log.doseGrams * targetRatio) - log.waterGrams
            return DialInRecommendation(
                headline = "Concentrate the cup",
                explanation = "Drawdown time looks reasonable, so thinness is likely driven by a high water-to-coffee ratio.",
                actions = listOf(
                    "Tighten ratio to 1:${formatOneDecimal(targetRatio)} (${(log.waterGrams + waterDelta).roundToInt()}g water for ${formatOneDecimal(log.doseGrams)}g dose)",
                    "Grind 1 click finer (try ${(log.grindClicks - 1).coerceAtLeast(1)} clicks) for extra body"
                ),
                grindClicksDelta = -1,
                waterDeltaGrams = waterDelta
            )
        }

        // 8. Drawdown-only or fine-tuning fallback
        return when {
            hasFastDrawdown -> DialInRecommendation(
                headline = "Slow down drawdown slightly",
                explanation = "Total brew time (${formatSeconds(log.totalDrawdownSec)}) finished quickly, leaving sweetness on the table.",
                actions = listOf(
                    "Grind 1–2 clicks finer (try ${(log.grindClicks - 1).coerceAtLeast(1)} clicks)",
                    "Extend bloom to 45s to saturate the bed evenly"
                ),
                grindClicksDelta = -1
            )
            hasSlowDrawdown -> DialInRecommendation(
                headline = "Open up the grind slightly",
                explanation = "Drawdown (${formatSeconds(log.totalDrawdownSec)}) ran long, which can mute delicate aromatics.",
                actions = listOf(
                    "Grind 2 clicks coarser (try ${log.grindClicks + 2} clicks)",
                    "Pour steadily from a low height to minimize fines migration"
                ),
                grindClicksDelta = 2
            )
            else -> DialInRecommendation(
                headline = "Fine-tune for sweetness",
                explanation = "Your parameters are already close; small single-variable adjustments will sharpen sweetness and clarity.",
                actions = listOf(
                    "Try raising water temperature by 1°C (to ${(log.waterTempC + 1f).coerceAtMost(98f).roundToInt()}°C) to lift aromatics",
                    "Keep grind at ${log.grindClicks} clicks and log hot-to-cool evolution next cup"
                ),
                tempDeltaC = 1f
            )
        }
    }

    private fun containsAny(text: String, keywords: List<String>): Boolean =
        keywords.any { text.contains(it) }

    private fun formatSeconds(sec: Int): String {
        val m = sec / 60
        val s = sec % 60
        return String.format(Locale.ROOT, "%d:%02d", m, s)
    }

    private fun formatOneDecimal(value: Float): String =
        String.format(Locale.ROOT, "%.1f", value)
}
