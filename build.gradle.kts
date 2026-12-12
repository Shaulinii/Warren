import com.android.build.gradle.BaseExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}

// Configurarea comună a tuturor modulelor stă aici, ca fișierele
// build.gradle.kts din module să conțină doar ce e specific fiecăruia.
subprojects {
    val configureAndroid: (BaseExtension) -> Unit = { android ->
        android.compileSdkVersion(36)
        android.defaultConfig {
            // 28: cerut de MediaPipe (feature:ai). Telefoanele de demo au Android 13+.
            minSdk = 28
            targetSdk = 36
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
        android.compileOptions {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
    }
    plugins.withId("com.android.application") { configureAndroid(extensions.getByType(BaseExtension::class.java)) }
    plugins.withId("com.android.library") { configureAndroid(extensions.getByType(BaseExtension::class.java)) }

    plugins.withId("org.jetbrains.kotlin.jvm") {
        extensions.configure<JavaPluginExtension> {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }
}
