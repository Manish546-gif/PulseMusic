package com.pulse.shared.ui.menu

import com.pulse.shared.api.playlistSongs
import com.pulse.shared.model.AlbumItem
import com.pulse.shared.model.ArtistItem
import com.pulse.shared.model.EpisodeItem
import com.pulse.shared.model.PlaylistItem
import com.pulse.shared.model.PodcastItem
import com.pulse.shared.model.SongItem
import com.pulse.shared.model.YTItem
import com.pulse.shared.model.toSongItem
import com.pulse.shared.state.GlobalYouTubeRepository

suspend fun loadMediaItemSongs(item: YTItem): List<SongItem> {
    val repository = GlobalYouTubeRepository.instance
    return when (item) {
        is SongItem -> {
            listOf(item)
        }

        is EpisodeItem -> {
            listOf(item.toSongItem())
        }

        is AlbumItem -> {
            repository.getAlbum(item.id)?.songs.orEmpty()
        }

        is ArtistItem -> {
            repository.getArtistSongs(item.id)
        }

        is PlaylistItem -> {
            repository.getPlaylist(item.id).playlistSongs()
        }

        is PodcastItem -> {
            // Every page, so playback covers the whole podcast and can start from its first episode.
            buildList {
                repository.getPodcastPages(item.id).collect { page -> page.episodes.mapTo(this) { it.toSongItem(page.podcast.title) } }
            }
        }

        else -> {
            emptyList()
        }
    }
}
