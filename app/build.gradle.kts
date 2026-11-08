plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val persistentKeystorePath = System.getenv("JUDHUR_KEYSTORE_FILE")

android {
    namespace = "com.judhur.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.judhur.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }
    signingConfigs {
        if (!persistentKeystorePath.isNullOrBlank()) {
            create("persistent") {
                storeFile = file(persistentKeystorePath)
                storePassword = System.getenv("JUDHUR_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("JUDHUR_KEY_ALIAS")
                keyPassword = System.getenv("JUDHUR_KEY_PASSWORD")
            }
        }
    }
    buildTypes {
        getByName("debug") {
            if (!persistentKeystorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("persistent")
            }
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
