plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.mohannedabuhassira.bookmarkme.core.common"
    compileSdk = 37
    compileSdkMinor = 1

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    testImplementation(project(":core:testing"))
}
