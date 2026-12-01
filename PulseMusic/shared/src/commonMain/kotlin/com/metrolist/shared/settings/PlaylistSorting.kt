package com.pulse.shared.settings

import com.pulse.shared.model.CollectionSort
import com.pulse.shared.model.PlaylistSongSort
import com.pulse.shared.model.SortDirection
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
