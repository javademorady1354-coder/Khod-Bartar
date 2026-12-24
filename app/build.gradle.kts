plugins {
    id("com.android.application")
}

android {
    namespace = "ir.khodbartar.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "ir.khodbartar.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "0.1.1"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
