/**
 * pulse Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.pulse.desktop.di

import com.pulse.desktop.state.playback.PlayerState
import com.pulse.desktop.storage.DownloadManager
import com.pulse.desktop.storage.SongCacheManager
import com.pulse.desktop.storage.desktopSongOfflineAvailability
import com.pulse.desktop.youtube.DesktopPageBoundTokenRuntime
import com.metrolist.innertubex.extraction.TokenProvider
import com.pulse.shared.db.MusicDatabase
import com.pulse.shared.db.OfflineSongAvailability
import com.pulse.shared.db.daos.DatabaseDao
import com.pulse.shared.db.getDatabaseBuilder
import com.pulse.shared.youtube.playback.DesktopTokenProvider
import com.pulse.shared.youtube.playback.LocalAudioSource
import org.koin.dsl.module

val composeStateModule =
    module {
        single<MusicDatabase> { getDatabaseBuilder().build() }
        single<LocalAudioSource> {
            LocalAudioSource { id, song ->
                DownloadManager.getLocalPlaybackResource(id, song) ?: SongCacheManager.getCachedPlaybackResource(id, song)
            }
        }
        single<DatabaseDao> { get<MusicDatabase>().dao() }
        single<OfflineSongAvailability> { desktopSongOfflineAvailability(get()) }
        single { DesktopPageBoundTokenRuntime() }
        single<TokenProvider> {
            DesktopTokenProvider(get<DesktopPageBoundTokenRuntime>()) {
                val queue = PlayerState.queue.snapshots.value
                queue.displayedItems
                    .asSequence()
                    .drop(queue.currentIndex + 1)
                    .take(2)
                    .map { it.id }
                    .toList()
            }
        }
    }
