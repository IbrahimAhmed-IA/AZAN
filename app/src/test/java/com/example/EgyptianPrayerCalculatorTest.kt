package com.example

import com.example.domain.EgyptGovernorates
import com.example.domain.EgyptianPrayerCalculator
import com.example.domain.PrayerMinuteOffsets
import com.example.domain.PrayerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EgyptianPrayerCalculatorTest {

    @Test
    fun cairoWinterTimesMatchEgyptianSurveyAuthority() {
        val cairo = EgyptGovernorates.findById("cairo")
        val schedule = EgyptianPrayerCalculator.calculateForDate(
            year = 2026,
            month = 11,
            day = 28,
            latitude = cairo.latitude,
            longitude = cairo.longitude,
            isSummerTime = false
        )

        assertEquals(2, schedule.utcOffsetHours)
        val fajr = schedule.entryFor(PrayerType.FAJR)
        val sunrise = schedule.entryFor(PrayerType.SUNRISE)
        val dhuhr = schedule.entryFor(PrayerType.DHUHR)
        val asr = schedule.entryFor(PrayerType.ASR)
        val maghrib = schedule.entryFor(PrayerType.MAGHRIB)
        val isha = schedule.entryFor(PrayerType.ISHA)

        // Expected Cairo Nov 28 (Egyptian General Authority of Survey, Shafi'i, UTC+2):
        // Fajr ~04:59, Sunrise ~06:31, Dhuhr ~11:43, Asr ~14:36, Maghrib ~16:55, Isha ~18:17
        val fajrMin = fajr.hour24 * 60 + fajr.minute
        assertTrue("Fajr should be around 04:59, was ${fajr.hour24}:${fajr.minute}", fajrMin in (4 * 60 + 57)..(5 * 60 + 2))
        assertTrue("Sunrise should be around 06:31, was ${sunrise.hour24}:${sunrise.minute}", sunrise.hour24 == 6 && sunrise.minute in 29..33)
        assertTrue("Dhuhr should be around 11:43, was ${dhuhr.hour24}:${dhuhr.minute}", dhuhr.hour24 == 11 && dhuhr.minute in 41..45)
        assertTrue("Asr should be around 14:36, was ${asr.hour24}:${asr.minute}", asr.hour24 == 14 && asr.minute in 34..38)
        assertTrue("Maghrib should be around 16:55, was ${maghrib.hour24}:${maghrib.minute}", maghrib.hour24 == 16 && maghrib.minute in 53..57)
        assertTrue("Isha should be around 18:17, was ${isha.hour24}:${isha.minute}", isha.hour24 == 18 && isha.minute in 15..19)
    }

    @Test
    fun manualSummerTimeAddsExactlyOneHourToAllPrayers() {
        val cairo = EgyptGovernorates.findById("cairo")
        val winter = EgyptianPrayerCalculator.calculateForDate(
            year = 2026,
            month = 7,
            day = 15,
            latitude = cairo.latitude,
            longitude = cairo.longitude,
            isSummerTime = false
        )
        val summer = EgyptianPrayerCalculator.calculateForDate(
            year = 2026,
            month = 7,
            day = 15,
            latitude = cairo.latitude,
            longitude = cairo.longitude,
            isSummerTime = true
        )

        assertEquals(2, winter.utcOffsetHours)
        assertEquals(3, summer.utcOffsetHours)
        PrayerType.entries.forEach { type ->
            val w = winter.entryFor(type)
            val s = summer.entryFor(type)
            val wMin = w.hour24 * 60 + w.minute
            val sMin = s.hour24 * 60 + s.minute
            assertEquals("Summer should shift ${type.id} by +60 min", (wMin + 60) % (24 * 60), sMin)
        }
    }

    @Test
    fun manualMinuteOffsetsAreAppliedAccurately() {
        val cairo = EgyptGovernorates.findById("cairo")
        val base = EgyptianPrayerCalculator.calculateForDate(
            year = 2026,
            month = 11,
            day = 28,
            latitude = cairo.latitude,
            longitude = cairo.longitude,
            isSummerTime = false
        )
        val adjusted = EgyptianPrayerCalculator.calculateForDate(
            year = 2026,
            month = 11,
            day = 28,
            latitude = cairo.latitude,
            longitude = cairo.longitude,
            isSummerTime = false,
            offsets = PrayerMinuteOffsets(fajr = 3, maghrib = -2)
        )

        val baseFajr = base.entryFor(PrayerType.FAJR)
        val adjFajr = adjusted.entryFor(PrayerType.FAJR)
        assertEquals(baseFajr.hour24 * 60 + baseFajr.minute + 3, adjFajr.hour24 * 60 + adjFajr.minute)

        val baseMaghrib = base.entryFor(PrayerType.MAGHRIB)
        val adjMaghrib = adjusted.entryFor(PrayerType.MAGHRIB)
        assertEquals(baseMaghrib.hour24 * 60 + baseMaghrib.minute - 2, adjMaghrib.hour24 * 60 + adjMaghrib.minute)
    }

    @Test
    fun all27GovernoratesAndCairoQiblaBearingAreValid() {
        assertEquals(27, EgyptGovernorates.all.size)
        val cairo = EgyptGovernorates.findById("cairo")
        val bearing = EgyptGovernorates.calculateQiblaBearing(cairo.latitude, cairo.longitude)
        assertTrue("Cairo Qibla should be ~136 deg SE, was $bearing", bearing in 134.0..138.0)
    }
}
