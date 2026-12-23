package com.stifler.libs.permissions

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

/**
 * Unwraps nested [ContextWrapper]s (e.g. [android.view.ContextThemeWrapper]) to find the
 * underlying [Activity].
 *
 * [androidx.compose.ui.platform.LocalContext] is not guaranteed to be the [Activity] itself —
 * nested navigation/theming can wrap it — so callers must not assume a direct cast succeeds.
 */
internal tailrec fun Context.findActivity(): Activity =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> error("Permission requests require an Activity context; none was found in $this")
    }
