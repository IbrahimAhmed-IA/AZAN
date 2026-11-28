package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.MuezzinPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_LOCKED_BOOT_COMPLETED
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val repo = MuezzinPreferencesRepository(context.applicationContext)
                    val settings = repo.getCurrentSettings()
                    PrayerAlarmScheduler.scheduleUpcomingAlarms(context.applicationContext, settings)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
