package com.pulsemusic.android.ui.menu

import androidx.compose.runtime.Composable
import com.pulse.shared.db.MusicDatabase
import com.pulse.shared.model.YTItem
import com.pulse.shared.ui.menu.SpeedDialToggle
import org.koin.compose.koinInject
import com.pulse.shared.ui.menu.rememberSpeedDialToggle as rememberSharedSpeedDialToggle

@Composable
internal fun rememberSpeedDialToggle(item: YTItem): SpeedDialToggle = rememberSharedSpeedDialToggle(item, koinInject<MusicDatabase>())
