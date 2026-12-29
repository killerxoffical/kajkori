plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Automatically activates Firebase Google Services when app/google-services.json is placed.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

android {
    namespace = "com.kajkori.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.kajkori.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 8
        versionName = "1.7.0"
        buildConfigField("int", "HOT_UPDATE_ID", "4")

        // Live Firebase Google Sign-In Web Client ID from google-services.json (client_type: 3)
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"131319363465-bn6aee5qu9o1ru6s0dohpnsi1sjsl9qa.apps.googleusercontent.com\"")
        buildConfigField("String", "CLOUDFLARE_UPLOAD_URL", "\"https://kajkori.ngmods503.workers.dev/upload\"")
        buildConfigField("String", "R2_VERSION_JSON_URL", "\"https://kajkori.ngmods503.workers.dev/version.json\"")
        buildConfigField("String", "GITHUB_VERSION_JSON_URL", "\"https://raw.githubusercontent.com/killerxoffical/kajkori/main/version.json\"")
        buildConfigField("String", "R2_APK_DOWNLOAD_URL", "\"https://kajkori.ngmods503.workers.dev/KajKori-latest.apk\"")
        buildConfigField("Boolean", "USE_FIREBASE_BACKEND", file("google-services.json").exists().toString())
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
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

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    // Core & Lifecycle
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")

    // Jetpack Compose Material 3
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    // Firebase (Spark / Free tier friendly: Auth + Firestore only, no paid Storage needed)
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")

    // Google Sign-In via Credential Manager
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    // Image Loading (Avatars & Proof Screenshots)
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Image Upload (Cloudinary Free API)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Debug tooling
    debugImplementation("androidx.compose.ui:ui-tooling")
}
