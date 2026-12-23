package com.stifler.libs.permissions

/**
 * Snapshot of a runtime permission state.
 *
 * @property isGranted The permission is currently granted.
 * @property shouldShowRationale The user has denied the permission at least once
 *   (but not permanently), so an explanation dialog should be shown before requesting again.
 * @property isPermanentlyDenied The user has denied the permission and checked
 *   "Don't ask again", or the platform indicates that showing a rationale is no longer
 *   appropriate. The user must be directed to app Settings to grant the permission.
 */
data class PermissionStatus(
    val isGranted: Boolean,
    val shouldShowRationale: Boolean,
    val isPermanentlyDenied: Boolean,
)
