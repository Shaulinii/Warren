// Kotlin pur: unealta comună de extragere, folosită de toate parserele de platformă.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    api(project(":core:model"))
    testImplementation(libs.junit)
}
