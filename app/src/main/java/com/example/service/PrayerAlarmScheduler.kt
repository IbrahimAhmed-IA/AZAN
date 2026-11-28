package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.MuezzinSettings
import com.example.domain.EgyptGovernorates
import com.example.domain.EgyptianPrayerCalculator
import com.example.domain.PrayerType
import java.util.Calendar

object PrayerAlarmScheduler {

    private const val ADHAN_REQUEST_BASE = 3000
    private const val PRE_ALERT_REQUEST_BASE = 4000

    fun canScheduleExactAlarms(context: Context): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
    }

    /**
     * Schedules all upcoming Adhan and Pre-Prayer alerts for the next 24+ hours
     * using strict fixed UTC+2 (Winter) or UTC+3 (Summer) timestamps.
     */
    fun scheduleUpcomingAlarms(context: Context, settings: MuezzinSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelAllAlarms(context, alarmManager)

        val nowMillis = System.currentTimeMillis()
        val gov = EgyptGovernorates.findById(settings.governorateId)
        val cal = EgyptianPrayerCalculator.currentEgyptCalendar(nowMillis, settings.isSummerTime)

        val todaySchedule = EgyptianPrayerCalculator.calculateForDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = gov.latitude,
            longitude = gov.longitude,
            isSummerTime = settings.isSummerTime,
            offsets = settings.offsets
        )

        cal.add(Calendar.DAY_OF_MONTH, 1)
        val tomorrowSchedule = EgyptianPrayerCalculator.calculateForDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = gov.latitude,
            longitude = gov.longitude,
            isSummerTime = settings.isSummerTime,
            offsets = settings.offsets
        )

        val obligatoryPrayers = listOf(
            PrayerType.FAJR,
            PrayerType.DHUHR,
            PrayerType.ASR,
            PrayerType.MAGHRIB,
            PrayerType.ISHA
        )

        val canExact = canScheduleExactAlarms(context)

        obligatoryPrayers.forEachIndexed { index, prayerType ->
            if (!settings.enabledAdhanPrayers.contains(prayerType)) return@forEachIndexed

            val todayEntry = todaySchedule.entryFor(prayerType)
            val tomorrowEntry = tomorrowSchedule.entryFor(prayerType)
            val targetEntry = if (todayEntry.epochMillis > nowMillis + 2_000L) todayEntry else tomorrowEntry

            val adhanIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = PrayerAlarmReceiver.ACTION_TRIGGER_ADHAN
                putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_ID, prayerType.id)
                putExtra(PrayerAlarmReceiver.EXTRA_IS_PRE_ALERT, false)
            }
            val adhanPi = PendingIntent.getBroadcast(
                context,
                ADHAN_REQUEST_BASE + index,
                adhanIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleSingle(alarmManager, targetEntry.epochMillis, adhanPi, canExact)

            // Optional Pre-Prayer Reminder ("اقترب موعد الصلاة")
            if (settings.prePrayerAlertMinutes > 0) {
                val leadMillis = settings.prePrayerAlertMinutes * 60_000L
                val todayPre = todayEntry.epochMillis - leadMillis
                val tomorrowPre = tomorrowEntry.epochMillis - leadMillis
                val targetPre = if (todayPre > nowMillis + 2_000L) todayPre else tomorrowPre

                val preIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    action = PrayerAlarmReceiver.ACTION_TRIGGER_PRE_ALERT
                    putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_ID, prayerType.id)
                    putExtra(PrayerAlarmReceiver.EXTRA_IS_PRE_ALERT, true)
                }
                val prePi = PendingIntent.getBroadcast(
                    context,
                    PRE_ALERT_REQUEST_BASE + index,
                    preIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleSingle(alarmManager, targetPre, prePi, canExact)
            }
        }
    }

    private fun scheduleSingle(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent,
        canExact: Boolean
    ) {
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun cancelAllAlarms(context: Context, alarmManager: AlarmManager) {
        for (i in 0..4) {
            val adhanPi = PendingIntent.getBroadcast(
                context,
                ADHAN_REQUEST_BASE + i,
                Intent(context, PrayerAlarmReceiver::class.java).apply {
                    action = PrayerAlarmReceiver.ACTION_TRIGGER_ADHAN
                },
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (adhanPi != null) alarmManager.cancel(adhanPi)

            val prePi = PendingIntent.getBroadcast(
                context,
                PRE_ALERT_REQUEST_BASE + i,
                Intent(context, PrayerAlarmReceiver::class.java).apply {
                    action = PrayerAlarmReceiver.ACTION_TRIGGER_PRE_ALERT
                },
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (prePi != null) alarmManager.cancel(prePi)
        }
    }
}
