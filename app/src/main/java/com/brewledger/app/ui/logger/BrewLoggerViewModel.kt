package com.brewledger.app.ui.logger

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.BrewTrack
import com.brewledger.app.data.local.entity.GrinderProfile
import com.brewledger.app.data.local.entity.PourStep
import com.brewledger.app.data.repository.BrewRepository
import com.brewledger.app.domain.YouTubeUrlParser
import dagger.hilt.android.lifecycle.HiltViewModel
import android.os.SystemClock
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

data class BrewLoggerUiState(
    val coffeeId: Long = 0L,
    val coffeeName: String = "",
    val restDaysRemaining: Int = 0,
    val remainingGrams: Float = 0f,
    val bagWeightGrams: Float = 250f,
    val bagPriceInr: Float = 0f,
    val savedGrinders: List<GrinderProfile> = emptyList(),
    val recipeId: Long? = null,
    val brewer: String = "V60",
    val grinderName: String = "",
    val waterType: String = "Filtered",
    val filterPaper: String = "V60 White",
    val pourCountText: String = "3",
    val doseText: String = "22.5",
    val waterText: String = "290",
    val tempText: String = "92",
    val clicksText: String = "27",
    val bloomSecText: String = "45",
    val drawdownSecText: String = "165",
    val agitationLevel: AgitationLevel = AgitationLevel.LOW,
    val techniqueTags: Set<String> = emptySet(),
    val pourSchedule: List<PourStep> = listOf(
        PourStep(1, 0, 55f, 45, 5.5f, 35, com.brewledger.app.data.local.entity.PourType.CENTER, AgitationLevel.LOW, "Bloom"),
        PourStep(2, 45, 175f, 45, 6.0f, 25, com.brewledger.app.data.local.entity.PourType.SPIRAL, AgitationLevel.MEDIUM, "Main pour"),
        PourStep(3, 90, 290f, 55, 5.0f, 35, com.brewledger.app.data.local.entity.PourType.CENTER, AgitationLevel.NONE, "Final pour")
    ),
    val timerRunning: Boolean = false,
    val elapsedMs: Long = 0L,
    val audioHapticCuesEnabled: Boolean = true,
    val baseDoseGrams: Float = 22.5f,
    val baseWaterGrams: Float = 290f,
    val basePourSchedule: List<PourStep> = emptyList()
)

@HiltViewModel
class BrewLoggerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BrewRepository,
    private val sessionHolder: BrewSessionHolder
) : ViewModel() {

    private val coffeeId: Long = checkNotNull(savedStateHandle["coffeeId"])
    private val recipeIdArg: Long = savedStateHandle["recipeId"] ?: -1L

    private val _uiState = MutableStateFlow(BrewLoggerUiState(coffeeId = coffeeId))
    val uiState: StateFlow<BrewLoggerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.observeGrinders().collect { grinders ->
                _uiState.update { it.copy(savedGrinders = grinders) }
            }
        }

        viewModelScope.launch {
            val coffee = repository.getCoffeeById(coffeeId)
            val recipe = if (recipeIdArg > 0L) {
                repository.getRecipeById(recipeIdArg)
            } else {
                repository.getDefaultRecipeForCoffee(coffeeId)
            }
            val latestLog = if (recipe == null) repository.getLatestLog(coffeeId) else null

            _uiState.update { current ->
                val base = current.copy(
                    coffeeName = coffee?.name.orEmpty(),
                    restDaysRemaining = coffee?.restDaysRemaining() ?: 0,
                    remainingGrams = coffee?.remainingGrams ?: 0f,
                    bagWeightGrams = coffee?.bagWeightGrams ?: 250f,
                    bagPriceInr = coffee?.bagPriceInr ?: 0f
                )
                when {
                    recipe != null -> base.copy(
                        recipeId = recipe.id,
                        brewer = recipe.brewer,
                        grinderName = recipe.grinderName,
                        doseText = recipe.doseGrams.toString(),
                        waterText = recipe.waterGrams.roundToInt().toString(),
                        tempText = recipe.waterTempC.roundToInt().toString(),
                        clicksText = recipe.grindClicks.toString(),
                        pourSchedule = recipe.pourSchedule.ifEmpty { current.pourSchedule },
                        pourCountText = recipe.pourSchedule.size.coerceAtLeast(1).toString(),
                        baseDoseGrams = recipe.doseGrams,
                        baseWaterGrams = recipe.waterGrams,
                        basePourSchedule = recipe.pourSchedule.ifEmpty { current.pourSchedule }
                    )
                    latestLog != null -> base.copy(
                        recipeId = latestLog.recipeId,
                        brewer = latestLog.brewer,
                        grinderName = latestLog.grinderName,
                        waterType = latestLog.waterType,
                        filterPaper = latestLog.filterPaper,
                        pourCountText = latestLog.pourCount.toString(),
                        doseText = latestLog.doseGrams.toString(),
                        waterText = latestLog.waterGrams.roundToInt().toString(),
                        tempText = latestLog.waterTempC.roundToInt().toString(),
                        clicksText = latestLog.grindClicks.toString(),
                        bloomSecText = latestLog.bloomTimeSec.toString(),
                        drawdownSecText = latestLog.totalDrawdownSec.toString(),
                        agitationLevel = latestLog.agitationLevel,
                        techniqueTags = latestLog.techniqueTags.toSet()
                    )
                    else -> base
                }
            }
        }
    }

    fun updateDose(v: String) = _uiState.update { it.copy(doseText = v) }
    fun updateWater(v: String) = _uiState.update { it.copy(waterText = v) }
    fun updateTemp(v: String) = _uiState.update { it.copy(tempText = v) }
    fun updateClicks(v: String) = _uiState.update { it.copy(clicksText = v) }
    fun updateGrinder(v: String) = _uiState.update { it.copy(grinderName = v) }

    fun selectGrinderProfile(profile: GrinderProfile) {
        _uiState.update {
            it.copy(grinderName = profile.name, clicksText = profile.defaultClicks.toString())
        }
    }

    fun saveCurrentGrinderProfile() {
        val name = _uiState.value.grinderName.trim()
        val clicks = _uiState.value.clicksText.toIntOrNull() ?: 27
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.saveGrinder(GrinderProfile(name = name, defaultClicks = clicks))
        }
    }
    fun updateBrewer(v: String) = _uiState.update { it.copy(brewer = v) }
    fun updateWaterType(v: String) = _uiState.update { it.copy(waterType = v) }
    fun updateFilterPaper(v: String) = _uiState.update { it.copy(filterPaper = v) }
    fun updatePourCount(v: String) = _uiState.update { it.copy(pourCountText = v) }
    fun updateBloomSec(v: String) = _uiState.update { it.copy(bloomSecText = v) }
    fun updateDrawdownSec(v: String) = _uiState.update { it.copy(drawdownSecText = v) }
    fun updateAgitation(level: AgitationLevel) = _uiState.update { it.copy(agitationLevel = level) }

    fun toggleTechnique(tag: String) {
        _uiState.update { state ->
            val next = state.techniqueTags.toMutableSet()
            if (!next.add(tag)) next.remove(tag)
            state.copy(techniqueTags = next)
        }
    }

    /**
     * Proportionally scales total water and every pour step's target weight & timing to the new dose.
     */
    fun scaleRecipeToCurrentDose() {
        _uiState.update { state ->
            val newDose = state.doseText.toFloatOrNull()?.coerceIn(5f, 60f) ?: return@update state
            val refDose = state.baseDoseGrams.coerceAtLeast(5f)
            val factor = newDose / refDose
            val sourceSchedule = state.basePourSchedule.ifEmpty { state.pourSchedule }
            val scaledWater = (state.baseWaterGrams * factor).roundToInt().toFloat()

            var cumSec = 0
            var prevW = 0f
            val scaledSteps = sourceSchedule.map { step ->
                val targetW = (step.targetWeightGrams * factor).roundToInt().toFloat()
                val rate = step.pourRateMlPerSec.coerceIn(1.5f, 15f)
                val pourSec = ((targetW - prevW).coerceAtLeast(0f) / rate).roundToInt().coerceIn(4, 60)
                val ddSec = step.targetDrawdownSec.coerceAtLeast(5)
                val dur = pourSec + ddSec
                val out = step.copy(
                    targetTimeSec = cumSec,
                    targetWeightGrams = targetW,
                    durationSec = dur
                )
                cumSec += dur
                prevW = targetW
                out
            }

            state.copy(
                waterText = scaledWater.roundToInt().toString(),
                pourSchedule = scaledSteps
            )
        }
    }

    fun toggleTimer() {
        if (_uiState.value.timerRunning) {
            stopTimerAndFillDrawdown()
        } else {
            val baseElapsed = _uiState.value.elapsedMs
            val startWall = SystemClock.elapsedRealtime()
            _uiState.update { it.copy(timerRunning = true) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(30L) // 30ms (~33fps) high-precision smooth curve & water update
                    val nowMs = baseElapsed + (SystemClock.elapsedRealtime() - startWall)
                    _uiState.update { it.copy(elapsedMs = nowMs) }
                }
            }
        }
    }

    private fun stopTimerAndFillDrawdown() {
        timerJob?.cancel()
        _uiState.update { state ->
            val sec = (state.elapsedMs / 1000L).toInt()
            state.copy(
                timerRunning = false,
                drawdownSecText = if (sec > 0) sec.toString() else state.drawdownSecText
            )
        }
    }

    fun toggleAudioHapticCues() {
        _uiState.update { it.copy(audioHapticCuesEnabled = !it.audioHapticCuesEnabled) }
    }

    fun scrubTimerToMs(ms: Long) {
        _uiState.update { it.copy(elapsedMs = ms.coerceAtLeast(0L)) }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(timerRunning = false, elapsedMs = 0L) }
    }

    fun commitDraftForExperience() {
        if (_uiState.value.timerRunning) {
            stopTimerAndFillDrawdown()
        }
        val s = _uiState.value
        sessionHolder.activeDraft = BrewDraft(
            coffeeId = s.coffeeId,
            coffeeName = s.coffeeName,
            recipeId = s.recipeId,
            brewer = s.brewer,
            grinderName = s.grinderName,
            waterType = s.waterType,
            filterPaper = s.filterPaper,
            pourCount = s.pourCountText.toIntOrNull()?.coerceAtLeast(1) ?: 3,
            doseGrams = s.doseText.toFloatOrNull() ?: 20f,
            waterGrams = s.waterText.toFloatOrNull() ?: 260f,
            waterTempC = s.tempText.toFloatOrNull() ?: 92f,
            grindClicks = s.clicksText.toIntOrNull() ?: 27,
            bloomTimeSec = s.bloomSecText.toIntOrNull() ?: 45,
            totalDrawdownSec = s.drawdownSecText.toIntOrNull() ?: 165,
            agitationLevel = s.agitationLevel,
            techniqueTags = s.techniqueTags.toList(),
            pourSchedule = s.pourSchedule
        )
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
