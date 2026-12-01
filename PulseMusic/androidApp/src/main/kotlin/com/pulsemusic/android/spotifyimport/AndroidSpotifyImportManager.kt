package com.pulsemusic.android.spotifyimport

import com.pulse.shared.network.sharedHttpEngine
import com.pulse.shared.settings.Settings
import com.pulse.shared.spotifyimport.SpotifyImportManager
import meow.nyx.spotlib.LogLevel
import meow.nyx.spotlib.SpotifyClient
import meow.nyx.spotlib.SpotifyConfig
import meow.nyx.spotlib.SpotifyLogger
import timber.log.Timber

internal val androidSpotifyImportManager: SpotifyImportManager by lazy(::createAndroidSpotifyImportManager)

private fun createAndroidSpotifyImportManager(): SpotifyImportManager =
    SpotifyImportManager(
        clientFactory = {
            SpotifyClient.create(
                SpotifyConfig(
                    engine = sharedHttpEngine,
                    logLevel = LogLevel.SUMMARY,
                    logger = SpotifyLogger { _, message -> Timber.tag("SpotifyApi").d(message) },
                ),
            )
        },
        loadStoredSession = { Settings.shared.spotifySession },
        saveStoredSession = { Settings.shared.spotifySession = it },
    )
