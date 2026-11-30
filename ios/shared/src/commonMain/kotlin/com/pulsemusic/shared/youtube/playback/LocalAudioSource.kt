package com.pulsemusic.shared.youtube.playback

import com.pulsemusic.shared.model.SongItem

fun interface LocalAudioSource {
    suspend fun resolve(
        videoId: String,
        song: SongItem?,
    ): PlaybackResource?
}
