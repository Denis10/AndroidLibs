import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
    `maven-publish`
}

group = providers.gradleProperty("GROUP").orElse("com.stifler.libs.build_logic").get()
version = providers.gradleProperty("VERSION_NAME").orElse("0.1.0").get()

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "com.stifler.libs.build_logic.android.application"
            implementationClass = "com.stifler.libs.build_logic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "com.stifler.libs.build_logic.android.library"
            implementationClass = "com.stifler.libs.build_logic.AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "com.stifler.libs.build_logic.android.compose"
            implementationClass = "com.stifler.libs.build_logic.AndroidComposeConventionPlugin"
        }
        register("androidPublishing") {
            id = "com.stifler.libs.build_logic.android.publishing"
            implementationClass = "com.stifler.libs.build_logic.AndroidPublishingConventionPlugin"
        }
        register("jvmLibrary") {
            id = "com.stifler.libs.build_logic.jvm.library"
            implementationClass = "com.stifler.libs.build_logic.JvmLibraryConventionPlugin"
        }
        register("jvmPublishing") {
            id = "com.stifler.libs.build_logic.jvm.publishing"
            implementationClass = "com.stifler.libs.build_logic.JvmPublishingConventionPlugin"
        }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}
