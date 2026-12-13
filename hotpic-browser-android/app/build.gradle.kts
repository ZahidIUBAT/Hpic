plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Optional signing setup. GitHub Actions (or a local build) can pass:
//   -PhotpicKeystoreFile=signing/hotpic-ci-keystore.p12
//   -PhotpicKeystorePassword=... -PhotpicKeyAlias=... -PhotpicKeyPassword=...
// When no keystore is supplied the release build uses the bundled sideload key, so
// consecutive builds keep the same signature and install as updates.
val customKeystore = providers.gradleProperty("hotpicKeystoreFile").orNull
val customStorePassword = providers.gradleProperty("hotpicKeystorePassword").orNull.orEmpty()
val customAlias = providers.gradleProperty("hotpicKeyAlias").orNull.orEmpty()
val customKeyPassword = providers.gradleProperty("hotpicKeyPassword").orNull.let {
    if (it.isNullOrBlank()) customStorePassword else it
}

// Fall back to the bundled sideload key so every local/CI release build is signed
// with the same certificate and installs as an update over the previous one.
val signedKeystore = if (customKeystore != null) {
    rootProject.file(customKeystore)
} else {
    rootProject.file("signing/hotpic-ci-keystore.p12")
}
val signedStorePassword = if (customKeystore != null) customStorePassword else "hotpicci"
val signedAlias = if (customKeystore != null) customAlias else "hotpic"
val signedKeyPassword = if (customKeystore != null) customKeyPassword else "hotpicci"
val hasSigningKey = signedKeystore.exists()

android {
    namespace = "cc.hotpic.browser"
    compileSdk = 35

    defaultConfig {
        applicationId = "cc.hotpic.browser"
        minSdk = 26
        targetSdk = 34
        versionCode = providers.gradleProperty("appVersionCode").orElse("1").get().toInt()
        versionName = providers.gradleProperty("appVersionName").orElse("1.0.0").get()
    }

    signingConfigs {
        if (hasSigningKey) {
            create("hotpic") {
                storeFile = signedKeystore
                storePassword = signedStorePassword
                keyAlias = signedAlias
                keyPassword = signedKeyPassword
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = if (hasSigningKey) signingConfigs.getByName("hotpic") else null
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        getByName("debug") {
            versionNameSuffix = "-debug"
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
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("androidx.webkit:webkit:1.11.0")
    // Fingerprint / face unlock for the app lock (needs a FragmentActivity host).
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("io.coil-kt:coil:2.6.0")
    implementation("org.jsoup:jsoup:1.17.2")
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.4.1")
    implementation("androidx.media3:media3-ui:1.4.1")
    implementation("androidx.media3:media3-datasource:1.4.1")
    implementation("androidx.media3:media3-database:1.4.1")
}
