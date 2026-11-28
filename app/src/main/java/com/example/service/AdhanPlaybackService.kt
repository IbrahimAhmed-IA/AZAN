package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

class AdhanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopPlaybackAndSelf()
                return START_NOT_STICKY
            }
            ACTION_PLAY_ADHAN, ACTION_PLAY_PRE_ALERT -> {
                val isPreAlert = intent.action == ACTION_PLAY_PRE_ALERT
                val title = intent.getStringExtra(EXTRA_TITLE)
                    ?: if (isPreAlert) getString(R.string.pre_alert_playing_now) else getString(R.string.adhan_playing_now)
                val body = intent.getStringExtra(EXTRA_BODY) ?: getString(R.string.app_subtitle)
                val volume = intent.getFloatExtra(EXTRA_VOLUME, 0.9f).coerceIn(0f, 1f)
                val customUriString = intent.getStringExtra(EXTRA_CUSTOM_URI)
                val labelAr = intent.getStringExtra(EXTRA_LABEL) ?: title

                ensureChannels()
                val notification = buildPlaybackNotification(
                    channelId = if (isPreAlert) CHANNEL_REMINDER else CHANNEL_ADHAN,
                    title = title,
                    body = body
                )

                val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                } else {
                    0
                }
                ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, serviceType)

                startMediaPlayback(
                    isPreAlert = isPreAlert,
                    customUriString = customUriString,
                    volume = volume,
                    labelAr = labelAr
                )
            }
        }
        return START_NOT_STICKY
    }

    private fun startMediaPlayback(
        isPreAlert: Boolean,
        customUriString: String?,
        volume: Float,
        labelAr: String
    ) {
        releasePlayer()

        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val player = MediaPlayer()
        var prepared = false

        try {
            player.setAudioAttributes(audioAttrs)
            if (!isPreAlert && !customUriString.isNullOrBlank()) {
                try {
                    player.setDataSource(applicationContext, Uri.parse(customUriString))
                    player.prepare()
                    prepared = true
                } catch (_: Exception) {
                    player.reset()
                    player.setAudioAttributes(audioAttrs)
                }
            }

            if (!prepared) {
                val rawResId = if (isPreAlert) R.raw.pre_prayer_alert else R.raw.adhan_default
                resources.openRawResourceFd(rawResId).use { afd ->
                    player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                player.prepare()
            }

            player.setVolume(volume, volume)
            player.setOnCompletionListener {
                stopPlaybackAndSelf()
            }
            player.setOnErrorListener { _, _, _ ->
                stopPlaybackAndSelf()
                true
            }
            player.start()
            mediaPlayer = player

            AdhanAudioController.setLiveVolumeListener { newVol ->
                try {
                    mediaPlayer?.setVolume(newVol, newVol)
                } catch (_: Exception) {
                }
            }
            AdhanAudioController.markPlaying(
                kind = if (isPreAlert) PlaybackKind.PRE_PRAYER_ALERT else PlaybackKind.ADHAN,
                labelAr = labelAr
            )
        } catch (_: Exception) {
            player.release()
            stopPlaybackAndSelf()
        }
    }

    private fun buildPlaybackNotification(
        channelId: String,
        title: String,
        body: String
    ): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            100,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AdhanPlaybackService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            101,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setContentIntent(openPending)
            .addAction(
                android.R.drawable.ic_media_pause,
                getString(R.string.stop_adhan),
                stopPending
            )
            .build()
    }

    private fun ensureChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(CHANNEL_ADHAN) == null) {
                val adhanChannel = NotificationChannel(
                    CHANNEL_ADHAN,
                    getString(R.string.notification_channel_adhan),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = getString(R.string.notification_channel_adhan_desc)
                    setSound(null, null) // MediaPlayer handles Adhan audio cleanly with user volume
                    enableVibration(true)
                }
                nm.createNotificationChannel(adhanChannel)
            }
            if (nm.getNotificationChannel(CHANNEL_REMINDER) == null) {
                val reminderChannel = NotificationChannel(
                    CHANNEL_REMINDER,
                    getString(R.string.notification_channel_reminder),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = getString(R.string.notification_channel_reminder_desc)
                    setSound(null, null)
                }
                nm.createNotificationChannel(reminderChannel)
            }
        }
    }

    private fun releasePlayer() {
        AdhanAudioController.setLiveVolumeListener(null)
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: Exception) {
            }
            try {
                player.release()
            } catch (_: Exception) {
            }
        }
        mediaPlayer = null
    }

    private fun stopPlaybackAndSelf() {
        releasePlayer()
        AdhanAudioController.markStopped()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        releasePlayer()
        AdhanAudioController.markStopped()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ADHAN = "muezzin_adhan_channel"
        private const val CHANNEL_REMINDER = "muezzin_pre_alert_channel"
        private const val NOTIFICATION_ID = 7001

        const val ACTION_PLAY_ADHAN = "com.example.action.PLAY_ADHAN"
        const val ACTION_PLAY_PRE_ALERT = "com.example.action.PLAY_PRE_ALERT"
        const val ACTION_STOP = "com.example.action.STOP_ADHAN"

        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_VOLUME = "extra_volume"
        const val EXTRA_CUSTOM_URI = "extra_custom_uri"
        const val EXTRA_LABEL = "extra_label"

        fun startAdhan(
            context: Context,
            title: String,
            body: String,
            volume: Float,
            customAudioUri: String?,
            labelAr: String
        ) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_PLAY_ADHAN
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_VOLUME, volume)
                putExtra(EXTRA_CUSTOM_URI, customAudioUri)
                putExtra(EXTRA_LABEL, labelAr)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun startPreAlert(
            context: Context,
            title: String,
            body: String,
            volume: Float,
            labelAr: String
        ) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_PLAY_PRE_ALERT
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_VOLUME, volume)
                putExtra(EXTRA_LABEL, labelAr)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
