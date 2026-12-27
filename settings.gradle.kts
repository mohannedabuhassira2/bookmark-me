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
        // link-preview, published by ../link-preview/scripts/publish-local.sh
        mavenLocal {
            content {
                includeGroup("io.github.mohannedabuhassira2")
            }
        }
    }
}

rootProject.name = "Bookmark Me"
include(":app")
include(":navigation")
include(":core:model")
include(":core:storage")
include(":core:designsystem")
include(":core:network")
include(":core:data")
include(":core:testing")
include(":core:ui-testing")
include(":features:bookmark")
include(":features:add")
