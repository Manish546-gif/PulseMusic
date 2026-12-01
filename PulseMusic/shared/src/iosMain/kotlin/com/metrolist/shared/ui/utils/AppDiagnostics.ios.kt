package com.pulse.shared.ui.utils

import com.pulse.shared.crash.IosCrashRecovery
import platform.UIKit.UIDevice

internal actual suspend fun diagnosticDeviceInfo(): DiagnosticDeviceInfo =
    DiagnosticDeviceInfo(
        platform = UIDevice.currentDevice.systemName,
        version = UIDevice.currentDevice.systemVersion,
        device = UIDevice.currentDevice.model,
        crashes = runCatching { IosCrashRecovery.count() }.getOrNull(),
    )
