plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

val aidatKeystorePath = System.getenv("AIDAT_KEYSTORE_PATH")
val aidatStorePassword = System.getenv("AIDAT_STORE_PASSWORD")
val aidatKeyAlias = System.getenv("AIDAT_KEY_ALIAS")
val aidatKeyPassword = System.getenv("AIDAT_KEY_PASSWORD")
val hasStableSigning = !aidatKeystorePath.isNullOrBlank() &&
    !aidatStorePassword.isNullOrBlank() &&
    !aidatKeyAlias.isNullOrBlank() &&
    !aidatKeyPassword.isNullOrBlank()

android {
    namespace = "com.ridvanosma.aidat"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.ridvanosma.aidat"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    val stableSigning = if (hasStableSigning) {
        signingConfigs.create("aidatStable") {
            storeFile = file(aidatKeystorePath!!)
            storePassword = aidatStorePassword
            keyAlias = aidatKeyAlias
            keyPassword = aidatKeyPassword
        }
    } else {
        null
    }

    buildTypes {
        debug {
            stableSigning?.let { signingConfig = it }
        }
        release {
            isMinifyEnabled = false
            stableSigning?.let { signingConfig = it }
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
    kotlinOptions { jvmTarget = "17" }

    buildFeatures { compose = true }
    packaging.resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.activity:activity-compose:1.10.0")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

