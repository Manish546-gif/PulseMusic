/*
 * pulse Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.pulse.shared.api.lyrics.romanizer

import com.pulse.shared.utils.XdgUtils
import java.io.File

internal actual fun glyphmindStorageDirectory(): String = File(XdgUtils.getXdgDataHome(), "pulse/glyphmind").absolutePath

internal actual fun removeLegacyJapaneseDictionary() {
    File(XdgUtils.getXdgDataHome(), "pulse/japanese-dictionary").deleteRecursively()
}
