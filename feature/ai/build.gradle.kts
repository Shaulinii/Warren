plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "ro.warren.ai"
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.mediapipe.tasks.decision)
    implementation(libs.kotlinx.coroutines.core)
}
