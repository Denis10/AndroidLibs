package com.stifler.libs.permissions

import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.net.toUri

/**
 * Creates and remembers a [PermissionState] for a single platform permission.
 *
 * The returned [PermissionState.status] is recomputed on every composition
 * (via [ContextCompat.checkSelfPermission]), so it automatically stays
 * accurate even when the user grants or revokes the permission from Settings
 * while the app is in the background.
 *
 * Usage:
 * ```kotlin
 * val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
 *
 * if (cameraPermission.status.isGranted) {
 *     CameraPreview()
 * } else {
 *     Button(onClick = { cameraPermission.launchPermissionRequest() }) {
 *         Text("Grant Camera")
 *     }
 * }
 * ```
 *
 * @param permission A platform permission constant, e.g.
 *   [android.Manifest.permission.ACCESS_FINE_LOCATION].
 * @return [PermissionState] bound to this composition.
 */
@Composable
fun rememberPermissionState(permission: String): PermissionState {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    val launcher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) {
            // Result is absorbed; isGranted is recomputed via
            // checkSelfPermission on the next composition pass.
        }

    // Re-evaluate every composition so the state stays accurate when the user
    // returns from Settings (where they may have granted or revoked).
    val isGranted =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    val shouldShowRationale = activity.shouldShowRequestPermissionRationale(permission)

    val status =
        PermissionStatus(
            isGranted = isGranted,
            shouldShowRationale = shouldShowRationale,
            isPermanentlyDenied = !isGranted && !shouldShowRationale,
        )

    val openSettings: () -> Unit =
        remember {
            {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                intent.data = "package:${context.packageName}".toUri()
                context.startActivity(intent)
            }
        }

    return remember(status, openSettings) {
        PermissionState(
            status = status,
            launchPermissionRequest = { launcher.launch(permission) },
            openAppSettings = openSettings,
        )
    }
}
