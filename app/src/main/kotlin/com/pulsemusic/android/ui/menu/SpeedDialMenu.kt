package com.pulsemusic.android.ui.menu

import androidx.compose.runtime.Composable
import com.pulsemusic.shared.db.MusicDatabase
import com.pulsemusic.shared.model.YTItem
import com.pulsemusic.shared.ui.menu.SpeedDialToggle
import org.koin.compose.koinInject
import com.pulsemusic.shared.ui.menu.rememberSpeedDialToggle as rememberSharedSpeedDialToggle

@Composable
internal fun rememberSpeedDialToggle(item: YTItem): SpeedDialToggle = rememberSharedSpeedDialToggle(item, koinInject<MusicDatabase>())
