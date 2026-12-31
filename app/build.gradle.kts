plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.questlink.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.questlink.app"
        minSdk = 30            // wireless debugging pairing needs Android 11+
        targetSdk = 32         // Quest OS is based on Android 12L (API 32)
        versionCode = 1
        versionName = "0.1.0"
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
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // ADB client library from the libadb-android README (JitPack).
    implementation("com.github.MuntashirAkon:libadb-android:3.1.1")
    implementation("org.conscrypt:conscrypt-android:2.5.3")
    implementation("com.github.MuntashirAkon:sun-security-android:1.1")
    // androidx.annotation for @NonNull/@Nullable in the port. Version is a starting point.
    implementation("androidx.annotation:annotation:1.7.1")
}
