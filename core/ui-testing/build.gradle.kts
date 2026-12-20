// What tests of screens use, on top of core:testing: Robolectric to run activities on the JVM,
// Compose's test rules, and Hilt's test application. A module running Hilt tests still adds
// kspTest(libs.hilt.compiler) itself, as annotation processors don't pass between modules.
plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.mohannedabuhassira.bookmarkme.core.uitesting"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    api(project(":core:testing"))

    api(libs.robolectric)
    api(libs.hilt.android.testing)
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui.test.junit4)
}
