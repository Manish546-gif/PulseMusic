package com.pulsemusic.shared.youtube.extraction.models

import com.pulsemusic.innertubex.extraction.ContentHints
import com.pulsemusic.innertubex.extraction.strategy.PlaybackClientCatalog
import com.pulsemusic.shared.model.SongItem
import com.pulsemusic.shared.model.isLive
import com.pulsemusic.shared.model.isUploadedType
import com.pulsemusic.shared.model.isVideoSong
import com.pulsemusic.shared.settings.MusicVideoQuality
import com.pulsemusic.shared.settings.Settings
import com.pulsemusic.shared.settings.targetHeight
import com.pulsemusic.shared.utils.getDeviceDisplayMaxVideoHeight
import com.pulsemusic.shared.youtube.playback.PlaybackBandwidthMeter
import com.pulsemusic.shared.youtube.playback.PlaybackNetworkState
import com.pulsemusic.shared.youtube.playback.PlaybackNetworkStateStore

fun SongItem.toContentHints(wantVideo: Boolean? = null): ContentHints {
    val uploaded = isUploaded || isUploadedType(musicVideoType)
    val normalizedType = musicVideoType?.uppercase()
    val devtoolsPlaybackSelection = Settings.shared.devtoolsPlaybackClient

    val kidsHint =
        when {
            normalizedType?.contains("KIDS") == true -> true
            normalizedType?.contains("YTKIDS") == true -> true
            else -> null
        }

    val liveHint = true.takeIf { isLive }

    val quality = Settings.shared.musicVideoQuality
    return ContentHints(
        isExplicit = isExplicit,
        isKidsContent = kidsHint,
        isLive = liveHint,
        isUploaded = uploaded,
        isLocal = isLocal,
        endpointParams = endpointParams,
        playbackClientOverrideId =
            devtoolsPlaybackSelection
                .takeUnless { it == PlaybackClientCatalog.AUTOMATIC_ID || it == PlaybackClientCatalog.SABR_FIRST_ID }
                ?.takeIf { PlaybackClientCatalog.findDevtoolsOverride(it) != null }
                ?: if (liveHint == true) "ANDROID" else null,
        sabrFirst = devtoolsPlaybackSelection == PlaybackClientCatalog.SABR_FIRST_ID,
        wantVideo = !uploaded && (wantVideo ?: (isVideoSong || liveHint == true)),
        maxVideoHeight =
            when (quality) {
                MusicVideoQuality.AUTO -> automaticVideoMaxHeight()
                else -> quality.targetHeight
            },
    ).withStreamCapabilities(allowProgressive = playbackPlaysProgressiveAudio)
}

/** Whether this platform's player can play audio from a muxed progressive file. */
internal expect val playbackPlaysProgressiveAudio: Boolean

fun automaticVideoMaxHeight(
    networkState: PlaybackNetworkState = PlaybackNetworkStateStore.current,
    bandwidthBps: Long = PlaybackBandwidthMeter.estimatedBandwidthBps,
    deviceMaxHeight: Int = getDeviceDisplayMaxVideoHeight(),
): Int {
    val isCellular = networkState.scope.contains("cell", ignoreCase = true) || !networkState.connected
    val bandwidthCap =
        when {
            bandwidthBps >= 15_000_000L -> 2160
            bandwidthBps >= 8_000_000L -> 1440
            bandwidthBps >= 4_000_000L -> 1080
            bandwidthBps >= 2_000_000L -> 720
            else -> 480
        }
    val effectiveCap = if (isCellular) minOf(720, bandwidthCap) else bandwidthCap
    return minOf(effectiveCap, deviceMaxHeight)
}
