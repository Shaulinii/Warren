// Kotlin pur: parserul se scrie și se testează fără telefon.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(project(":core:model"))
    // api, nu implementation: InstagramReelsParser extinde LayoutParser, deci cine îl folosește trebuie să-l vadă.
    api(project(":collector:common"))
    testImplementation(libs.junit)
}
