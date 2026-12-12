plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "ro.warren.collector"
}

dependencies {
    // Serviciul depinde DOAR de contracte. Nu știe ce parsere există:
    // le primește de la aplicație prin CollectorHost.
    api(project(":core:model"))
}
