plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "ro.warren.core.crypto"
}

dependencies {
    api(project(":core:model"))
    testImplementation(libs.junit)
}
