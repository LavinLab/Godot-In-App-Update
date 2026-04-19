plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.lavinlab.gupgotlib"
    compileSdk {
        version = release(35)
    }

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)

    // Add this line for In-App Updates
    implementation(libs.app.update)
    implementation(libs.app.update.ktx)

    // Godot Library dependency (ensure you have this for the Plugin classes)
    compileOnly(libs.godot)
}