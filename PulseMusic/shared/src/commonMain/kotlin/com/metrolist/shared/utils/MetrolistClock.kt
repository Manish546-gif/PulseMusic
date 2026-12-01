package com.pulse.shared.utils

import kotlin.time.Clock

object pulseClock {
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()
}
