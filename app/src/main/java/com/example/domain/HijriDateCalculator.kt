package com.example.domain

import java.util.Calendar
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthNameAr: String
) {
    fun formatArabic(): String = "$day $monthNameAr $year هـ"
}

/**
 * Pure offline Hijri & Arabic Gregorian date converter (Kuwaiti / Tabular Islamic algorithm)
 * with optional manual day offset (-2..+2) to match Egypt's Dar al-Ifta moon sighting.
 */
object HijriDateCalculator {

    private val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val gregorianMonthsAr = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val weekDaysAr = mapOf(
        Calendar.SATURDAY to "السبت",
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الاثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة"
    )

    fun gregorianMonthName(month1Based: Int): String =
        gregorianMonthsAr.getOrElse(month1Based - 1) { "" }

    fun formatGregorianArabic(calendar: Calendar): String {
        val dayName = weekDaysAr[calendar.get(Calendar.DAY_OF_WEEK)] ?: ""
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val monthName = gregorianMonthName(calendar.get(Calendar.MONTH) + 1)
        val year = calendar.get(Calendar.YEAR)
        return "$dayName، $day $monthName $year م"
    }

    fun gregorianToHijri(year: Int, month: Int, day: Int, dayOffset: Int = 0): HijriDate {
        // Compute Julian Day Number (integer noon-based) + user manual adjustment
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        val jdn = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045 + dayOffset

        val l0 = jdn - 1948440 + 10632
        val n = floor((l0 - 1) / 10631.0).toInt()
        val l1 = l0 - 10631 * n + 354
        val j = (floor((10985 - l1) / 5316.0).toInt()) * (floor((50 * l1) / 17719.0).toInt()) +
            (floor(l1 / 5670.0).toInt()) * (floor((43 * l1) / 15238.0).toInt())
        val l2 = l1 - (floor((30 - j) / 15.0).toInt()) * (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) * (floor((15238 * j) / 43.0).toInt()) + 29
        val hMonth = floor((24 * l2) / 709.0).toInt().coerceIn(1, 12)
        val hDay = (l2 - floor((709 * hMonth) / 24.0).toInt()).coerceIn(1, 30)
        val hYear = 30 * n + j - 30

        return HijriDate(
            day = hDay,
            month = hMonth,
            year = hYear,
            monthNameAr = hijriMonthsAr[hMonth - 1]
        )
    }
}
