package com.pulsemusic.shared.ui

import com.pulsemusic.innertubex.InnerTubeHttpException
import com.pulsemusic.shared.generated.resources.Res
import com.pulsemusic.shared.generated.resources.error_unknown
import com.pulsemusic.shared.generated.resources.page_load_failed_with_error
import org.jetbrains.compose.resources.getString

suspend fun Throwable.localizedPageLoadError(): String =
    getString(
        Res.string.page_load_failed_with_error,
        (this as? InnerTubeHttpException)?.status?.toString() ?: this::class.simpleName ?: getString(Res.string.error_unknown),
    )
