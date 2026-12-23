package com.stifler.libs.build_logic

import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidPublishingConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.run {
            pluginManager.apply("maven-publish")
            pluginManager.withPlugin("com.android.library") {
                configureAndroidLibraryPublishing()
            }
        }
    }
}
