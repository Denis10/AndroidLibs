package com.stifler.libs.permissions

import android.Manifest
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.provider.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * A location-aware permission gate that extends [PermissionGate] with a GPS
 * enabled check.
 *
 * The lifecycle is:
 * 1. Request the runtime permission (delegated to [PermissionGate]).
 * 2. Once the permission is granted, check whether GPS/location is enabled.
 *    If it is, compose [content]. If not, prompt the user to enable it via
 *    system Settings.
 *
 * The GPS status is refreshed every time the lifecycle reaches RESUMED, so
 * it stays accurate when the user returns from enabling GPS in Settings.
 *
 * @param modifier [Modifier] forwarded to the underlying [PermissionGate].
 * @param permission The location permission to request.
 *   Defaults to [Manifest.permission.ACCESS_FINE_LOCATION].
 * @param content Composed only when the runtime permission is granted
 *   **and** GPS is enabled.
 */
@Composable
fun LocationPermissionGate(
    modifier: Modifier = Modifier,
    permission: String = Manifest.permission.ACCESS_FINE_LOCATION,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val locationManager =
        remember {
            context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        }
    val lifecycleOwner = LocalLifecycleOwner.current

    var isGpsEnabled by remember {
        mutableStateOf(isLocationProviderEnabled(locationManager))
    }

    // Refresh GPS status every time the activity resumes so it picks up
    // changes the user makes in settings.
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    isGpsEnabled = isLocationProviderEnabled(locationManager)
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    PermissionGate(
        permission = permission,
        modifier = modifier,
        deniedMessage =
            "The compass uses your location for accurate heading and " +
                "future sky-mapping features.",
        rationaleText =
            "Location access helps the compass provide accurate bearings " +
                "and will power upcoming sky-mapping features. " +
                "Please grant the location permission to get the best experience.",
        permanentlyDeniedText =
            "Location permission has been permanently denied. " +
                "Open Settings to enable it manually, then return to the app.",
    ) {
        // Permission is granted — now check GPS
        if (isGpsEnabled) {
            content()
        } else {
            GpsDisabledDialog(
                onOpenSettings = {
                    val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                    context.startActivity(intent)
                },
            )
        }
    }
}

/**
 * Checks whether at least one location provider (GPS or network) is enabled.
 */
private fun isLocationProviderEnabled(locationManager: LocationManager): Boolean =
    locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

/**
 * Dialog prompting the user to enable GPS / location services.
 */
@Composable
private fun GpsDisabledDialog(onOpenSettings: () -> Unit) {
    AlertDialog(
        onDismissRequest = { /* user must enable GPS to proceed */ },
        title = { Text("Enable Location") },
        text = {
            Text(
                "Device location is turned off. " +
                    "Enable it in Settings for accurate compass readings.",
            )
        },
        confirmButton = {
            TextButton(onClick = onOpenSettings) {
                Text("Open Settings")
            }
        },
    )
}
