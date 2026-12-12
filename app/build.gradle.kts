plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ro.warren.app"

    defaultConfig {
        applicationId = "ro.warren"
        versionCode = 1
        versionName = "0.1-hackathon"

        // Adresa releului. Implicit, telefonul conectat prin USB ajunge la laptop cu
        // `adb reverse tcp:8787 tcp:8787`. Prin Wi-Fi: ./gradlew installDebug -Pwarren.relayUrl=http://IP:8787
        val relayUrl = providers.gradleProperty("warren.relayUrl").getOrElse("http://127.0.0.1:8787")
        buildConfigField("String", "RELAY_URL", "\"$relayUrl\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// `app` e singurul modul care le vede pe toate. Aici se leagă implementările de contracte.
dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(project(":core:crypto"))
    implementation(project(":core:ui"))

    implementation(project(":collector:service"))
    implementation(project(":collector:tiktok"))
    implementation(project(":collector:youtube"))
    implementation(project(":collector:instagram"))

    implementation(project(":feature:classifier"))
    implementation(project(":feature:ai"))
    implementation(project(":feature:analysis"))
    implementation(project(":feature:pairing"))
    implementation(project(":feature:transport"))
    implementation(project(":feature:parent"))
    implementation(project(":feature:child"))
    implementation(project(":feature:demo"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
}
