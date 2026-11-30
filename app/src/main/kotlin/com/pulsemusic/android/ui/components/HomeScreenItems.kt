@file:OptIn(
    ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.pulsemusic.android.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pulsemusic.android.playback.PlayerConnection
import com.pulsemusic.android.ui.utils.playSong
import com.pulsemusic.shared.generated.resources.Res
import com.pulsemusic.shared.generated.resources.explicit
import com.pulsemusic.shared.generated.resources.filter_downloaded
import com.pulsemusic.shared.generated.resources.saved_to_library
import com.pulsemusic.shared.generated.resources.song_liked
import com.pulsemusic.shared.model.AlbumItem
import com.pulsemusic.shared.model.ArtistItem
import com.pulsemusic.shared.model.BrowseItem
import com.pulsemusic.shared.model.EpisodeItem
import com.pulsemusic.shared.model.PlaylistItem
import com.pulsemusic.shared.model.PodcastItem
import com.pulsemusic.shared.model.SongItem
import com.pulsemusic.shared.model.YTItem
import com.pulsemusic.shared.model.toSongItem
import com.pulsemusic.shared.settings.displayName
import com.pulsemusic.shared.state.SongLikeState
import com.pulsemusic.shared.ui.components.CollectionPreviews
import com.pulsemusic.shared.ui.icons.SongStatusIcons
import kotlinx.coroutines.CoroutineScope
import org.jetbrains.compose.resources.stringResource

fun handleItemClick(
    item: YTItem,
    onNavigateToAlbum: (String) -> Unit,
    onNavigateToArtist: (String) -> Unit,
    onNavigateToPlaylist: (String, String?) -> Unit,
    onNavigateToPodcast: (String) -> Unit,
    playerConnection: PlayerConnection?,
    scope: CoroutineScope,
    onNavigateToBrowse: (String, String?, String) -> Unit = { _, _, _ -> },
    songs: List<SongItem> = emptyList(),
    startVideo: Boolean = false,
) {
    when (item) {
        is SongItem -> {
            playSong(item, playerConnection, scope, songs, startVideo = startVideo)
        }

        is AlbumItem -> {
            onNavigateToAlbum(item.id)
        }

        is ArtistItem -> {
            CollectionPreviews.record(item)
            onNavigateToArtist(item.id)
        }

        is PlaylistItem -> {
            onNavigateToPlaylist(item.id, item.thumbnail)
        }

        is PodcastItem -> {
            onNavigateToPodcast(item.id)
        }

        is EpisodeItem -> {
            playSong(item.toSongItem(), playerConnection, scope, songs)
        }

        is BrowseItem -> {
            onNavigateToBrowse(item.id, item.params, item.title)
        }
    }
}

@Composable
fun ExplicitBadge(modifier: Modifier = Modifier) {
    Icon(
        imageVector = SongStatusIcons.Explicit,
        contentDescription = stringResource(Res.string.explicit),
        tint = Color.Unspecified,
        modifier = modifier.offset(y = 1.dp).size(10.dp),
    )
}

@Composable
fun SongMetadataRow(
    song: SongItem,
    modifier: Modifier = Modifier,
    textStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodySmall,
    isDownloaded: Boolean = false,
) {
    MetadataRow(
        text =
            buildString {
                append(song.artists.joinToString { it.displayName })
                song.duration?.let { duration ->
                    if (isNotEmpty()) append(" • ")
                    append("${duration / 60}:${(duration % 60).toString().padStart(2, '0')}")
                }
            },
        modifier = modifier,
        textStyle = textStyle,
        statusBadges = { SongStatusBadges(song, isDownloaded) },
    )
}

@Composable
private fun MetadataRow(
    text: String,
    modifier: Modifier = Modifier,
    textStyle: androidx.compose.ui.text.TextStyle,
    statusBadges: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        statusBadges()
        Text(
            text = text,
            style = textStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SongStatusBadges(
    song: SongItem,
    isDownloaded: Boolean = false,
) {
    val isLiked = SongLikeState.isLiked(song.id)
    if (!isLiked && song.libraryRemoveToken == null && !isDownloaded && !song.isExplicit) return

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isLiked) {
            Icon(
                imageVector = SongStatusIcons.Liked,
                contentDescription = stringResource(Res.string.song_liked),
                tint = Color.Unspecified,
                modifier = Modifier.offset(y = 1.dp).size(11.dp, 10.dp),
            )
        }
        if (song.libraryRemoveToken != null) {
            Icon(
                imageVector = SongStatusIcons.Saved,
                contentDescription = stringResource(Res.string.saved_to_library),
                tint = Color.Unspecified,
                modifier = Modifier.offset(y = 1.dp).size(10.dp),
            )
        }
        if (isDownloaded) {
            Icon(
                imageVector = SongStatusIcons.Downloaded,
                contentDescription = stringResource(Res.string.filter_downloaded),
                tint = Color.Unspecified,
                modifier = Modifier.offset(y = 1.dp).size(11.dp),
            )
        }
        if (song.isExplicit) {
            ExplicitBadge()
        }
    }
}
