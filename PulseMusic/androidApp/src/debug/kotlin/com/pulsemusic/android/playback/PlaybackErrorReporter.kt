package com.pulsemusic.android.playback

import com.pulse.shared.model.SongItem
import com.pulse.shared.playback.PlaybackErrorContext
import com.pulse.shared.youtube.playback.PlaybackResource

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
