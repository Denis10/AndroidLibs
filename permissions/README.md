# permissions (`com.stifler.libs.permissions`)

Compose helpers for Android runtime-permission flows and location/GPS gates.

- Artifact: `com.stifler.libs:permissions:0.1.0`
- Package: `com.stifler.libs.permissions`
- `minSdk`: 26
- Java/Kotlin target: 17
- Compose dependencies are exposed as `api` (Compose BOM `2026.12.00`), so
  Compose apps can call the composables directly.

## Dependency

```kotlin
// From Maven / publishToMavenLocal
implementation("com.stifler.libs:permissions:0.1.0")

// Or from JitPack after tagging the repo:
implementation("com.github.<owner>.AndroidLibs:permissions:v0.1.0")
```

The library does not declare Android permissions in its manifest; declare the
permissions your feature needs in the app manifest:

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
```

## API

### `PermissionGate`

Handles the full runtime-permission lifecycle in one composable:

1. Not yet requested → inline prompt with a **Grant Permission** button.
2. Denied once (`shouldShowRationale = true`) → rationale `AlertDialog`.
3. Permanently denied → dialog directing the user to app Settings.
4. Granted → renders `content`.

```kotlin
PermissionGate(permission = Manifest.permission.CAMERA) {
    CameraPreview()
}
```

Titles/messages can be customized:

```kotlin
PermissionGate(
    permission = Manifest.permission.CAMERA,
    deniedTitle = "Camera required",
    deniedMessage = "Enable camera access to scan documents.",
    rationaleTitle = "Why camera access?",
    rationaleText = "The camera is used only to scan documents.",
    permanentlyDeniedTitle = "Camera disabled",
    permanentlyDeniedText = "Enable camera access in Settings to continue.",
) {
    CameraPreview()
}
```

### `LocationPermissionGate`

Requests a location permission (defaults to `ACCESS_FINE_LOCATION`) through
`PermissionGate`, then checks whether GPS or network location is enabled. If
location services are off, it shows a dialog that opens the system location
settings and refreshes when the activity resumes.

```kotlin
LocationPermissionGate {
    CompassContent()
}
```

Notes:
- Pass a custom `permission` if needed, e.g.
  `LocationPermissionGate(permission = Manifest.permission.ACCESS_COARSE_LOCATION) { ... }`.
- The default rationale/denied copy currently mentions "the compass"; adjust the
  composable or override the messages in a future version if reusing it outside
  that feature.

### `rememberPermissionState`

For custom permission UIs, use the state holder directly:

```kotlin
val camera = rememberPermissionState(Manifest.permission.CAMERA)

when {
    camera.status.isGranted -> CameraPreview()
    camera.status.shouldShowRationale -> {
        Button(onClick = camera.launchPermissionRequest) {
            Text("Grant camera")
        }
    }
    camera.status.isPermanentlyDenied -> {
        Button(onClick = camera.openAppSettings) {
            Text("Open Settings")
        }
    }
    else -> {
        Button(onClick = camera.launchPermissionRequest) {
            Text("Request camera")
        }
    }
}
```

`PermissionState` exposes:
- `status: PermissionStatus` (`isGranted`, `shouldShowRationale`,
  `isPermanentlyDenied`), recomputed on every composition so changes made in
  system Settings are picked up.
- `launchPermissionRequest: () -> Unit`
- `openAppSettings: () -> Unit`

The context is unwrapped to find the underlying `Activity`, so it works inside
themed/navigation `ContextWrapper`s as well.

## Sample

See the demo screen in
[`../sample/src/main/kotlin/com/stifler/libs/sample/permissions/PermissionsSample.kt`](../sample/src/main/kotlin/com/stifler/libs/sample/permissions/PermissionsSample.kt).

## Build and publish locally

```bash
./gradlew :permissions:assembleRelease
./gradlew :permissions:publishToMavenLocal
```

The module applies the shared Android library, Compose, and publishing
conventions (`com.stifler.libs.build_logic.android.library`,
`.android.compose`, `.android.publishing`). It builds an AAR with sources and
Dokka javadoc jars.
