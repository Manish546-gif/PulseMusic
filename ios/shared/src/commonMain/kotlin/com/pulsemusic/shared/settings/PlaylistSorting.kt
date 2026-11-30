package com.pulsemusic.shared.settings

import com.pulsemusic.shared.model.CollectionSort
import com.pulsemusic.shared.model.PlaylistSongSort
import com.pulsemusic.shared.model.SortDirection
import kotlinx.serialization.Serializable

@Serializable
data class SavedPlaylistSongSorting(
    val sort: PlaylistSongSort,
    val direction: SortDirection,
)

@Serializable
data class SavedPlaylistCollectionSorting(
    val sort: CollectionSort,
    val direction: SortDirection,
)
