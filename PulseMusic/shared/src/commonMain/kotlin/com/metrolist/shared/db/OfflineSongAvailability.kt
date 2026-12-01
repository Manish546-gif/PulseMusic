package com.pulse.shared.db

fun interface OfflineSongAvailability {
    suspend fun songIds(): Set<String>
}
