package com.pulsemusic.android.listentogether

import com.pulsemusic.shared.listentogether.ListenTogetherTrackResolver
import com.pulsemusic.shared.listentogether.toSongItem
import com.pulsemusic.shared.model.SongItem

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
