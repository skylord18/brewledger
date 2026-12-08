package com.brewledger.app.domain

import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

data class DynamicRatingResult(
    val suggestedRating: Float,
    val matchedPositives: List<String>,
    val matchedNegatives: List<String>
)

/**
 * Offline, zero-latency rating estimator combining taste sliders, descriptor tags,
 * and specialty-coffee sentiment scanning on free-text tasting notes (with negation handling).
 */
@Singleton
class DynamicRatingEngine @Inject constructor() {

    private val positiveKeywords = listOf(
        "syrupy", "sweet", "juicy", "clean", "vibrant", "floral", "silky", "velvety",
        "complex", "balanced", "amazing", "best", "dialed in", "lingering", "ripe",
        "smooth", "chocolatey", "fruity", "jammy", "crisp", "sparkling", "love",
        "great", "delicious", "bright", "rich", "creamy", "pleasant", "spot on",
        "good", "nice", "awesome", "perfect", "tasty", "excellent", "fantastic",
        "wonderful", "super", "fresh", "caramel", "honey", "berry", "peach", "mango",
        "jasmine", "cocoa", "rounds", "enjoyed", "yummy", "10/10", "wow"
    )

    private val negativeKeywords = listOf(
        "sour", "bitter", "astringent", "dry", "chalky", "harsh", "watery", "thin",
        "hollow", "muddy", "muted", "flat", "dull", "burnt", "ashy", "grassy",
        "under-extracted", "underextracted", "over-extracted", "overextracted",
        "stalled", "clogged", "weak", "unpleasant", "bad", "salty", "vinegar",
        "bland", "awful", "terrible", "horrible", "meh", "boring", "sharp",
        "acidic", "choked", "overpowering", "roasty", "smoky", "dusty", "metallic",
        "rubbery", "cardboard", "stale", "off", "hate", "worst", "disappointing"
    )

    private val negationPrefixes = listOf("not ", "no ", "zero ", "without ", "never ", "hardly ", "barely ")

    fun estimate(
        sweetness: Int,
        acidity: Int,
        bitterness: Int,
        body: Int,
        clarity: Int,
        astringency: Int,
        selectedTags: Set<String>,
        notes: String
    ): DynamicRatingResult {
        // 1. Base score from sliders (centered around 3.25)
        var score = 2.6f
        score += (sweetness - 2) * 0.28f
        score += (clarity - 2) * 0.22f
        score += (body - 2) * 0.14f
        score += when (acidity) {
            3, 4 -> 0.25f
            5 -> 0.10f
            2 -> 0.05f
            else -> -0.15f
        }
        score -= (bitterness - 2).coerceAtLeast(0) * 0.28f
        score -= (astringency - 1).coerceAtLeast(0) * 0.30f

        // 2. Quick descriptor tags
        val tagsLower = selectedTags.map { it.lowercase(Locale.ROOT) }.toSet()
        val positiveTagSet = setOf(
            "balanced", "juicy", "sweet", "syrupy", "clean",
            "fruity", "floral", "silky", "bright", "complex", "lingering"
        )
        val positiveTagCount = tagsLower.count { it in positiveTagSet }
        score += (positiveTagCount * 0.25f).coerceAtMost(1.1f)
        val defectCount = tagsLower.count {
            it in setOf("watery", "hollow", "sour", "bitter", "astringent", "muted", "muddy")
        }
        score -= defectCount * 0.32f

        // 3. Free-text notes sentiment with negation awareness
        val lowerNotes = notes.lowercase(Locale.ROOT)
        val foundPos = mutableListOf<String>()
        val foundNeg = mutableListOf<String>()

        if (lowerNotes.isNotBlank()) {
            positiveKeywords.forEach { kw ->
                val idx = lowerNotes.indexOf(kw)
                if (idx >= 0) {
                    if (isNegated(lowerNotes, idx)) {
                        foundNeg.add("not $kw")
                    } else {
                        foundPos.add(kw)
                    }
                }
            }
            negativeKeywords.forEach { kw ->
                val idx = lowerNotes.indexOf(kw)
                if (idx >= 0) {
                    if (isNegated(lowerNotes, idx)) {
                        foundPos.add("no $kw")
                    } else {
                        foundNeg.add(kw)
                    }
                }
            }
        }

        val netNotesBoost = (foundPos.size * 0.28f - foundNeg.size * 0.32f).coerceIn(-1.4f, 1.4f)
        score += netNotesBoost

        // Round to 0.1 star in [1.0, 5.0] so every slider move and comment keyword visibly updates the rating
        val clamped = score.coerceIn(1.0f, 5.0f)
        val snapped = (clamped * 10f).roundToInt() / 10f

        return DynamicRatingResult(
            suggestedRating = snapped,
            matchedPositives = foundPos.take(3),
            matchedNegatives = foundNeg.take(3)
        )
    }

    private fun isNegated(text: String, matchIndex: Int): Boolean {
        val windowStart = (matchIndex - 14).coerceAtLeast(0)
        val prefix = text.substring(windowStart, matchIndex)
        return negationPrefixes.any { prefix.endsWith(it) || prefix.contains(it) }
    }
}
