plugins {
    id("com.android.application")
}

android {
    namespace = "app.blueos.desktop"
    compileSdk = 34

    defaultConfig {
        applicationId = "app.blueos.desktop"
        minSdk = 29
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
