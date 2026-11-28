package com.example.domain

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerType(
    val id: String,
    val nameAr: String,
    val isObligatoryPrayer: Boolean
) {
    FAJR("fajr", "الفجر", true),
    SUNRISE("sunrise", "الشروق", false),
    DHUHR("dhuhr", "الظهر", true),
    ASR("asr", "العصر", true),
    MAGHRIB("maghrib", "المغرب", true),
    ISHA("isha", "العشاء", true);

    companion object {
        fun fromId(id: String?): PrayerType? = entries.firstOrNull { it.id == id }
    }
}

data class PrayerMinuteOffsets(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    fun offsetFor(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajr
        PrayerType.SUNRISE -> sunrise
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }
}

data class PrayerTimeEntry(
    val type: PrayerType,
    val hour24: Int,
    val minute: Int,
    val epochMillis: Long
)

data class DailyPrayerSchedule(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,
    val utcOffsetHours: Int, // Strictly 2 (Winter) or 3 (Summer)
    val prayers: List<PrayerTimeEntry>,
    val midnightHour: Int,
    val midnightMinute: Int,
    val lastThirdHour: Int,
    val lastThirdMinute: Int
) {
    fun entryFor(type: PrayerType): PrayerTimeEntry = prayers.first { it.type == type }
}

/**
 * 100% Offline Astronomical Prayer Times Engine for Egypt.
 *
 * Method: Egyptian General Authority of Survey (الهيئة المصرية العامة للمساحة)
 * - Fajr angle: 19.5 degrees below horizon
 * - Isha angle: 17.5 degrees below horizon
 * - Asr method: Shafi'i / Jumhur (shadow factor = 1.0)
 * - Sunrise / Maghrib: 0.833 degrees (refraction + solar semi-diameter)
 *
 * Strictly ignores OS automatic DST and device local timezone by evaluating all
 * timestamps against fixed GMT+02:00 (Winter) or GMT+03:00 (Summer).
 */
object EgyptianPrayerCalculator {

    private const val FAJR_ANGLE = 19.5
    private const val ISHA_ANGLE = 17.5
    private const val SUNRISE_SUNSET_ANGLE = 0.833
    private const val SHAFI_ASR_FACTOR = 1.0

    fun fixedEgyptTimeZone(isSummerTime: Boolean): TimeZone {
        return TimeZone.getTimeZone(if (isSummerTime) "GMT+03:00" else "GMT+02:00")
    }

    fun effectiveUtcOffsetHours(isSummerTime: Boolean): Int = if (isSummerTime) 3 else 2

    fun currentEgyptCalendar(nowMillis: Long, isSummerTime: Boolean): Calendar {
        return Calendar.getInstance(fixedEgyptTimeZone(isSummerTime)).apply {
            timeInMillis = nowMillis
        }
    }

    fun calculateForDate(
        year: Int,
        month: Int, // 1..12
        day: Int,
        latitude: Double,
        longitude: Double,
        isSummerTime: Boolean,
        offsets: PrayerMinuteOffsets = PrayerMinuteOffsets()
    ): DailyPrayerSchedule {
        val utcOffset = effectiveUtcOffsetHours(isSummerTime)
        val tz = fixedEgyptTimeZone(isSummerTime)

        // Julian Date at 0h UT adjusted for longitude
        val jDate = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        // Initial approximate day fractions for iterative refinement
        var fajr = 5.0 / 24.0
        var sunrise = 6.0 / 24.0
        var dhuhr = 12.0 / 24.0
        var asr = 15.0 / 24.0
        var maghrib = 18.0 / 24.0
        var isha = 19.5 / 24.0

        // Two astronomical refinement passes for sub-minute accuracy
        repeat(2) {
            fajr = sunAngleTime(jDate + fajr, FAJR_ANGLE, latitude, isMorning = true) / 24.0
            sunrise = sunAngleTime(jDate + sunrise, SUNRISE_SUNSET_ANGLE, latitude, isMorning = true) / 24.0
            dhuhr = computeMidDay(jDate + dhuhr) / 24.0
            asr = computeAsrTime(jDate + asr, SHAFI_ASR_FACTOR, latitude) / 24.0
            maghrib = sunAngleTime(jDate + maghrib, SUNRISE_SUNSET_ANGLE, latitude, isMorning = false) / 24.0
            isha = sunAngleTime(jDate + isha, ISHA_ANGLE, latitude, isMorning = false) / 24.0
        }

        // Convert fractional days to local fixed-offset hours (base UTC+2 + manual Summer +1)
        val tzShift = utcOffset.toDouble() - longitude / 15.0

        val rawHours = mapOf(
            PrayerType.FAJR to (fajr * 24.0 + tzShift),
            PrayerType.SUNRISE to (sunrise * 24.0 + tzShift),
            PrayerType.DHUHR to (dhuhr * 24.0 + tzShift),
            PrayerType.ASR to (asr * 24.0 + tzShift),
            PrayerType.MAGHRIB to (maghrib * 24.0 + tzShift),
            PrayerType.ISHA to (isha * 24.0 + tzShift)
        )

        val entries = PrayerType.entries.map { type ->
            val baseMinutes = (rawHours.getValue(type) * 60.0).roundToInt()
            val adjustedMinutes = normalizeDayMinutes(baseMinutes + offsets.offsetFor(type))
            val h = adjustedMinutes / 60
            val m = adjustedMinutes % 60
            val epoch = buildFixedEpochMillis(year, month, day, h, m, tz)
            PrayerTimeEntry(
                type = type,
                hour24 = h,
                minute = m,
                epochMillis = epoch
            )
        }

        // Spiritual night timings: Islamic Midnight & Last Third of Night (between Maghrib and Fajr)
        val maghribMin = entries.first { it.type == PrayerType.MAGHRIB }.let { it.hour24 * 60 + it.minute }
        val fajrMin = entries.first { it.type == PrayerType.FAJR }.let { it.hour24 * 60 + it.minute }
        val nightDurationMinutes = ((fajrMin + 24 * 60) - maghribMin) % (24 * 60)
        val midnightMin = (maghribMin + nightDurationMinutes / 2) % (24 * 60)
        val lastThirdMin = (maghribMin + (nightDurationMinutes * 2) / 3) % (24 * 60)

        return DailyPrayerSchedule(
            year = year,
            month = month,
            day = day,
            utcOffsetHours = utcOffset,
            prayers = entries,
            midnightHour = midnightMin / 60,
            midnightMinute = midnightMin % 60,
            lastThirdHour = lastThirdMin / 60,
            lastThirdMinute = lastThirdMin % 60
        )
    }

    private fun buildFixedEpochMillis(
        year: Int,
        month: Int,
        day: Int,
        hour24: Int,
        minute: Int,
        tz: TimeZone
    ): Long {
        return Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun normalizeDayMinutes(minutes: Int): Int {
        val m = minutes % (24 * 60)
        return if (m < 0) m + 24 * 60 else m
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private data class SolarPosition(val declinationDeg: Double, val equationOfTimeHours: Double)

    private fun sunPosition(jd: Double): SolarPosition {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqt = q / 15.0 - fixHour(ra)
        return SolarPosition(declinationDeg = decl, equationOfTimeHours = eqt)
    }

    private fun computeMidDay(jd: Double): Double {
        val eqt = sunPosition(jd).equationOfTimeHours
        return fixHour(12.0 - eqt)
    }

    private fun sunAngleTime(jd: Double, angleDegBelowHorizon: Double, latitude: Double, isMorning: Boolean): Double {
        val decl = sunPosition(jd).declinationDeg
        val noon = computeMidDay(jd)
        val numerator = -sinDeg(angleDegBelowHorizon) - sinDeg(decl) * sinDeg(latitude)
        val denominator = cosDeg(decl) * cosDeg(latitude)
        val cosHourAngle = (numerator / denominator).coerceIn(-1.0, 1.0)
        val hourAngle = acosDeg(cosHourAngle) / 15.0
        return if (isMorning) noon - hourAngle else noon + hourAngle
    }

    private fun computeAsrTime(jd: Double, shadowFactor: Double, latitude: Double): Double {
        val decl = sunPosition(jd).declinationDeg
        val noon = computeMidDay(jd)
        val altitudeDeg = acotDeg(shadowFactor + tanDeg(abs(latitude - decl)))
        val numerator = sinDeg(altitudeDeg) - sinDeg(decl) * sinDeg(latitude)
        val denominator = cosDeg(decl) * cosDeg(latitude)
        val cosHourAngle = (numerator / denominator).coerceIn(-1.0, 1.0)
        val hourAngle = acosDeg(cosHourAngle) / 15.0
        return noon + hourAngle
    }

    private fun sinDeg(deg: Double): Double = sin(Math.toRadians(deg))
    private fun cosDeg(deg: Double): Double = cos(Math.toRadians(deg))
    private fun tanDeg(deg: Double): Double = tan(Math.toRadians(deg))
    private fun asinDeg(x: Double): Double = Math.toDegrees(asin(x))
    private fun acosDeg(x: Double): Double = Math.toDegrees(acos(x))
    private fun atan2Deg(y: Double, x: Double): Double = Math.toDegrees(atan2(y, x))
    private fun acotDeg(x: Double): Double = Math.toDegrees(atan(1.0 / x))

    private fun fixAngle(angle: Double): Double {
        var a = angle - 360.0 * floor(angle / 360.0)
        if (a < 0) a += 360.0
        return a
    }

    private fun fixHour(hour: Double): Double {
        var h = hour - 24.0 * floor(hour / 24.0)
        if (h < 0) h += 24.0
        return h
    }

    fun formatTime(hour24: Int, minute: Int, use24Hour: Boolean): String {
        return if (use24Hour) {
            "%02d:%02d".format(hour24, minute)
        } else {
            val period = if (hour24 < 12) "ص" else "م"
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            "%d:%02d %s".format(hour12, minute, period)
        }
    }

    fun formatClockWithSeconds(hour24: Int, minute: Int, second: Int, use24Hour: Boolean): Pair<String, String> {
        return if (use24Hour) {
            "%02d:%02d:%02d".format(hour24, minute, second) to ""
        } else {
            val period = if (hour24 < 12) "صباحاً" else "مساءً"
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            "%02d:%02d:%02d".format(hour12, minute, second) to period
        }
    }

    fun formatCountdown(remainingMillis: Long): String {
        val totalSeconds = (remainingMillis.coerceAtLeast(0L) / 1000L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return "%02d:%02d:%02d".format(hours, minutes, seconds)
    }
}
