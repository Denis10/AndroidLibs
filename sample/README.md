# sample (`com.stifler.libs.sample`)

Demo host app for the libraries in this repository. It is an Android application
module (`com.android.application` via the shared application convention), not a
published library.

- Package / namespace: `com.stifler.libs.sample`
- Entry point: `sample/src/main/kotlin/com/stifler/libs/sample/MainActivity.kt`
- Current demos:
  - `permissions/PermissionsSample.kt` — camera permission gate using
    `PermissionGate` from `:permissions`

## Build and run

```bash
./gradlew :sample:assembleDebug
```

## Add a library demo

1. Add the library dependency to `sample/build.gradle.kts`:

   ```kotlin
   dependencies {
       implementation(project(":permissions"))
       implementation(project(":nextlib"))
   }
   ```

2. Add a sample screen under
   `sample/src/main/kotlin/com/stifler/libs/sample/<lib>/`.
3. Wire it into `MainActivity.kt` (or a sample navigation host as the app grows).

Keep one package/screen group per library so the sample stays organized as more
libraries are added.
