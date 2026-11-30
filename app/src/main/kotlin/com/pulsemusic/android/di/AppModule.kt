/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.pulsemusic.android.di

import coil3.ImageLoader
import coil3.imageLoader
import com.pulsemusic.android.playback.AudioCacheManager
import com.pulsemusic.android.playback.ExoPlaybackBenchmarkPlayer
import com.pulsemusic.android.playback.PlayerConnection
import com.pulsemusic.android.playback.SongDownloadManager
import com.pulsemusic.android.widget.MetrolistWidgetManager
import com.pulsemusic.android.widget.PlaylistWidgetManager
import com.pulsemusic.innertubex.InnerTube
import com.pulsemusic.innertubex.cipher.RemotePlayerConfigStore
import com.pulsemusic.innertubex.cipher.YouTubeCipherService
import com.pulsemusic.innertubex.extraction.InnerTubeExtractor
import com.pulsemusic.innertubex.extraction.TokenProvider
import com.pulsemusic.innertubex.extraction.YtConfigParserImpl
import com.pulsemusic.innertubex.extraction.strategy.ContentAwareFallbackStrategy
import com.pulsemusic.shared.api.YouTubeRepository
import com.pulsemusic.shared.api.musicvideo.MusicVideoResolver
import com.pulsemusic.shared.db.MusicDatabase
import com.pulsemusic.shared.db.daos.DatabaseDao
import com.pulsemusic.shared.db.entities.toSongItem
import com.pulsemusic.shared.db.getDatabaseBuilder
import com.pulsemusic.shared.youtube.benchmark.PlaybackBenchmarkEnvironment
import com.pulsemusic.shared.youtube.benchmark.PlaybackBenchmarkRunner
import com.pulsemusic.shared.youtube.logging.MetrolistInnerTubeLogger
import com.pulsemusic.shared.youtube.playback.DefaultStreamResolver
import com.pulsemusic.shared.youtube.playback.LocalAudioSource
import com.pulsemusic.shared.youtube.strategy.ClientHealthTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule =
    module {
        single<CoroutineScope> {
            CoroutineScope(SupervisorJob() + Dispatchers.Default)
        }

        single<MusicDatabase> {
            getDatabaseBuilder(androidContext()).build()
        }

        single<DatabaseDao> {
            get<MusicDatabase>().dao()
        }

        single<AudioCacheManager> {
            AudioCacheManager(
                context = androidContext(),
                database = get(),
            )
        }

        single<LocalAudioSource> {
            LocalAudioSource { id, song ->
                val storedSong = song ?: get<MusicDatabase>().dao().getSongById(id)?.toSongItem()
                storedSong?.let { get<AudioCacheManager>().getCachedPlaybackResource(it) }
            }
        }

        single<SongDownloadManager> {
            SongDownloadManager(
                context = androidContext(),
                audioCacheManager = get(),
                database = get(),
            )
        }

        single<ImageLoader> {
            androidContext().imageLoader
        }

        single<PlayerConnection> {
            PlayerConnection(
                context = androidContext(),
                scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
            )
        }

        single<PlaylistWidgetManager> {
            PlaylistWidgetManager(
                context = androidContext(),
                database = get(),
                applicationScope = get(),
                imageLoader = get(),
            )
        }

        single<MetrolistWidgetManager> {
            MetrolistWidgetManager(
                context = androidContext(),
                playlistWidgetManager = get(),
                imageLoader = get(),
            )
        }

        single {
            val innerTube = get<InnerTube>()
            val tokenProvider = get<TokenProvider>()
            val cipherService = get<YouTubeCipherService>()
            val musicVideoResolver = get<MusicVideoResolver>()
            PlaybackBenchmarkRunner(
                environmentFor = { anonymousSession ->
                    val benchmarkHealthTracker = ClientHealthTracker(persistenceEnabled = false)
                    val benchmarkInnerTube = innerTube.createIsolatedSession(includeAccount = !anonymousSession)
                    val benchmarkExtractor =
                        InnerTubeExtractor(
                            configParser =
                                YtConfigParserImpl(
                                    innerTube.httpClient,
                                    benchmarkInnerTube,
                                    get<RemotePlayerConfigStore>(),
                                    MetrolistInnerTubeLogger,
                                    cipherService = cipherService,
                                ),
                            cipherService = cipherService,
                            innerTube = benchmarkInnerTube,
                            fallbackStrategy = ContentAwareFallbackStrategy(benchmarkHealthTracker),
                            tokenProvider = tokenProvider,
                            clientHealthMonitor = benchmarkHealthTracker,
                            logger = MetrolistInnerTubeLogger,
                        )
                    PlaybackBenchmarkEnvironment(
                        httpClient = benchmarkInnerTube.httpClient,
                        youtubeRepository = YouTubeRepository(benchmarkInnerTube),
                        // The runner calls this off the main thread; ExoPlayer must be created and configured on main.
                        playerFactory = { runBlocking(Dispatchers.Main) { ExoPlaybackBenchmarkPlayer(androidContext()) } },
                        resolverFor = {
                            DefaultStreamResolver(
                                extractor = benchmarkExtractor,
                                innerTube = benchmarkInnerTube,
                                tokenProvider = tokenProvider,
                                clientHealthTracker = benchmarkHealthTracker,
                                playerConfigRefresh = { cipherService.refreshAfterStreamRejection() },
                                musicVideoResolver = musicVideoResolver,
                            )
                        },
                    )
                },
            )
        }

        includes(viewModelsModule)
    }
