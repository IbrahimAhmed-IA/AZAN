package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.EgyptGovernorates
import com.example.domain.PrayerMinuteOffsets
import com.example.domain.PrayerType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.muezzinDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "muezzin_egypt_offline_prefs"
)

data class MuezzinSettings(
    val governorateId: String = EgyptGovernorates.DEFAULT_ID,
    val isSummerTime: Boolean = false, // Strictly manual: false = UTC+2 (Winter), true = UTC+3 (Summer)
    val offsets: PrayerMinuteOffsets = PrayerMinuteOffsets(),
    val enabledAdhanPrayers: Set<PrayerType> = setOf(
        PrayerType.FAJR,
        PrayerType.DHUHR,
        PrayerType.ASR,
        PrayerType.MAGHRIB,
        PrayerType.ISHA
    ),
    val adhanVolume: Float = 0.9f,
    val customAudioUri: String? = null,
    val customAudioName: String? = null,
    val prePrayerAlertMinutes: Int = 10, // 0 = Off, 5, 10, 15 minutes before prayer
    val hijriDayOffset: Int = 0, // -2..+2
    val use24HourFormat: Boolean = false,
    val tasbihPresetIndex: Int = 0,
    val tasbihCurrentCount: Int = 0,
    val tasbihTotalCount: Int = 0
)

class MuezzinPreferencesRepository(private val context: Context) {

    private object Keys {
        val GOVERNORATE_ID = stringPreferencesKey("governorate_id")
        val IS_SUMMER_TIME = booleanPreferencesKey("is_summer_time")
        val OFFSET_FAJR = intPreferencesKey("offset_fajr")
        val OFFSET_SUNRISE = intPreferencesKey("offset_sunrise")
        val OFFSET_DHUHR = intPreferencesKey("offset_dhuhr")
        val OFFSET_ASR = intPreferencesKey("offset_asr")
        val OFFSET_MAGHRIB = intPreferencesKey("offset_maghrib")
        val OFFSET_ISHA = intPreferencesKey("offset_isha")

        val ENABLED_FAJR = booleanPreferencesKey("enabled_fajr")
        val ENABLED_DHUHR = booleanPreferencesKey("enabled_dhuhr")
        val ENABLED_ASR = booleanPreferencesKey("enabled_asr")
        val ENABLED_MAGHRIB = booleanPreferencesKey("enabled_maghrib")
        val ENABLED_ISHA = booleanPreferencesKey("enabled_isha")

        val ADHAN_VOLUME = floatPreferencesKey("adhan_volume")
        val CUSTOM_AUDIO_URI = stringPreferencesKey("custom_audio_uri")
        val CUSTOM_AUDIO_NAME = stringPreferencesKey("custom_audio_name")
        val PRE_PRAYER_MINUTES = intPreferencesKey("pre_prayer_minutes")
        val HIJRI_DAY_OFFSET = intPreferencesKey("hijri_day_offset")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")

        val TASBIH_PRESET_INDEX = intPreferencesKey("tasbih_preset_index")
        val TASBIH_CURRENT_COUNT = intPreferencesKey("tasbih_current_count")
        val TASBIH_TOTAL_COUNT = intPreferencesKey("tasbih_total_count")
    }

    val settingsFlow: Flow<MuezzinSettings> = context.muezzinDataStore.data.map { prefs ->
        val enabled = buildSet {
            if (prefs[Keys.ENABLED_FAJR] ?: true) add(PrayerType.FAJR)
            if (prefs[Keys.ENABLED_DHUHR] ?: true) add(PrayerType.DHUHR)
            if (prefs[Keys.ENABLED_ASR] ?: true) add(PrayerType.ASR)
            if (prefs[Keys.ENABLED_MAGHRIB] ?: true) add(PrayerType.MAGHRIB)
            if (prefs[Keys.ENABLED_ISHA] ?: true) add(PrayerType.ISHA)
        }
        MuezzinSettings(
            governorateId = prefs[Keys.GOVERNORATE_ID] ?: EgyptGovernorates.DEFAULT_ID,
            isSummerTime = prefs[Keys.IS_SUMMER_TIME] ?: false,
            offsets = PrayerMinuteOffsets(
                fajr = prefs[Keys.OFFSET_FAJR] ?: 0,
                sunrise = prefs[Keys.OFFSET_SUNRISE] ?: 0,
                dhuhr = prefs[Keys.OFFSET_DHUHR] ?: 0,
                asr = prefs[Keys.OFFSET_ASR] ?: 0,
                maghrib = prefs[Keys.OFFSET_MAGHRIB] ?: 0,
                isha = prefs[Keys.OFFSET_ISHA] ?: 0
            ),
            enabledAdhanPrayers = enabled,
            adhanVolume = (prefs[Keys.ADHAN_VOLUME] ?: 0.9f).coerceIn(0f, 1f),
            customAudioUri = prefs[Keys.CUSTOM_AUDIO_URI],
            customAudioName = prefs[Keys.CUSTOM_AUDIO_NAME],
            prePrayerAlertMinutes = prefs[Keys.PRE_PRAYER_MINUTES] ?: 10,
            hijriDayOffset = (prefs[Keys.HIJRI_DAY_OFFSET] ?: 0).coerceIn(-2, 2),
            use24HourFormat = prefs[Keys.USE_24_HOUR] ?: false,
            tasbihPresetIndex = prefs[Keys.TASBIH_PRESET_INDEX] ?: 0,
            tasbihCurrentCount = prefs[Keys.TASBIH_CURRENT_COUNT] ?: 0,
            tasbihTotalCount = prefs[Keys.TASBIH_TOTAL_COUNT] ?: 0
        )
    }

    suspend fun getCurrentSettings(): MuezzinSettings = settingsFlow.first()

    suspend fun setGovernorate(governorateId: String) {
        context.muezzinDataStore.edit { it[Keys.GOVERNORATE_ID] = governorateId }
    }

    suspend fun setSummerTime(isSummer: Boolean) {
        context.muezzinDataStore.edit { it[Keys.IS_SUMMER_TIME] = isSummer }
    }

    suspend fun setPrayerOffset(type: PrayerType, minutes: Int) {
        val clamped = minutes.coerceIn(-30, 30)
        context.muezzinDataStore.edit { prefs ->
            when (type) {
                PrayerType.FAJR -> prefs[Keys.OFFSET_FAJR] = clamped
                PrayerType.SUNRISE -> prefs[Keys.OFFSET_SUNRISE] = clamped
                PrayerType.DHUHR -> prefs[Keys.OFFSET_DHUHR] = clamped
                PrayerType.ASR -> prefs[Keys.OFFSET_ASR] = clamped
                PrayerType.MAGHRIB -> prefs[Keys.OFFSET_MAGHRIB] = clamped
                PrayerType.ISHA -> prefs[Keys.OFFSET_ISHA] = clamped
            }
        }
    }

    suspend fun resetAllOffsets() {
        context.muezzinDataStore.edit { prefs ->
            prefs[Keys.OFFSET_FAJR] = 0
            prefs[Keys.OFFSET_SUNRISE] = 0
            prefs[Keys.OFFSET_DHUHR] = 0
            prefs[Keys.OFFSET_ASR] = 0
            prefs[Keys.OFFSET_MAGHRIB] = 0
            prefs[Keys.OFFSET_ISHA] = 0
        }
    }

    suspend fun togglePrayerAdhan(type: PrayerType, enabled: Boolean) {
        context.muezzinDataStore.edit { prefs ->
            when (type) {
                PrayerType.FAJR -> prefs[Keys.ENABLED_FAJR] = enabled
                PrayerType.DHUHR -> prefs[Keys.ENABLED_DHUHR] = enabled
                PrayerType.ASR -> prefs[Keys.ENABLED_ASR] = enabled
                PrayerType.MAGHRIB -> prefs[Keys.ENABLED_MAGHRIB] = enabled
                PrayerType.ISHA -> prefs[Keys.ENABLED_ISHA] = enabled
                PrayerType.SUNRISE -> Unit
            }
        }
    }

    suspend fun setAdhanVolume(volume: Float) {
        context.muezzinDataStore.edit { it[Keys.ADHAN_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setCustomAudio(uri: String?, displayName: String?) {
        context.muezzinDataStore.edit { prefs ->
            if (uri == null) {
                prefs.remove(Keys.CUSTOM_AUDIO_URI)
                prefs.remove(Keys.CUSTOM_AUDIO_NAME)
            } else {
                prefs[Keys.CUSTOM_AUDIO_URI] = uri
                prefs[Keys.CUSTOM_AUDIO_NAME] = displayName ?: "ملف صوتي مخصص"
            }
        }
    }

    suspend fun setPrePrayerAlertMinutes(minutes: Int) {
        context.muezzinDataStore.edit { it[Keys.PRE_PRAYER_MINUTES] = minutes.coerceIn(0, 30) }
    }

    suspend fun setHijriDayOffset(offset: Int) {
        context.muezzinDataStore.edit { it[Keys.HIJRI_DAY_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun setUse24HourFormat(use24Hour: Boolean) {
        context.muezzinDataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }

    suspend fun updateTasbih(presetIndex: Int, currentCount: Int, totalCount: Int) {
        context.muezzinDataStore.edit { prefs ->
            prefs[Keys.TASBIH_PRESET_INDEX] = presetIndex
            prefs[Keys.TASBIH_CURRENT_COUNT] = currentCount
            prefs[Keys.TASBIH_TOTAL_COUNT] = totalCount
        }
    }
}
