# AndroidLibs

A single Gradle multi-project repository for Android libraries, a ktlint ruleset
library, a reusable convention-plugin library, and one sample app for all
libraries.

Licensed under the [Apache License 2.0](LICENSE).

## Repository layout

```text
AndroidLibs/
├── .editorconfig                   # editable ktlint/IDE defaults (bundled into lint-rules)
├── gradle/libs.versions.toml       # shared versions, dependencies and plugins
├── gradle.properties               # shared group/version and POM metadata
├── build-logic/
│   ├── settings.gradle.kts
│   └── convention/                 # reusable Gradle convention plugin library
├── permissions/                    # :permissions Android library
├── lint-rules/                     # :lint-rules ktlint ruleset (JVM library)
├── all/                            # :all Android aggregate artifact for Maven
└── sample/                         # :sample app with demos for every library
```

- `permissions` contains the runtime-permission Compose helpers (package
  `com.stifler.libs.permissions`) — see [`permissions/README.md`](permissions/README.md).
  Its build file applies the library, Compose and publishing conventions.
- `lint-rules` contains custom ktlint rules (package `com.stifler.lint_rules`,
  rule set id `stifler`). It is a JVM library, not an Android runtime dependency,
  so it is intentionally **not** part of `all`. See
  [`lint-rules/README.md`](lint-rules/README.md) for usage and adding rules.
- `all` is an empty Android library that `api`-depends on every published Android
  runtime library, so Maven users can add one dependency to get all of them — see
  [`all/README.md`](all/README.md).
- `sample` is the demo host app. Each library gets its own package/screen inside
  it — see [`sample/README.md`](sample/README.md).
- `build-logic/convention` is a publishable Gradle plugin project (group
  `com.stifler.libs.build_logic`, artifact `convention`) containing the shared
  conventions. See [`build-logic/README.md`](build-logic/README.md).

## Per-library docs

- [`permissions/README.md`](permissions/README.md) — Android runtime permission
  Compose helpers
- [`lint-rules/README.md`](lint-rules/README.md) — custom ktlint ruleset and
  `.editorconfig` usage
- [`all/README.md`](all/README.md) — aggregate "all runtime libraries" artifact
- [`build-logic/README.md`](build-logic/README.md) — reusable Gradle convention
  plugins
- [`sample/README.md`](sample/README.md) — demo host app

## Shared configuration

- **Dependency / plugin versions:** edit only
  [`gradle/libs.versions.toml`](gradle/libs.versions.toml). `compileSdk`,
  `targetSdk`, `minSdk`, Kotlin, AGP, ktlint and Compose BOM versions live there.
- **Maven coordinates:** `GROUP` and `VERSION_NAME` in
  [`gradle.properties`](gradle.properties) apply to published modules.
- **Formatting / lint config:** edit the root
  [`.editorconfig`](.editorconfig). Android Studio/ktlint read it directly, and
  the `lint-rules` build bundles it into the jar as the default template
  `com/stifler/lint_rules/editorconfig/default.editorconfig`.
- **Convention plugins** in `build-logic/convention`:
  - `com.stifler.libs.build_logic.android.application` — applies
    `com.android.application`, Compose, common SDK/Java config, and `targetSdk`.
  - `com.stifler.libs.build_logic.android.library` — applies `com.android.library`
    plus common SDK/Java config.
  - `com.stifler.libs.build_logic.android.compose` — applies the Kotlin Compose
    plugin and enables `android.buildFeatures.compose`.
  - `com.stifler.libs.build_logic.android.publishing` — applies `maven-publish` and
    publishes the release variant with sources and Dokka javadoc jars plus POM
    metadata.
  - `com.stifler.libs.build_logic.jvm.library` — applies Kotlin JVM + `java-library`
    with Java 17 compatibility.
  - `com.stifler.libs.build_logic.jvm.publishing` — applies `maven-publish` with
    sources/javadoc jars and POM metadata for JVM libraries.

  Common config reads `compileSdk`, `minSdk`, `targetSdk` from the root catalog
  (and also accepts `android-compileSdk`, `android-compileSdkMinor`,
  `android-minSdk`, `android-targetSdk` aliases for reuse in existing projects).

Examples:

```kotlin
// Android library module (permissions/build.gradle.kts)
plugins {
    id("com.stifler.libs.build_logic.android.library")
    id("com.stifler.libs.build_logic.android.compose")
    id("com.stifler.libs.build_logic.android.publishing")
}

android {
    namespace = "com.stifler.libs.permissions"
}
```

```kotlin
// JVM library module (lint-rules/build.gradle.kts)
plugins {
    id("com.stifler.libs.build_logic.jvm.library")
    id("com.stifler.libs.build_logic.jvm.publishing")
}

dependencies {
    implementation(libs.ktlint.cli.ruleset.core)
}
```

```kotlin
// App module (sample/build.gradle.kts)
plugins {
    id("com.stifler.libs.build_logic.android.application")
}

android {
    namespace = "com.stifler.libs.sample"
    defaultConfig {
        applicationId = "com.stifler.libs.sample"
    }
}
```

## Lint rules (`lint-rules`)

Full usage, `.editorconfig` overrides, and adding rules are documented in
[`lint-rules/README.md`](lint-rules/README.md).

The `:lint-rules` module packages custom ktlint rules discovered through
`META-INF/services/com.pinterest.ktlint.cli.ruleset.core.api.RuleSetProviderV3`.

Current rule set:
- Rule set id: `stifler`
- Rule: `stifler:no-double-bang` — bans `!!` and points to safe calls, early
  returns, or `requireNotNull`.

Consume it with kotlinter (or any ktlint setup using the same ktlint version):

```kotlin
plugins {
    id("org.jmailen.kotlinter") version "<kotlinter-version>"
}

dependencies {
    // Local Maven publication
    ktlint("com.stifler.libs:lint-rules:0.1.0")
    // Or from JitPack:
    // ktlint("com.github.Denis10.AndroidLibs:lint-rules:v0.1.0")
}
```

The consumer project's own `.editorconfig` always remains in control. Copy
`com/stifler/lint_rules/editorconfig/default.editorconfig` from the jar as a
starting point, or use the repo's root `.editorconfig`, and edit it for the
project. Standard ktlint toggles also work for custom rules:

```editorconfig
[*.{kt,kts}]
ktlint_stifler_no-double-bang = disabled
```

Changing the root `.editorconfig` and rebuilding updates the bundled default
copy automatically.

Adding a rule:
1. Add a `Rule` implementation under
   `lint-rules/src/main/kotlin/com/stifler/lint_rules/` using
   `RuleId("$RULE_SET_ID:<rule-name>")` and implement
   `RuleAutocorrectApproveHandler` (the current ktlint API).
2. Register it in `StiflerRuleSetProvider.getRuleProviders()`.
3. If the rule needs options, declare ktlint `EditorConfigProperty`s on the rule
   so projects can tune it from `.editorconfig`.
4. Keep `ktlint` in `gradle/libs.versions.toml` in lockstep with the ktlint
   engine bundled by the consumer's kotlinter version.

## Build and test locally

```bash
./gradlew :permissions:assembleRelease
./gradlew :lint-rules:jar
./gradlew :sample:assembleDebug
./gradlew :all:assembleRelease

# Verify Maven publications locally
./gradlew :permissions:publishToMavenLocal :all:publishToMavenLocal :lint-rules:publishToMavenLocal

# Publish the convention plugin library locally
./gradlew -p build-logic :convention:publishToMavenLocal
```

Local Maven coordinates:

```text
com.stifler.libs:permissions:0.1.0
com.stifler.libs:lint-rules:0.1.0
com.stifler.libs:all:0.1.0

# Convention plugin artifact
com.stifler.libs.build_logic:convention:0.1.0
# Plugin markers are also published, e.g.:
com.stifler.libs.build_logic.android.library:com.stifler.libs.build_logic.android.library.gradle.plugin:0.1.0
```

## Reuse the build-logic library in another project

For local reuse, include the `build-logic` build from the other project's
`settings.gradle.kts`:

```kotlin
pluginManagement {
    includeBuild("../AndroidLibs/build-logic")
}
```

The consuming project needs the shared catalog keys used by the conventions
(`compileSdk`/`minSdk`/`targetSdk`, or the `android-*` aliases) and must make AGP,
Kotlin JVM and Kotlin Compose plugins available on its build classpath (for
example via `plugins { alias(...) apply false }` in its root build). Then apply
the plugin IDs directly, just like in this repo.

Once published to Maven/JitPack/Central, consume the plugin markers from a
`pluginManagement { repositories { ... } }` block instead of `includeBuild`.

To **extend** the build logic, add a small plugin class under
`build-logic/convention/src/main/kotlin/com/stifler/libs/build_logic/`, register
its ID and implementation class in `build-logic/convention/build.gradle.kts`, and
reuse the helpers in `ProjectExtensions.kt` / `Publishing.kt` (`libsExt`,
`configureAndroidCommon()`, `configureAndroidCompose()`,
`configureAndroidLibraryPublishing()`, `configureJvmLibraryPublishing()`).

## Use from Git (JitPack)

Published on JitPack: <https://jitpack.io/#Denis10/AndroidLibs/v0.1.0>.

Tag future releases the same way:

```bash
git tag v0.1.1
git push origin v0.1.1
```

Add JitPack to the consumer's `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

Then depend on one library or all Android runtime libraries:

```kotlin
// One library
implementation("com.github.Denis10.AndroidLibs:permissions:v0.1.0")

// All Android runtime libraries (JitPack's aggregate for a multi-module repo)
implementation("com.github.Denis10:AndroidLibs:v0.1.0")

// Lint rules (build-time dependency)
ktlint("com.github.Denis10.AndroidLibs:lint-rules:v0.1.0")
```

JitPack builds the tag on first request (at <https://jitpack.io>), so the first
download can be slower. The repository tag is the version; no Maven publishing
setup or secrets are required.

## Publish to Maven (future)

`maven-publish` is already configured for every library module, `all`, and the
convention plugin. When you are ready to publish publicly, use **Maven Central**
through the Central Portal (<https://central.sonatype.com/>). Google Maven is only
for Google's own artifacts, and GitHub Packages requires authentication for
consumers, so Central is the standard public option. JitPack can stay available
as the zero-setup git dependency path.

Before your first Central release:

1. Register/verify a namespace in the Central Portal. Without your own domain,
   verify `io.github.denis10` and set `GROUP=io.github.denis10` in
   `gradle.properties` (JitPack coordinates stay under `com.github.Denis10...`
   regardless of `GROUP`).
2. POM metadata and the Apache-2.0 license are already filled in
   (`LICENSE`, `POM_URL`, `POM_LICENSE_*`, `POM_DEVELOPER_*`, `POM_SCM_*`).
   Central requires complete POM metadata and GPG signatures.
3. Add a Central publisher plugin (for example `com.vanniktech.maven.publish`,
   or `com.gradleup.nmcp` to upload the existing `maven-publish` publications
   through the Central Portal API) and a GPG key.
4. Publish on a tag with a GitHub Actions workflow or locally.

Future Maven Central coordinates (not published yet; available after switching
`GROUP` to the verified Central namespace and setting up signing/upload):

```text
io.github.denis10:permissions:0.1.0   # one Android library
io.github.denis10:lint-rules:0.1.0    # ktlint ruleset
io.github.denis10:all:0.1.0           # all Android runtime libraries
```

## Add a new library

For an Android library:
1. Create a folder (for example `nextlib/`) with `nextlib/build.gradle.kts`:

   ```kotlin
   plugins {
       id("com.stifler.libs.build_logic.android.library")
       id("com.stifler.libs.build_logic.android.publishing")
       // add id("com.stifler.libs.build_logic.android.compose") if needed
   }

   android {
       namespace = "com.stifler.libs.nextlib"
   }
   ```

   Put sources in `nextlib/src/main/kotlin/...`.

For a JVM library apply `com.stifler.libs.build_logic.jvm.library` and
`com.stifler.libs.build_logic.jvm.publishing` instead.

2. Register it in `settings.gradle.kts`:

   ```kotlin
   include(":nextlib")
   ```

3. If it is an Android runtime library, add it to the "all" artifact in
   `all/build.gradle.kts`:

   ```kotlin
   dependencies {
       api(project(":permissions"))
       api(project(":nextlib"))
   }
   ```

4. Add its demo screen under `sample/src/main/kotlin/com/stifler/libs/sample/nextlib/`
   and add `implementation(project(":nextlib"))` to `sample/build.gradle.kts`.

5. Add any new dependencies or plugin versions to `gradle/libs.versions.toml`.
# AndroidLibs
