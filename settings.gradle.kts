pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Bookmark Me"
include(":app")
include(":navigation")
include(":core:common")
include(":core:storage")
include(":core:designsystem")
include(":core:network")
include(":features:bookmarks")
include(":features:share")
