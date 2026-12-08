package com.brewledger.app.data.local

import androidx.room.TypeConverter
import com.brewledger.app.data.local.entity.AgitationLevel
import com.brewledger.app.data.local.entity.PourStep
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.time.LocalDate
import java.time.LocalDateTime

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromLocalDate(value: LocalDate?): Long? = value?.toEpochDay()

    @TypeConverter
    fun toLocalDate(value: Long?): LocalDate? = value?.let { LocalDate.ofEpochDay(it) }

    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime?): String? = value?.toString()

    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? = value?.let { LocalDateTime.parse(it) }

    @TypeConverter
    fun fromStringList(value: List<String>?): String = gson.toJson(value ?: emptyList<String>())

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun fromPourStepList(value: List<PourStep>?): String = gson.toJson(value ?: emptyList<PourStep>())

    @TypeConverter
    fun toPourStepList(value: String?): List<PourStep> {
        if (value.isNullOrBlank()) return emptyList()
        val type = object : TypeToken<List<PourStep>>() {}.type
        val raw: List<PourStep> = gson.fromJson(value, type) ?: emptyList()
        // Guard against Gson bypassing Kotlin default values on legacy JSON rows
        return raw.map { step ->
            @Suppress("USELESS_ELVIS")
            step.copy(
                durationSec = if (step.durationSec <= 0) 35 else step.durationSec,
                pourRateMlPerSec = if (step.pourRateMlPerSec <= 0f) 6.0f else step.pourRateMlPerSec,
                targetDrawdownSec = if (step.targetDrawdownSec <= 0) 30 else step.targetDrawdownSec,
                pourType = step.pourType ?: com.brewledger.app.data.local.entity.PourType.SPIRAL,
                agitation = step.agitation ?: AgitationLevel.LOW,
                note = step.note ?: ""
            )
        }
    }

    @TypeConverter
    fun fromAgitationLevel(value: AgitationLevel?): String = (value ?: AgitationLevel.LOW).name

    @TypeConverter
    fun toAgitationLevel(value: String?): AgitationLevel {
        return value?.let {
            runCatching { AgitationLevel.valueOf(it) }.getOrDefault(AgitationLevel.LOW)
        } ?: AgitationLevel.LOW
    }
}
