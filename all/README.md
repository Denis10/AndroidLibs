# all (`com.stifler.libs.all`)

Aggregate Android library artifact that exposes every published Android runtime
library through `api` dependencies, so consumers can pull all libraries with one
dependency.

- Artifact: `com.stifler.libs:all:0.1.1`
- Currently depends on:
  - `com.stifler.libs:permissions:0.1.1`

`lint-rules` is intentionally **not** included because it is a build-time ktlint
ruleset, not an Android runtime dependency.

## Dependency

```kotlin
// From Maven / publishToMavenLocal
implementation("com.stifler.libs:all:0.1.1")

// Or JitPack's generated aggregate for the whole multi-module repo:
implementation("com.github.Denis10:AndroidLibs:v0.1.1")
```

Prefer individual modules when an app only needs one library; use `all` when
pulling every runtime library at the same version is convenient.

## Add a new library to `all`

When adding a new Android runtime library, add it to `build.gradle.kts`:

```kotlin
dependencies {
    api(project(":permissions"))
    api(project(":nextlib"))
}
```

## Build and publish locally

```bash
./gradlew :all:assembleRelease
./gradlew :all:publishToMavenLocal
```

The module uses the shared Android library and publishing conventions
(`com.stifler.libs.build_logic.android.library`,
`com.stifler.libs.build_logic.android.publishing`).
