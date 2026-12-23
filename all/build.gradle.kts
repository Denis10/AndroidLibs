plugins {
    id("com.stifler.libs.build_logic.android.library")
    id("com.stifler.libs.build_logic.android.publishing")
}

android {
    namespace = "com.stifler.libs.all"
}

dependencies {
    api(project(":permissions"))
}
