package com.pulse.shared.api

class PlaylistNotFoundException(
    val playlistId: String,
) : Exception()
