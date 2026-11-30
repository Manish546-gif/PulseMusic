package com.pulsemusic.shared

import com.pulsemusic.shared.api.artwork.AnimatedArtworkService
import com.pulsemusic.shared.api.lastfm.LastFM
import com.pulsemusic.shared.auth.AuthManager
import com.pulsemusic.shared.backup.IosBackupRestoreManager
import com.pulsemusic.shared.db.MusicDatabase
import com.pulsemusic.shared.db.daos.DatabaseDao
import com.pulsemusic.shared.db.getDatabaseBuilder
import com.pulsemusic.shared.discord.DiscordRpcManager
import com.pulsemusic.shared.playback.MusicPlayer
import com.pulsemusic.shared.repository.LyricsRepository
import com.pulsemusic.shared.scrobble.ScrobbleSessions
import com.pulsemusic.shared.settings.BlockedContent
import com.pulsemusic.shared.settings.Settings
import com.pulsemusic.shared.state.GlobalYouTube
import com.pulsemusic.shared.state.SongLikeState
import com.pulsemusic.shared.state.coreModule
import com.pulsemusic.shared.youtube.di.sharedModule
import com.pulsemusic.shared.youtube.playback.StreamResolver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

object MetrolistPlatform {
    private var isInitialized = false

    fun initialize() {
        if (isInitialized) return
        IosBackupRestoreManager().recoverInterruptedRestore()
        isInitialized = true
        startKoin {
            modules(
                coreModule,
                sharedModule,
                module {
                    single<MusicDatabase> { getDatabaseBuilder(null).build() }
                    single<DatabaseDao> { get<MusicDatabase>().dao() }
                    single { AnimatedArtworkService(GlobalYouTube.client) }
                    single { MusicPlayer(animatedArtworkService = get()) }
                },
            )
        }

        LastFM.initialize(
            apiKey = BuildConfig.LASTFM_API_KEY,
            secret = BuildConfig.LASTFM_SECRET,
        )
        LastFM.sessionKey = Settings.shared.lastFmSession.ifBlank { null }
        ScrobbleSessions.restorePersistedAccounts()

        AuthManager().restorePersistedSession()

        val startupScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
        startupScope.launch {
            BlockedContent.refreshAiSlopBlocklist()
        }
        startupScope.launch {
            runCatching {
                KoinPlatform.getKoin().get<StreamResolver>().prewarm()
            }
        }
    }

    suspend fun reopenDatabaseAfterRestore(): MusicDatabase {
        val koin = KoinPlatform.getKoin()
        val database = getDatabaseBuilder(null).build()
        koin.declare(database)
        koin.declare(database.dao())
        koin.declare(MusicPlayer(animatedArtworkService = koin.get()))
        koin.declare(
            LyricsRepository(
                lyricsClient = koin.get(),
                lyricsTranslationClient = koin.get(),
                databaseDao = database.dao(),
                youtubeLyricsApi = koin.get(),
                aiModelCatalog = koin.get(),
            ),
        )
        refreshRestoredSettings()
        return database
    }

    suspend fun refreshRestoredSettings() {
        DiscordRpcManager.reloadAfterRestore(GlobalYouTube.client)
        AuthManager().restorePersistedSession()
        ScrobbleSessions.restorePersistedAccounts()
        SongLikeState.refreshFromSettings()
    }
}
