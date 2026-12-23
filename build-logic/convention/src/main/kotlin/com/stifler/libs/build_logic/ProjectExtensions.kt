package com.stifler.libs.build_logic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType

val Project.libsExt: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.versionOrNull(alias: String): String? =
    findVersion(alias).orElse(null)?.requiredVersion

internal fun VersionCatalog.requiredVersion(vararg aliases: String): String =
    aliases.firstNotNullOfOrNull(::versionOrNull)
        ?: error("Missing version in version catalog. Add one of: ${aliases.joinToString()}")

fun Project.configureAndroidCommon() {
    val compileSdk = libsExt.versionOrNull("compileSdk")
    val (compileSdkMajor, compileSdkMinor) =
        if (compileSdk != null) {
            compileSdk.substringBefore('.').toInt() to compileSdk.substringAfter('.', "0").toInt()
        } else {
            libsExt.requiredVersion("android-compileSdk").toInt() to
                (libsExt.versionOrNull("android-compileSdkMinor")?.toInt() ?: 0)
        }
    val minSdkVersion = libsExt.requiredVersion("minSdk", "android-minSdk").toInt()

    extensions.configure<CommonExtension> {
        compileSdk {
            version = release(compileSdkMajor) {
                minorApiLevel = compileSdkMinor
            }
        }
        defaultConfig.minSdk = minSdkVersion
    }
}

fun Project.configureAndroidCompose() {
    pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
    pluginManager.withPlugin("com.android.application") {
        extensions.configure<CommonExtension> {
            buildFeatures.compose = true
        }
    }
    pluginManager.withPlugin("com.android.library") {
        extensions.configure<CommonExtension> {
            buildFeatures.compose = true
        }
    }
}
