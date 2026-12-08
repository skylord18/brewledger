package com.brewledger.app.ui.logger

import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.PourStep
import javax.inject.Inject
import javax.inject.Singleton

data class BrewDraft(
    val coffeeId: Long,
    val coffeeName: String,
    val recipeId: Long? = null,
    val brewer: String = "V60",
    val grinderName: String = "",
    val waterType: String = "Filtered",
    val filterPaper: String = "V60 White",
    val pourCount: Int = 3,
    val doseGrams: Float = 22.5f,
    val waterGrams: Float = 290f,
    val waterTempC: Float = 92f,
    val grindClicks: Int = 27,
    val bloomTimeSec: Int = 45,
    val totalDrawdownSec: Int = 165,
    val agitationLevel: AgitationLevel = AgitationLevel.LOW,
    val techniqueTags: List<String> = emptyList(),
    val pourSchedule: List<PourStep> = emptyList()
)

@Singleton
class BrewSessionHolder @Inject constructor() {
    var activeDraft: BrewDraft? = null
}
