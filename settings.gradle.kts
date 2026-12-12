pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Warren"

// Aplicația: doar leagă modulele între ele.
include(":app")

// Contracte și infrastructură comună.
include(":core:model", ":core:data", ":core:crypto", ":core:ui")

// Citirea ecranului: serviciul, unealta comună de extragere și câte un parser pe platformă.
include(
    ":collector:service",
    ":collector:common",
    ":collector:tiktok",
    ":collector:youtube",
    ":collector:instagram",
)

// Logica și ecranele.
include(
    ":feature:classifier",
    ":feature:ai",
    ":feature:analysis",
    ":feature:pairing",
    ":feature:transport",
    ":feature:parent",
    ":feature:child",
    ":feature:demo",
)

// Serverul-releu: rulează pe laptop, mută plicuri criptate între telefoane.
include(":server:relay")
