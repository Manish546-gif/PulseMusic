package com.pulsemusic.shared.youtube.di

import com.pulsemusic.innertubex.InnerTube
import com.pulsemusic.innertubex.cipher.RemotePlayerConfigStore
import com.pulsemusic.innertubex.cipher.YouTubeCipherService
import com.pulsemusic.innertubex.extraction.InnerTubeExtractor
import com.pulsemusic.innertubex.extraction.StreamExtractor
import com.pulsemusic.innertubex.extraction.TokenProvider
import com.pulsemusic.innertubex.extraction.YtConfigParser
import com.pulsemusic.innertubex.extraction.YtConfigParserImpl
import com.pulsemusic.innertubex.extraction.strategy.ClientFallbackStrategy
import com.pulsemusic.innertubex.extraction.strategy.ClientHealthMonitor
import com.pulsemusic.innertubex.extraction.strategy.ContentAwareFallbackStrategy
import com.pulsemusic.shared.BuildConfig
import com.pulsemusic.shared.api.lyrics.AiModelCatalog
import com.pulsemusic.shared.api.lyrics.LyprioLyricsProvider
import com.pulsemusic.shared.api.lyrics.LyricsClient
import com.pulsemusic.shared.api.lyrics.LyricsFetcher
import com.pulsemusic.shared.api.lyrics.LyricsTranslationClient
import com.pulsemusic.shared.api.lyrics.YouTubeLyricsApi
import com.pulsemusic.shared.api.musicvideo.MusicVideoResolver
import com.pulsemusic.shared.repository.LyricsRepository
import com.pulsemusic.shared.state.GlobalYouTube
import com.pulsemusic.shared.youtube.logging.MetrolistInnerTubeLogger
import com.pulsemusic.shared.youtube.lyrics.InnerTubeLyricsApi
import com.pulsemusic.shared.youtube.playback.DefaultStreamResolver
import com.pulsemusic.shared.youtube.playback.LocalAudioSource
import com.pulsemusic.shared.youtube.playback.MetrolistPlayerConfigRepository
import com.pulsemusic.shared.youtube.playback.PlatformTokenProvider
import com.pulsemusic.shared.youtube.playback.StreamResolver
import com.pulsemusic.shared.youtube.strategy.ClientHealthTracker
import kotlinx.serialization.json.Json
import org.koin.dsl.module

val sharedModule =
    module {
        single {
            Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
            }
        }
        single { RemotePlayerConfigStore(get(), MetrolistPlayerConfigRepository, MetrolistInnerTubeLogger) }
        single<YtConfigParser> {
            YtConfigParserImpl(
                get(),
                get(),
                get(),
                MetrolistInnerTubeLogger,
                cipherService = get<YouTubeCipherService>(),
            )
        }

        single { ClientHealthTracker() }
        single<ClientHealthMonitor> { get<ClientHealthTracker>() }
        single<ClientFallbackStrategy> { ContentAwareFallbackStrategy(get()) }

        single { YouTubeCipherService(get(), get(), MetrolistInnerTubeLogger) }

        single<TokenProvider> { PlatformTokenProvider() }

        single<StreamExtractor> {
            InnerTubeExtractor(
                configParser = get(),
                cipherService = get<YouTubeCipherService>(),
                innerTube = get<InnerTube>(),
                fallbackStrategy = get(),
                tokenProvider = get<TokenProvider>(),
                clientHealthMonitor = get(),
                logger = MetrolistInnerTubeLogger,
            )
        }

        single<StreamResolver> {
            DefaultStreamResolver(
                extractor = get(),
                innerTube = get(),
                tokenProvider = getOrNull(),
                clientHealthTracker = get(),
                playerConfigRefresh = { get<YouTubeCipherService>().refreshAfterStreamRejection() },
                musicVideoResolver = get(),
                localAudioSource = getOrNull<LocalAudioSource>(),
            )
        }

        single<MusicVideoResolver> { MusicVideoResolver() }

        single { GlobalYouTube.repository }
        single<YouTubeLyricsApi> { InnerTubeLyricsApi(get()) }
        single {
            LyricsClient(
                httpClient = get(),
                youtubeLyricsApi = get(),
                lyprioLyricsProvider =
                    LyprioLyricsProvider.createOrNull(
                        httpClient = get(),
                        baseUrl = BuildConfig.LYPRIO_BASE_URL,
                        signingKeyBase64 = BuildConfig.LYPRIO_HMAC_KEY,
                        allowInsecureHttp = BuildConfig.DEBUG,
                    ),
            )
        }
        single<LyricsFetcher> { get<LyricsClient>() }
        single { LyricsTranslationClient(get(), get()) }
        single { AiModelCatalog(get()) }
        single {
            LyricsRepository(
                lyricsClient = get(),
                lyricsTranslationClient = get(),
                aiModelCatalog = get(),
                databaseDao = getOrNull(),
                youtubeLyricsApi = get(),
            )
        }
    }
