import org.gradle.language.jvm.tasks.ProcessResources

plugins {
    id("com.stifler.libs.build_logic.jvm.library")
    id("com.stifler.libs.build_logic.jvm.publishing")
}

dependencies {
    implementation(libs.ktlint.cli.ruleset.core)
}

tasks.named<ProcessResources>("processResources") {
    from(rootProject.layout.projectDirectory.file(".editorconfig")) {
        into("com/stifler/lint_rules/editorconfig")
        rename { "default.editorconfig" }
    }
}
