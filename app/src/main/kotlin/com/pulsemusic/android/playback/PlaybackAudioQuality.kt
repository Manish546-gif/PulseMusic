package com.pulsemusic.android.playback

import com.pulsemusic.innertubex.extraction.AudioQuality
import com.pulsemusic.shared.settings.Settings

internal fun playbackAudioQuality(): AudioQuality =
    try {
        AudioQuality.valueOf(Settings.shared.audioQuality)
    } catch (_: IllegalArgumentException) {
        AudioQuality.AUTO
    }
