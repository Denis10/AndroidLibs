package com.stifler.libs.build_logic

import org.gradle.api.Plugin
import org.gradle.api.Project

class JvmPublishingConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.run {
            pluginManager.apply("maven-publish")
            pluginManager.withPlugin("java") {
                configureJvmLibraryPublishing()
            }
        }
    }
}
