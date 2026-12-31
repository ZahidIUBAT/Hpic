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

// One source of truth for the version: BUILD_VERSION.txt in the project root, holding
// the version name on line 1 and the version code on line 2. CI and local builds may still
// override both with -PappVersionName / -PappVersionCode, but a build that forgets to pass
// them used to fall back to 1.0.0 / code 1 - an APK that cannot install over any earlier
// release ("App not installed", no explanation) and that reported the wrong version in
// every crash report. A missing or malformed file is now a build error instead.
val versionFile = rootProject.file("BUILD_VERSION.txt")
val versionLines = if (versionFile.isFile) {
    versionFile.readLines().map { it.trim().removePrefix("\uFEFF") }.filter { it.isNotEmpty() }
} else {
    emptyList()
}
val fileVersionName = versionLines.getOrNull(0).orEmpty()
val fileVersionCode = versionLines.getOrNull(1).orEmpty()
require(fileVersionName.isNotEmpty() && (fileVersionCode.toIntOrNull() ?: 0) > 0) {
    "BUILD_VERSION.txt must hold the version name on line 1 and the version code (> 0) on line 2; " +
        "found name='$fileVersionName' code='$fileVersionCode' in ${versionFile.absolutePath}"
}

android {
    namespace = "cc.hotpic.browser"
    compileSdk = 35

    defaultConfig {
        applicationId = "cc.hotpic.browser"
        minSdk = 26
        targetSdk = 34
        versionCode = providers.gradleProperty("appVersionCode").orElse(fileVersionCode).get().toInt()
        versionName = providers.gradleProperty("appVersionName").orElse(fileVersionName).get()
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
    // Unit tests that run in CI's plain JVM task: SafeFile (the class that decides whether a
    // killed process costs the user their offline library), SavedKind (what a downloaded file
    // is) and Pager (which address a list page names as its next). Nothing in them touches
    // Android, so no Robolectric and no emulator are needed — jsoup is plain Java, which is
    // why the pager rules can be tested at all.
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jsoup:jsoup:1.17.2")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("androidx.webkit:webkit:1.11.0")
    // Fingerprint / face unlock for the app lock (needs a FragmentActivity host).
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jsoup:jsoup:1.17.2")
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.4.1")
    implementation("androidx.media3:media3-ui:1.4.1")
    implementation("androidx.media3:media3-datasource:1.4.1")
    implementation("androidx.media3:media3-database:1.4.1")
}
