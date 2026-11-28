package com.example.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class PlaybackKind {
    ADHAN,
    PRE_PRAYER_ALERT
}

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val kind: PlaybackKind = PlaybackKind.ADHAN,
    val labelAr: String = ""
)

object AdhanAudioController {
    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    @Volatile
    private var liveVolumeListener: ((Float) -> Unit)? = null

    fun setLiveVolumeListener(listener: ((Float) -> Unit)?) {
        liveVolumeListener = listener
    }

    fun updateVolumeLive(volume: Float) {
        liveVolumeListener?.invoke(volume.coerceIn(0f, 1f))
    }

    fun markPlaying(kind: PlaybackKind, labelAr: String) {
        _state.value = AudioPlaybackState(
            isPlaying = true,
            kind = kind,
            labelAr = labelAr
        )
    }

    fun markStopped() {
        _state.value = AudioPlaybackState(isPlaying = false)
    }
}
