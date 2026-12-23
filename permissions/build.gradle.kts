plugins {
    id("com.stifler.libs.build_logic.android.library")
    id("com.stifler.libs.build_logic.android.compose")
    id("com.stifler.libs.build_logic.android.publishing")
}

android {
    namespace = "com.stifler.libs.permissions"
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
}
