plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.ecommerceapp"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.splash"  // FIXED!
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // ---------- AndroidX ----------
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation("androidx.activity:activity:1.8.0")
    implementation("androidx.core:core:1.12.0")
    // cardview dependency


    // ---------- Firebase BoM ----------
    implementation(platform("com.google.firebase:firebase-bom:33.5.1"))

    // ---------- Firebase ----------
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")

    // ---------- Google Sign-In ----------
    implementation(libs.credentials)
    implementation(libs.credentials.play.services.auth)
    implementation(libs.googleid)

    // ---------- RecyclerView ----------
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // ---------- GLIDE (CORRECT) ----------
    implementation("com.github.bumptech.glide:glide:4.16.0")
    // annotationProcessor only if using @GlideModule
    // annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // Firebase BoM (Bill of Materials) for version management
    implementation("com.google.firebase:firebase-bom:33.1.2")
    // Firebase ML Kit - AI Services
    // Core AI client
    implementation("com.google.ai.client.generativeai:generativeai:0.7.0")

// Google Play Services AI (enables on-device Gemini Nano)

// Added the shimmer library to enhance the animations effects.
    implementation("com.facebook.shimmer:shimmer:0.5.0")


// Firestore for database
    implementation("com.google.firebase:firebase-firestore")

// Analytics for tracking
    implementation("com.google.firebase:firebase-analytics")

    implementation("com.google.code.gson:gson:2.10.1")
    implementation(libs.generativeai)

    // ---------- Tests ----------
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}