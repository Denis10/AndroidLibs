plugins {
    id("com.stifler.libs.build_logic.android.application")
}

android {
    namespace = "com.stifler.libs.sample"

    defaultConfig {
        applicationId = "com.stifler.libs.sample"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":permissions"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.core.ktx)
}
