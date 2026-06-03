plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)

    id("com.google.gms.google-services")
}

android {
    namespace = "com.saladin.beasiswaku_jetpack"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.saladin.beasiswaku_jetpack.laravel"
        minSdk = 24
        targetSdk = 36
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    // Compose Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Firebase BoM (Bill of Materials) - Untuk menyamakan versi semua library Firebase
    implementation(platform("com.google.firebase:firebase-bom:32.8.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    // Import Firebase Cloud Messaging (FCM)
    implementation("com.google.firebase:firebase-messaging")

    // Google Play Services Auth (Untuk Google Sign-In)
    implementation("com.google.android.gms:play-services-auth:21.0.0")

    // Retrofit & OkHttp (Untuk koneksi ke API beasiswaku-api nanti)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Coil (Untuk me-load gambar URL dari internet/API ke Compose)
    implementation("io.coil-kt:coil-compose:2.6.0")

    // Library untuk icon tambahan (seperti icon mata)
    implementation("androidx.compose.material:material-icons-extended")

    // Jetpack DataStore untuk menyimpan Token
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-messaging-ktx")
    implementation("com.github.jeziellago:compose-markdown:0.5.4")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}