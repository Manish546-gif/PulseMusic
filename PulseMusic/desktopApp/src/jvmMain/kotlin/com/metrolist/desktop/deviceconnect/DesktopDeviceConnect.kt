package com.pulse.desktop.deviceconnect

import com.pulse.shared.deviceconnect.DeviceConnectDeviceType
import com.pulse.shared.deviceconnect.DeviceConnectManager

object DesktopDeviceConnect {
    val manager = DeviceConnectManager(localDeviceType = DeviceConnectDeviceType.DESKTOP)
}
