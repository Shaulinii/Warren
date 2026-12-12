// Kotlin pur: parserul se scrie și se testează fără telefon.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(project(":core:model"))
    testImplementation(libs.junit)
}
