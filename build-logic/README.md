# build-logic (`com.stifler.libs.build_logic`)

Reusable Gradle convention plugins shared by this repository and consumable from
other projects.

- Plugin project artifact: `com.stifler.libs.build_logic:convention:0.1.0`
- Kotlin package: `com.stifler.libs.build_logic`

## Plugins

| Plugin ID | What it applies |
|---|---|
| `com.stifler.libs.build_logic.android.application` | `com.android.application`, Compose, common Android SDK/Java config, `targetSdk` |
| `com.stifler.libs.build_logic.android.library` | `com.android.library`, common Android SDK/Java config |
| `com.stifler.libs.build_logic.android.compose` | Kotlin Compose plugin and `android.buildFeatures.compose = true` |
| `com.stifler.libs.build_logic.android.publishing` | `maven-publish` release variant publication with sources, Dokka javadoc and POM metadata |
| `com.stifler.libs.build_logic.jvm.library` | Kotlin JVM + `java-library`, Java 17 compatibility |
| `com.stifler.libs.build_logic.jvm.publishing` | `maven-publish` with sources/javadoc jars and POM metadata |

Common Android config reads `compileSdk`, `minSdk`, `targetSdk` from the root
version catalog, and also accepts the `android-compileSdk`,
`android-compileSdkMinor`, `android-minSdk`, and `android-targetSdk` aliases.

Android library namespaces, application IDs, module dependencies, and
publishing metadata are intentionally left to each module/project.

## Use in another project (local)

In the consuming project's `settings.gradle.kts`:

```kotlin
pluginManagement {
    includeBuild("../AndroidLibs/build-logic")
}
```

The consuming project must provide:

- the version catalog aliases used by the conventions (`compileSdk` / `minSdk` /
  `targetSdk`, or the `android-*` aliases)
- AGP, Kotlin JVM, and Kotlin Compose plugins on the build classpath (for
  example with `plugins { alias(...) apply false }` in its root build)

Then apply plugin IDs directly:

```kotlin
plugins {
    id("com.stifler.libs.build_logic.android.library")
    id("com.stifler.libs.build_logic.android.compose")
    id("com.stifler.libs.build_logic.android.publishing")
}
```

## Publish and consume as Maven plugins

```bash
./gradlew -p build-logic :convention:publishToMavenLocal
```

This publishes:

- `com.stifler.libs.build_logic:convention:0.1.0`
- plugin marker artifacts, e.g.
  `com.stifler.libs.build_logic.android.library:com.stifler.libs.build_logic.android.library.gradle.plugin:0.1.0`

Once published to Maven/JitPack/Central, a consumer can use the plugin markers
from `pluginManagement { repositories { ... } }` instead of `includeBuild`.

## Extend

1. Add a plugin class under
   `convention/src/main/kotlin/com/stifler/libs/build_logic/`.
2. Register its ID and implementation class in
   `convention/build.gradle.kts`.
3. Reuse or extend the helpers in `ProjectExtensions.kt` and `Publishing.kt`:
   - `libsExt`
   - `configureAndroidCommon()`
   - `configureAndroidCompose()`
   - `configureAndroidLibraryPublishing()`
   - `configureJvmLibraryPublishing()`
4. Add new versions/dependencies to
   `../gradle/libs.versions.toml`; this build imports the root catalog directly.
