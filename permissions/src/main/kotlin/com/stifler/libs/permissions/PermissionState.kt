package com.stifler.libs.permissions

/**
 * Holds the current [status] of a runtime permission together with actions to
 * request it or open app Settings.
 *
 * Obtain an instance via [rememberPermissionState].
 */
class PermissionState internal constructor(
    /** Current permission status, recomputed on every composition. */
    val status: PermissionStatus,
    /** Launches the system permission dialog. */
    val launchPermissionRequest: () -> Unit,
    /** Opens the app's detail page in system Settings. */
    val openAppSettings: () -> Unit,
)
