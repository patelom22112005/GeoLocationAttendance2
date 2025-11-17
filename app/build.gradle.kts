plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.geolocationattendance"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.geolocationattendance"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    // Enable ViewBinding (optional but recommended)
    buildFeatures {
        viewBinding = true
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    // AndroidX core + appcompat
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.7.0")

    // Material Design UI
    implementation("com.google.android.material:material:1.11.0")

    // Google Maps
    implementation("com.google.android.gms:play-services-maps:18.1.0")

    // Google Play Services Location API
    implementation("com.google.android.gms:play-services-location:21.0.1")

    // For ListView, activities, etc.
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
}
