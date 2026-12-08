package com.brewledger.app.ui.experience

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.data.local.entity.BrewRecipe
import com.brewledger.app.data.repository.BrewRepository
import com.brewledger.app.domain.DialInAdvisor
import com.brewledger.app.domain.DialInRecommendation
import com.brewledger.app.domain.DynamicRatingEngine
import com.brewledger.app.ui.logger.BrewDraft
import com.brewledger.app.ui.logger.BrewSessionHolder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject
import kotlin.math.roundToInt

data class ExperienceUiState(
    val draft: BrewDraft? = null,
    val overallRating: Float = 3.5f,
    val isAutoRatingEnabled: Boolean = true,
    val ratingHint: String = "Auto-adjusts from sliders, tags & notes",
    val sweetness: Int = 3,
    val acidity: Int = 3,
    val bitterness: Int = 2,
    val body: Int = 3,
    val clarity: Int = 3,
    val astringency: Int = 2,
    val selectedTags: Set<String> = emptySet(),
    val notes: String = "",
    val savedLog: BrewLog? = null,
    val recommendation: DialInRecommendation? = null,
    val recipeSavedFromSuggestion: Boolean = false
)

@HiltViewModel
class ExperienceViewModel @Inject constructor(
    private val repository: BrewRepository,
    private val advisor: DialInAdvisor,
    private val ratingEngine: DynamicRatingEngine,
    sessionHolder: BrewSessionHolder
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExperienceUiState(draft = sessionHolder.activeDraft))
    val uiState: StateFlow<ExperienceUiState> = _uiState.asStateFlow()

    init {
        updateAndRecalculate { it }
    }

    private fun updateAndRecalculate(transform: (ExperienceUiState) -> ExperienceUiState) {
        _uiState.update { current ->
            val updated = transform(current)
            if (!updated.isAutoRatingEnabled) return@update updated
            val res = ratingEngine.estimate(
                sweetness = updated.sweetness,
                acidity = updated.acidity,
                bitterness = updated.bitterness,
                body = updated.body,
                clarity = updated.clarity,
                astringency = updated.astringency,
                selectedTags = updated.selectedTags,
                notes = updated.notes
            )
            val cues = buildList {
                res.matchedPositives.forEach { add("+$it") }
                res.matchedNegatives.forEach { add("-$it") }
            }
            val hint = if (cues.isEmpty()) {
                "Auto-rating from sliders & tags"
            } else {
                "Auto-rating · Notes: ${cues.joinToString(", ")}"
            }
            updated.copy(overallRating = res.suggestedRating, ratingHint = hint)
        }
    }

    fun setRatingManual(rating: Float) = _uiState.update {
        it.copy(overallRating = rating, isAutoRatingEnabled = false, ratingHint = "Manual override")
    }

    fun reEnableAutoRating() = updateAndRecalculate { it.copy(isAutoRatingEnabled = true) }

    fun setSweetness(v: Int) = updateAndRecalculate { it.copy(sweetness = v) }
    fun setAcidity(v: Int) = updateAndRecalculate { it.copy(acidity = v) }
    fun setBitterness(v: Int) = updateAndRecalculate { it.copy(bitterness = v) }
    fun setBody(v: Int) = updateAndRecalculate { it.copy(body = v) }
    fun setClarity(v: Int) = updateAndRecalculate { it.copy(clarity = v) }
    fun setAstringency(v: Int) = updateAndRecalculate { it.copy(astringency = v) }
    fun setNotes(text: String) = updateAndRecalculate { it.copy(notes = text) }

    fun appendNotePrompt(sectionHeader: String) {
        updateAndRecalculate { state ->
            val prefix = if (state.notes.isBlank()) "" else "${state.notes.trimEnd()}\n\n"
            state.copy(notes = "$prefix$sectionHeader: ")
        }
    }

    fun toggleTag(tag: String) {
        updateAndRecalculate { state ->
            val next = state.selectedTags.toMutableSet()
            if (!next.add(tag)) next.remove(tag)
            state.copy(selectedTags = next)
        }
    }

    fun saveBrewAndGenerateAdvice() {
        val state = _uiState.value
        val draft = state.draft ?: return

        val candidateLog = BrewLog(
            coffeeId = draft.coffeeId,
            recipeId = draft.recipeId,
            timestamp = LocalDateTime.now(),
            brewer = draft.brewer,
            grinderName = draft.grinderName,
            waterType = draft.waterType,
            filterPaper = draft.filterPaper,
            pourCount = draft.pourCount,
            doseGrams = draft.doseGrams,
            waterGrams = draft.waterGrams,
            waterTempC = draft.waterTempC,
            grindClicks = draft.grindClicks,
            bloomTimeSec = draft.bloomTimeSec,
            totalDrawdownSec = draft.totalDrawdownSec,
            agitationLevel = draft.agitationLevel,
            techniqueTags = draft.techniqueTags,
            overallRating = state.overallRating,
            sweetness = state.sweetness,
            acidity = state.acidity,
            bitterness = state.bitterness,
            body = state.body,
            clarity = state.clarity,
            astringency = state.astringency,
            defectTags = state.selectedTags.toList(),
            notes = state.notes.trim()
        )

        val recommendation = advisor.analyze(candidateLog)
        val finalLog = candidateLog.copy(suggestedNextAdjustment = recommendation.toFormattedString())

        viewModelScope.launch {
            val insertedId = repository.saveLogAndDeductInventory(finalLog)
            _uiState.update {
                it.copy(
                    savedLog = finalLog.copy(id = insertedId),
                    recommendation = recommendation
                )
            }
        }
    }

    fun saveAdjustedRecipe() {
        val state = _uiState.value
        val draft = state.draft ?: return
        val rec = state.recommendation ?: return
        if (state.recipeSavedFromSuggestion) return

        val nextClicks = (draft.grindClicks + rec.grindClicksDelta).coerceAtLeast(1)
        val nextTemp = (draft.waterTempC + rec.tempDeltaC).coerceIn(80f, 99f)
        val nextWater = (draft.waterGrams + rec.waterDeltaGrams).coerceAtLeast(draft.doseGrams * 10f)
        val recipeName = if (rec.shouldLockInRecipe) {
            "Dialed-In ${draft.brewer} (${nextClicks}c)"
        } else {
            "Dial-In Next (${nextClicks}c · ${nextTemp.roundToInt()}°C)"
        }

        viewModelScope.launch {
            repository.saveRecipe(
                BrewRecipe(
                    coffeeId = draft.coffeeId,
                    recipeName = recipeName,
                    brewer = draft.brewer,
                    doseGrams = draft.doseGrams,
                    waterGrams = nextWater,
                    ratio = BrewRecipe.calculateRatio(draft.doseGrams, nextWater),
                    waterTempC = nextTemp,
                    grinderName = draft.grinderName,
                    grindClicks = nextClicks,
                    pourSchedule = draft.pourSchedule,
                    isDefault = rec.shouldLockInRecipe
                ),
                makeDefault = rec.shouldLockInRecipe
            )
            _uiState.update { it.copy(recipeSavedFromSuggestion = true) }
        }
    }
}
