package com.stifler.libs.build_logic

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.run {
            pluginManager.apply("com.android.application")
            configureAndroidCommon()
            configureAndroidCompose()
            extensions.configure<ApplicationExtension> {
                defaultConfig.targetSdk =
                    libsExt.requiredVersion("targetSdk", "android-targetSdk", "android-compileSdk")
                        .toInt()
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }
            }
        }
    }
}
