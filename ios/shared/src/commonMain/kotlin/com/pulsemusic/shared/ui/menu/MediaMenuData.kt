package com.pulsemusic.shared.ui.menu

import com.pulsemusic.shared.api.playlistSongs
import com.pulsemusic.shared.model.AlbumItem
import com.pulsemusic.shared.model.ArtistItem
import com.pulsemusic.shared.model.EpisodeItem
import com.pulsemusic.shared.model.PlaylistItem
import com.pulsemusic.shared.model.PodcastItem
import com.pulsemusic.shared.model.SongItem
import com.pulsemusic.shared.model.YTItem
import com.pulsemusic.shared.model.toSongItem
import com.pulsemusic.shared.state.GlobalYouTubeRepository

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
