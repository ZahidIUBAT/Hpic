plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Optional signing setup. GitHub Actions (or a local build) can pass:
//   -PhotpicKeystoreFile=signing/hotpic-ci-keystore.p12
//   -PhotpicKeystorePassword=... -PhotpicKeyAlias=... -PhotpicKeyPassword=...
// When no keystore is supplied the release build falls back to the debug key,
// which keeps every build installable for personal sideloading.
val keystorePath = providers.gradleProperty("hotpicKeystoreFile").orNull
val keystorePassword = providers.gradleProperty("hotpicKeystorePassword").orNull.orEmpty()
val keyAliasValue = providers.gradleProperty("hotpicKeyAlias").orNull.orEmpty()
val keyPasswordValue = providers.gradleProperty("hotpicKeyPassword").orNull.let {
    if (it.isNullOrBlank()) keystorePassword else it
}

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
        if (keystorePath != null) {
            create("hotpic") {
                storeFile = rootProject.file(keystorePath)
                storePassword = keystorePassword
                keyAlias = keyAliasValue
                keyPassword = keyPasswordValue
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = if (keystorePath != null) {
                signingConfigs.getByName("hotpic")
            } else {
                signingConfigs.getByName("debug")
            }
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
    implementation("androidx.webkit:webkit:1.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("io.coil-kt:coil:2.6.0")
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.4.1")
    implementation("androidx.media3:media3-ui:1.4.1")
}
