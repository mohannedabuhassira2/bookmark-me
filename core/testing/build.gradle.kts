plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.mohannedabuhassira.bookmarkme.core.testing"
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
    api(libs.junit)
    api(libs.mockk)
    api(libs.kotlinx.coroutines.test)
}
