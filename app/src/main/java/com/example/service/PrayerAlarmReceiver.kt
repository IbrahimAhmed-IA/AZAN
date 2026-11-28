package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.R
import com.example.data.MuezzinPreferencesRepository
import com.example.domain.EgyptGovernorates
import com.example.domain.PrayerType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerId = intent.getStringExtra(EXTRA_PRAYER_ID)
        val isPreAlert = intent.getBooleanExtra(EXTRA_IS_PRE_ALERT, false)
        val prayer = PrayerType.fromId(prayerId) ?: return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = MuezzinPreferencesRepository(context.applicationContext)
                val settings = repo.getCurrentSettings()
                val gov = EgyptGovernorates.findById(settings.governorateId)
                val tzText = if (settings.isSummerTime) "UTC+3" else "UTC+2"

                if (settings.enabledAdhanPrayers.contains(prayer)) {
                    if (isPreAlert) {
                        val title = context.getString(R.string.notification_pre_alert_title, prayer.nameAr)
                        val body = context.getString(
                            R.string.notification_pre_alert_body,
                            settings.prePrayerAlertMinutes,
                            prayer.nameAr,
                            gov.nameAr
                        )
                        AdhanPlaybackService.startPreAlert(
                            context = context.applicationContext,
                            title = title,
                            body = body,
                            volume = settings.adhanVolume,
                            labelAr = title
                        )
                    } else {
                        val title = context.getString(R.string.notification_prayer_title, prayer.nameAr)
                        val body = context.getString(R.string.notification_prayer_body, gov.nameAr, tzText)
                        AdhanPlaybackService.startAdhan(
                            context = context.applicationContext,
                            title = title,
                            body = body,
                            volume = settings.adhanVolume,
                            customAudioUri = settings.customAudioUri,
                            labelAr = "أذان ${prayer.nameAr}"
                        )
                    }
                }

                // Immediately reschedule next day's cycle
                PrayerAlarmScheduler.scheduleUpcomingAlarms(context.applicationContext, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_TRIGGER_ADHAN = "com.example.action.TRIGGER_ADHAN"
        const val ACTION_TRIGGER_PRE_ALERT = "com.example.action.TRIGGER_PRE_ALERT"
        const val EXTRA_PRAYER_ID = "extra_prayer_id"
        const val EXTRA_IS_PRE_ALERT = "extra_is_pre_alert"
    }
}
