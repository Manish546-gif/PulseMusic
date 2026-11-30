package com.pulsemusic.shared.api

class PlaylistNotFoundException(
    val playlistId: String,
) : Exception()
