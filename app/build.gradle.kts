import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.readerrabbit.game"
    compileSdk = 36
    val kp = Properties()
    val keyPropsFile = rootProject.file("key.properties")
    if (keyPropsFile.exists()) kp.load(keyPropsFile.inputStream())
    signingConfigs {
        if (kp.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(kp.getProperty("storeFile", "release-keystore.jks"))
                storePassword = kp.getProperty("storePassword")
                keyAlias = kp.getProperty("keyAlias")
                keyPassword = kp.getProperty("keyPassword")
            }
        }
    }
    defaultConfig {
        applicationId = "com.readerrabbit.game"
        minSdk = 26
        targetSdk = 36
        versionCode = 7
        versionName = "1.5-family-b-structure"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (signingConfigs.names.contains("release")) signingConfigs.getByName("release") else null
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}
dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.core:core-ktx:1.15.0")
}
