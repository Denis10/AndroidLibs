package com.stifler.libs.build_logic

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPom
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register

fun Project.configureAndroidLibraryPublishing() {
    configurePublishingCoordinates()
    extensions.configure<LibraryExtension> {
        publishing {
            singleVariant("release") {
                withSourcesJar()
                withJavadocJar()
            }
        }
    }

    afterEvaluate {
        val releaseComponent = project.components.findByName("release")
            ?: error("Release software component was not created for ${project.path}")
        extensions.configure<PublishingExtension> {
            publications {
                register<MavenPublication>("release") {
                    from(releaseComponent)
                    groupId = project.group.toString()
                    artifactId = project.name
                    version = project.version.toString()
                    configurePomMetadata(pom)
                }
            }
        }
    }
}

fun Project.configureJvmLibraryPublishing() {
    configurePublishingCoordinates()
    extensions.configure<JavaPluginExtension> {
        withSourcesJar()
        withJavadocJar()
    }

    afterEvaluate {
        val javaComponent = project.components.findByName("java")
            ?: error("Java software component was not created for ${project.path}")
        extensions.configure<PublishingExtension> {
            publications {
                register<MavenPublication>("maven") {
                    from(javaComponent)
                    groupId = project.group.toString()
                    artifactId = project.name
                    version = project.version.toString()
                    configurePomMetadata(pom)
                }
            }
        }
    }
}

private fun Project.configurePublishingCoordinates() {
    group = providers.gradleProperty("GROUP").orElse("com.stifler.libs").get()
    version = providers.gradleProperty("VERSION_NAME").orElse("0.1.0").get()
}

private fun Project.configurePomMetadata(pom: MavenPom) {
    val pomUrl = providers.gradleProperty("POM_URL").orNull
    val pomLicenseName = providers.gradleProperty("POM_LICENSE_NAME").orNull
    val pomLicenseUrl = providers.gradleProperty("POM_LICENSE_URL").orNull
    val pomDeveloperId = providers.gradleProperty("POM_DEVELOPER_ID").orNull
    val pomDeveloperName = providers.gradleProperty("POM_DEVELOPER_NAME").orNull
    val pomScmUrl = providers.gradleProperty("POM_SCM_URL").orNull
    val pomScmConnection = providers.gradleProperty("POM_SCM_CONNECTION").orNull
    val pomScmDeveloperConnection = providers.gradleProperty("POM_SCM_DEVELOPER_CONNECTION").orNull
    val pomDescription = providers.gradleProperty("POM_DESCRIPTION").orNull
        ?: "Kotlin library: ${project.name}"

    pom.name.set(name)
    pom.description.set(pomDescription)

    if (pomUrl != null) {
        pom.url.set(pomUrl)
    }
    if (pomLicenseName != null && pomLicenseUrl != null) {
        pom.licenses {
            license {
                name.set(pomLicenseName)
                url.set(pomLicenseUrl)
            }
        }
    }
    if (pomDeveloperId != null) {
        pom.developers {
            developer {
                id.set(pomDeveloperId)
                name.set(pomDeveloperName ?: pomDeveloperId)
            }
        }
    }
    if (pomScmUrl != null) {
        pom.scm {
            url.set(pomScmUrl)
            if (pomScmConnection != null) {
                connection.set(pomScmConnection)
            }
            if (pomScmDeveloperConnection != null) {
                developerConnection.set(pomScmDeveloperConnection)
            }
        }
    }
}
