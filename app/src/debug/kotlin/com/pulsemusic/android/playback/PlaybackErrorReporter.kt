package com.pulsemusic.android.playback

import com.pulsemusic.shared.model.SongItem
import com.pulsemusic.shared.playback.PlaybackErrorContext
import com.pulsemusic.shared.youtube.playback.PlaybackResource

internal object PlaybackErrorReporter {
    fun setActivePlayback(
        song: SongItem,
        resource: PlaybackResource?,
    ) = Unit

    fun clearActivePlayback() = Unit

    fun report(
        error: Throwable,
        context: PlaybackErrorContext,
    ) = Unit
}
