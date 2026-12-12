// Serverul-releu: Kotlin pe JVM, fără dependențe (folosește serverul HTTP din JDK).
// Pornire: ./gradlew :server:relay:run
plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

application {
    mainClass.set("ro.warren.relay.MainKt")
}

dependencies {
    testImplementation(libs.junit)
}
