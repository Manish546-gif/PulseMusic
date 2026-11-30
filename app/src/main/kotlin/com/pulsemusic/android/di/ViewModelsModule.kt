package com.pulsemusic.android.di

import android.app.Application
import com.pulsemusic.android.R
import com.pulsemusic.android.data.PlayHistoryRepository
import com.pulsemusic.android.playback.AndroidPlayerPlatformServices
import com.pulsemusic.android.playback.PlayerConnection
import com.pulsemusic.android.viewmodels.AboutArtistViewModel
import com.pulsemusic.android.viewmodels.AccountViewModel
import com.pulsemusic.android.viewmodels.AlbumViewModel
import com.pulsemusic.android.viewmodels.ArtistViewModel
import com.pulsemusic.android.viewmodels.BrowseViewModel
import com.pulsemusic.android.viewmodels.HistoryViewModel
import com.pulsemusic.android.viewmodels.HomeViewModel
import com.pulsemusic.android.viewmodels.LibraryViewModel
import com.pulsemusic.android.viewmodels.PlaybackViewModel
import com.pulsemusic.android.viewmodels.PlaylistViewModel
import com.pulsemusic.android.viewmodels.SearchViewModel
import com.pulsemusic.android.viewmodels.StatsViewModel
import com.pulsemusic.shared.api.artwork.AnimatedArtworkService
import com.pulsemusic.shared.api.artwork.DirectCanvasProvider
import com.pulsemusic.shared.viewmodels.PlayerViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelsModule =
    module {
        singleOf(::PlayHistoryRepository)

        viewModel { StatsViewModel(get<PlayHistoryRepository>()) }

        viewModel { params ->
            AlbumViewModel(
                params.getOrNull(),
                get(),
                get(),
                get<CoroutineScope>(),
            )
        }

        singleOf(::AnimatedArtworkService)

        viewModel { params ->
            BrowseViewModel(params[0], params[1], params[2])
        }

        viewModel { params ->
            ArtistViewModel(params.getOrNull(), get(), get(), get<CoroutineScope>())
        }

        viewModel { (id: String, name: String) -> AboutArtistViewModel(id, name) }

        viewModel {
            PlaybackViewModel(
                androidContext().applicationContext as Application,
                get(),
                get(),
            )
        }

        viewModelOf(::AccountViewModel)
        viewModel { HistoryViewModel(get<PlayHistoryRepository>(), get<CoroutineScope>()) }
        viewModelOf(::LibraryViewModel)
        viewModel {
            HomeViewModel(
                database = get(),
                likedSongsName = androidContext().getString(R.string.liked_songs),
            )
        }
        viewModelOf(::SearchViewModel)
        single { DirectCanvasProvider(get()) }

        viewModel { params ->
            PlaylistViewModel(
                params.getOrNull(),
                get(),
                get<CoroutineScope>(),
                thumbnailHint = params[1],
            )
        }

        single {
            PlayerViewModel(
                playerConnection = get<PlayerConnection>(),
                imageLoader = get(),
                platformContext = androidContext().applicationContext,
                platform = AndroidPlayerPlatformServices(androidContext().applicationContext, get(), get()),
                lyricsRepository = get(),
                animatedArtworkService = get(),
                musicVideoResolver = get(),
                viewModelScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
            )
        }
    }
