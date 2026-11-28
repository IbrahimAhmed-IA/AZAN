package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.MuezzinPreferencesRepository
import com.example.data.MuezzinSettings
import com.example.domain.AdhkarData
import com.example.domain.DailyPrayerSchedule
import com.example.domain.EgyptGovernorates
import com.example.domain.EgyptianPrayerCalculator
import com.example.domain.Governorate
import com.example.domain.HijriDate
import com.example.domain.HijriDateCalculator
import com.example.domain.PrayerTimeEntry
import com.example.domain.PrayerType
import com.example.service.AdhanAudioController
import com.example.service.AdhanPlaybackService
import com.example.service.AudioPlaybackState
import com.example.service.PrayerAlarmScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class MuezzinUiState(
    val settings: MuezzinSettings = MuezzinSettings(),
    val governorate: Governorate = EgyptGovernorates.all.first(),
    val clockTimeFormatted: String = "--:--:--",
    val clockPeriodAr: String = "",
    val gregorianDateAr: String = "",
    val hijriDate: HijriDate = HijriDate(1, 1, 1448, "محرم"),
    val todaySchedule: DailyPrayerSchedule? = null,
    val nextPrayer: PrayerTimeEntry? = null,
    val isNextPrayerTomorrow: Boolean = false,
    val countdownFormatted: String = "00:00:00",
    val progressBetweenPrayers: Float = 0f,
    val qiblaBearingDeg: Double = 136.0,
    val playbackState: AudioPlaybackState = AudioPlaybackState(),
    val exactAlarmsAllowed: Boolean = true
)

class MuezzinViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = MuezzinPreferencesRepository(appContext)
    private val tickerMillis = MutableStateFlow(System.currentTimeMillis())

    // Guard to avoid double-triggering Adhan/Pre-alert during the same minute while app is open
    private var lastForegroundAdhanKey: String? = null
    private var lastForegroundPreAlertKey: String? = null

    val uiState: StateFlow<MuezzinUiState> = combine(
        repository.settingsFlow,
        tickerMillis,
        AdhanAudioController.state
    ) { settings, nowMillis, playback ->
        buildUiState(settings, nowMillis, playback)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MuezzinUiState()
    )

    init {
        // 1-second live Egypt clock ticker & in-app exact second Adhan check
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                tickerMillis.value = now
                checkInAppPrayerTrigger(now)
                delay(1_000L)
            }
        }

        // Automatically reschedule offline alarms whenever relevant settings change
        viewModelScope.launch {
            var lastScheduleSignature: String? = null
            repository.settingsFlow.collect { settings ->
                val sig = listOf(
                    settings.governorateId,
                    settings.isSummerTime,
                    settings.offsets,
                    settings.enabledAdhanPrayers,
                    settings.prePrayerAlertMinutes
                ).joinToString("|")
                if (sig != lastScheduleSignature) {
                    lastScheduleSignature = sig
                    PrayerAlarmScheduler.scheduleUpcomingAlarms(appContext, settings)
                }
            }
        }
    }

    private fun buildUiState(
        settings: MuezzinSettings,
        nowMillis: Long,
        playback: AudioPlaybackState
    ): MuezzinUiState {
        val gov = EgyptGovernorates.findById(settings.governorateId)
        val cal = EgyptianPrayerCalculator.currentEgyptCalendar(nowMillis, settings.isSummerTime)
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)

        val (clockMain, clockPeriod) = EgyptianPrayerCalculator.formatClockWithSeconds(
            hour24 = hour,
            minute = minute,
            second = second,
            use24Hour = settings.use24HourFormat
        )
        val gregorianAr = HijriDateCalculator.formatGregorianArabic(cal)
        val hijri = HijriDateCalculator.gregorianToHijri(year, month, day, settings.hijriDayOffset)

        val todaySchedule = EgyptianPrayerCalculator.calculateForDate(
            year = year,
            month = month,
            day = day,
            latitude = gov.latitude,
            longitude = gov.longitude,
            isSummerTime = settings.isSummerTime,
            offsets = settings.offsets
        )

        val tomorrowCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrowSchedule = EgyptianPrayerCalculator.calculateForDate(
            year = tomorrowCal.get(Calendar.YEAR),
            month = tomorrowCal.get(Calendar.MONTH) + 1,
            day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
            latitude = gov.latitude,
            longitude = gov.longitude,
            isSummerTime = settings.isSummerTime,
            offsets = settings.offsets
        )

        val upcomingToday = todaySchedule.prayers.firstOrNull { it.epochMillis > nowMillis }
        val isTomorrow = upcomingToday == null
        val nextPrayer = upcomingToday ?: tomorrowSchedule.entryFor(PrayerType.FAJR)

        val prevPrayerMillis = if (isTomorrow) {
            todaySchedule.entryFor(PrayerType.ISHA).epochMillis
        } else {
            val idx = todaySchedule.prayers.indexOfFirst { it.type == nextPrayer.type }
            if (idx > 0) {
                todaySchedule.prayers[idx - 1].epochMillis
            } else {
                val yesterdayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -1) }
                EgyptianPrayerCalculator.calculateForDate(
                    year = yesterdayCal.get(Calendar.YEAR),
                    month = yesterdayCal.get(Calendar.MONTH) + 1,
                    day = yesterdayCal.get(Calendar.DAY_OF_MONTH),
                    latitude = gov.latitude,
                    longitude = gov.longitude,
                    isSummerTime = settings.isSummerTime,
                    offsets = settings.offsets
                ).entryFor(PrayerType.ISHA).epochMillis
            }
        }

        val totalSpan = (nextPrayer.epochMillis - prevPrayerMillis).coerceAtLeast(1L)
        val elapsed = (nowMillis - prevPrayerMillis).coerceIn(0L, totalSpan)
        val progress = (elapsed.toFloat() / totalSpan.toFloat()).coerceIn(0f, 1f)

        val remainingMillis = (nextPrayer.epochMillis - nowMillis).coerceAtLeast(0L)
        val countdown = EgyptianPrayerCalculator.formatCountdown(remainingMillis)
        val qibla = EgyptGovernorates.calculateQiblaBearing(gov.latitude, gov.longitude)

        return MuezzinUiState(
            settings = settings,
            governorate = gov,
            clockTimeFormatted = clockMain,
            clockPeriodAr = clockPeriod,
            gregorianDateAr = gregorianAr,
            hijriDate = hijri,
            todaySchedule = todaySchedule,
            nextPrayer = nextPrayer,
            isNextPrayerTomorrow = isTomorrow,
            countdownFormatted = countdown,
            progressBetweenPrayers = progress,
            qiblaBearingDeg = qibla,
            playbackState = playback,
            exactAlarmsAllowed = PrayerAlarmScheduler.canScheduleExactAlarms(appContext)
        )
    }

    private fun checkInAppPrayerTrigger(nowMillis: Long) {
        val state = uiState.value
        val schedule = state.todaySchedule ?: return
        val settings = state.settings
        val tzText = if (settings.isSummerTime) "UTC+3" else "UTC+2"

        schedule.prayers
            .filter { it.type.isObligatoryPrayer && settings.enabledAdhanPrayers.contains(it.type) }
            .forEach { entry ->
                val diff = nowMillis - entry.epochMillis
                val adhanKey = "${schedule.year}-${schedule.month}-${schedule.day}-${entry.type.id}"
                if (diff in 0L..2_500L && lastForegroundAdhanKey != adhanKey && !AdhanAudioController.state.value.isPlaying) {
                    lastForegroundAdhanKey = adhanKey
                    val title = appContext.getString(R.string.notification_prayer_title, entry.type.nameAr)
                    val body = appContext.getString(R.string.notification_prayer_body, state.governorate.nameAr, tzText)
                    AdhanPlaybackService.startAdhan(
                        context = appContext,
                        title = title,
                        body = body,
                        volume = settings.adhanVolume,
                        customAudioUri = settings.customAudioUri,
                        labelAr = "أذان ${entry.type.nameAr}"
                    )
                }

                if (settings.prePrayerAlertMinutes > 0) {
                    val preTime = entry.epochMillis - settings.prePrayerAlertMinutes * 60_000L
                    val preDiff = nowMillis - preTime
                    val preKey = "pre-$adhanKey-${settings.prePrayerAlertMinutes}"
                    if (preDiff in 0L..2_500L && lastForegroundPreAlertKey != preKey && !AdhanAudioController.state.value.isPlaying) {
                        lastForegroundPreAlertKey = preKey
                        val title = appContext.getString(R.string.notification_pre_alert_title, entry.type.nameAr)
                        val body = appContext.getString(
                            R.string.notification_pre_alert_body,
                            settings.prePrayerAlertMinutes,
                            entry.type.nameAr,
                            state.governorate.nameAr
                        )
                        AdhanPlaybackService.startPreAlert(
                            context = appContext,
                            title = title,
                            body = body,
                            volume = settings.adhanVolume,
                            labelAr = title
                        )
                    }
                }
            }
    }

    fun selectGovernorate(governorateId: String) {
        viewModelScope.launch { repository.setGovernorate(governorateId) }
    }

    fun setSummerTime(isSummer: Boolean) {
        viewModelScope.launch { repository.setSummerTime(isSummer) }
    }

    fun adjustPrayerOffset(type: PrayerType, deltaMinutes: Int) {
        val current = uiState.value.settings.offsets.offsetFor(type)
        viewModelScope.launch { repository.setPrayerOffset(type, current + deltaMinutes) }
    }

    fun resetAllOffsets() {
        viewModelScope.launch { repository.resetAllOffsets() }
    }

    fun togglePrayerAdhan(type: PrayerType) {
        if (!type.isObligatoryPrayer) return
        val currentlyEnabled = uiState.value.settings.enabledAdhanPrayers.contains(type)
        viewModelScope.launch { repository.togglePrayerAdhan(type, !currentlyEnabled) }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        AdhanAudioController.updateVolumeLive(clamped)
        viewModelScope.launch { repository.setAdhanVolume(clamped) }
    }

    fun setPrePrayerAlertMinutes(minutes: Int) {
        viewModelScope.launch { repository.setPrePrayerAlertMinutes(minutes) }
    }

    fun setHijriDayOffset(offset: Int) {
        viewModelScope.launch { repository.setHijriDayOffset(offset) }
    }

    fun setUse24HourFormat(use24Hour: Boolean) {
        viewModelScope.launch { repository.setUse24HourFormat(use24Hour) }
    }

    fun testAdhan() {
        val settings = uiState.value.settings
        AdhanPlaybackService.startAdhan(
            context = appContext,
            title = appContext.getString(R.string.adhan_playing_now),
            body = settings.customAudioName ?: appContext.getString(R.string.default_audio_name),
            volume = settings.adhanVolume,
            customAudioUri = settings.customAudioUri,
            labelAr = "تجربة الأذان"
        )
    }

    fun testPrePrayerAlert() {
        val settings = uiState.value.settings
        AdhanPlaybackService.startPreAlert(
            context = appContext,
            title = appContext.getString(R.string.pre_alert_playing_now),
            body = "تنبيه صوتي مرفق قبل دخول وقت الصلاة",
            volume = settings.adhanVolume,
            labelAr = "تنبيه: اقترب موعد الصلاة"
        )
    }

    fun stopAudio() {
        AdhanPlaybackService.stop(appContext)
    }

    fun onCustomAudioPicked(uri: Uri) {
        try {
            appContext.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
        }
        val displayName = resolveFileName(uri) ?: "ملف صوتي مخصص"
        viewModelScope.launch {
            repository.setCustomAudio(uri.toString(), displayName)
        }
    }

    fun restoreDefaultAudio() {
        viewModelScope.launch {
            repository.setCustomAudio(null, null)
        }
    }

    fun incrementTasbih() {
        val settings = uiState.value.settings
        val preset = AdhkarData.tasbihPresets.getOrElse(settings.tasbihPresetIndex) {
            AdhkarData.tasbihPresets.first()
        }
        val nextCount = if (settings.tasbihCurrentCount + 1 >= preset.targetCount) {
            0
        } else {
            settings.tasbihCurrentCount + 1
        }
        viewModelScope.launch {
            repository.updateTasbih(
                presetIndex = settings.tasbihPresetIndex,
                currentCount = nextCount,
                totalCount = settings.tasbihTotalCount + 1
            )
        }
    }

    fun selectTasbihPreset(index: Int) {
        val settings = uiState.value.settings
        viewModelScope.launch {
            repository.updateTasbih(
                presetIndex = index.coerceIn(0, AdhkarData.tasbihPresets.lastIndex),
                currentCount = 0,
                totalCount = settings.tasbihTotalCount
            )
        }
    }

    fun resetTasbihCurrent() {
        val settings = uiState.value.settings
        viewModelScope.launch {
            repository.updateTasbih(
                presetIndex = settings.tasbihPresetIndex,
                currentCount = 0,
                totalCount = settings.tasbihTotalCount
            )
        }
    }

    fun calculateScheduleForDate(year: Int, month: Int, day: Int): DailyPrayerSchedule {
        val state = uiState.value
        return EgyptianPrayerCalculator.calculateForDate(
            year = year,
            month = month,
            day = day,
            latitude = state.governorate.latitude,
            longitude = state.governorate.longitude,
            isSummerTime = state.settings.isSummerTime,
            offsets = state.settings.offsets
        )
    }

    private fun resolveFileName(uri: Uri): String? {
        return try {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        } catch (_: Exception) {
            null
        }
    }
}
