package com.pulsemusic.android.listentogether

import com.pulse.shared.listentogether.ListenTogetherTrackResolver
import com.pulse.shared.listentogether.toSongItem
import com.pulse.shared.model.SongItem

internal fun androidListenTogetherTrackResolver(
    metadata: suspend (String) -> SongItem?,
    fallbackArtist: suspend () -> String,
): ListenTogetherTrackResolver =
    ListenTogetherTrackResolver { track ->
        metadata(track.id) ?: track.toSongItem(
            fallbackArtist = fallbackArtist(),
            omitNonPositiveDuration = true,
        )
    }
