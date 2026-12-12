// Modul Kotlin pur: fără Android, ca să poată fi folosit și testat oriunde.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    testImplementation(libs.junit)
}
