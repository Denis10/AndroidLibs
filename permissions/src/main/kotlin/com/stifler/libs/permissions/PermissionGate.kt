package com.stifler.libs.permissions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Universal permission gate composable.
 *
 * Internally manages the full runtime-permission lifecycle:
 * 1. **Not yet requested** — shows an inline prompt with a "Grant Permission" button.
 * 2. **Denied once** (`shouldShowRationale = true`) — shows a rationale
 *    [AlertDialog] explaining why the permission is needed and offering
 *    to request it again.
 * 3. **Permanently denied** — shows an [AlertDialog] directing the user
 *    to open app Settings, with a button that launches
 *    `ACTION_APPLICATION_DETAILS_SETTINGS`.
 * 4. **Granted** — calls [content].
 *
 * The dialog title and text are customizable but come with sensible defaults
 * derived from the permission name.
 *
 * Usage:
 * ```kotlin
 * PermissionGate(permission = Manifest.permission.CAMERA) {
 *     CameraPreview()
 * }
 * ```
 *
 * @param permission Platform permission string (e.g. [android.Manifest.permission.CAMERA]).
 * @param modifier [Modifier] applied to the non-dialog UI surfaces.
 * @param deniedTitle Title for the inline "not yet requested" prompt.
 * @param deniedMessage Body text for the inline prompt.
 * @param rationaleTitle Title for the "denied once" rationale [AlertDialog].
 * @param rationaleText Body text for the rationale dialog.
 * @param permanentlyDeniedTitle Title for the "permanently denied" [AlertDialog].
 * @param permanentlyDeniedText Body text for the permanently-denied dialog.
 * @param content Composed only when the permission is granted.
 */
@Composable
fun PermissionGate(
    permission: String,
    modifier: Modifier = Modifier,
    deniedTitle: String = "Permission Required",
    deniedMessage: String =
        "This feature requires " +
            "the ${permissionName(permission)} permission to function.",
    rationaleTitle: String = "Permission Needed",
    rationaleText: String =
        "This feature works best with " +
            "the ${permissionName(permission)} permission. " +
            "Please grant it to continue.",
    permanentlyDeniedTitle: String = "Permission Denied",
    permanentlyDeniedText: String =
        "The ${permissionName(permission)} " +
            "permission has been permanently denied. " +
            "Open Settings to enable it manually.",
    content: @Composable () -> Unit,
) {
    val state = rememberPermissionState(permission)

    // Distinguish "not yet requested" from "permanently denied":
    // both have isGranted=false and shouldShowRationale=false, but
    // "permanently denied" only makes sense after the user has explicitly
    // interacted with the system dialog.
    var hasEverLaunched by rememberSaveable { mutableStateOf(false) }

    if (state.status.isGranted) {
        content()
        return
    }

    when {
        hasEverLaunched && state.status.shouldShowRationale -> {
            RationaleDialog(
                title = rationaleTitle,
                text = rationaleText,
                onRequest = { state.launchPermissionRequest() },
                onDismiss = { hasEverLaunched = false },
            )
        }

        hasEverLaunched && state.status.isPermanentlyDenied -> {
            PermanentlyDeniedDialog(
                title = permanentlyDeniedTitle,
                text = permanentlyDeniedText,
                onOpenSettings = { state.openAppSettings() },
                onDismiss = { hasEverLaunched = false },
            )
        }

        else -> {
            InlinePermissionPrompt(
                title = deniedTitle,
                message = deniedMessage,
                onRequest = {
                    hasEverLaunched = true
                    state.launchPermissionRequest()
                },
                modifier = modifier,
            )
        }
    }
}

/**
 * [AlertDialog] shown when the user denied the permission once and the platform
 * indicates we should show a rationale before asking again.
 */
@Composable
private fun RationaleDialog(
    title: String,
    text: String,
    onRequest: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { /* user must explicitly choose */ },
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onRequest) {
                Text("Request Permission")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Not now")
            }
        },
    )
}

/**
 * [AlertDialog] shown when the permission is permanently denied.
 * The only recovery path is opening app Settings.
 */
@Composable
private fun PermanentlyDeniedDialog(
    title: String,
    text: String,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { /* user must use Settings */ },
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onOpenSettings) {
                Text("Open Settings")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Not now")
            }
        },
    )
}

/**
 * Inline prompt shown before the first permission request is made.
 */
@Composable
private fun InlinePermissionPrompt(
    title: String,
    message: String,
    onRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onRequest) {
            Text("Grant Permission")
        }
    }
}

/**
 * Extracts a human-readable name from a full permission constant.
 *
 * `android.permission.ACCESS_FINE_LOCATION` → `"Location"`
 * `android.permission.CAMERA` → `"Camera"`
 */
internal fun permissionName(permission: String): String {
    val suffix = permission.substringAfterLast(".")
    return suffix
        .removePrefix("ACCESS_")
        .removeSuffix("_PERMISSION")
        .replace("_", " ")
        .lowercase()
        .replaceFirstChar { it.uppercase() }
}
