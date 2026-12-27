# HotPic Browser — complete source

| | |
|---|---|
| branch | `arena/967e3916-hpic` |
| commit | `52b1326` |
| version | 1.37.0 (build 55) |
| contents | 146 text files · 23,713 lines · 953 KB |

Every text file in the repository, complete and verbatim — build files, manifest, all Kotlin sources, layouts, drawables, values, the three in-WebView scripts, the test harnesses, the tools, CI and the documentation. Nothing is elided or abbreviated. Binary files are listed at the end rather than pasted.

## Contents

**1. Build, signing and version** — 8 files

- `hotpic-browser-android/BUILD_VERSION.txt` — 2 lines
- `hotpic-browser-android/settings.gradle.kts` — 18 lines
- `hotpic-browser-android/build.gradle.kts` — 4 lines
- `hotpic-browser-android/gradle.properties` — 6 lines
- `hotpic-browser-android/app/build.gradle.kts` — 94 lines
- `hotpic-browser-android/app/proguard-rules.pro` — 17 lines
- `hotpic-browser-android/.gitignore` — 12 lines
- `.gitignore` — 17 lines

**2. Manifest** — 1 file

- `hotpic-browser-android/app/src/main/AndroidManifest.xml` — 125 lines

**3. Kotlin sources** — 52 files

- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AdBlocker.kt` — 142 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AlbumCache.kt` — 54 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AlbumCardAdapter.kt` — 108 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AlbumFetcher.kt` — 261 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AlbumPagerActivity.kt` — 948 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AlbumProbe.kt` — 140 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AppLock.kt` — 215 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Bookmarks.kt` — 152 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/BrowseActivity.kt` — 127 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/BrowserActivity.kt` — 316 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Clips.kt` — 136 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/CrashActivity.kt` — 45 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/CrashGuard.kt` — 176 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/DiskCache.kt` — 189 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/DownloadFlow.kt` — 127 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/DownloadService.kt` — 936 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/DownloadStore.kt` — 189 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/DownloadsActivity.kt` — 210 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/FavouriteSync.kt` — 172 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Favourites.kt` — 129 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/FeedFetcher.kt` — 470 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/GestureOverlay.kt` — 139 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/HomeActivity.kt` — 1,541 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/HostResolver.kt` — 433 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/HotPicApp.kt` — 87 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Http.kt` — 171 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/ItemResolver.kt` — 206 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/LoginActivity.kt` — 143 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Media.kt` — 333 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/MediaCache.kt` — 134 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/MediaGridAdapter.kt` — 244 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/MediaProbe.kt` — 198 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/MediaSniff.kt` — 97 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/MediaTypes.kt` — 124 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Offline.kt` — 694 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/OfflineService.kt` — 501 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/OkHttpDataSource.kt` — 188 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/PagerProbe.kt` — 100 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Perf.kt` — 46 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Provided.kt` — 19 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/ReaderActivity.kt` — 1,402 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Repository.kt` — 2,203 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/SearchActivity.kt` — 164 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Settings.kt` — 166 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/SettingsActivity.kt` — 358 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/SiteEngine.kt` — 837 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Thumbs.kt` — 419 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Trust.kt` — 265 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Ui.kt` — 37 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Updater.kt` — 406 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/VideoLog.kt` — 59 lines
- `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/ZoomImageView.kt` — 203 lines

**4. Layouts** — 17 files

- `hotpic-browser-android/app/src/main/res/layout/activity_album_pager.xml` — 127 lines
- `hotpic-browser-android/app/src/main/res/layout/activity_browse.xml` — 47 lines
- `hotpic-browser-android/app/src/main/res/layout/activity_browser.xml` — 73 lines
- `hotpic-browser-android/app/src/main/res/layout/activity_crash.xml` — 75 lines
- `hotpic-browser-android/app/src/main/res/layout/activity_downloads.xml` — 79 lines
- `hotpic-browser-android/app/src/main/res/layout/activity_home.xml` — 179 lines
- `hotpic-browser-android/app/src/main/res/layout/activity_login.xml` — 62 lines
- `hotpic-browser-android/app/src/main/res/layout/activity_reader.xml` — 173 lines
- `hotpic-browser-android/app/src/main/res/layout/activity_search.xml` — 89 lines
- `hotpic-browser-android/app/src/main/res/layout/activity_settings.xml` — 350 lines
- `hotpic-browser-android/app/src/main/res/layout/item_album_card.xml` — 50 lines
- `hotpic-browser-android/app/src/main/res/layout/item_album_page.xml` — 144 lines
- `hotpic-browser-android/app/src/main/res/layout/item_download.xml` — 35 lines
- `hotpic-browser-android/app/src/main/res/layout/item_media.xml` — 68 lines
- `hotpic-browser-android/app/src/main/res/layout/item_reader_photo.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/layout/item_reader_video.xml` — 80 lines
- `hotpic-browser-android/app/src/main/res/layout/item_section.xml` — 25 lines

**5. Drawables** — 37 files

- `hotpic-browser-android/app/src/main/res/drawable/bg_address.xml` — 11 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_badge.xml` — 5 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_card.xml` — 6 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_chip.xml` — 22 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_chip_dark.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_dialog.xml` — 6 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_icon_button.xml` — 9 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_nav_item.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_photo_placeholder.xml` — 5 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_pill_ghost.xml` — 11 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_pill_primary.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_pill_teal.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_play_circle.xml` — 4 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_scrim_bottom.xml` — 9 lines
- `hotpic-browser-android/app/src/main/res/drawable/bg_scrim_top.xml` — 9 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_account.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_back.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_bug.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_close.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_download.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_folder.xml` — 9 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_forward.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_gear.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_globe.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_home.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_info.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_launcher_foreground.xml` — 25 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_lock.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_more.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_pause.xml` — 9 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_pip.xml` — 9 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_play.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_refresh.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_search.xml` — 11 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_shield.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_star.xml` — 10 lines
- `hotpic-browser-android/app/src/main/res/drawable/ic_star_on.xml` — 10 lines

**6. Values, animations and XML resources** — 12 files

- `hotpic-browser-android/app/src/main/res/anim/hp_fade_in.xml` — 6 lines
- `hotpic-browser-android/app/src/main/res/anim/hp_fade_out.xml` — 6 lines
- `hotpic-browser-android/app/src/main/res/anim/hp_pop_in.xml` — 16 lines
- `hotpic-browser-android/app/src/main/res/anim/hp_slide_in.xml` — 12 lines
- `hotpic-browser-android/app/src/main/res/anim/hp_slide_out.xml` — 12 lines
- `hotpic-browser-android/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` — 5 lines
- `hotpic-browser-android/app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml` — 5 lines
- `hotpic-browser-android/app/src/main/res/values/colors.xml` — 20 lines
- `hotpic-browser-android/app/src/main/res/values/strings.xml` — 65 lines
- `hotpic-browser-android/app/src/main/res/values/styles.xml` — 117 lines
- `hotpic-browser-android/app/src/main/res/xml/clip_paths.xml` — 9 lines
- `hotpic-browser-android/app/src/main/res/xml/network_security_config.xml` — 15 lines

**7. In-WebView scripts** — 3 files

- `hotpic-browser-android/app/src/main/assets/hotpic-guard.js` — 124 lines
- `hotpic-browser-android/app/src/main/assets/hotpic-page.js` — 679 lines
- `hotpic-browser-android/app/src/main/assets/hotpic-search.js` — 243 lines

**8. Repository tools** — 3 files

- `tools/audit-main-thread.py` — 166 lines
- `tools/check-layouts.py` — 76 lines
- `tools/check-resources.py` — 191 lines

**9. Page-script tests (jsdom)** — 9 files

- `tools/extractor-test/.gitignore` — 2 lines
- `tools/extractor-test/README.md` — 33 lines
- `tools/extractor-test/package.json` — 12 lines
- `tools/extractor-test/perf.js` — 149 lines
- `tools/extractor-test/run.js` — 102 lines
- `tools/extractor-test/search.js` — 210 lines
- `tools/extractor-test/fixtures/album.html` — 41 lines
- `tools/extractor-test/fixtures/grid.html` — 24 lines
- `tools/extractor-test/fixtures/list.html` — 30 lines

**10. Continuous integration** — 1 file

- `.github/workflows/android.yml` — 340 lines

**11. Project documentation** — 3 files

- `AUDIT.md` — 1,394 lines
- `README.md` — 1 lines
- `hotpic-browser-android/README.md` — 118 lines

---

## 1. Build, signing and version

### `hotpic-browser-android/BUILD_VERSION.txt`

```text
1.37.0
55
```

### `hotpic-browser-android/settings.gradle.kts`

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "HotPicBrowser"
include(":app")
```

### `hotpic-browser-android/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
}
```

### `hotpic-browser-android/gradle.properties`

```properties
org.gradle.jvmargs=-Xmx3g -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
android.useAndroidX=true
android.nonTransitiveRClass=true
kotlin.code.style=official
```

### `hotpic-browser-android/app/build.gradle.kts`

```kotlin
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
    implementation("org.jsoup:jsoup:1.17.2")
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.media3:media3-exoplayer-hls:1.4.1")
    implementation("androidx.media3:media3-ui:1.4.1")
    implementation("androidx.media3:media3-datasource:1.4.1")
    implementation("androidx.media3:media3-database:1.4.1")
}
```

### `hotpic-browser-android/app/proguard-rules.pro`

```text
# The JavaScript bridge is called from the page by name, so keep every
# @JavascriptInterface member if minification is ever enabled.
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class cc.hotpic.browser.PayloadBridge { *; }

# WebView JavaScript callbacks reference these names reflectively.
-keepattributes JavascriptInterface
-keepattributes *Annotation*

# Keep Media3 / OkHttp platform classes that R8 cannot see.
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
```

### `hotpic-browser-android/.gitignore`

```text
.gradle/
.idea/
local.properties
build/
**/build/
*.iml
*.hprof
.DS_Store
captures/
*.apk
*.aab
!signing/*.p12
```

### `.gitignore`

```text
# Node (extractor test harness)
node_modules/
package-lock.json

# Android build output
.gradle/
**/build/
local.properties
*.apk
*.aab
.idea/
*.iml
captures/
.DS_Store

# Keep the shared sideload signing key
!hotpic-browser-android/signing/*.p12
```

---

## 2. Manifest

### `hotpic-browser-android/app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.WAKE_LOCK" />
    <!-- The app lock asks the system for the fingerprint / face check. -->
    <uses-permission android:name="android.permission.USE_BIOMETRIC" />
    <uses-permission
        android:name="android.permission.USE_FINGERPRINT"
        android:maxSdkVersion="28" />
    <!-- Needed so an update can be installed from inside the app. -->
    <uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />
    <uses-permission
        android:name="android.permission.WRITE_EXTERNAL_STORAGE"
        android:maxSdkVersion="28" />

    <application
        android:name=".HotPicApp"
        android:allowBackup="false"
        android:enableOnBackInvokedCallback="false"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:networkSecurityConfig="@xml/network_security_config"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/AppTheme"
        android:usesCleartextTraffic="false">

        <activity
            android:name=".HomeActivity"
            android:configChanges="orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden|uiMode"
            android:exported="true"
            android:launchMode="singleTop"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
            <intent-filter android:autoVerify="false">
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.BROWSABLE" />
                <data android:scheme="https" android:host="hotpic.cc" android:pathPrefix="/album/" />
                <data android:scheme="https" android:host="www.hotpic.cc" android:pathPrefix="/album/" />
                <data android:scheme="https" android:host="hotpic3.cc" android:pathPrefix="/album/" />
                <data android:scheme="https" android:host="www.hotpic3.cc" android:pathPrefix="/album/" />
            </intent-filter>
        </activity>

        <activity
            android:name=".AlbumPagerActivity"
            android:configChanges="orientation|screenSize|smallestScreenSize|keyboardHidden"
            android:exported="false" />

        <activity
            android:name=".ReaderActivity"
            android:configChanges="orientation|screenSize|smallestScreenSize|screenLayout|keyboardHidden"
            android:exported="false"
            android:supportsPictureInPicture="true"
            android:theme="@style/AppTheme.Immersive" />

        <activity
            android:name=".BrowseActivity"
            android:exported="false"
            android:configChanges="orientation|screenSize|keyboardHidden" />

        <activity
            android:name=".SearchActivity"
            android:configChanges="orientation|screenSize|keyboardHidden"
            android:exported="false"
            android:windowSoftInputMode="stateVisible|adjustResize" />

        <activity
            android:name=".LoginActivity"
            android:configChanges="orientation|screenSize|smallestScreenSize|keyboardHidden"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <activity
            android:name=".SettingsActivity"
            android:configChanges="orientation|screenSize|keyboardHidden"
            android:exported="false" />

        <activity
            android:name=".CrashActivity"
            android:configChanges="orientation|screenSize|keyboardHidden"
            android:exported="false" />

        <activity
            android:name=".DownloadsActivity"
            android:configChanges="orientation|screenSize|keyboardHidden"
            android:exported="false" />

        <activity
            android:name=".BrowserActivity"
            android:configChanges="orientation|screenSize|smallestScreenSize|keyboardHidden|uiMode"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <provider
            android:name="androidx.core.content.FileProvider"
            android:authorities="${applicationId}.files"
            android:exported="false"
            android:grantUriPermissions="true">
            <meta-data
                android:name="android.support.FILE_PROVIDER_PATHS"
                android:resource="@xml/clip_paths" />
        </provider>

        <service
            android:name=".DownloadService"
            android:exported="false"
            android:foregroundServiceType="dataSync" />

        <service
            android:name=".OfflineService"
            android:exported="false"
            android:foregroundServiceType="dataSync" />
    </application>

</manifest>
```

---

## 3. Kotlin sources

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AdBlocker.kt`

```kotlin
package cc.hotpic.browser

import android.net.Uri
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Offline pop-up / ad / tracker filter.
 *
 * This is deliberately independent of any EasyList download so the app keeps
 * working on a cold start with no network: a curated host denylist, a few path
 * patterns that only apply to third-party hosts, plus counters used by the UI.
 */
object AdBlocker {

    @Volatile
    var enabled: Boolean = true

    val blockCount = AtomicInteger(0)
    val popupCount = AtomicInteger(0)

    private val perHost = ConcurrentHashMap<String, AtomicInteger>()

    private val blockedHosts: Set<String> = hashSetOf(
        // Ad exchanges / SSPs / DSPs
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adservice.google.com", "pagead2.googlesyndication.com",
        "googletagservices.com", "adnxs.com", "rubiconproject.com",
        "pubmatic.com", "openx.net", "casalemedia.com", "contextweb.com",
        "33across.com", "sharethrough.com", "sovrn.com", "lijit.com",
        "3lift.com", "gumgum.com", "indexww.com", "media.net",
        "mookie1.com", "serving-sys.com", "smartadserver.com",
        "adform.net", "adform.com", "teads.tv", "tremorhub.com",
        "districtm.io", "bidswitch.net", "advertising.com", "amazon-adsystem.com",
        "criteo.com", "criteo.net", "taboola.com", "outbrain.com",
        "mgid.com", "revcontent.com", "zergnet.com", "adskeeper.com",
        "adskeeper.co.uk", "bidvertiser.com", "adcash.com", "evadav.com",
        "galaksion.com", "kadam.net", "adspyglass.com", "tsyndicate.com",
        "adtelligent.com", "trafmag.com", "yieldlab.net", "yieldmo.com",
        // Pop-unders, push-notification and "redirect" networks
        "popads.net", "popcash.net", "poptm.com", "popcpms.com",
        "popmyads.com", "popunderjs.com", "propellerads.com",
        "propellerclick.com", "propellerpops.com", "onclickads.net",
        "onclickmax.com", "onclckds.com", "adsterra.com", "adsterra.net",
        "hilltopads.net", "hilltopads.com", "clickadu.com", "admaven.com",
        "ad-maven.com", "push.house", "pushground.com", "pushsale.net",
        "richpush.co", "notix.io", "megapush.net", "exoclick.com",
        "exosrv.com", "exdynsrv.com", "exoclick.net", "trafficjunky.net",
        "trafficfactory.biz", "trafficstars.com", "traffichaus.com",
        "adnium.com", "eroadvertising.com", "juicyads.com", "juicyads.net",
        "zedo.com", "clickaine.com", "rocoads.com",
        "a-ads.com", "coinzilla.io", "cointraffic.io", "revenuehits.com",
        "clksite.com",
        // Trackers
        "google-analytics.com", "googletagmanager.com", "analytics.google.com",
        "scorecardresearch.com", "quantserve.com", "hotjar.com",
        "mixpanel.com", "segment.io", "segment.com", "amplitude.com",
        "connect.facebook.net", "analytics.tiktok.com", "ads-twitter.com",
        "bat.bing.com", "clarity.ms", "fullstory.com", "mouseflow.com",
        "crazyegg.com", "histats.com", "statcounter.com",
        "mc.yandex.ru", "top.mail.ru",
        // Common malicious / junk redirector hosts
        "adf.ly", "linkbucks.com", "bc.vc", "go.ad2up.com", "ad2up.com",
        "dtscout.com", "onclasrv.com", "servingclks.com"
    )

    /** Path fragments that never appear on legitimate media URLs of third-party hosts. */
    private val blockedPathPatterns: List<Regex> = listOf(
        Regex("/popunder", RegexOption.IGNORE_CASE),
        Regex("/adserver/", RegexOption.IGNORE_CASE),
        Regex("/prebid[.-]", RegexOption.IGNORE_CASE),
        Regex("/ads?\\.js", RegexOption.IGNORE_CASE),
        Regex("/advert(?:isement)?s?/", RegexOption.IGNORE_CASE),
        Regex("/vast\\.xml", RegexOption.IGNORE_CASE)
    )

    fun isBlockedHost(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        val normalized = host.lowercase()
        for (entry in blockedHosts) {
            if (normalized == entry || normalized.endsWith(".$entry")) return true
        }
        return false
    }

    fun isBlocked(uri: Uri?): Boolean {
        if (!enabled || uri == null) return false
        val host = uri.host ?: return false
        if (isBlockedHost(host)) return true
        // Never apply path heuristics to the site's own domains.
        if (Trust.isSiteHost(host)) return false
        val path = (uri.path ?: "") + (uri.query?.let { "?$it" } ?: "")
        for (pattern in blockedPathPatterns) {
            if (pattern.containsMatchIn(path)) return true
        }
        return false
    }

    fun isBlockedUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        return isBlocked(Trust.parse(url))
    }

    fun recordBlock(host: String?) {
        blockCount.incrementAndGet()
        val key = host?.lowercase() ?: "unknown"
        val counter = perHost[key]
        if (counter == null) {
            perHost[key] = AtomicInteger(1)
        } else {
            counter.incrementAndGet()
        }
    }

    fun recordPopup() {
        popupCount.incrementAndGet()
    }

    fun topHosts(limit: Int): List<Pair<String, Int>> {
        val rows = ArrayList<Pair<String, Int>>()
        for ((host, counter) in perHost) {
            rows.add(Pair(host, counter.get()))
        }
        rows.sortByDescending { it.second }
        return if (rows.size > limit) rows.subList(0, limit) else rows
    }

    fun resetStats() {
        blockCount.set(0)
        popupCount.set(0)
        perHost.clear()
    }

    fun snapshot(): Map<String, Int> {
        val copy = HashMap<String, Int>()
        for ((host, counter) in perHost) {
            copy[host] = counter.get()
        }
        return Collections.unmodifiableMap(copy)
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AlbumCache.kt`

```kotlin
package cc.hotpic.browser

import org.json.JSONArray
import org.json.JSONObject

/**
 * Remembers album descriptions on disk.
 *
 * An album's item list changes rarely, and the first paint of the album screen is the
 * difference between "an app" and "a spinner". The stored copy is served immediately and
 * the live page replaces it when it arrives.
 */
object AlbumCache {

    fun read(url: String): AlbumPayload? {
        val text = DiskCache.readText(key(url)) ?: return null
        return try {
            val json = JSONObject(text)
            val items = ArrayList<MediaItem>()
            val array = json.optJSONArray("items") ?: JSONArray()
            for (index in 0 until array.length()) {
                MediaItem.fromJson(array.optJSONObject(index))?.let { items.add(it) }
            }
            if (items.isEmpty()) return null
            // The stored copy must be this album. Anything else is a miss, not a hit:
            // showing one album's contents under another name is the worst bug there is.
            val storedUrl = json.optString("pageUrl")
            if (storedUrl.isNotBlank() && !samePage(storedUrl, url)) return null
            AlbumPayload(
                title = json.optString("title").ifBlank { "HotPic album" },
                pageUrl = storedUrl.ifBlank { url },
                items = items,
                details = json.optString("details"),
                author = Author.fromJson(json.optJSONObject("author"))
            )
        } catch (error: Throwable) {
            null
        }
    }

    fun write(payload: AlbumPayload) {
        if (payload.items.isEmpty()) return
        try {
            DiskCache.writeText(key(payload.pageUrl), payload.toJson().toString())
        } catch (error: Throwable) {
            // Cache only.
        }
    }

    private fun key(url: String): String = "album:$url"

    private fun samePage(a: String, b: String): Boolean =
        a.trimEnd('/').equals(b.trimEnd('/'), ignoreCase = true)
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AlbumCardAdapter.kt`

```kotlin
package cc.hotpic.browser

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/** Home feed: one card per album, cover first. */
class AlbumCardAdapter(
    private val referer: () -> String,
    private val onClick: (Int) -> Unit
) :
    RecyclerView.Adapter<AlbumCardAdapter.Holder>() {

    private val items = ArrayList<AlbumCard>()

    init {
        // Stable ids keep RecyclerView from rebinding rows that did not change, which is
        // what "flicker" looks like: every cover re-requested on every update.
        setHasStableIds(true)
    }

    /**
     * Shows [cards]. When the new list is the old list plus more (a page arrived), only
     * the added rows are notified: the covers already on screen are left alone.
     */
    fun submit(cards: List<AlbumCard>) {
        if (cards.isEmpty()) {
            val had = items.size
            items.clear()
            if (had > 0) notifyItemRangeRemoved(0, had)
            return
        }
        if (items.isNotEmpty() && cards.size > items.size && cards.subList(0, items.size) == items) {
            val start = items.size
            items.addAll(cards.subList(start, cards.size))
            notifyItemRangeInserted(start, cards.size - start)
            return
        }
        // Same albums, same order: only the cards whose text actually changed are
        // rebound. A refresh used to call notifyDataSetChanged() and re-request every
        // cover on screen, which is the "grid blinks when it refreshes" report.
        if (cards.size == items.size && items.indices.all { items[it].url == cards[it].url }) {
            val changed = items.indices.filter { items[it] != cards[it] }
            items.clear()
            items.addAll(cards)
            if (changed.isEmpty()) return
            for (index in changed) notifyItemChanged(index)
            return
        }
        items.clear()
        items.addAll(cards)
        notifyDataSetChanged()
    }

    override fun getItemId(position: Int): Long =
        items.getOrNull(position)?.url?.hashCode()?.toLong() ?: RecyclerView.NO_ID

    fun append(cards: List<AlbumCard>): Int {
        if (cards.isEmpty()) return 0
        val start = items.size
        items.addAll(cards)
        notifyItemRangeInserted(start, cards.size)
        return cards.size
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_album_card, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        private val cover: ImageView = view.findViewById(R.id.cover)
        private val title: TextView = view.findViewById(R.id.title)
        private val count: TextView = view.findViewById(R.id.count)

        init {
            view.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) onClick(position)
            }
        }

        fun bind(card: AlbumCard) {
            title.text = card.title
            if (card.count > 0) {
                count.visibility = View.VISIBLE
                count.text = card.count.toString()
            } else {
                count.visibility = View.GONE
            }
            val image = card.cover
            // One loader for the whole app. Coil was used here alone, which meant a second
            // bitmap cache, a second thread pool and a different cross-fade from every
            // other screen — the cover grid visibly settled at a different rhythm.
            Thumbs.load(cover, image, Trust.originalVariant(image), referer())
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AlbumFetcher.kt`

```kotlin
package cc.hotpic.browser

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.util.Locale

/**
 * Reads an album page over plain HTTP instead of driving the shared WebView engine.
 *
 * Album pages are server-rendered: the grid list and the JSON-LD gallery are already
 * in the HTML, so there is no reason to queue behind the engine's single navigation
 * slot (which is what left v1.1.x/1.2.0 albums stuck on "Loading album…").
 *
 * Blocking; call it off the main thread.
 */
object AlbumFetcher {

    data class Fetched(
        val pageUrl: String,
        val title: String,
        val links: List<AlbumLink>,
        val media: List<MediaItem>,
        val details: String = "",
        /** The album's own tags, in page order, as links this app can open. */
        val tags: List<TagLink> = emptyList(),
        /** Who uploaded it, when the page shows and links a name. */
        val author: Author? = null
    )

    fun fetch(albumUrl: String, referer: String): Fetched? {
        if (!Trust.isSiteUrl(albumUrl)) return null
        val result = get(albumUrl, referer) ?: return null
        // The site redirects an expired or forbidden album somewhere else — often to the
        // home page or to another album. Reading that page as if it were this album is
        // how one album's pictures appear under another album's name, so a different
        // album id after redirects is a refusal, not a result.
        val served = result.finalUrl.ifBlank { albumUrl }
        val wanted = albumId(albumUrl)
        val got = albumId(served)
        if (wanted != null && got != wanted) {
            ResolveLog.note(albumUrl, "redirected to ${served.take(120)}")
            return null
        }
        val html = result.body
        if (html.isEmpty() || !html.contains("<html", ignoreCase = true)) return null
        val document = try {
            Jsoup.parse(html, served)
        } catch (error: Throwable) {
            return null
        }
        return Fetched(
            pageUrl = if (got != null) served else albumUrl,
            title = titleOf(document, albumUrl),
            links = linksOf(document, albumUrl),
            media = mediaOf(document),
            details = detailsOf(document),
            tags = tagsOf(document),
            author = authorOf(document)
        )
    }

    /**
     * The uploader, from the profile link the album page carries.
     *
     * The site links a profile as `/u/<name>`; the shaped selectors below also catch the
     * older `/user/`, `/profile/`, and plain `rel="author"` markup, so a change of markup
     * on the site does not simply lose the byline. The address is validated as a profile
     * path — `/uploads/...` also contains `/u/` and must not be mistaken for one.
     */
    private fun authorOf(document: Document): Author? {
        val selectors = listOf(
            "main.hp-album-main a[href]",
            ".hp-album-main a[href]",
            "a[rel=author]",
            "[itemprop=author] a[href]",
            "a[href]"
        )
        for (selector in selectors) {
            for (anchor in document.select(selector)) {
                val url = anchor.absUrl("href").ifEmpty { anchor.attr("href") }
                if (!Trust.isSiteUrl(url)) continue
                if (!PROFILE_PATH.containsMatchIn(url)) continue
                val name = anchor.text().trim().ifEmpty { anchor.attr("title").trim() }
                if (name.isEmpty() || name.length > 48) continue
                if (name.equals("Uploader", true) || name.equals("Profile", true)) continue
                return Author(name = name, url = url.substringBefore('#').trimEnd('/'))
            }
        }
        return null
    }

    /** A profile path, not merely a word containing `/u/`. */
    private val PROFILE_PATH = Regex("/(?:u|user|users|profile|author|uploader)/[A-Za-z0-9_%.-]+/?$",
        RegexOption.IGNORE_CASE)

    /** The album's tags as openable links (`/t/<slug>`), deduplicated by address. */
    private fun tagsOf(document: Document): List<TagLink> {
        val out = LinkedHashMap<String, TagLink>()
        for (anchor in document.select("a[href*=/t/]")) {
            val url = anchor.absUrl("href").ifEmpty { anchor.attr("href") }
            if (url.isBlank() || !Trust.isSiteUrl(url)) continue
            if (!url.contains("/t/")) continue
            val label = anchor.text().trim()
            if (label.isEmpty() || label.length > 32) continue
            out.putIfAbsent(url, TagLink(label, url))
        }
        return out.values.toList()
    }

    /** Author, tags and any counts the page states about itself. */
    private fun detailsOf(document: Document): String {
        val lines = StringBuilder()
        document.selectFirst("a[href*=/u/]")?.text()?.trim()?.takeIf { it.isNotEmpty() }?.let {
            lines.append("By ").append(it).append('\n')
        }
        val head = document.selectFirst("main.hp-album-main")
        val counts = head?.select(".hp-album-head__meta, .hp-album-meta, .meta")?.text()?.trim()
        if (!counts.isNullOrEmpty() && counts.length < 120) lines.append(counts).append('\n')
        val tags = document.select("a[href*=/t/]").map { it.text().trim() }.filter { it.isNotEmpty() }.distinct()
        if (tags.isNotEmpty()) lines.append("Tags: ").append(tags.take(8).joinToString(", ")).append('\n')
        val description = document.selectFirst("meta[property=og:description]")?.attr("content")?.trim()
        if (!description.isNullOrEmpty() && description.length < 200) lines.append(description).append('\n')
        return lines.toString().trim()
    }

    private fun titleOf(document: Document, albumUrl: String): String {
        val heading = document.selectFirst("main.hp-album-main h1, .hp-album-head__title h1, main h1, h1")
        val text = heading?.text()?.trim().orEmpty()
        if (text.isNotEmpty()) return text
        val raw = document.title().trim()
        return if (raw.isEmpty()) "HotPic album" else raw.split(" - ", " | ").first().trim()
    }

    /**
     * The album's table of contents: one link per file, plus the thumbnail the grid
     * shows for it. Related-album cards live outside the grid and are never read.
     */
    private fun linksOf(document: Document, albumUrl: String): List<AlbumLink> {
        val gallery = document.selectFirst("main.hp-album-main .hp-album-grid")
            ?: document.selectFirst(".hp-album-main .hp-album-grid")
            ?: document.selectFirst("#album-grid")
            ?: document.selectFirst(".album-grid")
            ?: document.selectFirst("#album-images")
            ?: document.selectFirst(".album-images")
            ?: document.selectFirst(".album-gallery")
            ?: document.selectFirst(".image-gallery")
            ?: return emptyList()
        val seen = HashSet<String>()
        val out = ArrayList<AlbumLink>(64)
        for (anchor in gallery.select("a[href]")) {
            var page = anchor.absUrl("href")
            if (page.isEmpty()) page = anchor.attr("href")
            if (!Trust.isSiteUrl(page)) continue
            if (!ITEM_ROUTE.containsMatchIn(page)) continue
            if (!seen.add(page)) continue
            val image = anchor.selectFirst("img")
            val video = if (image == null) anchor.selectFirst("video[poster]") else null
            val thumb = thumbOf(image) ?: posterOf(video)
            val kind = if (VIDEO_ROUTE.containsMatchIn(page) || looksLikeVideo(anchor)) KIND_VIDEO else KIND_IMAGE
            val title = image?.attr("alt")?.trim()?.takeIf { it.isNotEmpty() }
            out.add(AlbumLink(page = page, thumb = thumb, kind = kind, title = title))
            if (out.size >= MAX_LINKS) break
        }
        return out
    }

    private fun thumbOf(image: org.jsoup.nodes.Element?): String? {
        if (image == null) return null
        val candidates = listOf(
            "data-src", "data-original", "data-lazy-src", "data-full", "src"
        )
        for (attribute in candidates) {
            val value = image.attr(attribute).trim()
            if (value.isEmpty()) continue
            val absolute = if (value.startsWith("http") || value.startsWith("//")) {
                if (value.startsWith("//")) "https:$value" else value
            } else {
                image.absUrl(attribute).ifEmpty { value }
            }
            val canonical = canonicalMediaUrl(absolute) ?: continue
            if (Trust.isMediaUrl(canonical)) return canonical
        }
        val srcset = image.attr("srcset").trim()
        if (srcset.isNotEmpty()) {
            val first = srcset.split(",").firstOrNull()?.trim()?.split(" ")?.firstOrNull()
            if (first != null) return canonicalMediaUrl(first)
        }
        return null
    }

    /** Videos in a grid are marked with a player, a play badge or a duration. */
    private fun looksLikeVideo(anchor: org.jsoup.nodes.Element): Boolean {
        if (anchor.selectFirst("video, .play, .play-icon, .is-video, [class*=play], [data-video]") != null) return true
        val text = anchor.text()
        return DURATION.containsMatchIn(text)
    }

    private fun posterOf(video: org.jsoup.nodes.Element?): String? {
        if (video == null) return null
        val raw = video.attr("poster").trim()
        if (raw.isEmpty()) return null
        val absolute = if (raw.startsWith("//")) "https:$raw" else video.absUrl("poster").ifEmpty { raw }
        return canonicalMediaUrl(absolute)
    }

    /** JSON-LD gallery records are the fallback when a page has no grid markup. */
    private fun mediaOf(document: Document): List<MediaItem> {
        val out = ArrayList<MediaItem>(32)
        val seen = HashSet<String>()
        for (script in document.select("script[type=application/ld+json]")) {
            val text = script.data()
            if (text.isBlank()) continue
            for (match in CONTENT_URL.findAll(text)) {
                val canonical = canonicalMediaUrl(unescape(match.groupValues[1])) ?: continue
                if (!Trust.isMediaUrl(canonical)) continue
                val path = canonical.lowercase(Locale.US)
                if (path.contains("/thumb/") || path.contains("/thumbnail/")) continue
                if (!EXTENSION.containsMatchIn(path)) continue
                if (!seen.add(canonical)) continue
                val kind = detectMediaKind(canonical) ?: continue
                out.add(MediaItem(url = canonical, kind = kind))
                if (out.size >= MAX_MEDIA) return out
            }
        }
        return out
    }

    private fun unescape(raw: String): String {
        return raw.replace("\\/", "/").replace("&amp;", "&").replace("\\u0026", "&")
    }

    private fun get(url: String, referer: String): Http.Result? {
        val result = Http.get(url, referer) ?: return null
        if (result.code !in 200..299) return null
        if (result.body.isEmpty()) return null
        return result
    }

    /** The `/album/<id>` of an address, when it has one. */
    private fun albumId(url: String): String? {
        val path = Trust.parse(url)?.path ?: return null
        return Regex("^/album/([A-Za-z0-9_-]+)/?$").find(path)?.groupValues?.getOrNull(1)
    }

    private val ITEM_ROUTE = Regex(
        """^https?://[^/]+/(?:i|x|v|image|photo|picture|video|watch|post|pic|view)/[A-Za-z0-9_-]{2,}""",
        RegexOption.IGNORE_CASE
    )
    private val VIDEO_ROUTE = Regex("""^https?://[^/]+/(?:v|video|videos|watch)/""", RegexOption.IGNORE_CASE)
    private val CONTENT_URL = Regex(
        "\"(?:contentUrl|contentURL|url)\"\\s*:\\s*\"([^\"]+)\"",
        RegexOption.IGNORE_CASE
    )
    private val EXTENSION = Regex(
        """\.(?:jpe?g|png|webp|gif|avif|mp4|webm|mov|m3u8)(?:[?#]|$)""",
        RegexOption.IGNORE_CASE
    )
    private val DURATION = Regex("""\b\d{1,2}:\d{2}\b""")
    private const val MAX_LINKS = 1500
    private const val MAX_MEDIA = 400
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AlbumPagerActivity.kt`

```kotlin
package cc.hotpic.browser

import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

/**
 * One album per page, swipe sideways for the next album.
 *
 * Album data comes from [Repository], which keeps the neighbours warm, so the
 * next page usually paints its grid before the swipe ends.
 */
class AlbumPagerActivity : Activity() {

    private lateinit var pager: RecyclerView
    private lateinit var headerTitle: TextView
    private lateinit var headerCounter: TextView
    private lateinit var btnSave: ImageView
    private lateinit var adapter: PageAdapter
    private lateinit var snap: PagerSnapHelper

    private var current = 0
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    /**
     * Clears the pager's "loading more albums" state if its answer never arrives.
     *
     * Without this the header stayed on "N / M · loading…" and `loadingAlbums` stayed
     * true, so swiping never asked for another page again - the list simply ran out at
     * the last album already loaded.
     */
    private val moreWatchdog = Runnable {
        if (!loadingAlbums) return@Runnable
        loadingAlbums = false
        albumsRetryAt = System.currentTimeMillis() + 8000L
        CrashGuard.note("pager-more-watchdog")
        if (::adapter.isInitialized && ::headerCounter.isInitialized) updateHeader(current)
    }

    /** Guards the append-at-the-end behaviour so a fast swipe cannot ask twice. */
    private var loadingAlbums = false
    private var albumsEnded = false
    /** When a failed "load more" may be tried again. */
    private var albumsRetryAt = 0L

    /** Download progress is drawn on the tiles themselves. */
    private val downloadWatcher = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val states = DownloadStore.snapshot().associateBy { it.id }
            adapter.onDownloadsChanged(states)
        }
    }
    private val albumUpdated: (String) -> Unit = { url -> adapter.onAlbumUpdated(url) }

    private val feed: List<AlbumCard>
        get() = AlbumBus.feed

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("album-screen")
        setContentView(R.layout.activity_album_pager)
        Repository.init(this)
        DownloadStore.attach(this)
        Repository.host(findViewById(R.id.engineHost))
        if (feed.isEmpty()) {
            finish()
            return
        }
        current = AlbumBus.feedIndex.coerceIn(0, feed.size - 1)

        pager = findViewById(R.id.pager)
        headerTitle = findViewById(R.id.headerTitle)
        headerCounter = findViewById(R.id.headerCounter)
        btnSave = findViewById(R.id.btnSave)
        btnSave.setOnClickListener { toggleBookmark() }

        val manager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        pager.layoutManager = manager
        pager.setHasFixedSize(true)
        pager.itemAnimator = null
        pager.setItemViewCacheSize(3)
        snap = PagerSnapHelper()
        snap.attachToRecyclerView(pager)

        adapter = PageAdapter()
        pager.adapter = adapter
        pager.scrollToPosition(current)
        updateHeader(current)

        pager.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(view: RecyclerView, newState: Int) {
                if (newState != RecyclerView.SCROLL_STATE_IDLE) return
                val snapped = snap.findSnapView(manager) ?: return
                val position = manager.getPosition(snapped)
                if (position == RecyclerView.NO_POSITION) return
                current = position
                updateHeader(position)
                Repository.prefetchAround(position)
                // Swiping is browsing too: near the end of the opened list, ask for the
                // next page of albums so the swipe does not stop at a wall.
                if (position >= feed.size - 4) loadMoreAlbums()
            }
        })

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.btnMenu).setOnClickListener { showMenu() }

        Repository.prefetchAround(current)
        // Have the page after this list ready before the last swipe.
        Repository.warmNextPage()
        Repository.addAlbumListener(albumUpdated)
    }

    override fun onResume() {
        super.onResume()
        // Rebinding every page here made the whole pager flash after any dialog or
        // download. The visible page only needs its header and download state refreshed.
        if (::adapter.isInitialized) {
            updateHeader(current)
            adapter.onDownloadsChanged(DownloadStore.snapshot().associateBy { it.id })
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(DownloadStore.ACTION_CHANGED)
            addAction(DownloadStore.ACTION_FINISHED)
        }
        // Android 14 requires an explicit export flag on runtime receivers.
        androidx.core.content.ContextCompat.registerReceiver(
            this,
            downloadWatcher,
            filter,
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )
        downloadWatcher.onReceive(this, null)
    }

    override fun onStop() {
        try {
            unregisterReceiver(downloadWatcher)
        } catch (error: Throwable) {
            // Already unregistered.
        }
        super.onStop()
    }

    override fun onDestroy() {
        Repository.removeAlbumListener(albumUpdated)
        Repository.detach(findViewById(R.id.engineHost))
        super.onDestroy()
    }

    /**
     * Appends the next page of albums to the list the user is swiping through.
     *
     * The screen keeps its own copy of the cards ([AlbumBus.feed]); the repository's
     * feed is the one that grows, so it is copied back and only the new range is
     * announced — the pages already on screen are not rebound.
     */
    private fun loadMoreAlbums() {
        if (loadingAlbums) return
        if (albumsEnded && System.currentTimeMillis() < albumsRetryAt) return
        loadingAlbums = true
        albumsEnded = false
        handler.removeCallbacks(moreWatchdog)
        handler.postDelayed(moreWatchdog, 25000L)
        // Swiping into a wait with no word on screen reads as "stuck"; say what is happening.
        headerCounter.text = String.format(Locale.US, "%d / %d · loading…", current + 1, feed.size)
        val before = feed.size
        Repository.loadMoreFeed { ok, message ->
            handler.removeCallbacks(moreWatchdog)
            loadingAlbums = false
            AlbumBus.feed = Repository.feed.toList()
            val after = AlbumBus.feed.size
            if (after > before) {
                adapter.notifyItemRangeInserted(before, after - before)
                // Keep the albums either side of this one warm, including the new page.
                Repository.prefetchAround(current)
                Repository.warmNextPage()
            } else if (!ok) {
                updateHeader(current)
                if (message != null && message.startsWith("No more")) {
                    albumsEnded = true
                    albumsRetryAt = System.currentTimeMillis() + 10 * 60 * 1000L
                } else {
                    // A failure is worth another try in a moment, not for the rest of the day.
                    albumsRetryAt = System.currentTimeMillis() + 30_000L
                    if (message != null) toast(message)
                }
            }
            updateHeader(current)
        }
    }

    private fun updateHeader(position: Int) {
        val card = feed.getOrNull(position) ?: return
        val counter = String.format(Locale.US, "%d / %d", position + 1, feed.size)
        val offline = Offline.describe(card.url)
        val subtitle = if (offline != null) "$counter · $offline" else counter
        // A swipe should read as one page replacing another, not as text being overwritten.
        if (headerTitle.text != card.title) {
            headerTitle.animate().cancel()
            headerTitle.alpha = 0.25f
            headerTitle.text = card.title
            headerTitle.animate().alpha(1f).setDuration(140L).start()
        }
        headerCounter.text = subtitle
        paintBookmark(card)
    }

    private fun paintBookmark(card: AlbumCard) {
        val saved = Bookmarks.has(card.url)
        btnSave.setImageResource(if (saved) R.drawable.ic_star_on else R.drawable.ic_star)
    }

    private fun toggleBookmark() {
        val card = feed.getOrNull(current) ?: return
        val saved = Bookmarks.toggle(card)
        paintBookmark(card)
        if (saved) {
            // A favourite that is not with you offline is only half a favourite.
            Offline.enqueue(this, card.url, card.title)
            toast(
                if (Settings.offlineFavourites) "Saved · keeping this album on the phone"
                else "Saved to bookmarks"
            )
        } else {
            if (Offline.isSaved(card.url)) Offline.remove(card.url)
            toast("Removed from bookmarks")
        }
        updateHeader(current)
    }

    /**
     * Reads the album the same way the album screen does and shows what came back.
     * The report is copyable, so a broken album can be reported with facts attached.
     */
    private fun diagnose(url: String) {
        val cached = Repository.cached(url)
        val progress = Repository.loadProgress(url)
        toast("Reading album…")
        Thread {
            val report = try {
                AlbumProbe.report(url, Repository.feedUrl)
            } catch (error: Throwable) {
                "probe failed: ${error.javaClass.simpleName}: ${error.message}"
            }
            val appFacts = buildString {
                append("\n== app side ==\n")
                append("engine ready: ${Repository.isReady}\n")
                append("engine error: ${Repository.initError ?: "none"}\n")
                append("album cached: ${cached?.items?.size ?: 0} items\n")
                append("resolved: ${progress?.let { "${it.first}/${it.second}" } ?: "n/a"}\n")
                append(Repository.describe(url))
                append("last stage: ${CrashGuard.previousStage ?: "n/a"}\n")
            }
            runOnUiThread { showProbe(report + appFacts) }
        }.start()
    }

    private fun showProbe(text: String) {
        if (isFinishing) return
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.album_probe)
            .setMessage(text.trim())
            .setPositiveButton(R.string.close, null)
            .setNeutralButton("Copy") { _, _ ->
                val clipboard = getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                    as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("HotPic", text))
                toast("Copied")
            }
            .show()
    }

    private fun showDetails(card: AlbumCard) {
        val payload = Repository.cached(card.url)
        val items = payload?.items.orEmpty()
        val photos = items.count { !it.isVideo }
        val videos = items.count { it.isVideo }
        val text = buildString {
            append(card.title).append("\n\n")
            append("$photos photo").append(if (photos == 1) "" else "s")
            append(" · $videos video").append(if (videos == 1) "" else "s")
            append(" · ${items.size} file").append(if (items.size == 1) "" else "s").append('\n')
            val details = payload?.details.orEmpty()
            if (details.isNotBlank()) append('\n').append(details).append('\n')
            append('\n').append(card.url)
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.album_details)
            .setMessage(text)
            .setPositiveButton(R.string.close, null)
            .setNeutralButton("Copy") { _, _ -> copy(text) }
            .setNegativeButton("Diagnose") { _, _ -> diagnose(card.url) }
            .show()
    }

    /**
     * The album's own menu.
     *
     * Kept short on purpose: a menu of twelve rows is a menu nobody reads. The two
     * diagnostics ("diagnose" and the media probe) still exist, but they live in the
     * details dialog where a broken album is already being looked at.
     */
    private fun showMenu() {
        val card = feed.getOrNull(current) ?: return
        val holder = adapter.holderAt(current)
        val actions = ArrayList<Pair<String, () -> Unit>>(8)
        actions.add(
            (if (Bookmarks.has(card.url)) "Remove bookmark" else "Bookmark this album") to { toggleBookmark() }
        )
        actions.add("Download this album…" to { holder?.startDownload(FILTER_ALL) })
        actions.add(
            (if (Offline.isSaved(card.url)) "Remove the offline copy" else "Save for offline") to {
                if (Offline.isSaved(card.url)) {
                    Offline.remove(card.url)
                    toast("Offline copy removed")
                    updateHeader(current)
                } else {
                    Offline.enqueue(this, card.url, card.title)
                    toast("Saving this album for offline use…")
                }
            }
        )
        val author = holder?.author() ?: Repository.cached(card.url)?.author
        if (author != null) actions.add("Uploader: ${author.name}" to { showUploader() })
        actions.add("Tags" to { showTags() })
        actions.add("Album details" to { showDetails(card) })
        actions.add("Copy album link" to { copy(card.url) })
        actions.add("Reload album" to { holder?.reload() })
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(card.title)
            .setItems(actions.map { it.first }.toTypedArray()) { _, which ->
                actions.getOrNull(which)?.second?.invoke()
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    /**
     * Who uploaded this album, and the way to their other albums.
     *
     * The byline is read from the album page as it is fetched (see
     * [AlbumFetcher.authorOf]); a profile is a list page like any other, so it opens in the
     * home grid rather than in a WebView.
     */
    private fun showUploader() {
        val card = feed.getOrNull(current) ?: return
        val holder = adapter.holderAt(current)
        val author = holder?.author() ?: Repository.cached(card.url)?.author
        if (author == null) {
            toast("This album doesn't name its uploader")
            return
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(author.name)
            .setMessage("Uploaded this album.\n\n" + author.url)
            .setPositiveButton("View profile") { _, _ -> openProfile(author.url) }
            .setNeutralButton("Copy link") { _, _ -> copy(author.url) }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun openProfile(url: String) {
        startActivity(
            Intent(this, HomeActivity::class.java)
                .putExtra(HomeActivity.EXTRA_SECTION, url)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        )
    }

    /** Every tag the app has seen, as a list that opens in the album grid. */
    private fun showTags() {
        val tags = Repository.tags()
        if (tags.isEmpty()) {
            toast("No tags seen yet")
            return
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Tags")
            .setItems(tags.map { it.label }.toTypedArray()) { _, which ->
                val tag = tags.getOrNull(which) ?: return@setItems
                startActivity(
                    Intent(this, HomeActivity::class.java)
                        .putExtra(HomeActivity.EXTRA_SECTION, tag.url)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                )
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun copy(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("HotPic", text))
        toast("Copied")
    }

    private fun openBrowser(url: String) {
        startActivity(Intent(this, BrowserActivity::class.java).putExtra(BrowserActivity.EXTRA_URL, url))
    }

    internal fun openReader(items: List<MediaItem>, index: Int, title: String, pageUrl: String) {
        if (items.isEmpty()) return
        AlbumBus.readerItems = items
        AlbumBus.readerIndex = index.coerceIn(0, items.size - 1)
        AlbumBus.readerTitle = title
        AlbumBus.readerPageUrl = pageUrl
        startActivity(Intent(this, ReaderActivity::class.java))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    /**
     * Saves the given files as separate files.
     *
     * The two-style choice belongs to the album download buttons (see
     * [startDownload]); this is the plain path used for a single item, a cover, or a
     * file picked in the reader.
     */
    internal fun download(title: String, pageUrl: String, items: List<MediaItem>) {
        if (items.isEmpty()) {
            toast("Nothing to download here")
            return
        }
        DownloadFlow.start(this, title, pageUrl, items)
    }

    internal fun openItemPage(item: MediaItem, onDone: () -> Unit) {
        val page = item.page
        if (page.isNullOrBlank()) {
            toast("This item has no page link")
            onDone()
            return
        }
        openBrowser(page)
        onDone()
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        DownloadFlow.handleResult(this, requestCode, grantResults)
    }

    // ------------------------------------------------------------------ adapter

    private fun createPage(parent: ViewGroup): PageHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_album_page, parent, false)
        return PageHolder(view)
    }

    private inner class PageAdapter : RecyclerView.Adapter<PageHolder>() {

        private val holders = HashMap<Int, PageHolder>()

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageHolder = createPage(parent)

        override fun getItemCount(): Int = feed.size

        override fun onBindViewHolder(holder: PageHolder, position: Int) {
            holders[position] = holder
            holder.bind(feed[position], position)
        }

        override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
            super.onAttachedToRecyclerView(recyclerView)
        }

        override fun onViewRecycled(holder: PageHolder) {
            super.onViewRecycled(holder)
            // `bindingAdapterPosition` is already NO_POSITION by the time this runs on most
            // RecyclerView versions, so removing by position left every recycled holder in
            // the map - a leaked page, its GridView and its bitmaps for every album swiped
            // past, which is what made a long browsing session heavy. Remove by identity.
            val stale = holders.entries.filter { it.value === holder }.map { it.key }
            for (key in stale) holders.remove(key)
        }

        fun holderAt(position: Int): PageHolder? = holders[position]

        fun onDownloadsChanged(states: Map<String, DownloadStore.Entry>) {
            for (holder in holders.values) {
                holder.setDownloads(states)
            }
        }

        fun onAlbumUpdated(url: String) {
            for (holder in holders.values) {
                holder.onAlbumUpdated(url)
            }
        }
    }

    private inner class PageHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val title: TextView = view.findViewById(R.id.albumTitle)
        private val subtitle: TextView = view.findViewById(R.id.albumSubtitle)
        private val chips: LinearLayout = view.findViewById(R.id.chips)
        private val grid: GridView = view.findViewById(R.id.grid)
        private val statePanel: LinearLayout = view.findViewById(R.id.pageState)
        private val pageProgress: ProgressBar = view.findViewById(R.id.pageProgress)
        private val message: TextView = view.findViewById(R.id.pageMessage)
        private val btnRetry: Button = view.findViewById(R.id.btnRetryAlbum)
        private val btnFull: Button = view.findViewById(R.id.btnFull)
        private val btnPhotos: Button = view.findViewById(R.id.btnPhotos)
        private val btnVideos: Button = view.findViewById(R.id.btnVideos)

        private var card: AlbumCard? = null
        private var payload: AlbumPayload? = null
        private var filter = FILTER_ALL
        private var requested = false
        private var token = 0
        /** How many times an empty answer has been retried without the user asking. */
        private var autoRetries = 0

        /** Guards the "nothing arrived" retry so it never fires on a page that is gone. */
        private val clock = android.os.Handler(android.os.Looper.getMainLooper())
        private var watchdog: Runnable? = null

        private val gridAdapter = MediaGridAdapter(
            grid,
            referer = { albumUrl() },
            onClick = { index ->
                val items = visibleItems()
                if (index in items.indices) {
                    openReader(items, index, albumTitle(), albumUrl())
                }
            },
            onLongClick = { index -> showItemMenu(index) }
        )

        init {
            grid.adapter = gridAdapter
            grid.setOnScrollListener(object : android.widget.AbsListView.OnScrollListener {
                override fun onScrollStateChanged(view: android.widget.AbsListView?, scrollState: Int) = Unit
                override fun onScroll(view: android.widget.AbsListView?, firstVisibleItem: Int, visibleItemCount: Int, totalItemCount: Int) = Unit
            })
            btnRetry.setOnClickListener { reload() }
            // The byline is on the subtitle; tapping it is the "touch to show uploader".
            subtitle.setOnClickListener { showUploader() }
            btnFull.setOnClickListener { startDownload(FILTER_ALL) }
            btnPhotos.setOnClickListener { startDownload(FILTER_PHOTOS) }
            btnVideos.setOnClickListener { startDownload(FILTER_VIDEOS) }
        }

        fun bind(entry: AlbumCard, position: Int) {
            disarmWatchdog()
            val sameAlbum = card?.url == entry.url
            card = entry
            requested = false
            autoRetries = 0
            token++
            filter = prefs().getInt(KEY_FILTER, FILTER_ALL)
            if (!sameAlbum) gridAdapter.data = emptyList()
            if (gridAdapter.count > 0) hideState()
            title.text = entry.title
            title.visibility = View.GONE
            subtitle.text = if (entry.count > 0) getString(R.string.count_items, entry.count) else "Album ${position + 1}"
            val cached = Repository.cached(entry.url)
            payload = cached
            buildChips(entry.count)
            if (cached != null && cached.items.isNotEmpty()) {
                apply(cached)
            } else {
                payload = null
                showLoading(entry)
                load(entry)
            }
        }

        fun reload() {
            val entry = card ?: return
            payload = null
            requested = false
            autoRetries = 0
            grid.animate().cancel()
            grid.alpha = 1f
            token++
            showLoading(entry)
            load(entry)
        }

        /** The background item-page reader changed something for this album. */
        fun onAlbumUpdated(url: String) {
            val entry = card ?: return
            // The repository may name an album with a trailing slash or without it; the
            // raw comparison dropped exactly those updates, leaving the page empty.
            val asked = Offline.canonical(url)
            val mine = Offline.canonical(entry.url)
            val page = payload?.pageUrl?.let { Offline.canonical(it) }
            if (asked != mine && asked != page) return
            val fresh = Repository.cached(entry.url) ?: return
            val changed = fresh.items != payload?.items
            payload = fresh
            if (changed && fresh.items.isNotEmpty()) {
                hideState()
                applyFilter()
            }
            updateSubtitle()
        }

        fun setDownloads(states: Map<String, DownloadStore.Entry>) {
            gridAdapter.downloads = states
        }

        private fun showLoading(entry: AlbumCard) {
            if (payload != null) {
                // Thumbnails are already on screen; an overlay would just cover them.
                newChipsEnabled(true)
                return
            }
            gridAdapter.data = emptyList()
            pageProgress.visibility = View.VISIBLE
            statePanel.visibility = View.VISIBLE
            btnRetry.visibility = View.GONE
            message.text = getString(R.string.loading_album)
            newChipsEnabled(false)
        }

        private fun hideState() {
            statePanel.visibility = View.GONE
            pageProgress.visibility = View.GONE
            btnRetry.visibility = View.GONE
        }

        private fun load(entry: AlbumCard) {
            if (requested) return
            requested = true
            val minted = ++token
            armWatchdog(entry, minted)
            Repository.loadAlbum(entry.url) { loaded ->
                // Apply whenever this holder still shows that album. It used to also
                // require the bind token to be unchanged, and the pager rebinds pages
                // whenever the album list grows — so the answer was thrown away and the
                // page sat on "loading" until the user forced a reload.
                if (card?.url != entry.url) return@loadAlbum
                requested = false
                disarmWatchdog()
                if (loaded == null || loaded.items.isEmpty()) {
                    // Ask again by ourselves. "Open the album, then reload it" was the
                    // report, and the reload was doing nothing the first open could not:
                    // a re-read of the page. Doing it here removes the second tap.
                    if (autoRetries < MAX_AUTO_RETRIES) {
                        retryQuietly(entry)
                    } else {
                        statePanel.visibility = View.VISIBLE
                        pageProgress.visibility = View.GONE
                        btnRetry.visibility = View.VISIBLE
                        message.text = getString(R.string.album_failed) + "\nTap the text for details."
                        message.setOnClickListener { diagnose(entry.url) }
                        newChipsEnabled(true)
                    }
                } else {
                    autoRetries = 0
                    apply(loaded)
                }
            }
        }

        /**
         * Nothing on screen after twelve seconds means the request was lost, not slow.
         * Asking once more is free — the repository de-duplicates it — and it is the
         * difference between "open the album" and "open it, then reload it".
         */
        private fun armWatchdog(entry: AlbumCard, minted: Int) {
            disarmWatchdog()
            val runnable = Runnable {
                if (card?.url != entry.url) return@Runnable
                if (payload != null && payload?.items?.isNotEmpty() == true) return@Runnable
                if (minted != token) return@Runnable
                requested = false
                CrashGuard.note("album-load-retry")
                load(entry)
            }
            watchdog = runnable
            clock.postDelayed(runnable, 12_000L)
        }

        /**
         * Re-reads an album that came back empty, without waiting to be asked.
         *
         * Goes through [Repository.refreshAlbumNow], which ignores both the memory copy and
         * the disk copy — retrying through the same cache that just failed is what made the
         * manual reload look like the fix.
         */
        private fun retryQuietly(entry: AlbumCard) {
            autoRetries++
            statePanel.visibility = View.VISIBLE
            pageProgress.visibility = View.VISIBLE
            btnRetry.visibility = View.GONE
            message.text = "Reading the album again (${autoRetries + 1})…"
            newChipsEnabled(false)
            CrashGuard.note("album-auto-retry")
            clock.postDelayed({
                if (card?.url != entry.url) return@postDelayed
                Thread {
                    val fresh = try {
                        Repository.refreshAlbumNow(entry.url)
                    } catch (error: Throwable) {
                        null
                    }
                    clock.post {
                        if (card?.url != entry.url) return@post
                        if (fresh != null && fresh.items.isNotEmpty()) {
                            autoRetries = 0
                            apply(fresh)
                        } else if (autoRetries < MAX_AUTO_RETRIES) {
                            retryQuietly(entry)
                        } else {
                            payload = null
                            requested = false
                            load(entry)
                        }
                    }
                }.start()
            }, 800L)
        }

        private fun disarmWatchdog() {
            watchdog?.let { clock.removeCallbacks(it) }
            watchdog = null
        }

        private fun apply(loaded: AlbumPayload) {
            val wasEmpty = gridAdapter.count == 0
            payload = loaded
            hideState()
            updateSubtitle()
            applyFilter()
            newChipsEnabled(true)
            if (wasEmpty && gridAdapter.count > 0) {
                // First pictures for this page: fade them in rather than snapping from a
                // spinner to a full grid, which is the "flicker while swapping" report.
                grid.animate().cancel()
                grid.alpha = 0f
                grid.animate().alpha(1f).setDuration(180L).start()
            }
        }

        /** The uploader this page's album names, when the page named one. */
        fun author(): Author? = payload?.author ?: Repository.cached(card?.url)?.author

        private fun updateSubtitle() {
            val entry = card ?: return
            val total = payload?.items?.size ?: 0
            val progress = Repository.loadProgress(entry.url)
            val base = when {
                progress != null && progress.second > 0 ->
                    getString(R.string.resolving_files, progress.first, progress.second)
                total > 0 -> getString(R.string.count_items, total)
                else -> "Album ${bindingAdapterPosition + 1}"
            }
            val by = author()?.name
            subtitle.text = if (by != null) "$base · by $by" else base
        }

        private fun applyFilter() {
            val items = visibleItems()
            // Resolution only fills in the file behind each tile; the pictures are the
            // same, so the grid must not rebind (that was the flash while scrolling).
            // Rebind only what changed: a full refresh here cancelled every thumbnail
            // request in flight, which is what made scrolling feel unresponsive.
            gridAdapter.update(items)
            if (items.isEmpty()) {
                statePanel.visibility = View.VISIBLE
                pageProgress.visibility = View.GONE
                message.text = getString(R.string.empty_filter)
            } else {
                hideState()
            }
            btnFull.visibility = View.VISIBLE
            btnPhotos.isEnabled = payload?.items?.any { !it.isVideo } == true
            btnVideos.isEnabled = payload?.items?.any { it.isVideo } == true
        }

        private fun buildChips(declaredCount: Int) {
            chips.removeAllViews()
            val options = listOf(
                FILTER_ALL to getString(R.string.all),
                FILTER_PHOTOS to getString(R.string.photos),
                FILTER_VIDEOS to getString(R.string.videos)
            )
            for ((value, label) in options) {
                val chip = TextView(this@AlbumPagerActivity)
                chip.text = label
                chip.setTextSize(12f)
                chip.gravity = android.view.Gravity.CENTER
                chip.setPadding(dp(14), 0, dp(14), 0)
                chip.setBackgroundResource(R.drawable.bg_chip)
                chip.setTextColor(getColor(R.color.hp_text))
                chip.isSelected = value == filter
                val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(34))
                params.marginEnd = dp(8)
                chip.layoutParams = params
                chip.setOnClickListener {
                    if (filter == value) return@setOnClickListener
                    filter = value
                    prefs().edit().putInt(KEY_FILTER, value).apply()
                    for (index in 0 until chips.childCount) {
                        chips.getChildAt(index).isSelected = index == value
                    }
                    applyFilter()
                }
                chip.isEnabled = when (value) {
                    FILTER_PHOTOS -> declaredCount <= 0 || payload == null || payload?.items?.any { !it.isVideo } == true
                    FILTER_VIDEOS -> payload == null || payload?.items?.any { it.isVideo } == true
                    else -> true
                }
                chips.addView(chip)
            }
        }

        private fun newChipsEnabled(enabled: Boolean) {
            for (index in 0 until chips.childCount) {
                chips.getChildAt(index).isEnabled = enabled
            }
        }

        /** What this page would show now; the media probe needs the same list. */
        fun itemsForProbe(): List<MediaItem> = visibleItems()

        private fun visibleItems(): List<MediaItem> {
            val fresh = Repository.cached(card?.url) ?: payload
            val items = fresh?.items ?: return emptyList()
            return when (filter) {
                FILTER_PHOTOS -> items.filter { !it.isVideo }
                FILTER_VIDEOS -> items.filter { it.isVideo }
                else -> items
            }
        }

        private fun albumTitle(): String =
            Repository.cached(card?.url)?.title ?: payload?.title ?: card?.title ?: "HotPic album"

        private fun albumUrl(): String =
            Repository.cached(card?.url)?.pageUrl ?: payload?.pageUrl ?: card?.url ?: Trust.HOME_URL

        fun startDownload(mode: Int) {
            val items = Repository.cached(card?.url)?.items ?: payload?.items ?: emptyList()
            val selected = when (mode) {
                FILTER_PHOTOS -> items.filter { !it.isVideo }
                FILTER_VIDEOS -> items.filter { it.isVideo }
                else -> items
            }
            if (selected.isEmpty()) {
                toast(if (mode == FILTER_VIDEOS) getString(R.string.empty_filter) else "This album is empty")
                return
            }
            // Whatever is not read yet is resolved by the downloader itself, so there is
            // no reason to refuse the tap and ask the user to come back later.
            val ready = selected.count { !it.provisional && Trust.isMediaUrl(it.url) }
            if (ready < selected.size) {
                toast("Saving ${selected.size} files — ${selected.size - ready} still being read")
            }
            val label = when (mode) {
                FILTER_PHOTOS -> "photos"
                FILTER_VIDEOS -> "videos"
                else -> "files"
            }
            val title = albumTitle()
            val pageUrl = albumUrl()
            // One question, two honest answers. The old build asked "start?" here and
            // then asked again, which looked like the ZIP option did not exist.
            AlertDialog.Builder(this@AlbumPagerActivity, R.style.HotPicDialog)
                .setTitle("Download ${selected.size} $label")
                .setItems(
                    arrayOf(
                        "Separate files — one per ${if (mode == FILTER_VIDEOS) "video" else "$label"}",
                        "One ZIP — ${title.take(40)}.zip"
                    )
                ) { _, which ->
                    if (which == 1) {
                        DownloadFlow.start(this@AlbumPagerActivity, title, pageUrl, selected, zip = true)
                    } else {
                        DownloadFlow.start(this@AlbumPagerActivity, title, pageUrl, selected)
                    }
                }
                .setNegativeButton(R.string.close, null)
                .show()
        }

        private fun showItemMenu(index: Int) {
            val items = visibleItems()
            val item = items.getOrNull(index) ?: return
            val options = arrayOf(
                if (item.isVideo) "Play video" else "View photo",
                "Save this file",
                "Copy link",
                "Open item page"
            )
            AlertDialog.Builder(this@AlbumPagerActivity, R.style.HotPicDialog)
                .setTitle(item.title ?: if (item.isVideo) "Video" else "Photo")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> openReader(items, index, albumTitle(), albumUrl())
                        1 -> download("${albumTitle()} – file", albumUrl(), listOf(item))
                        2 -> copy(item.url)
                        3 -> openItemPage(item) { }
                    }
                }
                .setNegativeButton(getString(R.string.cancel), null)
                .show()
        }

        private fun toast(message: String) {
            android.widget.Toast.makeText(this@AlbumPagerActivity, message, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun prefs() = getSharedPreferences("hotpic", MODE_PRIVATE)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    companion object {
        private const val FILTER_ALL = 0
        private const val FILTER_PHOTOS = 1
        private const val FILTER_VIDEOS = 2
        private const val KEY_FILTER = "album_filter"
        /** Automatic re-reads of an album that answered with nothing. */
        private const val MAX_AUTO_RETRIES = 2
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AlbumProbe.kt`

```kotlin
package cc.hotpic.browser

import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Describes what the app actually receives for an album URL.
 *
 * This exists because the site can answer with a challenge page, a redirect, an empty
 * shell or markup that no selector matches — and from a screenshot all four look like
 * "the album never loads". The report is plain text so it can be copied out of the app.
 */
object AlbumProbe {

    fun report(albumUrl: String, referer: String): String {
        val started = System.currentTimeMillis()
        val result = Http.get(albumUrl, referer)
        val took = System.currentTimeMillis() - started
        val cookies = Http.cookiesFor(albumUrl)

        val text = StringBuilder()
        text.append("HotPic ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) album probe\n")
        text.append(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())).append('\n')
        text.append("album: ").append(albumUrl).append('\n')
        text.append("referer: ").append(referer).append('\n')
        text.append("cookies sent: ").append(if (cookies.isBlank()) "none" else "${cookies.length} chars").append('\n')

        if (result == null) {
            text.append("\n== http ==\nno answer at all (timeout, DNS or TLS failure)\n")
            return text.toString()
        }

        text.append("\n== http ==\n")
        text.append("code: ").append(result.code).append('\n')
        text.append("type: ").append(result.contentType.ifBlank { "unknown" }).append('\n')
        text.append("bytes: ").append(result.bytes).append(" in ").append(took).append(" ms\n")

        val body = result.body
        val challenge = CHALLENGE.firstOrNull { body.contains(it, ignoreCase = true) }
        if (challenge != null) {
            text.append("challenge page: \"").append(challenge).append("\"\n")
        }

        val document = try {
            Jsoup.parse(body, albumUrl)
        } catch (error: Throwable) {
            null
        }
        if (document == null) {
            text.append("\n== dom ==\nnot parseable as HTML\n")
            return text.toString()
        }

        text.append("\n== dom ==\n")
        text.append("title: ").append(document.title().take(80)).append('\n')

        for (selector in SELECTORS) {
            val found = document.selectFirst(selector) != null
            text.append(selector).append(": ").append(if (found) "yes" else "no").append('\n')
        }

        val anchors = document.select("a[href]")
        val itemLinks = anchors.count { link ->
            val absolute = link.absUrl("href")
            absolute.isNotEmpty() && ITEM_ROUTE.containsMatchIn(absolute)
        }
        text.append("anchors: ").append(anchors.size).append(", item links: ").append(itemLinks).append('\n')

        val samples = anchors.mapNotNull { it.absUrl("href").ifEmpty { null } }
            .filter { Trust.isSiteUrl(it) }
            .distinct()
            .take(12)
        if (samples.isNotEmpty()) {
            text.append("sample links:\n")
            for (sample in samples) text.append("  ").append(trimUrl(sample)).append('\n')
        }

        val jsonLd = document.select("script[type=application/ld+json]")
        val urls = ArrayList<String>()
        for (script in jsonLd) {
            for (match in URL_PATTERN.findAll(script.data())) {
                val url = match.groupValues[1].replace("\\/", "/")
                if (EXTENSION.containsMatchIn(url) && urls.size < 10) urls.add(url)
            }
        }
        text.append("json-ld blocks: ").append(jsonLd.size).append(", media urls: ").append(urls.size).append('\n')
        for (url in urls.take(6)) text.append("  ").append(url).append('\n')

        text.append("\n== item pages ==\n")
        text.append(ResolveLog.summary())

        text.append("\n== images ==\n")
        text.append(ImageLog.summary())

        if (itemLinks == 0 && urls.isEmpty()) {
            text.append("\n== body head ==\n")
            text.append(compact(body.take(900))).append('\n')
        }
        return text.toString()
    }

    private fun trimUrl(url: String): String {
        return url.take(120)
    }

    private fun compact(raw: String): String {
        return raw.replace(WHITESPACE, " ").trim()
    }

    private val SELECTORS = listOf(
        "main.hp-album-main .hp-album-grid",
        ".hp-album-grid",
        "#album-images",
        ".album-gallery",
        "main.hp-album-main",
        "main"
    )

    private val CHALLENGE = listOf(
        "Just a moment", "cf-browser-verification", "challenge-platform",
        "Checking your browser", "Attention Required", "Access denied",
        "Enable JavaScript", "ddos-guard"
    )

    private val ITEM_ROUTE = Regex(
        """^https?://[^/]+/(?:i|x|v|image|photo|picture|video|watch|post|pic|view)/[A-Za-z0-9_-]{2,}""",
        RegexOption.IGNORE_CASE
    )
    private val URL_PATTERN = Regex(
        "\"(?:contentUrl|contentURL|url)\"\\s*:\\s*\"([^\"]+)\"",
        RegexOption.IGNORE_CASE
    )
    private val WHITESPACE = Regex("""\s+""")
    private val EXTENSION = Regex(
        """\.(?:jpe?g|png|webp|gif|avif|mp4|webm|m3u8)(?:[?#]|$)""",
        RegexOption.IGNORE_CASE
    )
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/AppLock.kt`

```kotlin
package cc.hotpic.browser

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.WindowManager
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * The app lock.
 *
 * Off by default. When it is on, the app asks for the phone's fingerprint, face or
 * device PIN whenever it comes back to the foreground after being away — not when moving
 * between its own screens, because that would be a prompt every other tap.
 *
 * The prompt is the system's own ([BiometricPrompt]), so nothing about the fingerprint is
 * handled by this app: it only learns "yes" or "no".
 *
 * Hardening, in the order it matters:
 *
 * 1. **Every screen is behind the lock, not just the home grid.** The other screens cannot
 *    be started from outside the app, but Android restores the top screen from the recents
 *    task after a process death, so the album or reader could come back without the home
 *    screen ever being created. [enforce] sends any such screen back to home, which asks.
 * 2. **Nothing is visible while locked.** With the lock on, every window gets
 *    `FLAG_SECURE`, so the task switcher shows a blank card instead of the albums behind
 *    the prompt, and screenshots and screen recordings are refused.
 * 3. **Dismissing the prompt leaves nothing behind** — the whole task finishes (see
 *    `HomeActivity.askForUnlock`).
 * 4. **A cold start always asks**, even if the process was killed and recreated.
 */
object AppLock {

    /** How many of this app's screens are visible right now. */
    private var visible = 0

    /** When true the app must ask before it may be used again. */
    private var pending = false

    /** Set the first time the app is created so a cold start also asks. */
    private var initialised = false

    fun noteVisible() {
        visible++
        if (!initialised) {
            initialised = true
            if (Settings.appLock) pending = true
        }
    }

    fun noteHidden() {
        visible = (visible - 1).coerceAtLeast(0)
        if (visible == 0 && Settings.appLock) pending = true
    }

    /**
     * The screen went off.
     *
     * `onStop` covers the normal case, but a phone can sleep while this app is still
     * "started" (split screen, a translucent system dialog on top), which would otherwise
     * keep the app unlocked across a pocket-and-wake.
     */
    fun noteScreenOff() {
        if (Settings.appLock) pending = true
    }

    /** True when a prompt is owed (enabled and the app has been away). */
    fun shouldPrompt(): Boolean {
        if (!Settings.appLock) {
            pending = false
            return false
        }
        return pending
    }

    fun markUnlocked() {
        pending = false
    }

    /** True when the app should not be usable until the prompt is answered. */
    fun needsUnlock(): Boolean = Settings.appLock && pending

    /**
     * Marks a window private while the lock is on.
     *
     * Called for every screen as it starts, so the protection applies to whatever the user
     * was last looking at — which is the screen the task switcher would otherwise show.
     */
    fun secure(activity: Activity) {
        if (activity.isFinishing || activity.isDestroyed) return
        try {
            val window = activity.window ?: return
            if (Settings.appLock) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        } catch (error: Throwable) {
            CrashGuard.note("lock-secure-failed")
        }
    }

    /**
     * Sends a screen that is not the home screen back home when an unlock is owed.
     *
     * The home screen is the only one that can show [BiometricPrompt] — the others are
     * plain `Activity`s — and it is also the only screen the lock was ever asked on. This
     * is what closes the recents-restore hole: a restored album screen is replaced by the
     * home screen, which immediately asks.
     *
     * @return true when the caller has been superseded and should not continue.
     */
    fun enforce(activity: Activity): Boolean {
        if (!needsUnlock()) return false
        if (activity is HomeActivity) return false
        if (activity.isFinishing || activity.isDestroyed) return true
        return try {
            activity.startActivity(
                Intent(activity, HomeActivity::class.java).addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
            )
            activity.finish()
            true
        } catch (error: Throwable) {
            CrashGuard.note("lock-enforce-failed")
            // Nothing safe to do but close the screen that should not be visible.
            activity.finish()
            true
        }
    }

    /**
     * Allowed authenticators, by Android version.
     *
     * Combining the sensor with the device PIN is only supported from API 30; asking for
     * that pair on Android 8–10 makes the library throw, so older phones get the sensor
     * alone (and are told so when nothing is enrolled).
     */
    private fun allowed(): Int =
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        }

    /** True when this phone can actually do it; false means the toggle must say why. */
    fun canUse(context: Context): Boolean {
        val manager = BiometricManager.from(context)
        return manager.canAuthenticate(allowed()) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun echo(context: Context): String {
        val manager = BiometricManager.from(context)
        return when (manager.canAuthenticate(allowed())) {
            BiometricManager.BIOMETRIC_SUCCESS -> "Ready — fingerprint, face or PIN"
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "This phone has no fingerprint or face sensor"
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> "The sensor is not available right now"
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "No fingerprint or PIN is set up on this phone"
            else -> "This phone cannot use the app lock"
        }
    }

    /**
     * Asks for the system check. [onDismissed] runs when the user backs out or fails;
     * the caller decides whether that closes the screen.
     */
    fun request(
        activity: FragmentActivity,
        onUnlocked: () -> Unit,
        onDismissed: () -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    markUnlocked()
                    onUnlocked()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onDismissed()
                }

                override fun onAuthenticationFailed() {
                    // A single wrong finger is not the end; the system keeps the prompt up.
                }
            }
        )
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle("HotPic Browser is locked")
            .setSubtitle("Unlock with your fingerprint, face or PIN")
            .setAllowedAuthenticators(allowed())
        // Below API 30 the sensor stands alone, and a prompt without the device-PIN
        // fallback must offer a cancel button of its own.
        if (android.os.Build.VERSION.SDK_INT < 30) {
            builder.setNegativeButtonText("Cancel")
        }
        val info = builder.build()
        try {
            prompt.authenticate(info)
        } catch (error: Throwable) {
            // A phone that reports support but refuses the prompt must not crash the app.
            CrashGuard.note("lock-prompt-failed")
            onDismissed()
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Bookmarks.kt`

```kotlin
package cc.hotpic.browser

import org.json.JSONArray
import java.io.File

/**
 * Albums the user saved, in the order they were saved.
 *
 * A bookmark is the same thing the grid shows — address, title, cover, file count —
 * so a saved album can be drawn without opening it. It is a small list, so the whole
 * thing is rewritten on every change; nothing here is large enough to need more.
 */
object Bookmarks {

    private const val FILE = "bookmarks.json"
    private const val MAX = 500

    private val lock = Any()
    private var cache: MutableList<AlbumCard>? = null

    private fun file(): File? {
        val base = HotPicApp.instance?.filesDir ?: return null
        return File(base, FILE)
    }

    fun all(): List<AlbumCard> = synchronized(lock) { load().toList() }

    fun count(): Int = synchronized(lock) { load().size }

    /**
     * True when this album is saved.
     *
     * Compared the way [Offline] compares albums (`hotpic.cc/album/x` is
     * `www.hotpic.cc/album/x/`), because the card that reaches this screen comes from a
     * different page than the one that saved it often enough to matter: the star then
     * showed "not saved" for an album that was, and pressing it added a duplicate.
     */
    fun has(url: String): Boolean = synchronized(lock) {
        val wanted = canonicalUrl(url)
        load().any { canonicalUrl(it.url) == wanted }
    }

    /** @return true when the album is now saved, false when it was removed. */
    fun toggle(card: AlbumCard): Boolean {
        if (!Trust.isSiteUrl(card.url)) return false
        synchronized(lock) {
            val list = load()
            val wanted = canonicalUrl(card.url)
            val existing = list.indexOfFirst { canonicalUrl(it.url) == wanted }
            val saved: Boolean
            if (existing >= 0) {
                list.removeAt(existing)
                saved = false
            } else {
                list.add(0, card)
                while (list.size > MAX) list.removeAt(list.size - 1)
                saved = true
            }
            store(list)
            return saved
        }
    }

    /**
     * Adds every card that is not already saved.
     *
     * Used by the import: an address that is already a bookmark keeps the entry it has,
     * because that one may carry a better cover or title than the imported line.
     *
     * @return how many cards were actually added.
     */
    fun addAll(cards: List<AlbumCard>): Int {
        if (cards.isEmpty()) return 0
        synchronized(lock) {
            val list = load()
            val known = list.map { canonicalUrl(it.url) }.toHashSet()
            var added = 0
            for (card in cards) {
                if (!Trust.isSiteUrl(card.url)) continue
                if (!known.add(canonicalUrl(card.url))) continue
                list.add(0, card)
                added++
            }
            if (added > 0) {
                while (list.size > MAX) list.removeAt(list.size - 1)
                store(list)
            }
            return added
        }
    }

    /** The same reduction the offline index uses, so a saved album is found either way. */
    private fun canonicalUrl(url: String): String = Offline.canonical(url)

    /** Replaces the stored card for this album, if it is still a bookmark. */
    fun update(card: AlbumCard) {
        synchronized(lock) {
            val list = load()
            val wanted = canonicalUrl(card.url)
            val index = list.indexOfFirst { canonicalUrl(it.url) == wanted }
            if (index < 0) return
            list[index] = card
            store(list)
        }
    }

    fun remove(url: String) {
        synchronized(lock) {
            val list = load()
            val wanted = canonicalUrl(url)
            if (list.removeAll { canonicalUrl(it.url) == wanted }) store(list)
        }
    }

    private fun load(): MutableList<AlbumCard> {
        cache?.let { return it }
        val out = ArrayList<AlbumCard>()
        val raw = try {
            file()?.takeIf { it.isFile }?.readText()
        } catch (error: Throwable) {
            null
        }
        if (!raw.isNullOrBlank()) {
            try {
                val array = JSONArray(raw)
                for (index in 0 until array.length()) {
                    AlbumCard.fromJson(array.optJSONObject(index))?.let { out.add(it) }
                }
            } catch (error: Throwable) {
                CrashGuard.note("bookmarks-unreadable")
            }
        }
        cache = out
        return out
    }

    private fun store(list: List<AlbumCard>) {
        val array = JSONArray()
        for (card in list) {
            try {
                array.put(card.toJson())
            } catch (error: Throwable) {
                // Skip the entry, keep the rest.
            }
        }
        try {
            file()?.writeText(array.toString())
        } catch (error: Throwable) {
            CrashGuard.note("bookmarks-write-failed")
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/BrowseActivity.kt`

```kotlin
package cc.hotpic.browser

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView

/**
 * The site's sections, as a native list.
 *
 * HotPic's own navigation is a flat strip of links, which hides most sections on a
 * phone. This screen turns every link the engine has seen into a row with a subtitle,
 * plus the fixed sections the site always has, so browsing does not depend on a chip
 * row that scrolls off screen.
 */
class BrowseActivity : Activity() {

    private class Section(val label: String, val subtitle: String, val url: String)

    private val adapter = SectionAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_browse)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        val list = findViewById<ListView>(R.id.sections)
        list.adapter = adapter
        list.setOnItemClickListener { _, _, position, _ ->
            val section = adapter.sections.getOrNull(position) ?: return@setOnItemClickListener
            if (section.url.isBlank()) {
                SettingsActivity.open(this)
                return@setOnItemClickListener
            }
            if (section.url == SIGNIN) {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return@setOnItemClickListener
            }
            setResult(RESULT_OK, Intent().putExtra(EXTRA_URL, section.url))
            finish()
        }
        adapter.sections = buildSections()
    }

    private fun buildSections(): List<Section> {
        val out = ArrayList<Section>()
        val seen = HashSet<String>()
        val known = mapOf(
            "videos" to "Video albums",
            "albums" to "Every album",
            "album" to "Every album",
            "gallery" to "Gallery",
            "images" to "Picture albums",
            "photos" to "Photo albums",
            "hotpic" to "HotPic picks",
            "random" to "Random album",
            "new" to "Just uploaded",
            "popular" to "Most played"
        )
        for ((key, url) in Repository.nav) {
            if (!Trust.isSiteUrl(url)) continue
            if (!seen.add(url)) continue
            val label = key.replaceFirstChar { it.uppercase() }
            val subtitle = known[key.lowercase()] ?: url.substringAfter("hotpic.cc").ifBlank { "/" }
            out.add(Section(label, subtitle, url))
        }
        val fixed = listOf(
            Section("Most played", "What everyone is watching", popularUrl()),
            Section("Videos", "All video albums", "https://hotpic.cc/videos/"),
            Section("Gallery", "Everything, newest first", "https://hotpic.cc/t/gallery"),
            Section("Images", "Picture albums", "https://hotpic.cc/t/images"),
            Section("Photos", "Photo albums", "https://hotpic.cc/t/photos"),
            Section("HotPic picks", "Hand-picked albums", "https://hotpic.cc/t/hotpic"),
            Section("Random", "A random album", "https://hotpic.cc/random"),
            Section("Storage & cache", "Sizes, limits, clear", "")
        )
        for (section in fixed) if (seen.add(section.url)) out.add(section)
        // Tags the site itself exposed: its real filters, not guesses.
        for (tag in Repository.tags()) {
            if (seen.add(tag.url)) out.add(Section(tag.label, "Tag", tag.url))
        }
        out.add(Section("Sign in to the site", "Needed for content behind an account", SIGNIN))
        return out
    }

    /** The site's own "popular" section if it has one, else the route it usually uses. */
    private fun popularUrl(): String {
        for ((key, url) in Repository.nav) {
            val lower = key.lowercase()
            if (lower == "popular" || lower == "trending" || lower == "top" || lower == "hot") return url
        }
        return "https://hotpic.cc/popular"
    }

    private inner class SectionAdapter : BaseAdapter() {
        var sections: List<Section> = emptyList()
            set(value) {
                field = value
                notifyDataSetChanged()
            }

        override fun getCount(): Int = sections.size

        override fun getItem(position: Int): Any = sections[position]

        override fun getItemId(position: Int): Long = sections[position].url.hashCode().toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: layoutInflater.inflate(R.layout.item_section, parent, false)
            val section = sections[position]
            view.findViewById<TextView>(R.id.sectionTitle).text = section.label
            view.findViewById<TextView>(R.id.sectionSubtitle).text = section.subtitle
            return view
        }
    }

    companion object {
        const val EXTRA_URL = "section_url"
        private const val SIGNIN = "about:signin"
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/BrowserActivity.kt`

```kotlin
package cc.hotpic.browser

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar

/**
 * A small, safe site view for the rare page that has no native screen: the
 * site's own "random" or account pages. Ads, pop-ups and off-site navigation
 * are all stopped here, and the shield counters are shared with the engine.
 */
class BrowserActivity : Activity() {

    private lateinit var web: WebView
    private lateinit var address: EditText
    private lateinit var progress: ProgressBar

    /** The site's one search script, shared with the hidden engine. */
    private val searchScript: String by lazy {
        try {
            assets.open("hotpic-search.js").bufferedReader().use { it.readText() }
        } catch (error: Exception) {
            ""
        }
    }

    /** Set when this view was opened to run a search on the site itself. */
    private var searchQuery: String? = null
    private var searchSubmitted = false
    private var searchStartUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_browser)
        web = findViewById(R.id.web)
        address = findViewById(R.id.address)
        progress = findViewById(R.id.progress)

        configure()

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { goBack() }
        findViewById<ImageView>(R.id.btnReload).setOnClickListener { web.reload() }
        findViewById<ImageView>(R.id.btnShield).setOnClickListener { showShield() }

        address.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                val typed = address.text.toString().trim()
                val target = if (typed.startsWith("http")) typed else "https://$typed"
                if (Trust.isSiteUrl(target)) web.loadUrl(target) else toast("Only HotPic pages open here")
                true
            } else {
                false
            }
        }

        searchQuery = intent?.getStringExtra(EXTRA_SEARCH)?.trim()?.takeIf { it.isNotEmpty() }
        val target = intent?.getStringExtra(EXTRA_URL) ?: Trust.HOME_URL
        searchStartUrl = if (Trust.isSiteUrl(target)) target else Trust.HOME_URL
        web.loadUrl(searchStartUrl ?: Trust.HOME_URL)
        if (searchQuery != null) toast("Searching the site for \"$searchQuery\"…")
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configure() {
        val settings = web.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.userAgentString = SiteEngine.USER_AGENT
        settings.loadsImagesAutomatically = true
        settings.blockNetworkImage = false

        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }

            override fun onJsAlert(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                result?.confirm()
                return true
            }

            override fun onJsConfirm(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                result?.cancel()
                return true
            }

            override fun onJsPrompt(
                view: WebView?,
                url: String?,
                message: String?,
                defaultValue: String?,
                result: JsPromptResult?
            ): Boolean {
                result?.cancel()
                return true
            }

            override fun onShowFileChooser(
                view: WebView?,
                filePathCallback: android.webkit.ValueCallback<Array<android.net.Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                filePathCallback?.onReceiveValue(null)
                return true
            }
        }

        web.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return true
                if (!request.isForMainFrame) return true
                if (!Trust.isSiteUrl(url)) {
                    // Never leave HotPic inside this view: those are the tab-grabbing ads.
                    AdBlocker.recordPopup()
                    return true
                }
                return false
            }

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val url = request?.url ?: return null
                if (AdBlocker.isBlocked(url)) {
                    AdBlocker.recordBlock(url.host)
                    return WebResourceResponse("text/plain", "utf-8", "".byteInputStream())
                }
                return null
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                if (url != null) address.setText(url)
                injectGuard(view)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (url != null) address.setText(url)
                injectGuard(view)
                onSearchPageLoaded(view, url)
            }
        }
        web.setDownloadListener { url, _, _, _, _ ->
            val kind = detectMediaKind(url)
            if (kind != null && Trust.isMediaUrl(url)) {
                DownloadFlow.start(this, "HotPic file", web.url ?: Trust.HOME_URL, listOf(MediaItem(url, kind)))
            } else {
                toast("That file isn't a picture or video")
            }
        }
    }

    /**
     * Runs the site's own search, then learns the address it lands on.
     *
     * The first page load types the query into whatever search box the site has. Once a
     * different page arrives, its address is the answer to "where does this site search":
     * it is stored, so the next search runs natively over HTTP instead of opening a view.
     */
    private fun onSearchPageLoaded(view: WebView?, url: String?) {
        val query = searchQuery ?: return
        if (view == null) return
        if (!searchSubmitted) {
            val start = searchStartUrl
            if (start == null || url == null || samePage(url, start)) {
                submitSearch(view, query)
            }
            return
        }
        val landed = url ?: return
        if (!Trust.isSiteUrl(landed) || samePage(landed, searchStartUrl ?: "")) return
        val encoded = try {
            java.net.URLEncoder.encode(query, "UTF-8")
        } catch (error: Throwable) {
            query
        }
        val slug = query.lowercase().replace(Regex("\\s+"), "-")
        val template = when {
            landed.contains(encoded) -> landed.replace(encoded, "%s")
            landed.contains(slug) -> landed.replace(slug, "%s")
            landed.contains(query.replace(" ", "+")) -> landed.replace(query.replace(" ", "+"), "%s")
            else -> null
        }
        if (template != null) {
            Settings.searchTemplate = template
            Repository.learnSearchAddress(template)
            toast("Search address saved — next time it runs natively")
        } else {
            toast("Results are in the site's page — copy the address to keep it")
        }
        searchQuery = null
    }

    /** Types the query into the site's search box and presses enter. */
    private fun submitSearch(view: WebView, query: String) {
        val literal = try {
            org.json.JSONObject.quote(query)
        } catch (error: Throwable) {
            "\"" + query.replace("\"", "") + "\""
        }
        try {
            val script = searchScript + "\n;window.__hotpicSearch(" + literal + ");"
            view.evaluateJavascript(script) { result ->
                val outcome = result?.trim()?.trim('"').orEmpty()
                if (outcome == "submit" || outcome == "navigate") {
                    searchSubmitted = true
                } else if (outcome == "skip") {
                    // An upload/edit form is not a search page: nothing was typed.
                    toast("This page has no search box — open the home page first")
                } else {
                    toast("No search box found on this page")
                }
            }
        } catch (error: Throwable) {
            toast("Could not run the site's search here")
        }
    }

    private fun samePage(a: String, b: String): Boolean =
        a.trimEnd('/').equals(b.trimEnd('/'), ignoreCase = true)

    private fun injectGuard(view: WebView?) {
        if (view == null) return
        try {
            val script = assets.open("hotpic-guard.js").bufferedReader().use { it.readText() }
            view.evaluateJavascript(script, null)
        } catch (error: Exception) {
            // Guard is a nicety; the WebViewClient already blocks most of it.
        }
    }

    private fun goBack() {
        if (web.canGoBack()) {
            web.goBack()
        } else {
            finish()
        }
    }

    private fun showShield() {
        val snapshot = AdBlocker.snapshot()
        val top = AdBlocker.topHosts(8)
        val text = StringBuilder()
        text.append("Pop-ups stopped: ${AdBlocker.popupCount.get()}\n")
        text.append("Requests blocked: ${AdBlocker.blockCount.get()}\n")
        text.append("Hosts on the list: ${snapshot.size}\n")
        if (top.isNotEmpty()) {
            text.append("\nBusiest hosts:\n")
            for ((host, count) in top) text.append("• $host — $count\n")
        }
        text.append("\nThis view only ever shows hotpic.cc.")
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.shield_title)
            .setMessage(text.toString().trim())
            .setPositiveButton(R.string.close, null)
            .setNeutralButton("Copy link") { _, _ ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("HotPic", web.url ?: Trust.HOME_URL))
            }
            .show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        DownloadFlow.handleResult(this, requestCode, grantResults)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            goBack()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        web.stopLoading()
        web.destroy()
        super.onDestroy()
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_URL = "browser_url"
        const val EXTRA_SEARCH = "browser_search"

    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Clips.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import android.net.Uri
import okhttp3.Request
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Downloads a single clip into the app's cache so another app can play it.
 *
 * The reader's own player is the fast path, but when a phone's decoder refuses a
 * format there is still the gallery app, whose player ships its own decoders. A plain
 * link is not enough for that: the media host needs the HotPic referer, which an
 * external app cannot send. So the file is fetched here, with the correct headers, and
 * handed over through a [FileProvider] content URI.
 */
object Clips {

    private const val DIR = "clips"
    private const val BUFFER = 128 * 1024

    private val work = Executors.newFixedThreadPool(1)
    private val client by lazy {
        Http.client.newBuilder()
            .readTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    fun dir(context: Context): File = File(context.cacheDir, DIR).apply { mkdirs() }

    fun sizeBytes(context: Context): Long = try {
        dir(context).listFiles()?.sumOf { it.length() } ?: 0L
    } catch (error: Throwable) {
        0L
    }

    fun clear(context: Context) {
        try {
            dir(context).listFiles()?.forEach { it.delete() }
        } catch (error: Throwable) {
            CrashGuard.note("clips-clear-failed")
        }
    }

    /** A content:// URI the system player can read. */
    fun uri(context: Context, file: File): Uri = Provided.uri(context, file)

    fun fetch(
        context: Context,
        item: MediaItem,
        referer: String,
        position: Int,
        progress: (written: Long, total: Long) -> Unit,
        done: (File) -> Unit,
        fail: (String) -> Unit
    ) {
        val app = context.applicationContext
        val name = item.suggestedName(position)
        work.execute {
            val folder = dir(app)
            val target = File(folder, name)
            val part = File(folder, "$name.part")
            var failure: String? = null
            try {
                val request = Request.Builder()
                    .url(item.url)
                    .header("Referer", referer)
                    .header("User-Agent", SiteEngine.USER_AGENT)
                    .header("Accept", "*/*")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        failure = "HTTP ${response.code}"
                        return@use
                    }
                    val body = response.body
                    if (body == null) {
                        failure = "empty answer"
                        return@use
                    }
                    val total = body.contentLength()
                    var written = 0L
                    body.byteStream().use { input ->
                        part.outputStream().use { output ->
                            val buffer = ByteArray(BUFFER)
                            var last = 0L
                            while (true) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                output.write(buffer, 0, read)
                                written += read
                                val now = System.currentTimeMillis()
                                if (now - last > 400) {
                                    last = now
                                    progress(written, total)
                                }
                            }
                        }
                    }
                    if (written <= 0L) {
                        failure = "empty file"
                        return@use
                    }
                    if (target.exists()) target.delete()
                    if (!part.renameTo(target)) {
                        // Some volumes refuse a rename across directories; copy instead.
                        part.copyTo(target, overwrite = true)
                        part.delete()
                    }
                }
            } catch (error: Throwable) {
                failure = error.message ?: error.javaClass.simpleName
            }
            val problem = failure
            if (problem != null) {
                part.delete()
                fail(problem)
            } else {
                done(target)
            }
        }
    }

    fun describe(bytes: Long): String = if (bytes <= 0) "empty" else Settings.formatBytes(bytes)

    fun caption(written: Long, total: Long): String {
        val have = String.format(Locale.US, "%.1f MB", written / (1024.0 * 1024.0))
        if (total <= 0L) return "Saving the clip… $have"
        val percent = (written * 100 / total).coerceIn(0, 100)
        return "Saving the clip for your gallery app… $percent%  ($have of ${describe(total)})"
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/CrashActivity.kt`

```kotlin
package cc.hotpic.browser

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

/**
 * Shows the previous crash so it can be read or copied on the phone itself.
 *
 * This is a separate activity on purpose: the home screen may have failed while
 * inflating, and calling setContentView twice in one activity is not safe (the
 * window replaces the content through a transition, so the new views are not in
 * the hierarchy yet).
 */
class CrashActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("crash-screen")
        setContentView(R.layout.activity_crash)

        val report = CrashGuard.lastReport(this) ?: "No report was saved."
        val text = findViewById<TextView>(R.id.report)
        if (text != null) text.text = report

        findViewById<Button>(R.id.btnCopy)?.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("HotPic crash", report))
            android.widget.Toast.makeText(this, "Report copied", android.widget.Toast.LENGTH_SHORT).show()
        }

        val retry = {
            CrashGuard.clear(this)
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
        findViewById<Button>(R.id.btnRetry)?.setOnClickListener { retry() }
        findViewById<Button>(R.id.btnClose)?.setOnClickListener { retry() }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/CrashGuard.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Keeps the last crash on disk so the app can show it on the next start.
 *
 * The phone is the only place this app actually runs, so a crash report the
 * user can read (and copy) beats a log they cannot reach.
 */
object CrashGuard {

    private const val FILE_NAME = "last-crash.txt"
    private const val SHOWN_NAME = "last-crash.shown"
    private const val STAGE_NAME = "stage.txt"

    @Volatile
    private var installed = false

    @Volatile
    private var wroteThisProcess = false

    @Volatile
    private var appContext: Context? = null

    /**
     * Where the previous run stopped, if it never reached the home screen.
     * This also catches crashes the JVM handler cannot see (native WebView
     * failures, low-level aborts).
     */
    var previousStage: String? = null
        private set

    /** Rough marker of what the app was doing, included in every report. */
    @Volatile
    var stage: String = "start"
        private set

    fun note(value: String) {
        if (value == stage) return
        stage = value
        val context = appContext ?: return
        try {
            File(context.filesDir, STAGE_NAME).writeText(value)
        } catch (ignored: Throwable) {
            // Diagnostics only.
        }
    }

    fun install(context: Context) {
        if (installed) return
        installed = true
        val app = context.applicationContext
        appContext = app
        previousStage = readPreviousStage(app)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                write(app, format(error, thread.name), append = wroteThisProcess)
            } catch (ignored: Throwable) {
                // Never let reporting itself crash the crash handler.
            }
            previous?.uncaughtException(thread, error)
        }
    }

    private fun format(error: Throwable, threadName: String): String {
        return buildString {
            val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            append("HotPic ").append(BuildConfig.VERSION_NAME)
            append(" (").append(BuildConfig.VERSION_CODE).append(") crash\n")
            append(stamp).append('\n')
            append("Android ").append(Build.VERSION.RELEASE)
            append(" (API ").append(Build.VERSION.SDK_INT).append(")\n")
            append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n')
            append("Thread: ").append(threadName).append('\n')
            append("Stage: ").append(stage).append('\n')
            append("Previous run stopped at: ").append(previousStage ?: "n/a").append("\n\n")
            append("== engine ==\n")
            append("ready: ").append(Repository.isReady).append('\n')
            append("error: ").append(Repository.initError ?: "none").append("\n\n")
            append("== stack ==\n")
            append(android.util.Log.getStackTraceString(error))
        }
    }

    /** Saves a throwable caught by the app itself (not by the JVM handler yet). */
    fun report(context: Context, error: Throwable) {
        try {
            write(context.applicationContext, format(error, Thread.currentThread().name), append = wroteThisProcess)
        } catch (ignored: Throwable) {
            // Nothing else we can do.
        }
    }

    /**
     * The first crash of a session is the interesting one; anything that follows
     * is usually a side effect of it, so it is appended instead of replacing it.
     */
    private fun write(app: Context, text: String, append: Boolean) {
        val file = File(app.filesDir, FILE_NAME)
        if (append && file.exists()) {
            val existing = try {
                file.readText()
            } catch (error: Throwable) {
                ""
            }
            file.writeText(existing + "\n\n== later in the same run ==\n" + text)
        } else {
            file.writeText(text)
        }
        wroteThisProcess = true
    }

    /**
     * Returns the report only the first time after a crash, so a one-off failure
     * does not keep blocking the app every launch. The text stays available from
     * the Diagnostics dialog afterwards.
     */
    private fun readPreviousStage(context: Context): String? {
        return try {
            val file = File(context.filesDir, STAGE_NAME)
            if (!file.exists()) return null
            val value = file.readText().trim()
            if (value.isEmpty() || value == "ready" || value == "home-visible") null else value
        } catch (error: Throwable) {
            null
        }
    }

    fun takeUnseenReport(context: Context): String? {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            val shown = File(context.filesDir, SHOWN_NAME)
            if (!file.exists()) return null
            val text = file.readText()
            val current = "HotPic ${BuildConfig.VERSION_NAME} ("
            if (!text.startsWith(current)) {
                // A report from an older build says nothing about this one.
                file.delete()
                shown.delete()
                return null
            }
            if (shown.exists() && shown.lastModified() >= file.lastModified()) return null
            shown.writeText("1")
            if (text.isBlank()) null else text
        } catch (error: Throwable) {
            null
        }
    }

    fun lastReport(context: Context): String? {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            if (!file.exists()) return null
            val text = file.readText()
            if (text.isBlank()) null else text
        } catch (error: Throwable) {
            null
        }
    }

    fun clear(context: Context) {
        try {
            File(context.filesDir, FILE_NAME).delete()
            File(context.filesDir, SHOWN_NAME).delete()
        } catch (error: Throwable) {
            // Nothing to do.
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/DiskCache.kt`

```kotlin
package cc.hotpic.browser

import java.io.File

/**
 * Small on-disk cache for thumbnails and album descriptions, so a second visit to a
 * screen does not go back to the network.
 *
 * Everything lives under `cacheDir/hp` and is trimmed when it grows: this is a cache,
 * never a data store, and the system may delete it at any time.
 */
object DiskCache {

    private const val MAX_FILES = 40000
    /** Trimming lists the whole directory, so it runs at most this often. */
    private const val TRIM_EVERY_MS = 30_000L

    @Volatile
    private var lastTrim = 0L

    private fun maxBytes(): Long = Settings.imageCacheMb.toLong() * 1024L * 1024L

    /** File-name scheme. 2 = SHA-256 names; 1 was the colliding hash-length names. */
    private const val SCHEMA = "2"

    private val dir: File? by lazy {
        val base = HotPicApp.instance?.cacheDir ?: return@lazy null
        val root = File(base, "hp")
        try {
            root.mkdirs()
            val marker = File(root, ".schema")
            val current = if (marker.isFile) marker.readText().trim() else ""
            if (current != SCHEMA) {
                // Old names could collide, so an upgrade throws the old cache away rather
                // than risk serving one album's pictures for another. A cache is cheap;
                // a wrong album is not.
                root.listFiles()?.forEach { file -> if (file != marker) file.deleteRecursively() }
                marker.writeText(SCHEMA)
            }
        } catch (error: Throwable) {
            CrashGuard.note("cache-schema-failed")
        }
        root.takeIf { it.isDirectory }
    }

    /**
     * A file per key, named by a real digest.
     *
     * This used to be `String.hashCode() + "-" + length`, which was wrong in a way that
     * showed on screen: every album address has the same length, so any two that hashed
     * alike shared a file — one album's pictures could be served for another. A SHA-256
     * of the key makes that impossible.
     */
    private fun fileFor(key: String): File? {
        val root = dir ?: return null
        return File(root, digest(key))
    }

    private fun digest(key: String): String {
        return try {
            val bytes = java.security.MessageDigest.getInstance("SHA-256")
                .digest(key.toByteArray(Charsets.UTF_8))
            val hex = StringBuilder(bytes.size * 2)
            for (byte in bytes) hex.append(String.format("%02x", byte))
            hex.toString()
        } catch (error: Throwable) {
            // No digest available: fall back to the old scheme rather than lose the cache.
            key.hashCode().toUInt().toString(16) + "-" + key.length
        }
    }

    fun readText(key: String): String? {
        val file = fileFor(key) ?: return null
        return try {
            if (file.isFile && file.length() > 0) file.readText() else null
        } catch (error: Throwable) {
            null
        }
    }

    fun writeText(key: String, text: String) {
        val file = fileFor(key) ?: return
        try {
            file.writeText(text)
            trim()
        } catch (error: Throwable) {
            // A failed write only costs a cache miss.
        }
    }

    fun readBytes(key: String): ByteArray? {
        val file = fileFor(key) ?: return null
        return try {
            if (file.isFile && file.length() > 0) file.readBytes() else null
        } catch (error: Throwable) {
            null
        }
    }

    fun writeBytes(key: String, bytes: ByteArray) {
        val file = fileFor(key) ?: return
        try {
            file.writeBytes(bytes)
            trim()
        } catch (error: Throwable) {
            // Ignore: cache only.
        }
    }

    /** Applies the current ceiling immediately (settings screen). */
    fun trimNow() = trim(force = true)

    /** The size limit changed; make the next write trim again. */
    fun forgetTrim() {
        lastTrim = 0L
    }

    fun sizeBytes(): Long {
        val root = dir ?: return 0L
        return try {
            root.listFiles()?.sumOf { it.length() } ?: 0L
        } catch (error: Throwable) {
            0L
        }
    }

    fun count(): Int {
        val root = dir ?: return 0
        return try {
            root.listFiles()?.size ?: 0
        } catch (error: Throwable) {
            0
        }
    }

    fun clear() {
        val root = dir ?: return
        try {
            root.listFiles()?.forEach { it.delete() }
        } catch (error: Throwable) {
            CrashGuard.note("picture-cache-clear-failed")
        }
        lastTrim = 0L
    }

    /**
     * Trimming walks (and sorts) every cached file, so it is never allowed to run on the
     * thread that just wrote one: a decoder spent a few hundred milliseconds per trim
     * doing nothing but listing a directory of tens of thousands of files.
     */
    private val trimmer = java.util.concurrent.Executors.newSingleThreadExecutor()
    private val trimPending = java.util.concurrent.atomic.AtomicBoolean(false)

    private fun trim(force: Boolean = false) {
        if (trimPending.get()) return
        if (trimPending.compareAndSet(false, true)) {
            trimmer.execute {
                try {
                    trimNowBlocking(force)
                } catch (error: Throwable) {
                    CrashGuard.note("cache-trim-failed")
                } finally {
                    trimPending.set(false)
                }
            }
        }
    }

    private fun trimNowBlocking(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastTrim < TRIM_EVERY_MS) return
        lastTrim = now
        val root = dir ?: return
        val files = root.listFiles() ?: return
        val limit = maxBytes()
        var total = files.sumOf { it.length() }
        if (files.size <= MAX_FILES && total <= limit) return
        val ordered = files.sortedBy { it.lastModified() }
        var remaining = files.size
        for (file in ordered) {
            if (remaining <= MAX_FILES && total <= limit) break
            val length = file.length()
            if (file.delete()) {
                remaining--
                total -= length
            }
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/DownloadFlow.kt`

```kotlin
package cc.hotpic.browser

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import org.json.JSONArray

/**
 * Small front door for downloads: asks for the legacy storage permission when
 * needed, then hands the file list to [DownloadService], which saves every
 * picture and video separately into a folder of its own.
 */
object DownloadFlow {

    const val REQUEST_STORAGE = 8109

    private var pendingAlbum: String? = null
    private var pendingReferer: String = Trust.HOME_URL
    private var pendingItems: List<MediaItem> = emptyList()
    private var pendingZip = false
    private var needsStorage = false

    val isBusy: Boolean get() = DownloadStore.albumInProgress != null

    fun start(
        activity: Activity,
        album: String,
        referer: String,
        items: List<MediaItem>,
        zip: Boolean = false
    ): Boolean {
        // A resolved tile carries the file; an unresolved one carries its item page, and
        // DownloadService reads that page itself. Refusing the unresolved ones (as this
        // did) is what made "Save this album" answer "still loading" and save nothing at
        // all — the download is perfectly able to resolve them.
        val files = items.filter {
            !it.isStreamManifest() &&
                ((!it.provisional && Trust.isMediaUrl(it.url)) || (it.provisional && it.page != null))
        }
        if (files.isEmpty()) {
            activity.toast("There is nothing in this album to save yet")
            return false
        }
        if (isBusy) {
            activity.toast("A download is already running")
            return false
        }
        pendingAlbum = album.ifBlank { "HotPic album" }
        pendingReferer = referer.takeIf { Trust.isSiteUrl(it) } ?: Trust.HOME_URL
        pendingItems = files
        pendingZip = zip
        val missing = ArrayList<String>(2)
        needsStorage = needsStoragePermission(activity)
        if (needsStorage) missing.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationsAllowed(activity)) {
            missing.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (missing.isEmpty()) {
            launch(activity)
            return true
        }
        activity.requestPermissions(missing.toTypedArray(), REQUEST_STORAGE)
        return true
    }

    fun handleResult(activity: Activity, requestCode: Int, grantResults: IntArray): Boolean {
        if (requestCode != REQUEST_STORAGE) return false
        val storageGranted = !needsStorage || (
            grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
            )
        if (!storageGranted) {
            activity.toast("Storage permission is needed to save files")
            clear()
            return true
        }
        launch(activity)
        return true
    }

    private fun needsStoragePermission(activity: Activity): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return false
        return ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) != PackageManager.PERMISSION_GRANTED
    }

    private fun notificationsAllowed(activity: Activity): Boolean {
        return ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun launch(activity: Activity) {
        val album = pendingAlbum
        val items = pendingItems
        if (album == null || items.isEmpty()) {
            clear()
            return
        }
        val array = JSONArray()
        for (item in items) array.put(item.toJson())
        val intent = Intent(activity, DownloadService::class.java)
            .setAction(DownloadService.ACTION_START)
            .putExtra(DownloadService.EXTRA_TITLE, album)
            .putExtra(DownloadService.EXTRA_REFERER, pendingReferer)
            .putExtra(DownloadService.EXTRA_ITEMS, array.toString())
            .putExtra(DownloadService.EXTRA_ZIP, pendingZip)
        ContextCompat.startForegroundService(activity, intent)
        activity.toast(
            if (pendingZip) "Building one ZIP from ${items.size} files…"
            else "Saving ${items.size} file${if (items.size == 1) "" else "s"}…"
        )
        clear()
    }

    private fun clear() {
        pendingZip = false
        pendingAlbum = null
        pendingItems = emptyList()
        pendingReferer = Trust.HOME_URL
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/DownloadService.kt`

```kotlin
package cc.hotpic.browser

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentValues
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.provider.MediaStore
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.util.Collections
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Foreground downloader for whole albums.
 *
 * Every picture and video is fetched as its own file over its own connection
 * (three at a time) and written straight into the gallery folder
 * `Download/HotPic/<album>/` — no ZIP, no intermediate archive, so the first
 * files are usable while the rest are still arriving.
 *
 * All requests carry the HotPic referer and the app user agent, because the
 * media CDN rejects bare requests.
 */
class DownloadService : Service() {

    private val running = AtomicBoolean(false)
    private val cancelled = AtomicBoolean(false)
    private val activeCalls: MutableSet<Call> = Collections.synchronizedSet(HashSet<Call>())

    private val lock = Any()
    private var savedBytes = 0L
    private var totalBytes = 0L

    private val client: OkHttpClient get() = Http.downloadClient

    override fun onCreate() {
        super.onCreate()
        CrashGuard.note("download-service")
        DownloadStore.attach(this)
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                cancel()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                if (running.get()) {
                    toast("A download is already running")
                    return START_NOT_STICKY
                }
                startForegroundNotice()
                val title = intent.getStringExtra(EXTRA_TITLE)?.ifBlank { null } ?: "HotPic album"
                val referer = intent.getStringExtra(EXTRA_REFERER)?.takeIf { Trust.isSiteUrl(it) }
                    ?: Trust.HOME_URL
                val items = parse(intent.getStringExtra(EXTRA_ITEMS))
                if (items.isEmpty()) {
                    toast("Nothing to download")
                    stopSelf()
                    return START_NOT_STICKY
                }
                if (intent.getBooleanExtra(EXTRA_ZIP, false)) {
                    startZip(title, referer, items)
                } else {
                    start(title, referer, items)
                }
                return START_NOT_STICKY
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        cancelled.set(true)
        super.onDestroy()
    }

    // ------------------------------------------------------------------ setup

    private fun startForegroundNotice() {
        val notification = buildNotification("Preparing download", 0, 0, 0)
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            notification,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            } else {
                0
            }
        )
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(CHANNEL_ID, "Downloads", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Album downloads"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(title: String, done: Int, total: Int, progress: Int): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, DownloadsActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cancelIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, DownloadService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(if (total > 0) "$done of $total files" else "Starting…")
            .setProgress(100, progress, progress <= 0)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(open)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancelIntent)
            .build()
    }

    // ------------------------------------------------------------------ job

    private fun start(album: String, referer: String, items: List<MediaItem>) {
        running.set(true)
        cancelled.set(false)
        savedBytes = 0
        totalBytes = 0
        DownloadStore.begin(album, items)
        val folder = sanitizeFileName(album).ifBlank { "HotPic album" }.take(60)

        Thread {
            val workers = Executors.newFixedThreadPool(WORKERS)
            val index = AtomicInteger(0)
            val saved = AtomicInteger(0)
            val failed = AtomicInteger(0)
            val latch = CountDownLatch(WORKERS)

            repeat(WORKERS) {
                workers.execute {
                    try {
                        while (!cancelled.get()) {
                            val position = index.getAndIncrement()
                            if (position >= items.size) break
                            val item = items[position]
                            if (download(item, folder, referer)) saved.incrementAndGet() else failed.incrementAndGet()
                            publishProgress(album, saved.get() + failed.get(), items.size)
                        }
                    } finally {
                        latch.countDown()
                    }
                }
            }
            latch.await()
            workers.shutdownNow()

            val folderLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                "Download/HotPic/$folder"
            } else {
                "Download/HotPic/$folder"
            }
            val savedCount = saved.get()
            val failedCount = failed.get()
            DownloadStore.finish(album, savedCount, failedCount, folderLabel)
            running.set(false)
            notifyFinished(album, savedCount, failedCount, folderLabel)
            stopSelf()
        }.start()
    }

    /**
     * One archive instead of a folder of files.
     *
     * Each file is fetched to a temporary file first and only then added to the ZIP, so
     * a broken connection cannot leave a corrupt entry inside an otherwise good archive.
     * Fetching runs several files at a time and the archive is written in order, so the
     * download is not slower for being a ZIP.
     */
    private fun startZip(album: String, referer: String, items: List<MediaItem>) {
        running.set(true)
        cancelled.set(false)
        savedBytes = 0
        totalBytes = 0
        DownloadStore.begin(album, items)
        val base = sanitizeFileName(album).ifBlank { "HotPic album" }.take(60)
        val archive = uniqueArchiveName("$base.zip")

        Thread {
            val tempDir = File(cacheDir, "zip").apply { mkdirs() }
            var target: Uri? = null
            var saved = 0
            var failed = 0
            try {
                val file = createTargetFor("application/zip", "", archive)
                target = file
                val zip = ZipOutputStream(BufferedOutputStream(openTarget(file), COPY_BUFFER))
                // Files are fetched in parallel and written in order: the archive stays
                // sequential (as ZIP requires), but the network is not idle between
                // entries, which is where a ZIP used to lose its speed.
                val pool = Executors.newFixedThreadPool(WORKERS)
                try {
                    val futures = items.mapIndexed { index, item ->
                        pool.submit(Callable {
                            zipPiece(index, item, tempDir, referer)
                        })
                    }
                    val used = HashSet<String>()
                    for ((position, future) in futures.withIndex()) {
                        if (cancelled.get()) {
                            futures.forEach { it.cancel(true) }
                            break
                        }
                        val item = items[position]
                        DownloadStore.activate(item.url)
                        val piece = try {
                            future.get()
                        } catch (error: Throwable) {
                            null
                        }
                        if (piece != null && piece.error == null && piece.temp.isFile && piece.temp.length() > 0) {
                            try {
                                zip.putNextEntry(ZipEntry(entryNameFor(piece.source, used)))
                                piece.temp.inputStream().buffered(COPY_BUFFER).use { input ->
                                    input.copyTo(zip, COPY_BUFFER)
                                }
                                zip.closeEntry()
                                saved++
                                DownloadStore.done(item.url)
                            } catch (io: Exception) {
                                failed++
                                DownloadStore.failed(item.url, io.message ?: "Could not add to the ZIP")
                            }
                        } else {
                            failed++
                            DownloadStore.failed(item.url, piece?.error ?: "Download failed")
                        }
                        piece?.temp?.delete()
                        publishProgress(album, position + 1, items.size)
                    }
                    pool.shutdownNow()
                } finally {
                    try {
                        zip.close()
                    } catch (error: Exception) {
                        // A close failure is reported through the saved count.
                    }
                }
                if (saved == 0 || cancelled.get()) {
                    discardTarget(target)
                } else {
                    publishTarget(target)
                }
            } catch (error: Throwable) {
                discardTarget(target)
                failed = items.size
            } finally {
                try {
                    tempDir.listFiles()?.forEach { it.delete() }
                } catch (error: Exception) {
                    // Cache folder: the system can always take it back.
                }
            }
            val where = "Download/HotPic/$archive"
            DownloadStore.finish(album, saved, failed, where)
            running.set(false)
            notifyFinished(album, saved, failed, where)
            stopSelf()
        }.start()
    }

    /** One file on its way into the archive. */
    private class ZipPiece(
        val source: MediaItem,
        val temp: File,
        val error: String?
    )

    /** Resolves and fetches one entry to a temporary file (runs on a pool thread). */
    private fun zipPiece(index: Int, item: MediaItem, tempDir: File, referer: String): ZipPiece {
        var source = item
        if (item.provisional && item.page != null) {
            val resolved = ItemResolver.resolve(item.page, referer)
            if (resolved != null) {
                source = item.copy(url = resolved.url, kind = resolved.kind, provisional = false)
            }
        }
        val attempts = LinkedHashSet<String>()
        attempts.add(source.url)
        Trust.originalVariant(source.url)?.let { attempts.add(it) }
        Trust.cdnVariant(source.url)?.let { attempts.add(it) }
        val temp = File(tempDir, "entry-$index.tmp")
        var error: String? = "Download failed"
        for (url in attempts) {
            if (cancelled.get()) break
            val attempt = fetchToTemp(source.copy(url = url), referer, temp)
            if (attempt == null) {
                error = null
                break
            }
            error = attempt
        }
        return ZipPiece(source, temp, error)
    }

    /** Streams one file into a temporary file; null on success, else the reason. */
    private fun fetchToTemp(source: MediaItem, referer: String, temp: File): String? {
        val call = client.newCall(
            Request.Builder()
                .url(source.url)
                .header("Referer", referer)
                .header("User-Agent", SiteEngine.USER_AGENT)
                .header("Accept", "*/*")
                .header("Accept-Language", "en-US,en;q=0.9")
                .build()
        )
        var failure: String? = null
        try {
            val response = call.execute()
            response.use { res ->
                if (!res.isSuccessful) {
                    failure = "HTTP ${res.code}"
                    return@use
                }
                val body = res.body ?: run {
                    failure = "empty answer"
                    return@use
                }
                activeCalls.add(call)
                var written = 0L
                body.byteStream().use { input ->
                    temp.outputStream().buffered(COPY_BUFFER).use { output ->
                        val buffer = ByteArray(COPY_BUFFER)
                        while (true) {
                            if (cancelled.get()) throw IllegalStateException("cancelled")
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            written += read
                            noteBytes(read.toLong())
                        }
                    }
                }
                if (written == 0L) failure = "empty file"
            }
        } catch (error: Exception) {
            failure = error.message ?: "Download failed"
        } finally {
            activeCalls.remove(call)
        }
        if (failure != null) {
            try {
                temp.delete()
            } catch (error: Exception) {
                // Nothing to do.
            }
        }
        return failure
    }

    private fun entryNameFor(item: MediaItem, used: MutableSet<String>): String {
        val raw = Trust.parse(item.url)?.lastPathSegment
            ?.let { android.net.Uri.decode(it) }
            ?.let { sanitizeFileName(it) }
            ?.takeIf { it.isNotBlank() }
            ?: item.suggestedName(0)
        var name = raw
        var counter = 2
        val stem = raw.substringBeforeLast('.', raw)
        val extension = raw.substringAfterLast('.', "")
        while (!used.add(name)) {
            name = if (extension.isEmpty()) {
                "$stem (${counter++})"
            } else {
                "$stem (${counter++}).$extension"
            }
            if (counter > 500) break
        }
        return name
    }

    private fun uniqueArchiveName(name: String): String {
        var candidate = name
        var counter = 2
        val stem = name.substringBeforeLast('.', name)
        while (exists("", candidate)) {
            candidate = "$stem (${counter++}).zip"
            if (counter > 99) break
        }
        return candidate
    }

    private fun download(item: MediaItem, folder: String, referer: String): Boolean {
        if (item.isStreamManifest()) {
            DownloadStore.failed(item.url, "Streaming playlist — play it instead")
            return false
        }
        // The album grid only knows thumbnails; read the item page for the real file.
        var source = item
        if (item.provisional && item.page != null) {
            val resolved = ItemResolver.resolve(item.page, referer)
            if (resolved != null) {
                source = item.copy(url = resolved.url, kind = resolved.kind, provisional = false)
            }
        }
        DownloadStore.activate(item.url)

        // The site lists media on its own host but serves it from a CDN (and the other
        // way round for older albums). If one host refuses, the same path on the other
        // is tried before giving up: a blocked CDN must not lose the file.
        val attempts = LinkedHashSet<String>()
        attempts.add(source.url)
        Trust.originalVariant(source.url)?.let { attempts.add(it) }
        Trust.cdnVariant(source.url)?.let { attempts.add(it) }

        var lastError = "Download failed"
        for (url in attempts) {
            if (cancelled.get()) break
            val attempt = source.copy(url = url)
            val error = transferFast(item, attempt, folder, referer)
            if (error == null) return true
            lastError = error
        }
        DownloadStore.failed(item.url, lastError)
        return false
    }

    /**
     * Chooses how a file is fetched.
     *
     * A file big enough to matter is asked for in three ranges at once, which is where
     * the extra speed comes from on a fast link: one connection rarely fills the pipe.
     * Anything small, or a server that ignores `Range`, goes through the single stream.
     */
    private fun transferFast(item: MediaItem, source: MediaItem, folder: String, referer: String): String? {
        if (!Settings.parallelFetch) return transfer(item, source, folder, referer)
        val total = probeTotal(source, referer)
        if (total == null || total < SEGMENT_MIN_BYTES) return transfer(item, source, folder, referer)
        val name = uniqueName(source, folder)
        return transferSegments(item, source, folder, name, referer, total)
    }

    /** Total size from a one-byte range request; null when ranges are not offered. */
    private fun probeTotal(source: MediaItem, referer: String): Long? {
        val call = client.newCall(
            Request.Builder()
                .url(source.url)
                .header("Referer", referer)
                .header("User-Agent", SiteEngine.USER_AGENT)
                .header("Accept", "*/*")
                .header("Range", "bytes=0-0")
                .build()
        )
        return try {
            val response = call.execute()
            response.use { res ->
                if (res.code != 206) {
                    null
                } else {
                    val range = res.header("Content-Range")
                    if (range == null) null
                    else Regex("/\\s*(\\d+)\\s*$").find(range)?.groupValues?.getOrNull(1)?.toLongOrNull()
                }
            }
        } catch (error: Throwable) {
            null
        }
    }

    /** Splits a file into at most [SEGMENTS] ranges, each at least 512 KB. */
    private fun segmentsOf(total: Long): List<Pair<Long, Long>> {
        val count = SEGMENTS.coerceAtMost(((total / (512 * 1024)) + 1).toInt()).coerceAtLeast(1)
        val size = total / count
        val out = ArrayList<Pair<Long, Long>>(count)
        for (index in 0 until count) {
            val start = index * size
            val end = if (index == count - 1) total - 1 else start + size - 1
            out.add(start to end)
        }
        return out
    }

    /** Three connections into one temporary file, then one local copy to the gallery. */
    private fun transferSegments(
        item: MediaItem,
        source: MediaItem,
        folder: String,
        name: String,
        referer: String,
        total: Long
    ): String? {
        val tempDir = File(cacheDir, "parts").apply { mkdirs() }
        val temp = File(tempDir, "part-${System.nanoTime()}.bin")
        val parts = segmentsOf(total)
        var failure: String? = null
        var target: Uri? = null
        var published = false
        try {
            RandomAccessFile(temp, "rw").use { file ->
                file.setLength(total)
                val channel = file.channel
                val errors = Collections.synchronizedList(ArrayList<String>())
                val pool = Executors.newFixedThreadPool(parts.size)
                val latch = CountDownLatch(parts.size)
                for ((start, end) in parts) {
                    pool.execute {
                        try {
                            fetchRange(source.url, referer, start, end, channel)
                        } catch (error: Throwable) {
                            errors.add(error.message ?: "range failed")
                        } finally {
                            latch.countDown()
                        }
                    }
                }
                latch.await()
                pool.shutdownNow()
                if (errors.isNotEmpty()) failure = errors.first()
            }
            if (failure != null) return failure
            // A video's bytes must be a video: an item page that answered with the poster
            // would otherwise be saved as a clip that plays as a still picture.
            if (item.kind == KIND_VIDEO && MediaSniff.isPicture(temp)) {
                return "the site sent a picture instead of the video"
            }
            target = createTarget(item, folder, name)
            var ok = false
            try {
                openTarget(target).use { output ->
                    temp.inputStream().buffered(COPY_BUFFER).use { input ->
                        input.copyTo(output, COPY_BUFFER)
                    }
                }
                ok = true
            } catch (error: Throwable) {
                failure = error.message ?: "could not save the joined file"
            }
            if (ok) {
                publishTarget(target)
                DownloadStore.done(item.url)
                published = true
                return null
            }
            return failure ?: "could not save the joined file"
        } catch (error: Throwable) {
            return error.message ?: "parallel download failed"
        } finally {
            if (!published) discardTarget(target)
            try {
                temp.delete()
            } catch (error: Exception) {
                // Cache file: nothing to report.
            }
        }
    }

    /** One range of one file, written at its own offset. */
    private fun fetchRange(
        url: String,
        referer: String,
        start: Long,
        end: Long,
        channel: FileChannel
    ) {
        val call = client.newCall(
            Request.Builder()
                .url(url)
                .header("Referer", referer)
                .header("User-Agent", SiteEngine.USER_AGENT)
                .header("Accept", "*/*")
                .header("Range", "bytes=$start-$end")
                .build()
        )
        activeCalls.add(call)
        var position = start
        try {
            val response = call.execute()
            response.use { res ->
                if (res.code != 206) throw IllegalStateException("HTTP ${res.code}")
                val body = res.body ?: throw IllegalStateException("empty answer")
                body.byteStream().use { input ->
                    val buffer = ByteArray(COPY_BUFFER)
                    while (true) {
                        if (cancelled.get()) throw IllegalStateException("cancelled")
                        val read = input.read(buffer)
                        if (read <= 0) break
                        var offset = 0
                        while (offset < read) {
                            val chunk = ByteBuffer.wrap(buffer, offset, read - offset)
                            val written = channel.write(chunk, position + offset)
                            if (written <= 0) throw IllegalStateException("write failed")
                            offset += written
                        }
                        position += read
                        noteBytes(read.toLong())
                    }
                }
            }
            if (position < end + 1) throw IllegalStateException("short range")
        } finally {
            activeCalls.remove(call)
        }
    }

    /** @return null on success, or a short reason why this host did not work. */
    private fun transfer(item: MediaItem, source: MediaItem, folder: String, referer: String): String? {
        val name = uniqueName(source, folder)
        var target: Uri? = null
        var output: OutputStream? = null
        var ok = false
        var failure: String? = null
        val call = client.newCall(
            Request.Builder()
                .url(source.url)
                .header("Referer", referer)
                .header("User-Agent", SiteEngine.USER_AGENT)
                .header("Accept", "*/*")
                .header("Accept-Language", "en-US,en;q=0.9")
                .build()
        )
        try {
            target = createTarget(source, folder, name)
            val response = call.execute()
            response.use { res ->
                if (!res.isSuccessful) {
                    failure = "HTTP ${res.code}"
                    return@use
                }
                val body = res.body
                if (body == null) {
                    failure = "empty answer"
                    return@use
                }
                val length = body.contentLength().coerceAtLeast(0)
                activeCalls.add(call)
                output = openTarget(target)
                var written = 0L
                body.byteStream().use { input ->
                    val buffer = ByteArray(COPY_BUFFER)
                    var lastUpdate = 0L
                    while (true) {
                        if (cancelled.get()) throw IllegalStateException("cancelled")
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        written += read
                        val now = System.currentTimeMillis()
                        if (now - lastUpdate > 300) {
                            lastUpdate = now
                            DownloadStore.progress(item.url, written, length)
                            noteBytes(read.toLong())
                        }
                    }
                }
                if (written == 0L) failure = "empty file"
            }
            if (failure == null && item.kind == KIND_VIDEO && looksLikePicture(target)) {
                failure = "the site sent a picture instead of the video"
            }
            if (failure == null) ok = true
        } catch (error: Exception) {
            failure = error.message ?: "Download failed"
        } finally {
            activeCalls.remove(call)
            try {
                output?.close()
            } catch (error: Exception) {
                // Nothing left to report.
            }
            if (ok) {
                publishTarget(target)
                DownloadStore.done(item.url)
            } else {
                discardTarget(target)
            }
        }
        return if (ok) null else failure
    }

    /** Reads the first bytes of a just-written file, to catch a picture saved as video. */
    private fun looksLikePicture(target: Uri?): Boolean {
        if (target == null) return false
        return try {
            val head = ByteArray(16)
            val read = contentResolver.openInputStream(target)?.use { it.read(head) } ?: return false
            MediaSniff.isPictureBytes(head, read)
        } catch (error: Throwable) {
            false
        }
    }

    private fun uniqueName(item: MediaItem, folder: String): String {
        val raw = Trust.parse(item.url)?.lastPathSegment
            ?.let { android.net.Uri.decode(it) }
            ?.let { sanitizeFileName(it) }
            ?.takeIf { it.contains('.') && it.length <= 80 }
        val base = raw ?: item.suggestedName(0)
        val stem = base.substringBeforeLast('.', base)
        val extension = base.substringAfterLast('.', item.extension())
        var candidate = base
        var counter = 2
        while (exists(folder, candidate)) {
            candidate = "$stem (${counter++}).$extension"
            if (counter > 99) break
        }
        return candidate
    }

    private fun exists(folder: String, name: String): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val projection = arrayOf(MediaStore.MediaColumns._ID)
            val selection = "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND " +
                "${MediaStore.MediaColumns.RELATIVE_PATH}=?"
            // MediaStore stores the folder with or without its trailing slash depending
            // on the Android version, so both spellings are asked.
            val relative = relativePath(folder)
            for (spelling in linkedSetOf(relative, relative.trimEnd('/'))) {
                contentResolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    arrayOf(name, spelling),
                    null
                )?.use { cursor ->
                    if (cursor.count > 0) return true
                }
            }
            return false
        }
        return legacyFolder(folder).let { File(it, name).exists() }
    }

    private fun relativePath(folder: String): String =
        if (folder.isBlank()) "Download/HotPic/" else "Download/HotPic/$folder/"

    private fun createTarget(item: MediaItem, folder: String, name: String): Uri =
        createTargetFor(item.mimeType(), folder, name)

    private fun createTargetFor(mime: String, folder: String, name: String): Uri {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath(folder).trimEnd('/'))
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("MediaStore refused the file")
            return uri
        }
        val directory = legacyFolder(folder)
        if (!directory.exists() && !directory.mkdirs()) {
            throw IllegalStateException("Can't create the download folder")
        }
        return Uri.fromFile(File(directory, name))
    }

    private fun openTarget(uri: Uri): OutputStream {
        if (uri.scheme == "file") {
            @Suppress("DEPRECATION")
            val path = uri.path
            if (path == null) throw IllegalStateException("no file path")
            return FileOutputStream(File(path)).buffered(COPY_BUFFER)
        }
        val stream = contentResolver.openOutputStream(uri, "w")
            ?: throw IllegalStateException("Can't open the destination")
        return stream.buffered(COPY_BUFFER)
    }

    private fun publishTarget(uri: Uri?) {
        if (uri == null) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            try {
                contentResolver.update(uri, values, null, null)
            } catch (error: Exception) {
                // The entry simply stays pending; nothing else to do.
            }
        } else if (uri.scheme == "file") {
            val path = uri.path ?: return
            MediaScannerConnection.scanFile(this, arrayOf(path), null, null)
        }
    }

    private fun discardTarget(uri: Uri?) {
        if (uri == null) return
        try {
            if (uri.scheme == "file") {
                uri.path?.let { File(it).delete() }
            } else {
                contentResolver.delete(uri, null, null)
            }
        } catch (error: Exception) {
            // Best effort cleanup.
        }
    }

    private fun legacyFolder(folder: String): File {
        @Suppress("DEPRECATION")
        val root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        return File(File(root, "HotPic"), folder)
    }

    // ------------------------------------------------------------------ progress

    private fun noteBytes(delta: Long) {
        synchronized(lock) {
            savedBytes += delta
        }
    }

    private fun publishProgress(album: String, completed: Int, total: Int) {
        val progress = if (total > 0) (completed * 100) / total else 0
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, buildNotification(album, completed, total, progress))
    }

    private fun notifyFinished(album: String, saved: Int, failed: Int, folder: String) {
        val done = Intent(this, DownloadsActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val pending = PendingIntent.getActivity(
            this,
            0,
            done,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val text = when {
            saved == 0 -> "Nothing was saved"
            failed == 0 -> "$saved file${if (saved == 1) "" else "s"} saved to $folder"
            else -> "$saved saved · $failed failed"
        }
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(album)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, notification)
        toast(text)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
    }

    private fun cancel() {
        cancelled.set(true)
        synchronized(activeCalls) {
            for (call in activeCalls) call.cancel()
        }
        activeCalls.clear()
    }

    private val mainHandler by lazy { android.os.Handler(android.os.Looper.getMainLooper()) }

    /**
     * Toasts need a Looper. Download workers are plain threads, so hop to the main
     * thread; calling Toast.makeText off-main throws on Android 11+.
     */
    private fun toast(message: String) {
        mainHandler.post {
            try {
                android.widget.Toast.makeText(applicationContext, message, android.widget.Toast.LENGTH_SHORT).show()
            } catch (error: Throwable) {
                // A toast is a nicety, never a reason to crash.
            }
        }
    }

    private fun parse(json: String?): List<MediaItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            MediaItem.listFromJson(JSONArray(json)).filter { !it.isStreamManifest() }
        } catch (error: Exception) {
            emptyList()
        }
    }

    companion object {
        const val ACTION_START = "cc.hotpic.browser.action.START_DOWNLOAD"
        const val ACTION_CANCEL = "cc.hotpic.browser.action.CANCEL_DOWNLOAD"

        const val EXTRA_TITLE = "download_title"
        const val EXTRA_REFERER = "download_referer"
        const val EXTRA_ITEMS = "download_items"
        const val EXTRA_ZIP = "download_zip"

        private const val CHANNEL_ID = "hotpic_downloads"
        private const val NOTIFICATION_ID = 4301
        private const val WORKERS = 4
        /** Ranges per file when the server offers them. */
        private const val SEGMENTS = 3
        private const val SEGMENT_MIN_BYTES = 1_500_000L
        private const val COPY_BUFFER = 128 * 1024
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/DownloadStore.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import java.util.Collections

/**
 * Live view of what the downloader is doing.
 *
 * The service writes here, the Downloads screen reads here, and a broadcast is
 * fired on every meaningful change so the list never has to poll blindly.
 */
object DownloadStore {

    const val ACTION_CHANGED = "cc.hotpic.browser.action.DOWNLOAD_CHANGED"
    const val ACTION_FINISHED = "cc.hotpic.browser.action.DOWNLOAD_FINISHED"
    const val EXTRA_ALBUM = "album"
    const val EXTRA_SAVED = "saved"
    const val EXTRA_FAILED = "failed"
    const val EXTRA_FOLDER = "folder"

    const val STATE_WAITING = 0
    const val STATE_ACTIVE = 1
    const val STATE_DONE = 2
    const val STATE_FAILED = 3

    data class Entry(
        val id: String,
        val name: String,
        val album: String,
        val state: Int,
        val bytes: Long,
        val total: Long,
        val message: String? = null
    ) {
        val progress: Int
            get() = when {
                state == STATE_DONE -> 100
                total > 0 -> ((bytes * 100) / total).toInt().coerceIn(0, 100)
                else -> 0
            }
    }

    private val entries = LinkedHashMap<String, Entry>()
    private val lock = Any()

    @Volatile
    private var context: Context? = null

    @Volatile
    var albumInProgress: String? = null
        private set

    fun attach(appContext: Context) {
        context = appContext.applicationContext
    }

    fun begin(album: String, items: List<MediaItem>) {
        synchronized(lock) {
            entries.clear()
            albumInProgress = album
            items.forEachIndexed { index, item ->
                val id = item.url
                entries[id] = Entry(
                    id = id,
                    name = displayName(item, index),
                    album = album,
                    state = STATE_WAITING,
                    bytes = 0,
                    total = 0
                )
            }
        }
        notifyChanged()
    }

    fun activate(id: String) {
        update(id) { it.copy(state = STATE_ACTIVE) }
    }

    fun progress(id: String, bytes: Long, total: Long) {
        update(id) { it.copy(bytes = bytes, total = total, state = STATE_ACTIVE) }
        notifyChanged()
    }

    fun done(id: String) {
        update(id) { it.copy(state = STATE_DONE, bytes = it.total.coerceAtLeast(it.bytes)) }
        notifyChanged()
    }

    fun failed(id: String, message: String?) {
        update(id) { it.copy(state = STATE_FAILED, message = message) }
        notifyChanged()
    }

    fun finish(album: String, saved: Int, failed: Int, folder: String?) {
        synchronized(lock) {
            albumInProgress = null
        }
        val ctx = context ?: return
        ctx.sendBroadcast(
            Intent(ACTION_FINISHED)
                .setPackage(ctx.packageName)
                .putExtra(EXTRA_ALBUM, album)
                .putExtra(EXTRA_SAVED, saved)
                .putExtra(EXTRA_FAILED, failed)
                .putExtra(EXTRA_FOLDER, folder)
        )
        notifyChanged()
    }

    fun snapshot(): List<Entry> {
        synchronized(lock) {
            return Collections.unmodifiableList(entries.values.toList())
        }
    }

    fun activeCount(): Int {
        synchronized(lock) {
            return entries.values.count { it.state == STATE_ACTIVE || it.state == STATE_WAITING }
        }
    }

    fun clear() {
        synchronized(lock) {
            entries.clear()
            albumInProgress = null
        }
        notifyChanged()
    }

    private const val NOTIFY_EVERY_MS = 400L
    private val handler = Handler(Looper.getMainLooper())
    private var lastNotify = 0L
    private var trailing: Runnable? = null

    private fun update(id: String, change: (Entry) -> Entry) {
        synchronized(lock) {
            val current = entries[id] ?: return
            entries[id] = change(current)
        }
    }

    /**
     * Tells the screens that a file's progress moved.
     *
     * A download reports every chunk, and every broadcast makes the album grid rebind its
     * visible cells; unthrottled that is a rebind per 64 KB of a video. Updates are
     * therefore at most one per [NOTIFY_EVERY_MS], with one trailing broadcast so the
     * last percentage always lands.
     */
    private fun notifyChanged() {
        val ctx = context ?: return
        val now = SystemClock.uptimeMillis()
        val wait = NOTIFY_EVERY_MS - (now - lastNotify)
        if (wait <= 0L) {
            lastNotify = now
            broadcast(ctx)
            return
        }
        if (trailing != null) return
        val runnable = Runnable {
            trailing = null
            lastNotify = SystemClock.uptimeMillis()
            context?.let { broadcast(it) }
        }
        trailing = runnable
        handler.postDelayed(runnable, wait)
    }

    private fun broadcast(ctx: Context) {
        try {
            ctx.sendBroadcast(Intent(ACTION_CHANGED).setPackage(ctx.packageName))
        } catch (error: Throwable) {
            CrashGuard.note("download-broadcast-failed")
        }
    }

    private fun displayName(item: MediaItem, index: Int): String {
        val fromUrl = Trust.parse(item.url)?.lastPathSegment
            ?.substringAfterLast('/')
            ?.let { android.net.Uri.decode(it) }
        if (!fromUrl.isNullOrBlank() && fromUrl.contains('.')) return sanitizeFileName(fromUrl).take(80)
        return item.suggestedName(index)
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/DownloadsActivity.kt`

```kotlin
package cc.hotpic.browser

import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

/** Live list of the files the downloader is saving right now. */
class DownloadsActivity : Activity() {

    private lateinit var list: RecyclerView
    private lateinit var empty: TextView
    private lateinit var summary: TextView
    private lateinit var adapter: EntryAdapter
    private val handler = Handler(Looper.getMainLooper())
    private var receiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_downloads)
        DownloadStore.attach(this)

        list = findViewById(R.id.list)
        empty = findViewById(R.id.empty)
        summary = findViewById(R.id.summary)
        adapter = EntryAdapter()
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter
        list.itemAnimator = null

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.btnFolder).setOnClickListener { openDownloadsFolder() }

        registerReceiver()
        refresh()
    }

    override fun onResume() {
        super.onResume()
        refresh()
        handler.post(ticker)
    }

    override fun onPause() {
        handler.removeCallbacks(ticker)
        super.onPause()
    }

    override fun onDestroy() {
        receiver?.let {
            try {
                unregisterReceiver(it)
            } catch (error: Exception) {
                // Already detached.
            }
        }
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private val ticker = object : Runnable {
        override fun run() {
            if (DownloadStore.activeCount() > 0) refresh()
            handler.postDelayed(this, 700)
        }
    }

    private fun refresh() {
        val entries = DownloadStore.snapshot()
        adapter.submit(entries)
        empty.visibility = if (entries.isEmpty()) View.VISIBLE else View.GONE
        list.visibility = if (entries.isEmpty()) View.GONE else View.VISIBLE
        val album = DownloadStore.albumInProgress
        summary.text = when {
            album != null -> {
                val active = entries.count { it.state == DownloadStore.STATE_ACTIVE || it.state == DownloadStore.STATE_WAITING }
                "Saving $album · $active left · Download/HotPic"
            }
            entries.isEmpty() -> "Files land in Download/HotPic/<album>/"
            else -> {
                val done = entries.count { it.state == DownloadStore.STATE_DONE }
                val failed = entries.count { it.state == DownloadStore.STATE_FAILED }
                String.format(Locale.US, "Last album: %d saved · %d failed", done, failed)
            }
        }
    }

    private fun registerReceiver() {
        val listener = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    DownloadStore.ACTION_CHANGED -> refresh()
                    DownloadStore.ACTION_FINISHED -> {
                        refresh()
                        val saved = intent.getIntExtra(DownloadStore.EXTRA_SAVED, 0)
                        val failed = intent.getIntExtra(DownloadStore.EXTRA_FAILED, 0)
                        android.widget.Toast.makeText(
                            this@DownloadsActivity,
                            getString(R.string.files_saved, saved, failed),
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
        receiver = listener
        val filter = IntentFilter().apply {
            addAction(DownloadStore.ACTION_CHANGED)
            addAction(DownloadStore.ACTION_FINISHED)
        }
        ContextCompat.registerReceiver(this, listener, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    private fun openDownloadsFolder() {
        val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)
        try {
            startActivity(intent)
        } catch (error: Exception) {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.externalstorage.documents/root/primary")))
        }
    }

    private inner class EntryAdapter : RecyclerView.Adapter<EntryHolder>() {

        private val items = ArrayList<DownloadStore.Entry>()

        fun submit(entries: List<DownloadStore.Entry>) {
            // Progress arrives several times a second. Rebinding every row made the whole
            // list redraw (and its progress bars restart) while one file was downloading;
            // only rows that actually changed are touched.
            if (entries.size == items.size && items.indices.all { items[it].id == entries[it].id }) {
                val changed = items.indices.filter { items[it] != entries[it] }
                if (changed.isEmpty()) return
                items.clear()
                items.addAll(entries)
                for (index in changed) notifyItemChanged(index)
                return
            }
            items.clear()
            items.addAll(entries)
            notifyDataSetChanged()
        }

        override fun getItemCount(): Int = items.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntryHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_download, parent, false)
            return EntryHolder(view)
        }

        override fun onBindViewHolder(holder: EntryHolder, position: Int) {
            holder.bind(items[position])
        }
    }

    private inner class EntryHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val name: TextView = view.findViewById(R.id.name)
        private val bar: ProgressBar = view.findViewById(R.id.bar)
        private val state: TextView = view.findViewById(R.id.state)

        fun bind(entry: DownloadStore.Entry) {
            name.text = entry.name
            val whenDone = when (entry.state) {
                DownloadStore.STATE_DONE -> "Saved"
                DownloadStore.STATE_FAILED -> entry.message ?: "Failed"
                DownloadStore.STATE_ACTIVE -> progressLabel(entry)
                else -> "Waiting"
            }
            state.text = "${entry.album} · $whenDone"
            if (entry.state == DownloadStore.STATE_WAITING) {
                bar.isIndeterminate = true
            } else {
                bar.isIndeterminate = false
                bar.progress = entry.progress
            }
            state.setTextColor(
                getColor(
                    when (entry.state) {
                        DownloadStore.STATE_DONE -> R.color.hp_teal
                        DownloadStore.STATE_FAILED -> R.color.hp_accent
                        else -> R.color.hp_text_faint
                    }
                )
            )
        }

        private fun progressLabel(entry: DownloadStore.Entry): String {
            if (entry.total > 0) {
                return "${formatBytes(entry.bytes)} / ${formatBytes(entry.total)}"
            }
            return formatBytes(entry.bytes)
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/FavouriteSync.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import android.os.Handler
import android.os.Looper

/**
 * One tap that brings every favourite up to date, **file by file**.
 *
 * Per bookmarked album three things happen, in this order:
 *
 * 1. the page is re-read, so new items appear and removed ones disappear;
 * 2. every file the album should have on this phone is checked — present, the right size,
 *    and really the kind of file it claims to be (a clip that is a saved poster is the
 *    fault that reads as "the video won't play", and no album-level check ever finds it);
 * 3. anything missing or damaged is queued for the offline copy, which re-reads the album
 *    and fetches exactly what is gone.
 *
 * It runs on its own thread and reports both counters — albums and files — so the screen
 * can show a real progress bar rather than a spinner.
 */
object FavouriteSync {

    /** One step of the run: album n of m (the bar), and the files checked so far. */
    data class Progress(
        val album: Int,
        val albums: Int,
        val title: String,
        val filesChecked: Int,
        val badFiles: Int,
        /** True while the album's own files are being checked, not read. */
        val checking: Boolean = false
    )

    data class Result(
        val albums: Int,
        val changed: Int,
        val failed: List<String>,
        val queued: Int,
        /** Files the albums should have on this phone, counted once per file. */
        val files: Int = 0,
        /** Files that are not on the phone at all and were queued. */
        val missingFiles: Int = 0,
        /** Files that were there but unusable, deleted and queued again. */
        val damagedFiles: Int = 0
    ) {
        val badFiles: Int get() = missingFiles + damagedFiles
    }

    @Volatile
    private var running = false

    fun isRunning(): Boolean = running

    fun start(
        context: Context,
        onProgress: (Progress) -> Unit,
        onDone: (Result) -> Unit
    ): Boolean {
        if (running) return false
        running = true
        val app = context.applicationContext
        val main = Handler(Looper.getMainLooper())
        Thread {
            var changed = 0
            var queued = 0
            var files = 0
            var missingFiles = 0
            var damagedFiles = 0
            val failed = ArrayList<String>()
            var total = 0
            try {
                val cards = Bookmarks.all()
                total = cards.size
                for ((index, card) in cards.withIndex()) {
                    main.post {
                        onProgress(Progress(index, total, card.title, files, missingFiles + damagedFiles))
                    }
                    if (!Trust.isSiteUrl(card.url)) {
                        failed.add(card.title)
                        continue
                    }
                    val before = Repository.cached(card.url)
                    // resolve = false: the sync needs the item *list*, not every item page
                    // read. Fifty albums are re-read per tap; a thousand page reads behind
                    // them is not work anybody asked for.
                    val now = Repository.refreshAlbumNow(card.url, resolve = false)
                    if (now == null) {
                        failed.add(card.title)
                        continue
                    }
                    // Compare what the album *is*, not how far it has been read: the
                    // cached copy holds resolved file addresses while a fresh read holds
                    // item pages, so comparing urls reported all fifty-five albums as
                    // "changed" on every sync.
                    val updated = before == null ||
                        before.items.size != now.items.size ||
                        before.items.map { it.page ?: it.url } != now.items.map { it.page ?: it.url }
                    if (updated) {
                        changed++
                        // Keep the bookmark's own card (title, cover, count) in step with
                        // the album it stands for.
                        val cover = now.items.firstOrNull()?.thumbUrl()
                            ?: now.items.firstOrNull()?.url
                        Bookmarks.update(
                            AlbumCard(
                                url = card.url,
                                title = now.title,
                                cover = cover,
                                count = now.items.size
                            )
                        )
                    }
                    val saved = Offline.get(card.url)
                    val hasCopy = saved != null && saved.items.isNotEmpty()
                    // Every file, not just the album — but only for an album that is
                    // actually on the phone. "Missing" files in an album that was never
                    // saved are not damage, they are simply not there.
                    var bad = 0
                    var missing = 0
                    var damaged = 0
                    if (hasCopy) {
                        main.post {
                            onProgress(
                                Progress(
                                    index, total, now.title, files,
                                    missingFiles + damagedFiles, checking = true
                                )
                            )
                        }
                        val audit = try {
                            Offline.audit(card.url, now.items)
                        } catch (error: Throwable) {
                            CrashGuard.note("favourite-audit-failed")
                            null
                        }
                        if (audit != null) {
                            files += audit.total
                            bad = audit.bad
                            missing = audit.missing
                            damaged = audit.damaged
                            missingFiles += missing
                            damagedFiles += damaged
                        }
                    }
                    main.post {
                        onProgress(Progress(index + 1, total, now.title, files, missingFiles + damagedFiles))
                    }
                    val needsCopy = !hasCopy || (saved != null && Offline.needsRepair(saved))
                    if ((hasCopy || Settings.offlineFavourites) &&
                        (updated || needsCopy || bad > 0)
                    ) {
                        OfflineService.request(app, card.url, now.title)
                        queued++
                    }
                }
                main.post {
                    onProgress(Progress(total, total, "Finished", files, missingFiles + damagedFiles))
                    onDone(Result(total, changed, failed, queued, files, missingFiles, damagedFiles))
                }
            } catch (error: Throwable) {
                CrashGuard.report(app, error)
                main.post {
                    onDone(Result(total, changed, failed, queued, files, missingFiles, damagedFiles))
                }
            } finally {
                running = false
            }
        }.start()
        return true
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Favourites.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Favourites in a form that can leave the phone.
 *
 * Three shapes, because three different things get done with a list of albums:
 *
 * * **links** — one address per line, for pasting into a chat or another browser;
 * * **text** — address plus title, tab separated, still readable;
 * * **json** — the app's own format, the only one that round-trips (title, cover, count),
 *   and the one [import] reads back.
 *
 * Files are written into the app's cache and handed to other apps through the same
 * [Provided] FileProvider the clips use, so no storage permission is involved at any size.
 */
object Favourites {

    private const val DIR = "exports"

    private fun dir(context: Context): File = File(context.cacheDir, DIR).apply { mkdirs() }

    private fun stamp(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    /** One address per line — the format a person can paste anywhere. */
    fun links(cards: List<AlbumCard>): String =
        cards.joinToString("\n") { it.url } + if (cards.isEmpty()) "" else "\n"

    /** Address and title, tab separated, with a header that says what the file is. */
    fun text(cards: List<AlbumCard>): String {
        val out = StringBuilder()
        out.append("# HotPic Browser favourites — ").append(stamp()).append('\n')
        out.append("# ").append(cards.size).append(" albums — title, then address\n")
        for (card in cards) {
            out.append(card.title.replace('\t', ' ').replace('\n', ' '))
                .append('\t')
                .append(card.url)
                .append('\n')
        }
        return out.toString()
    }

    /** The full record, the only shape that survives a round trip. */
    fun json(cards: List<AlbumCard>): String {
        val albums = JSONArray()
        for (card in cards) albums.put(card.toJson())
        return JSONObject()
            .put("what", "hotpic-browser-favourites")
            .put("version", 1)
            .put("exported", stamp())
            .put("albums", albums)
            .toString(2)
    }

    fun writeLinks(context: Context, cards: List<AlbumCard>): File? =
        write(context, "favourites-${stamp()}.txt", links(cards))

    fun writeJson(context: Context, cards: List<AlbumCard>): File? =
        write(context, "favourites-${stamp()}.json", json(cards))

    private fun write(context: Context, name: String, body: String): File? {
        return try {
            val file = File(dir(context), name)
            file.writeText(body)
            // Old exports are of no use once a new one exists.
            dir(context).listFiles()?.forEach { other ->
                if (other != file) other.delete()
            }
            file
        } catch (error: Throwable) {
            CrashGuard.note("favourites-export-failed")
            null
        }
    }

    /**
     * Reads a file back into cards.
     *
     * Accepts the JSON this app writes, a bare JSON array, and plain text (one address per
     * line, or `title<TAB>address`). Anything that is not a site address is skipped, so a
     * half-edited file still imports what it can.
     *
     * @return the cards found, in file order, de-duplicated by address.
     */
    fun parse(raw: String): List<AlbumCard> {
        if (raw.isBlank()) return emptyList()
        val out = LinkedHashMap<String, AlbumCard>()
        val trimmed = raw.trim()
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            try {
                val albums = if (trimmed.startsWith("[")) {
                    JSONArray(trimmed)
                } else {
                    JSONObject(trimmed).optJSONArray("albums") ?: JSONArray()
                }
                for (index in 0 until albums.length()) {
                    AlbumCard.fromJson(albums.optJSONObject(index))?.let { card ->
                        out.putIfAbsent(card.url, card)
                    }
                }
                if (out.isNotEmpty()) return out.values.toList()
            } catch (error: Throwable) {
                CrashGuard.note("favourites-import-json-failed")
                // Fall through to the line reader: a hand-edited file is common.
            }
        }
        for (line in raw.lineSequence()) {
            val text = line.trim()
            if (text.isEmpty() || text.startsWith("#")) continue
            val parts = text.split('\t')
            val url = (parts.lastOrNull() ?: "").trim()
            if (!Trust.isSiteUrl(url)) continue
            val title = if (parts.size > 1) {
                parts.dropLast(1).joinToString(" ").trim().ifBlank { "Album" }
            } else {
                "Album"
            }
            out.putIfAbsent(url, AlbumCard(url = url, title = title, cover = null, count = 0))
        }
        return out.values.toList()
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/FeedFetcher.kt`

```kotlin
package cc.hotpic.browser

import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * Reads album *lists* over plain HTTP.
 *
 * The feed and the section pages are server-rendered — the album cards are in the HTML
 * the site sends. Driving a WebView for them cost a navigation, a settle delay and a
 * script injection before a single card appeared; parsing the HTML costs one request.
 * The engine stays as the fallback for pages that really are rendered by script.
 *
 * Blocking; call it off the main thread.
 */
object FeedFetcher {

    data class Page(
        val url: String,
        val title: String,
        val cards: List<AlbumCard>,
        val nav: Map<String, String>,
        val tags: List<TagLink>,
        /** The site's own "next page" link for this list, when it publishes one. */
        val next: String? = null
    )

    private val ALBUM_PATH = Regex("^/album/[A-Za-z0-9_-]+/?$")
    private val ITEM_PATH = Regex(
        "^/(?:i|x|v|p|pic|picture|image|photo|post|watch|view|video|videos)/[A-Za-z0-9_-]+/?$"
    )
    private val TAG_PATH = Regex("^/t/([A-Za-z0-9_-]+)/?$")
    private val NAV_WORDS = setOf(
        "home", "albums", "album", "all", "recent", "latest", "new", "popular",
        "trending", "random", "search", "explore", "gallery", "login", "sign in", "account"
    )
    private val COUNT = Regex("(\\d+)\\s*(?:photos?|pics?|pictures?|images?|files?|videos?|items?|media)", RegexOption.IGNORE_CASE)

    fun fetch(url: String, referer: String): Page? {
        if (!Trust.isSiteUrl(url)) return null
        val result = Http.get(url, referer) ?: return null
        if (result.code !in 200..299 || result.body.isBlank()) return null
        val document = try {
            Jsoup.parse(result.body, url)
        } catch (error: Throwable) {
            return null
        }
        val albums = cardsOf(document, url)
        return Page(
            url = url,
            title = titleOf(document),
            // A search result is often a wall of single pictures, not albums: when a
            // page lists no album links at all, its item links become the cards, so a
            // search that answers with photos is still an answer.
            cards = albums.ifEmpty { itemCardsOf(document, url) },
            nav = navOf(document),
            tags = tagsOf(document),
            next = nextOf(document, url)
        )
    }

    /**
     * The next page of a list, in the order a browser would find it.
     *
     * The site renders its pager server-side, so the trustworthy answer is its own
     * markup: `rel=next` first, then a pager link that says next, then any link whose
     * address carries a page number higher than this one.
     */
    private fun nextOf(document: Document, pageUrl: String): String? {
        val current = pageNumber(pageUrl) ?: 0
        try {
            document.selectFirst("a[rel=next], link[rel=next]")?.let { element ->
                val href = element.absUrl("href").ifBlank { element.attr("href") }
                if (Trust.isSiteUrl(href) && href != pageUrl) return href
            }
            for (selector in listOf(
                "a.next", "a.next-page", ".pagination a", ".pager a", ".hp-pager a",
                "li.next a", "a[aria-label~=(?i)next]"
            )) {
                for (element in document.select(selector)) {
                    val text = element.text().trim().lowercase()
                    val label = element.attr("aria-label").lowercase()
                    val rel = element.attr("rel").lowercase()
                    val href = element.absUrl("href").ifBlank { element.attr("href") }
                    if (!Trust.isSiteUrl(href)) continue
                    val isNext = text == "next" || text == "\u203a" || text == "\u00bb" ||
                        text == ">" || label.contains("next") || rel == "next"
                    if (!isNext) continue
                    if (href != pageUrl) return href
                }
            }
            // Last resort: the pager lists numbered links; take the next number up.
            var best: String? = null
            var bestNumber = current
            for (element in document.select(".pagination a, .pager a, .hp-pager a, a[href*=\"page=\"], a[href*=\"/page/\"]")) {
                val href = element.absUrl("href").ifBlank { element.attr("href") }
                if (!Trust.isSiteUrl(href)) continue
                val number = pageNumber(href) ?: continue
                if (number <= current) continue
                if (best == null || number < bestNumber) {
                    best = href
                    bestNumber = number
                }
            }
            return best
        } catch (error: Throwable) {
            return null
        }
    }

    /** The page number an address carries: `?page=2`, `/page/2`, `?paged=2`. */
    private fun pageNumber(url: String): Int? {
        val match = Regex("[?&](?:page|paged|p)=(\\d+)").find(url)
            ?: Regex("/page/(\\d+)/?$").find(url)
            ?: Regex("[?&]pageNum=(\\d+)").find(url)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    private fun titleOf(document: Document): String {
        val heading = document.selectFirst("main h1, .hp-album-head__title h1, h1")
        val text = heading?.text()?.trim().orEmpty()
        if (text.isNotEmpty() && text.length <= 90) return text
        val raw = document.title().trim()
        if (raw.isEmpty()) return "HotPic"
        return raw.split(" - ", " | ").first().trim()
    }

    private fun cardsOf(document: Document, base: String): List<AlbumCard> {
        val found = LinkedHashMap<String, AlbumCard>()
        for (anchor in document.select("a[href]")) {
            val href = anchor.attr("abs:href")
            if (href.isBlank()) continue
            if (!Trust.isSiteUrl(href)) continue
            val path = Trust.parse(href)?.path ?: continue
            if (!ALBUM_PATH.matches(path)) continue
            val key = path.lowercase()
            val cover = coverOf(anchor)
            val title = titleOf(anchor)
            val count = COUNT.find(anchor.text())?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
            val existing = found[key]
            if (existing == null) {
                found[key] = AlbumCard(url = href, title = title, cover = cover, count = count)
            } else {
                if (existing.cover == null && cover != null) {
                    found[key] = existing.copy(cover = cover)
                }
                if (existing.count == 0 && count > 0) {
                    val updated = found[key] ?: existing
                    found[key] = updated.copy(count = count)
                }
            }
            if (found.size >= 240) break
        }
        return found.values.toList()
    }

    private fun titleOf(anchor: Element): String {
        val heading = anchor.selectFirst("h1,h2,h3,h4,h5,[class*=title],[class*=name]")
        val candidates = listOf(
            anchor.attr("title"),
            heading?.text().orEmpty(),
            anchor.selectFirst("img")?.attr("alt").orEmpty(),
            anchor.text()
        )
        for (candidate in candidates) {
            val clean = clean(candidate)
            if (clean.isNotEmpty() && clean.length <= 110) return clean
        }
        return "Album"
    }

    private fun clean(raw: String): String {
        return raw.replace(Regex("\\s+"), " ").trim()
    }

    /**
     * Single pictures and videos as cards.
     *
     * The site's search answers with item pages (`/i/<id>`, `/v/<id>`) rather than
     * albums, so an album-only reader sees an empty page where a browser sees results.
     * Each item becomes a one-file card; tapping it opens the file itself.
     */
    private fun itemCardsOf(document: Document, base: String): List<AlbumCard> {
        val found = LinkedHashMap<String, AlbumCard>()
        for (anchor in document.select("a[href]")) {
            val href = anchor.attr("abs:href")
            if (href.isBlank() || !Trust.isSiteUrl(href)) continue
            val path = Trust.parse(href)?.path ?: continue
            if (!ITEM_PATH.matches(path)) continue
            val cover = coverOf(anchor)
            // A link with neither a picture nor a name is navigation, not a result.
            if (cover == null && clean(anchor.text()).isEmpty()) continue
            val key = path.lowercase()
            if (found.containsKey(key)) continue
            val title = titleOf(anchor).ifBlank {
                if (path.contains("/v/") || path.contains("/video/")) "Video" else "Photo"
            }
            found[key] = AlbumCard(url = href, title = title, cover = cover, count = 1)
            if (found.size >= 120) break
        }
        return found.values.toList()
    }

    private fun coverOf(anchor: Element): String? {
        var image = anchor.selectFirst("img")
        if (image == null) {
            val parent = anchor.parent()
            if (parent != null) image = parent.selectFirst("img")
        }
        if (image == null) return null
        val nodes = listOf(
            image.attr("data-src"),
            image.attr("data-original"),
            image.attr("data-lazy-src"),
            image.attr("src"),
            firstFromSrcset(image.attr("srcset"))
        )
        for (node in nodes) {
            if (node.isBlank()) continue
            val absolute = absolute(node, anchor)
            if (absolute != null && Trust.isMediaUrl(absolute)) return absolute
        }
        return null
    }

    private fun firstFromSrcset(value: String): String {
        if (value.isBlank()) return ""
        return value.split(',').firstOrNull()?.trim()?.substringBefore(' ').orEmpty()
    }

    private fun absolute(raw: String, context: Element): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("http")) return trimmed
        if (trimmed.startsWith("//")) return "https:$trimmed"
        val base = context.baseUri().ifBlank { Trust.HOME_URL }
        return try {
            java.net.URI(base).resolve(trimmed).toString()
        } catch (error: Throwable) {
            null
        }
    }

    private fun navOf(document: Document): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        for (anchor in document.select("a[href]")) {
            val label = clean(anchor.text()).lowercase()
            if (label.isEmpty() || label.length > 24 || label !in NAV_WORDS) continue
            val href = anchor.attr("abs:href")
            if (!Trust.isSiteUrl(href)) continue
            if (!out.containsKey(label)) out[label] = href
        }
        return out
    }

    private fun tagsOf(document: Document): List<TagLink> {
        val out = LinkedHashMap<String, TagLink>()
        for (anchor in document.select("a[href]")) {
            val href = anchor.attr("abs:href")
            if (!Trust.isSiteUrl(href)) continue
            val path = Trust.parse(href)?.path ?: continue
            val match = TAG_PATH.find(path) ?: continue
            if (out.containsKey(href)) continue
            val label = clean(anchor.text()).ifBlank { match.groupValues[1] }
            out[href] = TagLink(label = label, url = href)
            if (out.size >= 120) break
        }
        return out.values.toList()
    }
}

/**
 * The last feed, on disk.
 *
 * A cold start used to be a spinner: the grid only existed once the network answered.
 * Keeping the cards means the home screen paints immediately and refreshes behind the
 * user, which is the difference between "an app" and "a browser".
 */
object FeedStore {

    private const val LAST_URL = "feed:last-url"
    private const val TAGS_KEY = "struct:tags"
    private const val NAV_KEY = "struct:nav"
    private const val PAGE_PREFIX = "struct:page:"

    /** Anything older than this is shown, then refreshed underneath. */
    const val FRESH_MS = 30L * 60L * 1000L

    /** Tags the site has shown so far, kept across launches. */
    fun saveTags(tags: List<TagLink>) {
        if (tags.isEmpty()) return
        try {
            val array = JSONArray()
            tags.forEach { tag -> array.put(JSONObject().put("label", tag.label).put("url", tag.url)) }
            DiskCache.writeText(TAGS_KEY, array.toString())
        } catch (error: Throwable) {
            // Cache only.
        }
    }

    fun tags(): List<TagLink> {
        val text = DiskCache.readText(TAGS_KEY) ?: return emptyList()
        return try {
            val array = JSONArray(text)
            val out = ArrayList<TagLink>(array.length())
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val url = item.optString("url")
                if (!Trust.isSiteUrl(url)) continue
                out.add(TagLink(label = item.optString("label"), url = url))
            }
            out
        } catch (error: Throwable) {
            emptyList()
        }
    }

    fun saveNav(nav: Map<String, String>) {
        if (nav.isEmpty()) return
        try {
            val json = JSONObject()
            nav.forEach { (key, value) -> json.put(key, value) }
            DiskCache.writeText(NAV_KEY, json.toString())
        } catch (error: Throwable) {
            // Cache only.
        }
    }

    fun nav(): Map<String, String> {
        val text = DiskCache.readText(NAV_KEY) ?: return emptyMap()
        return try {
            val json = JSONObject(text)
            val out = LinkedHashMap<String, String>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = json.optString(key)
                if (Trust.isSiteUrl(value)) out[key] = value
            }
            out
        } catch (error: Throwable) {
            emptyMap()
        }
    }

    /** One section page (cards, title, nav, tags) on disk, keyed by its address. */
    fun savePage(url: String, title: String, cards: List<AlbumCard>, nav: Map<String, String>, tags: List<TagLink>) {
        if (url.isBlank() || cards.isEmpty()) return
        try {
            DiskCache.writeText(PAGE_PREFIX + url, encode(url, title, cards, nav, tags))
        } catch (error: Throwable) {
            // Cache only.
        }
    }

    fun readPage(url: String): Snapshot? {
        val text = DiskCache.readText(PAGE_PREFIX + url) ?: return null
        val snapshot = decode(text, url) ?: return null
        // A cached page must be the page it was asked for; a different address means the
        // stored copy belongs to something else, which is a miss.
        val stored = snapshot.url
        if (stored.isNotBlank() && !stored.trimEnd('/').equals(url.trimEnd('/'), ignoreCase = true)) {
            return null
        }
        return snapshot
    }

    fun save(url: String, title: String, cards: List<AlbumCard>, nav: Map<String, String>, tags: List<TagLink>) {
        if (cards.isEmpty()) return
        try {
            DiskCache.writeText(key(url), encode(url, title, cards, nav, tags))
            DiskCache.writeText(LAST_URL, url)
            savePage(url, title, cards, nav, tags)
            saveTags(tags)
            saveNav(nav)
        } catch (error: Throwable) {
            // Cache only.
        }
    }

    private fun encode(
        url: String,
        title: String,
        cards: List<AlbumCard>,
        nav: Map<String, String>,
        tags: List<TagLink>
    ): String {
        val json = JSONObject()
            .put("url", url)
            .put("title", title)
            .put("at", System.currentTimeMillis())
            .put("cards", JSONArray().apply { cards.forEach { put(it.toJson()) } })
            .put("nav", JSONObject().apply { nav.forEach { (key, value) -> put(key, value) } })
            .put(
                "tags",
                JSONArray().apply {
                    tags.forEach { tag ->
                        put(JSONObject().put("label", tag.label).put("url", tag.url))
                    }
                }
            )
        return json.toString()
    }

    fun last(): Snapshot? {
        val url = DiskCache.readText(LAST_URL) ?: return null
        return read(url)
    }

    fun read(url: String): Snapshot? {
        val text = DiskCache.readText(key(url)) ?: return null
        return decode(text, url)
    }

    private fun decode(text: String, url: String): Snapshot? {
        return try {
            val json = JSONObject(text)
            val array = json.optJSONArray("cards") ?: return null
            val cards = ArrayList<AlbumCard>(array.length())
            for (index in 0 until array.length()) {
                AlbumCard.fromJson(array.optJSONObject(index))?.let { cards.add(it) }
            }
            if (cards.isEmpty()) return null
            val navJson = json.optJSONObject("nav")
            val nav = LinkedHashMap<String, String>()
            if (navJson != null) {
                val keys = navJson.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = navJson.optString(key)
                    if (Trust.isSiteUrl(value)) nav[key] = value
                }
            }
            val tagsJson = json.optJSONArray("tags")
            val tags = ArrayList<TagLink>()
            if (tagsJson != null) {
                for (index in 0 until tagsJson.length()) {
                    val item = tagsJson.optJSONObject(index) ?: continue
                    val tagUrl = item.optString("url")
                    if (!Trust.isSiteUrl(tagUrl)) continue
                    tags.add(TagLink(item.optString("label"), tagUrl))
                }
            }
            Snapshot(
                url = json.optString("url").ifBlank { url },
                title = json.optString("title"),
                cards = cards,
                nav = nav,
                tags = tags,
                at = json.optLong("at", 0L)
            )
        } catch (error: Throwable) {
            null
        }
    }

    data class Snapshot(
        val url: String,
        val title: String,
        val cards: List<AlbumCard>,
        val nav: Map<String, String>,
        val tags: List<TagLink>,
        val at: Long
    )

    private fun key(url: String): String = "feed:$url"
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/GestureOverlay.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.FrameLayout
import kotlin.math.abs
import kotlin.math.hypot

/**
 * The invisible glass on top of the video surface.
 *
 * A tap toggles the controls, a double tap jumps 10 seconds, a sideways drag
 * seeks and a vertical drag changes brightness (left half) or volume (right
 * half) — the gestures people already expect from a video player.
 */
class GestureOverlay @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    interface Listener {
        fun onTap()
        fun onDoubleTap(x: Float)
        fun onSeek(totalMs: Long, finished: Boolean)
        fun onVolume(deltaPercent: Float, finished: Boolean)
        fun onBrightness(deltaPercent: Float, finished: Boolean)
    }

    var listener: Listener? = null

    private val slop: Float = 18f * resources.displayMetrics.density
    private val detector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(event: MotionEvent): Boolean = true

            override fun onSingleTapConfirmed(event: MotionEvent): Boolean {
                listener?.onTap()
                return true
            }

            override fun onDoubleTap(event: MotionEvent): Boolean {
                listener?.onDoubleTap(event.x)
                return true
            }
        }
    )

    private var downX = 0f
    private var downY = 0f
    private var lastX = 0f
    private var lastY = 0f
    private var mode = MODE_NONE
    private var seekTotal = 0L
    private var volumeTotal = 0f
    private var brightnessTotal = 0f

    init {
        isClickable = true
        setWillNotDraw(true)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        detector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                lastX = event.x
                lastY = event.y
                mode = MODE_NONE
                seekTotal = 0
                volumeTotal = 0f
                brightnessTotal = 0f
            }

            MotionEvent.ACTION_MOVE -> {
                if (mode == MODE_NONE) {
                    val dx = event.x - downX
                    val dy = event.y - downY
                    if (hypot(dx, dy) > slop) {
                        mode = if (abs(dx) > abs(dy)) {
                            MODE_SEEK
                        } else if (downX < width / 2f) {
                            MODE_BRIGHTNESS
                        } else {
                            MODE_VOLUME
                        }
                        parent?.requestDisallowInterceptTouchEvent(true)
                    }
                }
                when (mode) {
                    MODE_SEEK -> {
                        val span = width.coerceAtLeast(1)
                        val delta = ((event.x - lastX) / span) * SEEK_WINDOW_MS
                        seekTotal += delta.toLong()
                        lastX = event.x
                        listener?.onSeek(seekTotal, false)
                    }

                    MODE_VOLUME -> {
                        val delta = (lastY - event.y) / height.coerceAtLeast(1)
                        volumeTotal += delta
                        lastY = event.y
                        listener?.onVolume(volumeTotal, false)
                    }

                    MODE_BRIGHTNESS -> {
                        val delta = (lastY - event.y) / height.coerceAtLeast(1)
                        brightnessTotal += delta
                        lastY = event.y
                        listener?.onBrightness(brightnessTotal, false)
                    }
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                when (mode) {
                    MODE_SEEK -> listener?.onSeek(seekTotal, true)
                    MODE_VOLUME -> listener?.onVolume(volumeTotal, true)
                    MODE_BRIGHTNESS -> listener?.onBrightness(brightnessTotal, true)
                }
                mode = MODE_NONE
            }
        }
        return true
    }

    companion object {
        private const val MODE_NONE = 0
        private const val MODE_SEEK = 1
        private const val MODE_VOLUME = 2
        private const val MODE_BRIGHTNESS = 3
        private const val SEEK_WINDOW_MS = 90000f
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/HomeActivity.kt`

```kotlin
package cc.hotpic.browser

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

/**
 * The app's front door: a native grid of album covers.
 *
 * Nothing here is a web page — the hidden [SiteEngine] does the reading and
 * this screen only draws what it returns.
 */
class HomeActivity : FragmentActivity() {

    private lateinit var feedView: RecyclerView
    private lateinit var adapter: AlbumCardAdapter
    private lateinit var refresh: SwipeRefreshLayout
    private lateinit var status: LinearLayout
    private lateinit var statusText: TextView
    private lateinit var statusSpinner: ProgressBar
    private lateinit var btnRetry: Button
    private lateinit var blockChip: TextView
    private lateinit var navRow: LinearLayout
    private lateinit var navScroll: View

    private var loadingMore = false
    private var loadingFeed = false
    /** An update waiting for the "install from this app" permission. */
    private var pendingRelease: Updater.Release? = null
    private var updateDialog: AlertDialog? = null
    /** Which section the feed is showing, so its chip can stay lit. */
    private var activeSection: String? = null
    private var lockAsking = false
    /** True once the current grid has no further pages; reset whenever it changes. */
    private var listEnded = false
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    /**
     * Clears a "loading" flag that never came back.
     *
     * Every one of these flags is the lock on the next page: when a callback is lost (a
     * dropped engine job, a resolver thread that died, an activity that lost the answer to
     * a rotation) the grid stops growing and nothing on screen says why. Twenty seconds is
     * long enough for a slow page and short enough that the user's next scroll works.
     */
    private val pagingWatchdog = Runnable {
        if (loadingMore || loadingFeed) {
            loadingMore = false
            loadingFeed = false
            CrashGuard.note("paging-watchdog")
            toast("That page didn't arrive — scroll again to retry")
        }
    }

    private fun armPagingWatchdog() {
        handler.removeCallbacks(pagingWatchdog)
        handler.postDelayed(pagingWatchdog, 20000L)
    }

    private fun disarmPagingWatchdog() {
        handler.removeCallbacks(pagingWatchdog)
    }
    private lateinit var feedTitleView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("home-create")
        // The report lives in its own activity: the home view may have failed to
        // inflate, and this activity must never call setContentView twice.
        if (CrashGuard.takeUnseenReport(this) != null) {
            openCrashScreen()
            return
        }
        try {
            startUi()
        } catch (error: Throwable) {
            CrashGuard.report(this, error)
            openCrashScreen()
        }
    }

    private fun openCrashScreen() {
        try {
            startActivity(Intent(this, CrashActivity::class.java))
        } catch (ignored: Throwable) {
            // Nothing else to try; at least the report is on disk.
        }
        finish()
    }

    private fun startUi() {
        CrashGuard.note("home-layout")
        setContentView(R.layout.activity_home)
        CrashGuard.note("engine-init")
        Repository.init(this)
        DownloadStore.attach(this)

        feedView = findViewById(R.id.feed)
        refresh = findViewById(R.id.refresh)
        status = findViewById(R.id.status)
        statusText = findViewById(R.id.statusText)
        statusSpinner = findViewById(R.id.statusSpinner)
        btnRetry = findViewById(R.id.btnRetry)
        blockChip = findViewById(R.id.blockChip)
        // The chip is the shield: tapping it says what was blocked.
        blockChip.setOnClickListener { showShield() }
        navRow = findViewById(R.id.navRow)
        navScroll = findViewById(R.id.navScroll)
        feedTitleView = findViewById(R.id.feedTitle)

        adapter = AlbumCardAdapter(referer = { Repository.feedUrl }) { index -> openAlbum(index) }
        feedView.layoutManager = GridLayoutManager(this, 2)
        feedView.adapter = adapter
        feedView.setHasFixedSize(false)

        refresh.setColorSchemeColors(getColor(R.color.hp_accent))
        refresh.setProgressBackgroundColorSchemeColor(getColor(R.color.hp_surface))
        refresh.setOnRefreshListener { loadFeed(refresh = true) }

        feedView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(view: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val manager = view.layoutManager as? GridLayoutManager ?: return
                if (manager.findLastVisibleItemPosition() >= adapter.itemCount - 5) loadMore()
            }
        })

        btnRetry.setOnClickListener { loadFeed(refresh = true) }
        findViewById<ImageView>(R.id.btnSearch).setOnClickListener { openSearch() }
        findViewById<ImageView>(R.id.btnBookmarks).apply {
            setOnClickListener { showBookmarks() }
            setOnLongClickListener {
                showBookmarks()
                true
            }
        }
        findViewById<ImageView>(R.id.btnDownloads).setOnClickListener {
            startActivity(Intent(this, DownloadsActivity::class.java))
        }
        findViewById<ImageView>(R.id.btnMenu).setOnClickListener { showMenu() }

        // With the lock on, the window starts covered: the prompt is drawn over a black
        // screen, not over the albums the user has not unlocked the app to see.
        if (Settings.appLock) showLockCover()

        Repository.host(findViewById(R.id.engineHost))

        if (!Repository.isReady) {
            showStatus(
                "The web engine couldn't start on this device.\n${Repository.initError ?: ""}".trim(),
                retry = true
            )
            btnRetry.text = "Open site view"
            btnRetry.setOnClickListener {
                startActivity(Intent(this, BrowserActivity::class.java))
            }
            return
        }
        handleIntent(intent)
        if (Repository.feed.isNotEmpty()) {
            // Painted from the feed on disk; refresh quietly underneath it.
            adapter.submit(Repository.feed)
            hideStatus()
            buildNav()
            loadFeed(refresh = true)
        } else {
            showStatus(getString(R.string.loading_feed), retry = false)
            loadFeed(refresh = true)
        }
        CrashGuard.note("ready")
        // Favourites that were still being saved when the app was last killed are picked up
        // here, where the app is unambiguously in the foreground.
        Offline.resume(this)
        openRequestedSection(intent)
        autoCheckUpdates()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!::feedView.isInitialized) return
        openRequestedSection(intent)
        handleIntent(intent)
    }

    /**
     * Opens a list another screen asked for — a tag picked in the album screen, say.
     *
     * Handled on create *and* on a new intent, because the home grid is usually already
     * underneath the screen that asked for the tag.
     */
    private fun openRequestedSection(asked: Intent?) {
        val from = asked ?: return
        val url = from.getStringExtra(EXTRA_SECTION)?.takeIf { Trust.isSiteUrl(it) } ?: return
        if (!::navRow.isInitialized) return
        from.removeExtra(EXTRA_SECTION)
        // Never act on a link while the app is still locked: the screen behind the prompt
        // would be a list the user has not unlocked the app to see.
        if (AppLock.needsUnlock()) {
            pendingSection = url
            return
        }
        val label = url.substringAfter("hotpic.cc").trim('/').ifBlank { "Results" }
        openNav(label, url)
    }

    /** Links held back until the lock is answered. */
    private var pendingLink: String? = null
    private var pendingSection: String? = null

    private fun consumePendingTargets() {
        if (AppLock.needsUnlock()) return
        val section = pendingSection
        val link = pendingLink
        pendingSection = null
        pendingLink = null
        if (section != null) {
            openNav(section.substringAfter("hotpic.cc").trim('/').ifBlank { "Results" }, section)
        }
        if (link != null) openAlbum(link)
    }

    /** A hotpic.cc/album/... link opens that album straight away — unless it is locked. */
    private fun handleIntent(intent: Intent?) {
        val link = intent?.data?.toString() ?: return
        if (!Trust.isSiteUrl(link)) return
        if (AppLock.needsUnlock()) {
            pendingLink = link
            return
        }
        openAlbum(link)
    }

    private fun openAlbum(link: String) {
        val card = AlbumCard(url = link, title = "HotPic album", cover = null, count = 0)
        AlbumBus.feed = listOf(card)
        AlbumBus.feedIndex = 0
        startActivity(Intent(this, AlbumPagerActivity::class.java))
    }

    override fun onResume() {
        super.onResume()
        askForUnlock()
        // No prompt owed (lock off, or already unlocked): the cover comes off.
        if (!AppLock.needsUnlock()) hideLockCover()
        // The lock may have been switched off while a link was held back.
        consumePendingTargets()
        val pending = pendingRelease
        if (pending != null && Updater.canInstall(this)) {
            pendingRelease = null
            startUpdate(pending)
        }
        if (!::feedView.isInitialized) return
        Repository.host(findViewById(R.id.engineHost))
        updateBlockChip()
        if (Repository.feed.isNotEmpty() && adapter.itemCount == 0) {
            adapter.submit(Repository.feed)
            hideStatus()
        }
        // Favourites saved in the background are picked up here too, not only on the first
        // create: a star pressed on another screen, or a run the phone interrupted, must
        // not wait for the next cold start. Offline.resume throttles itself.
        if (Repository.isReady) Offline.resume(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            updateDialog?.dismiss()
        } catch (ignored: Throwable) {
            // Already gone.
        }
        updateDialog = null
        if (::refresh.isInitialized) refresh.isRefreshing = false
        Repository.detach(findViewById(R.id.engineHost))
    }

    // ------------------------------------------------------------------ feed

    private fun loadFeed(refresh: Boolean) {
        if (loadingFeed) return
        loadingFeed = true
        armPagingWatchdog()
        if (refresh) {
            if (adapter.itemCount == 0) showStatus(getString(R.string.loading_feed), retry = false)
        } else {
            loadingMore = true
        }
        Repository.loadFeed(refresh) { ok, message ->
            disarmPagingWatchdog()
            loadingFeed = false
            loadingMore = false
            this.refresh.isRefreshing = false
            val wasEmpty = adapter.itemCount == 0
            adapter.submit(Repository.feed)
            listEnded = false
            if (wasEmpty && Repository.feed.isNotEmpty()) fadeFeedIn()
            maybeLoadMore()
            if (ok && Repository.feed.isNotEmpty()) {
                activeSection = null
                hideStatus()
                buildNav()
                updateBlockChip()
            } else if (Repository.feed.isEmpty()) {
                showStatus(message ?: "Couldn't load albums.", retry = true)
            } else if (message != null) {
                toast(message)
            }
        }
    }

    private fun loadMore() {
        if (loadingMore || loadingFeed || listEnded) return
        loadingMore = true
        armPagingWatchdog()
        val done: (Boolean, String?) -> Unit = { ok, message ->
            disarmPagingWatchdog()
            loadingMore = false
            if (ok) {
                adapter.submit(Repository.feed)
                maybeLoadMore()
            } else if (message != null && message.startsWith("No more")) {
                // Once a list has nothing more, stop asking on every scroll.
                listEnded = true
                toast(message)
            } else if (message != null) {
                // A page that failed for a reason other than the end of the list keeps
                // the list open: the next scroll tries again.
                toast(message)
            }
        }
        // The grid on screen decides what "more" means: a section pages itself, the
        // home list pages the site's front pages.
        val section = activeSection
        if (section != null) {
            Repository.loadMoreSection(section, done)
        } else {
            Repository.loadMoreFeed(done)
        }
    }

    /**
     * Pages a list that cannot be scrolled.
     *
     * A category with eight albums on a tall screen has no scroll gesture and therefore no
     * way to reach page two: the "bottom of the list" is already on screen. Asking for the
     * next page right away is what makes paging work *everywhere*, not only on lists long
     * enough to reach their own end.
     */
    private fun maybeLoadMore() {
        if (loadingMore || loadingFeed || listEnded || showingBookmarks) return
        if (Repository.source != Repository.Source.HOME && Repository.source != Repository.Source.SECTION) return
        if (adapter.itemCount == 0) return
        if (!::feedView.isInitialized) return
        feedView.post {
            if (adapter.itemCount == 0 || listEnded || loadingMore || loadingFeed) return@post
            if (!feedView.canScrollVertically(1) && !feedView.canScrollVertically(-1)) loadMore()
        }
    }

    private fun buildNav() {
        val links = Repository.nav.filterKeys { key ->
            val lower = key.lowercase()
            lower != "home" && lower != "hotpic"
        }
        navRow.removeAllViews()
        navScroll.visibility = View.VISIBLE
        val browseChip = TextView(this)
        browseChip.text = "Browse"
        browseChip.setBackgroundResource(R.drawable.bg_chip)
        val browseParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(34)
        )
        browseParams.marginEnd = dp(8)
        browseChip.layoutParams = browseParams
        browseChip.setTextColor(getColor(R.color.hp_text))
        browseChip.setTextSize(12f)
        browseChip.gravity = android.view.Gravity.CENTER
        browseChip.setPadding(dp(14), 0, dp(14), 0)
        browseChip.setOnClickListener { showCategories() }
        navRow.addView(browseChip)

        // The favourites view gets its own one-tap update: re-read every bookmarked album
        // and bring the offline copies in step with it.
        if (showingBookmarks) {
            val syncChip = TextView(this)
            syncChip.text = "Sync all"
            syncChip.setBackgroundResource(R.drawable.bg_chip)
            syncChip.layoutParams = browseParams
            syncChip.setTextColor(getColor(R.color.hp_accent))
            syncChip.setTextSize(12f)
            syncChip.gravity = android.view.Gravity.CENTER
            syncChip.setPadding(dp(14), 0, dp(14), 0)
            syncChip.setOnClickListener { syncFavourites() }
            navRow.addView(syncChip)

            val exportChip = TextView(this)
            exportChip.text = "Export"
            exportChip.setBackgroundResource(R.drawable.bg_chip)
            exportChip.layoutParams = browseParams
            exportChip.setTextColor(getColor(R.color.hp_text))
            exportChip.setTextSize(12f)
            exportChip.gravity = android.view.Gravity.CENTER
            exportChip.setPadding(dp(14), 0, dp(14), 0)
            exportChip.setOnClickListener { exportFavourites() }
            navRow.addView(exportChip)
        }

        // Tags are half of how this site is organised, and the home page only prints a few
        // of them: this opens every tag the app has seen, including the ones learned from
        // album pages.
        val tagsChip = TextView(this)
        tagsChip.text = "Tags"
        tagsChip.setBackgroundResource(R.drawable.bg_chip)
        tagsChip.layoutParams = browseParams
        tagsChip.setTextColor(getColor(R.color.hp_text))
        tagsChip.setTextSize(12f)
        tagsChip.gravity = android.view.Gravity.CENTER
        tagsChip.setPadding(dp(14), 0, dp(14), 0)
        tagsChip.setOnClickListener { showTags() }
        navRow.addView(tagsChip)

        val shown = HashSet(links.values)
        for ((label, url) in CATEGORIES) {
            if (!shown.add(url)) continue
            if (Repository.isDeadSection(url)) continue
            navRow.addView(chip(label, url))
        }
        for ((label, url) in links) {
            if (Repository.isDeadSection(url)) continue
            val text = label.replaceFirstChar { it.uppercase() }
            navRow.addView(chip(text, url))
        }
        // A section the site exposed as a tag gets its own chip too.
        for (tag in Repository.tags().take(3)) {
            val known = navRow.childCount
            var duplicate = false
            for (index in 0 until known) {
                val existing = navRow.getChildAt(index) as? TextView
                if (existing != null && existing.tag == tag.url) duplicate = true
            }
            if (duplicate) continue
            val view = chip(tag.label, tag.url)
            view.tag = tag.url
            navRow.addView(view)
        }
        updateFeedTitle()
    }

    /** The category shortcuts that are always worth having, whatever the site ships. */
    private val CATEGORIES = listOf(
        "Videos" to "https://hotpic.cc/videos/",
        "Gallery" to "https://hotpic.cc/t/gallery",
        "Pictures" to "https://hotpic.cc/t/images",
        "Photos" to "https://hotpic.cc/t/photos",
        "Picks" to "https://hotpic.cc/t/hotpic"
    )

    private fun chip(label: String, url: String): TextView {
        val view = TextView(this)
        view.text = label
        view.setBackgroundResource(if (url == activeSection) R.drawable.bg_pill_primary else R.drawable.bg_chip)
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(34)
        )
        params.marginEnd = dp(8)
        view.layoutParams = params
        view.setTextColor(getColor(if (url == activeSection) R.color.hp_white else R.color.hp_text))
        view.setTextSize(12f)
        view.gravity = android.view.Gravity.CENTER
        view.setPadding(dp(14), 0, dp(14), 0)
        view.tag = url
        view.setOnClickListener { openNav(label, url) }
        return view
    }

    /**
     * One tap: re-read every favourite and update what is kept offline for it.
     *
     * The work is done off the main thread ([FavouriteSync]); this only shows where it has
     * got to and what it changed. The dialog can be dismissed while the sync continues.
     */
    private fun syncFavourites() {
        val cards = Bookmarks.all()
        if (cards.isEmpty()) {
            toast("No bookmarks yet — tap the star on an album first")
            return
        }
        if (FavouriteSync.isRunning()) {
            toast("A sync is already running")
            return
        }
        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val status = TextView(this).apply {
            text = "Reading bookmarks…"
            setTextColor(getColor(R.color.hp_text))
            setTextSize(14f)
            setPadding(dp(20), dp(10), dp(20), dp(4))
        }
        val counts = TextView(this).apply {
            text = "0 of ${cards.size} albums"
            setTextColor(getColor(R.color.hp_text_dim))
            setTextSize(12f)
            setPadding(dp(20), 0, dp(20), dp(4))
        }
        val filesLine = TextView(this).apply {
            text = "0 files checked"
            setTextColor(getColor(R.color.hp_text_dim))
            setTextSize(12f)
            setPadding(dp(20), 0, dp(20), dp(14))
        }
        // A determinate bar: the albums are known up front, so the run has a real length.
        val bar = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            progress = 0
            isIndeterminate = false
            progressTintList = android.content.res.ColorStateList.valueOf(getColor(R.color.hp_accent))
            progressBackgroundTintList =
                android.content.res.ColorStateList.valueOf(getColor(R.color.hp_surface_high))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(6)
            )
            setPadding(dp(20), dp(6), dp(20), 0)
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(bar)
            addView(status)
            addView(counts)
            addView(filesLine)
        }
        val dialog = AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Syncing favourites")
            .setView(box)
            .setNegativeButton("Hide", null)
            .setCancelable(true)
            .create()
        dialog.show()

        val started = FavouriteSync.start(
            this,
            onProgress = { step ->
                if (isFinishing || isDestroyed) return@start
                val percent = if (step.albums > 0) (step.album * 100 / step.albums) else 0
                bar.progress = percent.coerceIn(0, 100)
                counts.text = "${step.album} of ${step.albums} albums"
                filesLine.text = buildString {
                    append(step.filesChecked).append(" files checked")
                    if (step.badFiles > 0) {
                        append(" · ").append(step.badFiles).append(" missing or damaged")
                    }
                }
                status.text = when {
                    step.album >= step.albums -> "Finishing…"
                    step.checking -> "Checking files: ${step.title}"
                    else -> "Reading: ${step.title}"
                }
            },
            onDone = { result ->
                try {
                    dialog.dismiss()
                } catch (ignored: Throwable) {
                    // Already gone.
                }
                if (isFinishing || isDestroyed) return@start
                val summary = StringBuilder()
                summary.append(result.albums).append(" favourite")
                    .append(if (result.albums == 1) "" else "s").append(" checked")
                if (result.changed > 0) summary.append("\n").append(result.changed)
                    .append(" changed")
                if (result.files > 0) {
                    summary.append("\n").append(result.files).append(" file")
                        .append(if (result.files == 1) "" else "s").append(" checked")
                }
                if (result.badFiles > 0) {
                    summary.append("\n").append(result.badFiles).append(" file")
                        .append(if (result.badFiles == 1) "" else "s").append(" to fetch again")
                    val parts = ArrayList<String>(2)
                    if (result.missingFiles > 0) parts.add("${result.missingFiles} not on the phone")
                    if (result.damagedFiles > 0) parts.add("${result.damagedFiles} unusable")
                    if (parts.isNotEmpty()) summary.append(" (").append(parts.joinToString(", ")).append(")")
                }
                if (result.queued > 0) summary.append("\n").append(result.queued)
                    .append(" offline cop").append(if (result.queued == 1) "y" else "ies")
                    .append(" updating")
                if (result.badFiles > 0 && result.queued == 0) {
                    summary.append("\n\nOffline favourites are off, so nothing is being ")
                        .append("downloaded. Turn them on in Settings to keep these albums.")
                }
                if (result.failed.isNotEmpty()) {
                    summary.append("\n").append(result.failed.size).append(" could not be read:")
                    for (name in result.failed.take(4)) summary.append("\n· ").append(name)
                }
                AlertDialog.Builder(this, R.style.HotPicDialog)
                    .setTitle("Favourites synced")
                    .setMessage(summary.toString())
                    .setPositiveButton(R.string.close, null)
                    .show()
                // The grid on screen may be the bookmarks themselves: redraw them.
                if (showingBookmarks) showBookmarks()
            }
        )
        if (!started) {
            try {
                dialog.dismiss()
            } catch (ignored: Throwable) {
                // Already gone.
            }
        }
    }

    /** Sync, export and import, behind one row instead of three. */
    private fun showFavouriteActions() {
        val count = Bookmarks.all().size
        val options = arrayOf(
            "Sync all${if (count > 0) " ($count album${if (count == 1) "" else "s"})" else ""}",
            "Export…",
            "Import from a file…"
        )
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Favourites")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> syncFavourites()
                    1 -> exportFavourites()
                    2 -> importFavourites()
                }
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    /**
     * Everything a list of favourites is good for, in one dialog.
     *
     * Copying and sharing need no permission at all; the file is written into the app's
     * cache and handed over through the FileProvider the clips already use, so this works
     * the same on Android 8 and Android 15.
     */
    private fun exportFavourites() {
        val cards = Bookmarks.all()
        if (cards.isEmpty()) {
            toast("No bookmarks yet — tap the star on an album first")
            return
        }
        val options = arrayOf(
            "Copy the ${cards.size} links",
            "Share as text",
            "Save as a .json file",
            "Save as a .txt list",
            "Import from a file…"
        )
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Favourites")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        val clipboard = getSystemService(android.content.ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(
                            android.content.ClipData.newPlainText("HotPic favourites", Favourites.links(cards))
                        )
                        toast("${cards.size} links copied")
                    }
                    1 -> shareFavourites(Favourites.text(cards), "text/plain", "favourites.txt")
                    2 -> {
                        val file = Favourites.writeJson(this, cards)
                        if (file == null) toast("Could not write the file") else {
                            shareFavouritesFile(file, "application/json")
                        }
                    }
                    3 -> {
                        val file = Favourites.writeLinks(this, cards)
                        if (file == null) toast("Could not write the file") else {
                            shareFavouritesFile(file, "text/plain")
                        }
                    }
                    4 -> importFavourites()
                }
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun shareFavourites(body: String, type: String, name: String) {
        try {
            val send = Intent(Intent.ACTION_SEND)
                .setType(type)
                .putExtra(Intent.EXTRA_SUBJECT, "HotPic Browser favourites")
                .putExtra(Intent.EXTRA_TEXT, body)
            startActivity(Intent.createChooser(send, "Share favourites ($name)"))
        } catch (error: Throwable) {
            toast("No app could take the list")
        }
    }

    private fun shareFavouritesFile(file: java.io.File, type: String) {
        try {
            val uri = Provided.uri(this, file)
            val send = Intent(Intent.ACTION_SEND)
                .setType(type)
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(Intent.createChooser(send, "Save or send ${file.name}"))
        } catch (error: Throwable) {
            toast("Could not hand the file over")
        }
    }

    private fun importFavourites() {
        try {
            val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            startActivityForResult(pick, REQUEST_IMPORT)
        } catch (error: Throwable) {
            toast("No file picker on this phone")
        }
    }

    private fun readImportedFavourites(uri: android.net.Uri) {
        val worker = java.util.concurrent.Executors.newSingleThreadExecutor()
        worker.execute {
            val text = try {
                contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            } catch (error: Throwable) {
                null
            }
            val cards = try {
                Favourites.parse(text.orEmpty())
            } catch (error: Throwable) {
                emptyList()
            }
            runOnUiThread {
                worker.shutdown()
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (cards.isEmpty()) {
                    toast("No album links found in that file")
                    return@runOnUiThread
                }
                val added = Bookmarks.addAll(cards)
                showBookmarks()
                toast(
                    if (added > 0) "Added $added favourite${if (added == 1) "" else "s"}"
                    else "Those albums are already saved"
                )
            }
        }
    }

    /** Every tag the app knows, newest pages included, as one list. */
    private fun showTags() {
        val tags = Repository.tags()
        if (tags.isEmpty()) {
            toast("No tags seen yet — open an album first")
            return
        }
        val labels = tags.map { it.label }.toTypedArray()
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Tags")
            .setItems(labels) { _, which ->
                val tag = tags.getOrNull(which) ?: return@setItems
                openNav(tag.label, tag.url)
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    /** A short fade the first time a grid has something to show. */
    private fun fadeFeedIn() {
        if (!::feedView.isInitialized) return
        feedView.animate().cancel()
        feedView.alpha = 0.2f
        feedView.animate().alpha(1f).setDuration(220L).start()
    }

    /** Names the section above the grid instead of leaving the feed anonymous. */
    private fun updateFeedTitle() {
        val title = Repository.feedTitle
        feedTitleView.text = title
        feedTitleView.visibility = if (title.isBlank()) View.GONE else View.VISIBLE
    }

    private fun openNav(label: String, url: String) {
        showingBookmarks = false
        // The old grid stays where it is, dimmed, while the new one is read. Blanking it
        // first was the flash everyone sees when switching tabs.
        if (adapter.itemCount > 0) {
            feedView.animate().cancel()
            feedView.animate().alpha(0.45f).setDuration(120L).start()
        } else {
            showStatus("Loading $label…", retry = false)
        }
        Repository.loadSection(url) { ok, message, used ->
            feedView.animate().cancel()
            feedView.animate().alpha(1f).setDuration(160L).start()
            adapter.submit(Repository.feed)
            listEnded = false
            if (ok) {
                activeSection = used ?: url
                hideStatus()
                updateBlockChip()
                buildNav()
                feedView.scrollToPosition(0)
                maybeLoadMore()
            } else {
                buildNav()
                showStatus(
                    message ?: "Nothing there.",
                    retry = true
                )
            }
        }
    }

    private fun openAlbum(index: Int) {
        val card = Repository.feed.getOrNull(index)
        // A search can answer with one picture instead of an album: open the file.
        if (card != null && Trust.isItemUrl(card.url)) {
            openSingleItem(card)
            return
        }
        AlbumBus.feed = Repository.feed.toList()
        AlbumBus.feedIndex = index.coerceIn(0, (AlbumBus.feed.size - 1).coerceAtLeast(0))
        Repository.prefetchAround(AlbumBus.feedIndex)
        startActivity(Intent(this, AlbumPagerActivity::class.java))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    /**
     * Opens a card that points at one picture or video rather than an album.
     *
     * The item page holds the real file, so it is read once and the file is shown in the
     * app's own viewer; if that fails, the site's own page opens instead of a dead end.
     */
    private fun openSingleItem(card: AlbumCard) {
        showStatus("Opening ${card.title}…", retry = false)
        Thread {
            val resolved = try {
                ItemResolver.resolve(card.url, card.url)
            } catch (error: Throwable) {
                null
            }
            runOnUiThread {
                hideStatus()
                if (resolved == null) {
                    startActivity(
                        Intent(this, BrowserActivity::class.java)
                            .putExtra(BrowserActivity.EXTRA_URL, card.url)
                    )
                    return@runOnUiThread
                }
                AlbumBus.readerItems = listOf(
                    MediaItem(
                        url = resolved.url,
                        kind = resolved.kind,
                        poster = resolved.poster,
                        page = card.url,
                        title = card.title
                    )
                )
                AlbumBus.readerIndex = 0
                AlbumBus.readerTitle = card.title
                AlbumBus.readerPageUrl = card.url
                startActivity(Intent(this, ReaderActivity::class.java))
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }.start()
    }

    // ------------------------------------------------------------------ chrome

    private fun updateBlockChip() {
        val blocked = Repository.blockedCount
        if (blocked <= 0) {
            blockChip.visibility = View.GONE
        } else {
            blockChip.visibility = View.VISIBLE
            blockChip.text = getString(R.string.blocked_count, blocked)
        }
    }

    private fun showStatus(message: String, retry: Boolean) {
        statusSpinner.visibility = if (retry) View.GONE else View.VISIBLE
        statusText.text = message
        btnRetry.visibility = if (retry) View.VISIBLE else View.GONE
        if (status.visibility != View.VISIBLE) {
            status.animate().cancel()
            status.visibility = View.VISIBLE
            status.alpha = 0f
            status.animate().alpha(1f).setDuration(150L).start()
        }
    }

    private fun hideStatus() {
        if (status.visibility != View.VISIBLE) return
        status.animate().cancel()
        status.animate().alpha(0f).setDuration(130L).withEndAction {
            if (status.alpha < 0.05f) status.visibility = View.GONE
        }.start()
    }

    private class MenuRow(
        val icon: Int,
        val label: String,
        val note: String,
        val action: () -> Unit
    )

    /**
     * The menu is deliberately short: anything that already has a button of its own
     * (search, bookmarks, downloads, refresh) is not repeated here.
     */
    private fun showMenu() {
        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val rows = arrayListOf(
            MenuRow(R.drawable.ic_folder, "Categories", "Every category the site publishes") { showCategories() },
            MenuRow(R.drawable.ic_globe, "Site", "Read a page without the ads") {
                startActivity(Intent(this, BrowserActivity::class.java))
            },
            MenuRow(R.drawable.ic_account, "Sign in to the site", "Opens the site's own login") { signIn() },
            MenuRow(
                R.drawable.ic_lock,
                "App lock",
                if (Settings.appLock) "On — asks when you come back" else "Off"
            ) { toggleAppLock() },
            MenuRow(
                R.drawable.ic_star,
                "Favourites",
                "${Bookmarks.all().size} saved — sync, export or import"
            ) { showFavouriteActions() },
            MenuRow(R.drawable.ic_gear, "Settings", "Storage, cache, updates") {
                SettingsActivity.open(this)
            },
            MenuRow(R.drawable.ic_info, "About HotPic Browser", "Version ${Updater.currentVersion()}") { showAbout() }
        )

        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }
        val dialog = AlertDialog.Builder(this, R.style.HotPicDialog).setView(list).create()

        for (row in rows) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(dp(20), dp(12), dp(20), dp(12))
                isClickable = true
                isFocusable = true
            }
            val attrs = intArrayOf(android.R.attr.selectableItemBackground)
            val typed = obtainStyledAttributes(attrs)
            line.setBackgroundResource(typed.getResourceId(0, 0))
            typed.recycle()

            line.addView(ImageView(this).apply {
                setImageResource(row.icon)
                setColorFilter(getColor(R.color.hp_text_dim))
                layoutParams = LinearLayout.LayoutParams(dp(22), dp(22)).apply {
                    marginEnd = dp(18)
                }
            })
            line.addView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(TextView(this@HomeActivity).apply {
                    text = row.label
                    setTextColor(getColor(R.color.hp_text))
                    textSize = 15f
                })
                addView(TextView(this@HomeActivity).apply {
                    text = row.note
                    setTextColor(getColor(R.color.hp_text_faint))
                    textSize = 11f
                })
            })
            line.setOnClickListener {
                dialog.dismiss()
                row.action()
            }
            list.addView(line)
        }
        dialog.show()
    }

    /**
     * An opaque layer over the whole screen while the app is locked.
     *
     * `FLAG_SECURE` keeps the content out of the task switcher; this keeps it out of the
     * user's sight while the system prompt is asking, which is what "the background should
     * be hidden" means on a phone that is being handed around.
     */
    private var lockCover: View? = null

    private fun showLockCover() {
        if (lockCover != null) return
        val cover = View(this)
        cover.setBackgroundColor(0xFF000000.toInt())
        cover.isClickable = true
        cover.setOnClickListener { }
        try {
            addContentView(
                cover,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
            lockCover = cover
        } catch (error: Throwable) {
            CrashGuard.note("lock-cover-failed")
        }
    }

    private fun hideLockCover() {
        val cover = lockCover ?: return
        lockCover = null
        try {
            (cover.parent as? ViewGroup)?.removeView(cover)
        } catch (error: Throwable) {
            CrashGuard.note("lock-cover-failed")
        }
    }

    /** The app lock, asked once per return to the app. */
    private fun askForUnlock() {
        if (lockAsking) return
        if (!AppLock.shouldPrompt()) return
        lockAsking = true
        showLockCover()
        if (!AppLock.canUse(this)) {
            // The sensor is gone (or was never enrolled). The phone's own PIN still works,
            // so the app asks for that rather than locking its owner out for good.
            val keyguard = getSystemService(android.app.KeyguardManager::class.java)
            val confirm = try {
                keyguard?.createConfirmDeviceCredentialIntent(
                    "HotPic Browser is locked",
                    "Enter your phone's PIN, pattern or password"
                )
            } catch (error: Throwable) {
                null
            }
            if (confirm == null) {
                toast("No screen lock is set on this phone — the app lock cannot be used")
                Settings.appLock = false
                lockAsking = false
                hideLockCover()
                return
            }
            startActivityForResult(confirm, REQUEST_UNLOCK)
            return
        }
        AppLock.request(
            this,
            onUnlocked = {
                lockAsking = false
                hideLockCover()
                consumePendingTargets()
            },
            onDismissed = {
                lockAsking = false
                // No unlock, no app: going back must not leave the grid on screen.
                showLockCover()
                finishAffinity()
            }
        )
    }

    /** Turns the fingerprint / face lock on or off, and says why it cannot work. */
    private fun toggleAppLock() {
        if (!Settings.appLock && !AppLock.canUse(this)) {
            toast(AppLock.echo(this))
            return
        }
        val on = !Settings.appLock
        Settings.appLock = on
        if (on) {
            AppLock.markUnlocked()
            toast("App lock on — it will ask when you come back")
        } else {
            toast("App lock off")
        }
    }

    /** The albums saved with the star, drawn in the same grid as everything else. */
    /** True while the grid is showing the bookmarks rather than the site's feed. */
    private var showingBookmarks = false

    private fun showBookmarks() {
        val cards = Bookmarks.all()
        if (cards.isEmpty()) {
            toast("No bookmarks yet. Open an album and tap the star.")
            return
        }
        Repository.showCards(cards, "Bookmarks")
        adapter.submit(Repository.feed)
        activeSection = null
        showingBookmarks = true
        buildNav()
        hideStatus()
        toast("${cards.size} bookmarked album${if (cards.size == 1) "" else "s"}")
    }

    private fun showShield() {
        val snapshot = AdBlocker.snapshot()
        val top = AdBlocker.topHosts(8)
        val text = StringBuilder()
        text.append("Pop-ups stopped: ${AdBlocker.popupCount.get()}\n")
        text.append("Requests blocked: ${AdBlocker.blockCount.get()}\n")
        text.append("Hosts on the list: ${snapshot.size}\n")
        if (top.isNotEmpty()) {
            text.append("\nBusiest hosts:\n")
            for ((host, count) in top) text.append("• $host — $count\n")
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.shield_title)
            .setMessage(text.toString().trim())
            .setPositiveButton(R.string.close, null)
            .setNeutralButton("Reset") { _, _ ->
                AdBlocker.resetStats()
                updateBlockChip()
            }
            .show()
    }

    private fun prefs() = getSharedPreferences("hotpic", MODE_PRIVATE)

    private fun recentSearches(): List<String> {
        val raw = prefs().getString(KEY_SEARCHES, null) ?: return emptyList()
        return raw.split("\n").filter { it.isNotBlank() }.take(6)
    }

    private fun rememberSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        val all = ArrayList(recentSearches())
        all.remove(trimmed)
        all.add(0, trimmed)
        prefs().edit().putString(KEY_SEARCHES, all.take(6).joinToString("\n")).apply()
    }

    /** Opens the site's own search, learned from what it does with the query. */
    private fun searchOnSite(query: String) {
        startActivity(
            Intent(this, BrowserActivity::class.java)
                .putExtra(BrowserActivity.EXTRA_SEARCH, query)
        )
    }

    /** The search screen: focused field, keyboard up, history underneath. */
    private fun openSearch() {
        startActivityForResult(Intent(this, SearchActivity::class.java), REQUEST_SEARCH)
    }

    /** Recents first, then a fresh query. */
    private fun showSearch() {
        val recents = recentSearches()
        if (recents.isEmpty()) {
            askForQuery()
            return
        }
        val options = (recents + "New search…").toTypedArray()
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Search")
            .setItems(options) { _, which ->
                if (which < recents.size) runSearch(recents[which]) else askForQuery()
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun askForQuery() {
        val input = android.widget.EditText(this)
        input.hint = "Search albums"
        input.setSingleLine(true)
        val pad = (16 * resources.displayMetrics.density).toInt()
        input.setPadding(pad, pad, pad, pad)
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Search")
            .setView(input)
            .setPositiveButton("Go") { _, _ -> runSearch(input.text.toString()) }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun runSearch(query: String) {
        showingBookmarks = false
        rememberSearch(query)
        showStatus("Searching for \"$query\"…", retry = false)
        Repository.search(query) { ok, message ->
            adapter.submit(Repository.feed)
            listEnded = false
            activeSection = null
            buildNav()
            if (ok) {
                hideStatus()
                btnRetry.text = getString(R.string.retry)
                btnRetry.setOnClickListener { loadFeed(refresh = true) }
            } else {
                showStatus(message ?: "Nothing found.", retry = true)
                if ((message ?: "").startsWith("Nothing found")) {
                    // The last word goes to the site itself: its own search page is
                    // opened, and the address it lands on is remembered for next time.
                    btnRetry.text = "Search on the site"
                    btnRetry.setOnClickListener { searchOnSite(query) }
                } else if ((message ?: "").contains("sign in", ignoreCase = true)) {
                    // Searching often needs an account; offer the way in right here.
                    btnRetry.text = "Sign in"
                    btnRetry.setOnClickListener { signIn() }
                } else {
                    btnRetry.text = getString(R.string.retry)
                    btnRetry.setOnClickListener { runSearch(query) }
                }
            }
        }
    }

    /** Opens the native Browse screen: every section the site exposes. */
    private fun showCategories() {
        startActivityForResult(Intent(this, BrowseActivity::class.java), REQUEST_BROWSE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_IMPORT) {
            val uri = data?.data
            if (resultCode == RESULT_OK && uri != null) readImportedFavourites(uri)
            return
        }
        if (requestCode == REQUEST_UNLOCK) {
            if (resultCode == RESULT_OK) {
                AppLock.markUnlocked()
                lockAsking = false
                hideLockCover()
                consumePendingTargets()
            } else {
                lockAsking = false
                showLockCover()
                finishAffinity()
            }
            return
        }
        if (requestCode == REQUEST_SEARCH) {
            if (resultCode != RESULT_OK) return
            val query = data?.getStringExtra(SearchActivity.EXTRA_QUERY)
            if (!query.isNullOrBlank()) {
                if (data?.getBooleanExtra(SearchActivity.EXTRA_SITE, false) == true) {
                    searchOnSite(query)
                } else {
                    runSearch(query)
                }
                return
            }
            val url = data?.getStringExtra(SearchActivity.EXTRA_URL)
            if (!url.isNullOrBlank()) {
                openNav(url.substringAfter("hotpic.cc").trim('/').ifBlank { "Results" }, url)
            }
            return
        }
        if (requestCode == REQUEST_LOGIN) {
            // A session usually changes what the site shows, so start from the top.
            activeSection = null
            adapter.submit(emptyList())
            loadFeed(refresh = true)
            toast("Session stored — reloading")
            return
        }
        if (requestCode != REQUEST_BROWSE) return
        if (resultCode != RESULT_OK) return
        val url = data?.getStringExtra(BrowseActivity.EXTRA_URL) ?: return
        openNav(url.substringAfter("hotpic.cc").trim('/').ifBlank { "Browse" }, url)
    }

    /**
     * The site's own login page, opened inside the app.
     *
     * Android keeps every browser's cookie store to itself, so a login made in Chrome
     * can never be read here. Signing in through the app's own WebView gives the engine
     * exactly the same session, and the cookies persist for the app.
     */
    private fun signIn() {
        val login = Repository.nav.entries.firstOrNull { (key, _) ->
            val lower = key.lowercase().replace(" ", "")
            lower == "login" || lower == "signin" || lower == "account" || lower == "profile"
        }?.value
        startActivityForResult(
            Intent(this, LoginActivity::class.java).putExtra(LoginActivity.EXTRA_URL, login),
            REQUEST_LOGIN
        )
    }

    // ------------------------------------------------------------------ updates

    private fun autoCheckUpdates() {
        if (!Updater.shouldAutoCheck(this)) return
        Updater.check(this) { release, _ ->
            runOnUiThread {
                if (release == null || isFinishing || isDestroyed) return@runOnUiThread
                if (Updater.skipped(this) == release.tag) return@runOnUiThread
                showUpdateDialog(release)
            }
        }
    }

    private fun checkUpdates() {
        toast("Checking for updates…")
        Updater.check(this) { release, problem ->
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (release != null) {
                    showUpdateDialog(release)
                } else if (problem != null) {
                    AlertDialog.Builder(this, R.style.HotPicDialog)
                        .setTitle("Can't check for updates")
                        .setMessage(problem)
                        .setPositiveButton("Update settings") { _, _ -> SettingsActivity.open(this) }
                        .setNegativeButton(R.string.close, null)
                        .show()
                } else {
                    toast("You're on the newest build (${Updater.currentVersion()})")
                }
            }
        }
    }

    private fun showUpdateDialog(release: Updater.Release) {
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Update ${release.version} available")
            .setMessage(
                "This build: ${Updater.currentVersion()}\n\n" +
                    release.notes.ifBlank { "A newer build is published on GitHub." }
            )
            .setPositiveButton("Download & install") { _, _ -> startUpdate(release) }
            .setNeutralButton("Later", null)
            .setNegativeButton("Skip this version") { _, _ -> Updater.skip(this, release.tag) }
            .show()
    }

    private fun startUpdate(release: Updater.Release) {
        if (!Updater.canInstall(this)) {
            pendingRelease = release
            toast("Allow installs from HotPic, then come back")
            Updater.askForInstallPermission(this)
            return
        }
        val label = TextView(this)
        label.setTextColor(getColor(R.color.hp_text))
        label.textSize = 13f
        label.text = "Downloading…"
        val pad = dp(20)
        label.setPadding(pad, dp(10), pad, 0)
        val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        bar.max = 100
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.addView(
            bar,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(6))
        )
        box.addView(label)
        val dialog = AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Updating to ${release.version}")
            .setView(box)
            .setCancelable(false)
            .setNegativeButton(R.string.cancel, null)
            .create()
        dialog.show()
        updateDialog = dialog

        Updater.download(
            context = this,
            release = release,
            progress = { written, total ->
                runOnUiThread {
                    if (isFinishing) return@runOnUiThread
                    label.text = Updater.sizeLabel(written, total)
                    if (total > 0) bar.progress = (written * 100 / total).toInt().coerceIn(0, 100)
                }
            },
            done = { file ->
                runOnUiThread {
                    if (!isFinishing) {
                        try {
                            dialog.dismiss()
                        } catch (ignored: Throwable) {
                            // Already gone.
                        }
                        Updater.install(this, file)
                    }
                }
            },
            fail = { message ->
                runOnUiThread {
                    if (isFinishing) return@runOnUiThread
                    try {
                        dialog.dismiss()
                    } catch (ignored: Throwable) {
                        // Already gone.
                    }
                    toast("Update failed: $message")
                }
            }
        )
    }

    private fun showDiagnostics() {
        val webView = try {
            val info = androidx.webkit.WebViewCompat.getCurrentWebViewPackage(this)
            if (info == null) "not installed" else "${info.packageName} ${info.versionName}"
        } catch (error: Throwable) {
            "unknown"
        }
        val text = buildString {
            append("HotPic ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n")
            append("Android ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})\n")
            append("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}\n")
            append("WebView: $webView\n")
            append("Engine ready: ${Repository.isReady}\n")
            append("Engine error: ${Repository.initError ?: "none"}\n")
            append("Previous run stopped at: ${CrashGuard.previousStage ?: "finished cleanly"}\n")
            append("Last crash: ${if (CrashGuard.lastReport(this@HomeActivity) != null) "saved" else "none"} (Copy copies the report)\n")
            append("Feed albums: ${Repository.feed.size}\n")
            append("Blocked requests: ${AdBlocker.blockCount.get()}\n")
            append("Blocked pop-ups: ${AdBlocker.popupCount.get()}\n")
            append("Downloads running: ${DownloadStore.activeCount()}\n")
            append("Picture cache: ${Settings.formatBytes(DiskCache.sizeBytes())} of ${Settings.imageCacheMb} MB\n")
            append("Video cache: ${Settings.formatBytes(MediaCache.sizeBytes())} of ${Settings.videoCacheMb} MB\n")
            append("Software video decoding: ${Settings.softwareVideo}\n")
            append("\n== cdn ==\n")
            Trust.refreshCdnHost()
            val liveCdn = Trust.liveCdnHost() ?: "not resolved yet (probing)"
            append("live cdn host: $liveCdn\n")
            append("\n== dns ==\n")
            append(HostResolver.summary())
            append("\n== images ==\n")
            append(ImageLog.summary())
            append("\n== search ==\n")
            append(Repository.lastSearchReport)
            append("\n")
            append("\n== speed ==\n")
            append(Perf.summary())
            append("\n== video ==\n")
            append(VideoLog.summary())
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.diagnostics)
            .setMessage(text.trim())
            .setPositiveButton(R.string.close, null)
            .setNegativeButton("Pager probe") { _, _ -> runPagerProbe() }
            .setNeutralButton("Copy") { _, _ -> copyToClipboard(text) }
            .show()
    }

    /**
     * Asks the live page how it pages.
     *
     * Prints the HTTP view of the feed and then the page's own forward controls, so a
     * report can settle "next page" without another guess.
     */
    private fun runPagerProbe() {
        val url = Repository.feedUrl.ifBlank { Trust.HOME_URL }
        toast("Probing paging…")
        PagerProbe.report(url, Repository.engineHandle) { report ->
            runOnUiThread {
                AlertDialog.Builder(this, R.style.HotPicDialog)
                    .setTitle("Pager probe")
                    .setMessage(report.trim())
                    .setPositiveButton(R.string.close, null)
                    .setNeutralButton("Copy") { _, _ -> copyToClipboard(report) }
                    .show()
            }
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(android.content.Context.CLIPBOARD_SERVICE)
            as android.content.ClipboardManager
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("HotPic", text))
        toast("Copied")
    }

    private fun showAbout() {
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.about_title)
            .setMessage(
                "HotPic ${BuildConfig.VERSION_NAME}\n\n" +
                    "Native browser for hotpic.cc. Albums, pictures and videos are read by a " +
                    "hidden engine and shown in the app's own screens — there is no web view " +
                    "to poke at.\n\nDownloads run three files at a time into " +
                    "Download/HotPic/<album>/."
            )
            .setPositiveButton(R.string.close, null)
            .setNeutralButton("Diagnostics") { _, _ -> showDiagnostics() }
            .show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    override fun onBackPressed() {
        finish()
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    companion object {
        /** A list address another screen wants this grid to open (a tag, usually). */
        const val EXTRA_SECTION = "section_url"
    }
}

private const val REQUEST_BROWSE = 41
private const val REQUEST_LOGIN = 42
private const val REQUEST_SEARCH = 43
private const val REQUEST_UNLOCK = 44
private const val REQUEST_IMPORT = 45
private const val KEY_SEARCHES = "recent_searches"
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/HostResolver.kt`

```kotlin
package cc.hotpic.browser

import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.UnknownHostException
import java.util.Collections
import java.util.Random
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * Resolves hostnames through four different answers, in increasing order of effort.
 *
 * The phone report is specific: `hotpic.cc` resolves (172.67.164.31) and pages load, while
 * `cdn2.kiwi99.space` and `cdn3.kiwi99.space` answer nothing — and DNS-over-HTTPS answered
 * nothing either, thirty times over. Two explanations remain, and they need different
 * fixes: the resolver on that connection is lying (an ISP-side block, common for this kind
 * of host), or the names no longer exist anywhere.
 *
 * So one answer is not enough evidence. Each method is tried on its own and recorded:
 *
 *  1. the system resolver (fast, and the only one a healthy network ever needs);
 *  2. plain DNS to Google, Cloudflare and Quad9 by address — a blocked *resolver* usually
 *     still leaves port 53 to the outside open, and this is what an ISP-level NXDOMAIN
 *     forgery fails against;
 *  3. DNS-over-TLS to the same addresses (port 853), for networks that filter port 53;
 *  4. DNS-over-HTTPS (Cloudflare, then Google, then both by address).
 *
 * [diagnose] runs all four for one host and prints exactly what each said, so a report from
 * a phone can settle which of the two explanations is true instead of assuming one.
 */
object HostResolver : Dns {

    private const val TTL_MS = 10L * 60L * 1000L
    private const val NEGATIVE_TTL_MS = 60L * 1000L
    private const val UDP_TIMEOUT_MS = 1200
    private const val TLS_TIMEOUT_MS = 2000

    private class Entry(val addresses: List<InetAddress>, val expires: Long, val source: String)

    private val cache = Collections.synchronizedMap(HashMap<String, Entry>())

    /** Recent lookups, so Diagnostics can show what the network did. */
    private val recent = Collections.synchronizedList(ArrayList<String>())

    private val publicResolvers = listOf("8.8.8.8", "1.1.1.1", "9.9.9.9")

    private val random = Random()

    var fallbacks: Int = 0
        private set
    var answered: Int = 0
        private set

    /** Deliberately a plain client: resolving the resolver through itself would loop. */
    private val bootstrap: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .callTimeout(6, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val endpoints = listOf(
        "https://cloudflare-dns.com/dns-query?type=A&name=",
        "https://dns.google/resolve?type=A&name=",
        "https://1.1.1.1/dns-query?type=A&name=",
        "https://8.8.8.8/resolve?type=A&name="
    )

    override fun toString(): String = "HotPic resolver"

    override fun lookup(hostname: String): List<InetAddress> {
        val now = System.currentTimeMillis()
        cache[hostname]?.let { entry ->
            if (entry.expires > now) return entry.addresses
            cache.remove(hostname)
        }

        literal(hostname)?.let { return listOf(it) }

        val system = try {
            Dns.SYSTEM.lookup(hostname)
        } catch (error: Throwable) {
            emptyList()
        }
        if (system.isNotEmpty()) {
            remember(hostname, system, now + TTL_MS, "system")
            return system
        }

        fallbacks++
        for (server in publicResolvers) {
            val found = try {
                udpQuery(hostname, server)
            } catch (error: Throwable) {
                emptyList()
            }
            if (found.isNotEmpty()) {
                answered++
                remember(hostname, found, now + TTL_MS, "udp:$server")
                return found
            }
        }

        for (server in publicResolvers) {
            val found = try {
                tlsQuery(hostname, server)
            } catch (error: Throwable) {
                emptyList()
            }
            if (found.isNotEmpty()) {
                answered++
                remember(hostname, found, now + TTL_MS, "dot:$server")
                return found
            }
        }

        val overHttps = resolveOverHttps(hostname)
        if (overHttps.isNotEmpty()) {
            answered++
            remember(hostname, overHttps, now + TTL_MS, "doh")
            return overHttps
        }

        remember(hostname, emptyList(), now + NEGATIVE_TTL_MS, "failed")
        throw UnknownHostException(
            "No answer for \"$hostname\" from the system resolver, 8.8.8.8, 1.1.1.1, 9.9.9.9 " +
                "or DNS-over-HTTPS"
        )
    }

    /**
     * What the last lookup of this host found: "system", "udp:8.8.8.8", "doh", "failed",
     * or null when it was never asked. Used to explain a failure in words a person can act
     * on instead of an exception name.
     */
    fun state(host: String?): String? {
        if (host.isNullOrBlank()) return null
        val entry = cache[host.lowercase()] ?: cache[host] ?: return null
        return entry.source
    }

    /**
     * System resolver only, for callers that must not wait on the fallbacks.
     *
     * Cached, including the failures: this is what [Trust.refreshCdnHost] walks when it
     * looks for a live CDN name, and six uncached lookups per call on a network whose DNS
     * is being tampered with is how a "quick check" turned into a stall.
     */
    fun systemOnly(hostname: String): List<InetAddress> {
        val now = System.currentTimeMillis()
        cache[hostname]?.let { entry -> if (entry.expires > now) return entry.addresses }
        val addresses = try {
            Dns.SYSTEM.lookup(hostname)
        } catch (error: Throwable) {
            emptyList()
        }
        if (addresses.isEmpty()) {
            remember(hostname, emptyList(), now + NEGATIVE_TTL_MS, "failed")
        } else {
            remember(hostname, addresses, now + TTL_MS, "system")
        }
        return addresses
    }

    /** Every method, one host, printed. Used by the media probe. */
    fun diagnose(hostname: String): String {
        val text = StringBuilder()
        text.append("dns ").append(hostname).append('\n')
        text.append("  system: ").append(describe {
            Dns.SYSTEM.lookup(hostname).joinToString(", ") { it.hostAddress.orEmpty() }
        }).append('\n')
        for (server in publicResolvers) {
            text.append("  udp ").append(server).append(": ").append(describe {
                udpQuery(hostname, server).joinToString(", ") { it.hostAddress.orEmpty() }
            }).append('\n')
        }
        for (server in publicResolvers) {
            text.append("  tls ").append(server).append(": ").append(describe {
                tlsQuery(hostname, server).joinToString(", ") { it.hostAddress.orEmpty() }
            }).append('\n')
        }
        for (endpoint in endpoints) {
            val label = endpoint.substringAfter("//").substringBefore('/')
            text.append("  https ").append(label).append(": ").append(describe {
                val found = httpsQuery(hostname, endpoint)
                if (found.isEmpty()) "no answer" else found.joinToString(", ") { it.hostAddress.orEmpty() }
            }).append('\n')
        }
        return text.toString()
    }

    /**
     * Tries the obvious neighbours of a host that resolves nowhere.
     *
     * When `cdn3.kiwi99.space` has no A record anywhere, the useful next question is
     * whether the zone itself still exists and the CDN simply moved — so the apex and the
     * usual names are asked, cheaply (system resolver, then one UDP query to 8.8.8.8).
     */
    fun siblings(hostname: String): String {
        val labels = hostname.lowercase().trim('.').split('.')
        if (labels.size < 2) return "no zone to walk\n"
        val zone = labels.takeLast(2).joinToString(".")
        val candidates = LinkedHashSet<String>()
        candidates.add(zone)
        for (name in listOf("cdn1", "cdn2", "cdn3", "cdn4", "cdn5", "cdn6", "img", "static", "files", "media", "dl")) {
            candidates.add("$name.$zone")
        }
        val text = StringBuilder()
        for (candidate in candidates) {
            if (candidate == hostname.lowercase()) continue
            val answer = try {
                val quick = Dns.SYSTEM.lookup(candidate)
                if (quick.isNotEmpty()) quick.joinToString(", ") { it.hostAddress.orEmpty() }
                else {
                    val slow = udpQuery(candidate, "8.8.8.8")
                    if (slow.isEmpty()) null else slow.joinToString(", ") { it.hostAddress.orEmpty() }
                }
            } catch (error: Throwable) {
                null
            }
            text.append("  ").append(candidate).append(": ")
                .append(if (answer == null) "no answer" else answer).append('\n')
        }
        return text.toString()
    }

    private fun describe(block: () -> String): String {
        return try {
            val value = block()
            if (value.isBlank()) "no answer" else value
        } catch (error: Throwable) {
            "FAILED (${error.javaClass.simpleName})"
        }
    }

    private fun literal(hostname: String): InetAddress? {
        val looksLikeIp = hostname.contains(':') ||
            hostname.matches(Regex("^\\d{1,3}(\\.\\d{1,3}){3}$"))
        if (!looksLikeIp) return null
        return try {
            InetAddress.getByName(hostname)
        } catch (error: Throwable) {
            null
        }
    }

    // ------------------------------------------------------------------ wire format

    private fun query(hostname: String): ByteArray {
        val out = ByteArrayOutputStream(64)
        val id = random.nextInt(65536)
        out.write(id shr 8)
        out.write(id and 0xff)
        out.write(0x01) // recursion desired
        out.write(0x00)
        out.write(0x00); out.write(0x01) // one question
        out.write(0x00); out.write(0x00)
        out.write(0x00); out.write(0x00)
        out.write(0x00); out.write(0x00)
        for (label in hostname.trim('.').split('.')) {
            val bytes = label.toByteArray(Charsets.US_ASCII)
            if (bytes.isEmpty() || bytes.size > 63) continue
            out.write(bytes.size)
            out.write(bytes)
        }
        out.write(0x00)
        out.write(0x00); out.write(0x01) // A
        out.write(0x00); out.write(0x01) // IN
        return out.toByteArray()
    }

    /**
     * Reads the A records out of a DNS answer.
     *
     * Only what is needed: questions skipped, answers walked, compression pointers allowed,
     * IPv4 addresses collected. CNAME chains are left alone because a recursive resolver
     * normally returns the addresses alongside the alias.
     */
    private fun parseAnswers(packet: ByteArray): List<InetAddress> {
        if (packet.size < 12) return emptyList()
        val questions = ((packet[4].toInt() and 0xff) shl 8) or (packet[5].toInt() and 0xff)
        val answers = ((packet[6].toInt() and 0xff) shl 8) or (packet[7].toInt() and 0xff)
        var pos = 12
        repeat(questions) {
            pos = skipName(packet, pos) + 4
            if (pos < 0 || pos > packet.size) return emptyList()
        }
        val found = ArrayList<InetAddress>(2)
        repeat(answers) {
            if (pos + 2 > packet.size) return found
            pos = if ((packet[pos].toInt() and 0xC0) == 0xC0) pos + 2 else skipName(packet, pos)
            if (pos + 10 > packet.size) return found
            val type = ((packet[pos].toInt() and 0xff) shl 8) or (packet[pos + 1].toInt() and 0xff)
            val length = ((packet[pos + 8].toInt() and 0xff) shl 8) or (packet[pos + 9].toInt() and 0xff)
            val start = pos + 10
            if (start + length > packet.size) return found
            if (type == 1 && length == 4) {
                val address = byteArrayOf(packet[start], packet[start + 1], packet[start + 2], packet[start + 3])
                try {
                    found.add(InetAddress.getByAddress(address))
                } catch (error: Throwable) {
                    // A bad answer is not an answer.
                }
            }
            pos = start + length
        }
        return found
    }

    private fun skipName(packet: ByteArray, start: Int): Int {
        var pos = start
        while (pos < packet.size) {
            val length = packet[pos].toInt() and 0xff
            if (length == 0) return pos + 1
            if ((length and 0xC0) == 0xC0) return pos + 2
            pos += length + 1
        }
        return packet.size
    }

    // ------------------------------------------------------------------ transports

    private fun udpQuery(hostname: String, server: String): List<InetAddress> {
        DatagramSocket().use { socket ->
            socket.soTimeout = UDP_TIMEOUT_MS
            val payload = query(hostname)
            socket.send(DatagramPacket(payload, payload.size, InetAddress.getByName(server), 53))
            val buffer = ByteArray(2048)
            val packet = DatagramPacket(buffer, buffer.size)
            socket.receive(packet)
            return parseAnswers(buffer.copyOf(packet.length))
        }
    }

    private fun tlsQuery(hostname: String, server: String): List<InetAddress> {
        val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
        val socket = factory.createSocket() as SSLSocket
        try {
            socket.connect(InetSocketAddress(server, 853), TLS_TIMEOUT_MS)
            socket.soTimeout = TLS_TIMEOUT_MS
            socket.startHandshake()
            val payload = query(hostname)
            val stream = socket.outputStream
            stream.write((payload.size shr 8) and 0xff)
            stream.write(payload.size and 0xff)
            stream.write(payload)
            stream.flush()
            val input = DataInputStream(socket.inputStream)
            val length = input.readUnsignedShort()
            val answer = ByteArray(length)
            input.readFully(answer)
            return parseAnswers(answer)
        } finally {
            try {
                socket.close()
            } catch (error: Throwable) {
                // Already closed.
            }
        }
    }

    private fun resolveOverHttps(hostname: String): List<InetAddress> {
        for (endpoint in endpoints) {
            try {
                val found = httpsQuery(hostname, endpoint)
                if (found.isNotEmpty()) return found
            } catch (error: Throwable) {
                // Try the next endpoint.
            }
        }
        return emptyList()
    }

    private fun httpsQuery(hostname: String, endpoint: String): List<InetAddress> {
        val request = Request.Builder()
            .url(endpoint + java.net.URLEncoder.encode(hostname, "UTF-8"))
            .header("Accept", "application/dns-json")
            .header("User-Agent", "HotPicBrowser/${BuildConfig.VERSION_NAME}")
            .build()
        bootstrap.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) return emptyList()
            val answers = JSONObject(body).optJSONArray("Answer") ?: return emptyList()
            val found = ArrayList<InetAddress>(2)
            for (index in 0 until answers.length()) {
                val answer = answers.optJSONObject(index) ?: continue
                if (answer.optInt("type") != 1) continue
                val text = answer.optString("data")
                if (text.isBlank()) continue
                try {
                    found.add(InetAddress.getByName(text))
                } catch (error: Throwable) {
                    // Skip a malformed record.
                }
            }
            return found
        }
    }

    private fun remember(host: String, addresses: List<InetAddress>, expires: Long, source: String) {
        cache[host] = Entry(addresses, expires, source)
        if (recent.size >= 20) recent.removeAt(0)
        val shape = if (addresses.isEmpty()) "no answer" else addresses.first().hostAddress
        recent.add("$host -> $shape ($source)")
    }

    /** For Diagnostics: what resolution has been doing. */
    fun summary(): String {
        val lines = StringBuilder()
        lines.append("fallbacks used: ").append(fallbacks)
            .append(", answered: ").append(answered).append('\n')
        val entries = synchronized(recent) { recent.toList() }
        if (entries.isEmpty()) {
            lines.append("no lookups recorded\n")
        } else {
            for (line in entries.takeLast(10)) lines.append("  ").append(line).append('\n')
        }
        return lines.toString()
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/HotPicApp.kt`

```kotlin
package cc.hotpic.browser

import android.app.Activity
import android.app.Application
import android.app.Application.ActivityLifecycleCallbacks
import android.webkit.WebSettings

class HotPicApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // First thing in the process: catch a crash and keep it on disk.
        CrashGuard.install(this)
        CrashGuard.note("app-start")
        try {
            instance = this
            DownloadStore.attach(this)
        } catch (error: Throwable) {
            CrashGuard.report(this, error)
        }
        // Sleeping the phone locks the app even if a system dialog kept a screen started.
        try {
            val filter = android.content.IntentFilter(android.content.Intent.ACTION_SCREEN_OFF)
            androidx.core.content.ContextCompat.registerReceiver(
                this,
                object : android.content.BroadcastReceiver() {
                    override fun onReceive(context: android.content.Context?, intent: android.content.Intent?) {
                        AppLock.noteScreenOff()
                    }
                },
                filter,
                androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } catch (error: Throwable) {
            CrashGuard.note("lock-screen-receiver-failed")
        }
        // The lock cares about the whole app, not one screen: it is armed when the last
        // of these screens goes away and asked for when one comes back.
        try {
            registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
                override fun onActivityStarted(activity: android.app.Activity) {
                    AppLock.noteVisible()
                    // Every window is private while the lock is on, and any screen other
                    // than home is replaced by home when an unlock is owed.
                    AppLock.secure(activity)
                    AppLock.enforce(activity)
                }

                override fun onActivityStopped(activity: android.app.Activity) {
                    AppLock.noteHidden()
                }

                override fun onActivityCreated(activity: android.app.Activity, state: android.os.Bundle?) = Unit
                override fun onActivityResumed(activity: android.app.Activity) = Unit
                override fun onActivityPaused(activity: android.app.Activity) = Unit
                override fun onActivitySaveInstanceState(activity: android.app.Activity, state: android.os.Bundle) = Unit
                override fun onActivityDestroyed(activity: android.app.Activity) = Unit
            })
        } catch (error: Throwable) {
            CrashGuard.note("app-lock-callbacks-failed")
        }
    }

    /** Same UA the WebView uses, so image CDNs treat us like the browser. */
    val userAgent: String by lazy {
        val base = try {
            WebSettings.getDefaultUserAgent(this)
        } catch (error: Throwable) {
            "Mozilla/5.0 (Linux; Android)"
        }
        "$base HotPicBrowser/${BuildConfig.VERSION_NAME}"
    }

    companion object {
        @Volatile
        var instance: HotPicApp? = null

        fun userAgentOf(context: android.content.Context): String {
            instance?.let { return it.userAgent }
            return try {
                WebSettings.getDefaultUserAgent(context)
            } catch (error: Throwable) {
                "Mozilla/5.0 (Linux; Android)"
            }
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Http.kt`

```kotlin
package cc.hotpic.browser

import android.webkit.CookieManager
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Plain HTTP access to HotPic, sharing the hidden WebView's cookie jar.
 *
 * The site sets session cookies while the engine loads pages; without them a direct
 * request can come back as a challenge or a redirect loop. Sharing [CookieManager]
 * means the requests the app makes on its own look like the session that is already
 * signed in.
 */
object Http {

    class Result(
        val code: Int,
        val contentType: String,
        val bytes: Int,
        val body: String,
        /** The address actually served, after any redirects. */
        val finalUrl: String = ""
    ) {
        val isHtml: Boolean get() = contentType.contains("html", ignoreCase = true) || body.contains("<html", true)
    }

    private val cookies = object : CookieJar {
        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            val raw = try {
                CookieManager.getInstance().getCookie(url.toString())
            } catch (error: Throwable) {
                null
            } ?: return emptyList()
            if (raw.isBlank()) return emptyList()
            return raw.split(";").mapNotNull { part ->
                val trimmed = part.trim()
                if (trimmed.isEmpty() || !trimmed.contains('=')) null else Cookie.parse(url, trimmed)
            }
        }

        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            try {
                val manager = CookieManager.getInstance()
                for (cookie in cookies) manager.setCookie(url.toString(), cookie.toString())
            } catch (error: Throwable) {
                // Losing a cookie only costs a retry.
            }
        }
    }

    /**
     * One dispatcher for the whole app.
     *
     * The default ceiling is 5 requests per host, which is why a grid of thumbnails
     * arrived in queues of five. Phones open many connections to the same CDN quite
     * happily, and the site's own pages use several sub-domains, so both numbers are
     * raised here; the connection pool is what keeps them cheap to reuse.
     */
    private fun tuned(): OkHttpClient.Builder = OkHttpClient.Builder()
        .cookieJar(cookies)
        // The ISP on the phone this was reported from cannot resolve the media CDN at
        // all, while the site itself resolves fine. Every client here therefore falls
        // back to DNS-over-HTTPS when the system resolver has no answer.
        .dns(HostResolver)
        .dispatcher(
            okhttp3.Dispatcher(Executors.newCachedThreadPool()).apply {
                maxRequests = 48
                maxRequestsPerHost = 16
            }
        )
        .connectionPool(okhttp3.ConnectionPool(24, 5, TimeUnit.MINUTES))
        .followRedirects(true)
        .followSslRedirects(true)

    val client: OkHttpClient by lazy {
        tuned()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Thumbnails: short timeouts. A host the device cannot reach must fail in
     * seconds, not hold a slot for half a minute.
     */
    val imageClient: OkHttpClient by lazy {
        client.newBuilder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    fun imageRequest(url: String, referer: String?): Request {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", SiteEngine.USER_AGENT)
            .header("Accept", "image/avif,image/webp,image/*,*/*;q=0.8")
            .header("Accept-Language", "en-US,en;q=0.9")
        // Some CDNs refuse a foreign Referer; leaving it out is a second, different
        // request rather than a repeat of the same one.
        if (!referer.isNullOrBlank()) builder.header("Referer", referer)
        return builder.build()
    }

    val downloadClient: OkHttpClient by lazy {
        tuned()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    /** GET a page as text. Returns null on a transport or HTTP failure. */
    fun get(url: String, referer: String, accept: String = HTML): Result? {
        if (!Trust.isSiteUrl(url) && !Trust.isMediaUrl(url)) return null
        val request = Request.Builder()
            .url(url)
            .header("Referer", referer)
            .header("User-Agent", SiteEngine.USER_AGENT)
            .header("Accept", accept)
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        // One page, one retry: a dropped connection or a stall on a mobile network is
        // common enough that giving up on the first miss is what makes pages "sometimes
        // not load". A real 4xx is not retried — that answer will not change.
        for (attempt in 0..1) {
            try {
                client.newCall(request).execute().use { response ->
                    val body = response.body ?: return null
                    val bytes = body.bytes()
                    if (response.code >= 500 && attempt == 0) {
                        // Server hiccup: worth one more try.
                    } else {
                        return Result(
                            code = response.code,
                            contentType = response.header("Content-Type").orEmpty(),
                            bytes = bytes.size,
                            body = String(bytes, Charsets.UTF_8),
                            finalUrl = response.request.url.toString()
                        )
                    }
                }
            } catch (error: Throwable) {
                if (attempt == 1) return null
            }
            try {
                Thread.sleep(240)
            } catch (ignored: InterruptedException) {
                Thread.currentThread().interrupt()
                return null
            }
        }
        return null
    }

    fun cookiesFor(url: String): String {
        return try {
            CookieManager.getInstance().getCookie(url).orEmpty()
        } catch (error: Throwable) {
            ""
        }
    }

    const val HTML = "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8"
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/ItemResolver.kt`

```kotlin
package cc.hotpic.browser

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.util.Collections
import java.util.Locale

/**
 * Reads one HotPic item page (`/i/<id>` or `/v/<id>`) and returns the real file.
 *
 * Which node holds the file differs per page type and per site version, so every known
 * source is tried in order of trust, and whatever was found is reported in [ResolveLog]
 * so a page that yields nothing can be diagnosed from the device.
 */
object ItemResolver {

    fun resolve(itemUrl: String, referer: String): MediaItem? {
        if (!Trust.isSiteUrl(itemUrl)) return null
        return try {
            resolveUnsafe(itemUrl, referer)
        } catch (error: Throwable) {
            ResolveLog.note(itemUrl, "crash: ${error.javaClass.simpleName}")
            null
        }
    }

    private fun resolveUnsafe(itemUrl: String, referer: String): MediaItem? {
        val result = Http.get(itemUrl, referer)
        if (result == null) {
            ResolveLog.note(itemUrl, "no answer")
            return null
        }
        if (result.code !in 200..299) {
            ResolveLog.note(itemUrl, "HTTP ${result.code}")
            return null
        }
        if (!result.body.contains("<html", ignoreCase = true)) {
            ResolveLog.note(itemUrl, "not html (${result.contentType})")
            return null
        }
        val document = try {
            Jsoup.parse(result.body, itemUrl)
        } catch (error: Throwable) {
            ResolveLog.note(itemUrl, "parse failed")
            return null
        }
        val isVideoRoute = VIDEO_ROUTE.containsMatchIn(itemUrl)
        val candidates = ArrayList<Candidate>(10)

        val itemId = itemUrl.trimEnd('/').substringAfterLast('/')

        // 1. The site's own download button: the canonical file.
        val button = document.selectFirst("#download-button[data-media], [data-media][data-extension], .download-button[data-media]")
        if (button != null) {
            val raw = button.attr("data-media")
            val extension = button.attr("data-extension").removePrefix(".").lowercase(Locale.US)
            val url = if (extension.isNotEmpty() && !HAS_EXTENSION.containsMatchIn(raw)) "$raw.$extension" else raw
            candidates.add(Candidate(url, 130))
        }
        document.selectFirst("a[download][href]")?.let { candidates.add(Candidate(it.attr("href"), 120)) }

        // 2. The primary media element. Lazy loaders keep the real path in data-* first.
        val mainNodes = document.select("#main-image, .image-outer img, .show-image img, #media img, main img")
        for (node in mainNodes) {
            for (attribute in LAZY_ATTRIBUTES) {
                val value = node.attr(attribute).trim()
                if (value.isNotEmpty()) candidates.add(Candidate(value, 125))
            }
        }

        // 3. Video players, preferring the one that belongs to this item id.
        for (video in document.select("video")) {
            val jid = video.attr("data-jid")
            val own = jid.isEmpty() || itemUrl.contains(jid)
            val score = if (own) 128 else 90
            if (jid.isNotEmpty() && !own) continue
            candidates.add(Candidate(video.attr("src"), score))
            for (source in video.select("source[src]")) candidates.add(Candidate(source.attr("src"), score - 2))
            video.attr("data-src").takeIf { it.isNotBlank() }?.let { candidates.add(Candidate(it, score - 3)) }
        }

        // 4. Player configuration. Video pages keep the file in a data-* attribute or in
        // inline JS rather than in a <video> tag, so scan both.
        for (node in document.select("[data-media],[data-file],[data-video],[data-mp4],[data-hls],[data-source]")) {
            for (attribute in DATA_ATTRIBUTES) {
                val value = node.attr(attribute).trim()
                if (value.isNotEmpty() && MEDIA_EXTENSION.containsMatchIn(value)) {
                    candidates.add(Candidate(value, 112))
                }
            }
        }
        for (script in document.select("script:not([src])")) {
            val code = script.data()
            if (code.isBlank() || code.length > 400_000) continue
            val owned = code.contains(itemId, ignoreCase = true)
            for (match in MEDIA_URL.findAll(code)) {
                candidates.add(Candidate(match.groupValues[1], if (owned) 108 else 92))
            }
        }

        // 5. Structured data and the share metadata.
        for (script in document.select("script[type=application/ld+json]")) {
            for (match in CONTENT_URL.findAll(script.data())) {
                candidates.add(Candidate(match.groupValues[1], 100))
            }
        }
        document.selectFirst("meta[property=og:video], meta[property=og:video:url]")
            ?.let { candidates.add(Candidate(it.attr("content"), 80)) }
        document.selectFirst("meta[property=og:image], meta[name=twitter:image]")
            ?.let { candidates.add(Candidate(it.attr("content"), 70)) }

        // The route is not a reliable kind: this site serves videos under /i/ too.
        val pageHasVideo = isVideoRoute ||
            document.selectFirst("video, [data-jid], .video-player, #player, .player") != null
        val file = pick(candidates, pageHasVideo)
        if (file == null) {
            ResolveLog.note(itemUrl, "no file (${candidates.size} candidates, ${document.title().take(40)})")
            return null
        }
        val poster = if (file.kind == KIND_VIDEO) posterOf(document) else null
        ResolveLog.note(itemUrl, "ok ${file.kind} ${file.url.takeLast(48)}")
        return file.copy(poster = poster)
    }

    /** A still for the player tile: the player's poster, else the page's share image. */
    private fun posterOf(document: Document): String? {
        val poster = document.selectFirst("video[poster]")?.attr("poster")
        val raw = poster?.takeIf { it.isNotBlank() }
            ?: document.selectFirst("meta[property=og:image], meta[name=twitter:image]")?.attr("content")
            ?: document.selectFirst("img[itemprop=thumbnailUrl]")?.attr("src")
            ?: return null
        return canonicalMediaUrl(raw)
    }

    /**
     * @param wantVideo true for pages with a player. Videos never fall back to an
     * image: `og:image` on those pages is the poster, not a downloadable file.
     */
    private fun pick(candidates: List<Candidate>, wantVideo: Boolean): MediaItem? {
        val ordered = candidates.filter { it.raw.isNotBlank() }.sortedByDescending { it.score }
        var best: MediaItem? = null
        var bestScore = -1
        for (candidate in ordered) {
            val canonical = canonicalMediaUrl(candidate.raw) ?: continue
            if (!Trust.isMediaUrl(canonical)) continue
            if (JUNK_PATH.containsMatchIn(canonical)) continue
            if (THUMB_PATH.containsMatchIn(canonical)) continue
            val kind = detectMediaKind(canonical) ?: continue
            val isVideo = kind == KIND_VIDEO
            if (wantVideo != isVideo) continue
            if (candidate.score <= bestScore) continue
            best = MediaItem(url = canonical, kind = kind)
            bestScore = candidate.score
            if (candidate.score >= 125) break
        }
        return best
    }

    private class Candidate(val raw: String, val score: Int)

    private val LAZY_ATTRIBUTES = listOf(
        "src", "data-src", "data-original", "data-full", "data-large", "data-image", "data-url"
    )
    private val DATA_ATTRIBUTES = listOf(
        "data-media", "data-file", "data-video", "data-mp4", "data-hls", "data-source"
    )
    private val VIDEO_ROUTE = Regex("""^https?://[^/]+/v(?:ideo)?/""", RegexOption.IGNORE_CASE)
    private val MEDIA_EXTENSION = Regex("""\.(?:mp4|m3u8|webm|mov)(?:[?#]|$)""", RegexOption.IGNORE_CASE)
    /** Absolute or protocol-relative media URL quoted inside an inline script. */
    private val MEDIA_URL = Regex(
        """((?:https?:)?//[^"'\s<>]+?\.(?:mp4|m3u8|webm|mov)(?:\?[^"'\s<>]*)?)""",
        RegexOption.IGNORE_CASE
    )
    private val HAS_EXTENSION = Regex("""\.[a-z0-9]{2,5}(?:[?#]|$)""", RegexOption.IGNORE_CASE)
    private val THUMB_PATH = Regex("""/thumb(?:nail)?s?/""", RegexOption.IGNORE_CASE)
    private val JUNK_PATH = Regex(
        """/(?:static|assets|theme|themes|logo|logos|icon|icons|avatar|avatars|emoji|smilies|banner|sponsor|ads?)/""",
        RegexOption.IGNORE_CASE
    )
    private val CONTENT_URL = Regex(
        "\"(?:contentUrl|contentURL)\"\\s*:\\s*\"([^\"]+)\"",
        RegexOption.IGNORE_CASE
    )
}

/** The last few item pages the app read, for the album probe. */
object ResolveLog {

    private const val MAX = 16
    private val entries = Collections.synchronizedList(ArrayList<String>())

    fun note(pageUrl: String, outcome: String) {
        val id = pageUrl.substringAfterLast('/')
        if (entries.size >= MAX) entries.removeAt(0)
        entries.add("$id → $outcome")
    }

    fun summary(): String {
        val recent = synchronized(entries) { entries.toList() }
        if (recent.isEmpty()) return "no item pages read yet\n"
        val text = StringBuilder()
        for (line in recent) text.append("  ").append(line).append('\n')
        return text.toString()
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/LoginActivity.kt`

```kotlin
package cc.hotpic.browser

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView

/**
 * The site's own sign-in page, shown in a real WebView.
 *
 * Why here and not in the phone's browser: Android gives every app its own cookie
 * store, so a session created in Chrome can never be read by this app. A login made in
 * this WebView lands in the same [CookieManager] the hidden engine uses, which means the
 * engine is signed in from that moment on — no tokens, no copying cookies by hand.
 *
 * Navigation is deliberately unrestricted (https only) because a site may hand login to
 * a third-party provider; the ad filter still runs, so a pop-up cannot open a window
 * over the form.
 */
class LoginActivity : Activity() {

    private lateinit var web: WebView
    private lateinit var progress: ProgressBar
    private lateinit var title: TextView
    private var startAt: String = ""
    private var recovered = false

    private fun looksMissing(pageTitle: String, url: String?): Boolean {
        val text = pageTitle.lowercase()
        val missing = text.contains("404") || text.contains("not found") || text.contains("oops")
        // Only recover once, and never loop back to a page we already fell back to.
        return missing && url != null && url != Trust.HOME_URL
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("login-screen")
        setContentView(R.layout.activity_login)
        web = findViewById(R.id.loginWeb)
        progress = findViewById(R.id.loginProgress)
        title = findViewById(R.id.loginTitle)

        findViewById<ImageView>(R.id.btnClose).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnDone).setOnClickListener {
            flushCookies()
            setResult(RESULT_OK)
            finish()
        }
        title.text = "Sign in"

        val settings = web.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadsImagesAutomatically = true
        settings.userAgentString = SiteEngine.USER_AGENT
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.setSupportMultipleWindows(false)
        settings.mediaPlaybackRequiresUserGesture = true
        settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)

        web.webChromeClient = object : android.webkit.WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress >= 100) View.GONE else View.VISIBLE
            }
        }

        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val uri = request?.url ?: return null
                if (AdBlocker.isBlocked(uri)) {
                    AdBlocker.recordBlock(uri.host)
                    return WebResourceResponse("text/plain", "utf-8", "".byteInputStream())
                }
                return null
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                CookieManager.getInstance().flush()
                val pageTitle = view?.title.orEmpty()
                title.text = pageTitle.take(28).ifBlank { "Sign in" }
                progress.visibility = View.GONE
                // A guessed login route may not exist on this site; land on the home
                // page instead of leaving the user on a 404.
                if (!recovered && looksMissing(pageTitle, url)) {
                    recovered = true
                    view?.loadUrl(Trust.HOME_URL)
                }
            }
        }

        val requested = intent?.getStringExtra(EXTRA_URL).orEmpty()
        startAt = if (Trust.isSiteUrl(requested)) requested else LOGIN_URL
        web.loadUrl(startAt)
    }

    private fun flushCookies() {
        try {
            CookieManager.getInstance().flush()
        } catch (error: Throwable) {
            CrashGuard.note("cookie-flush-failed")
        }
    }

    override fun onPause() {
        flushCookies()
        super.onPause()
    }

    override fun onDestroy() {
        flushCookies()
        try {
            web.destroy()
        } catch (error: Throwable) {
            // Nothing left to do.
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_URL = "login_url"

        /** The site's login route, with its home page as the fallback landing spot. */
        private val LOGIN_URL = Trust.HOME_URL.trimEnd('/') + "/login"
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Media.kt`

```kotlin
package cc.hotpic.browser

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

const val KIND_IMAGE = "image"
const val KIND_VIDEO = "video"

private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "avif", "bmp", "heic")
private val VIDEO_EXTENSIONS = setOf("mp4", "webm", "mov", "m4v", "mkv", "ts")
private val STREAM_EXTENSIONS = setOf("m3u8", "mpd")

/**
 * The URL the app should actually request.
 *
 * HotPic lists `https://hotpic.cc/uploads/...` but that path is not served from the
 * site host: the same file lives on the media CDN (`cdn3.kiwi99.space`). The site's own
 * downloader script rewrites exactly this way, and keeps the original only as a fallback.
 */
fun canonicalMediaUrl(raw: String?): String? {
    val value = raw?.trim().orEmpty().replace("&amp;", "&").replace("\\/", "/")
    if (value.isEmpty()) return null
    val withScheme = when {
        value.startsWith("//") -> "https:$value"
        value.startsWith("http://") -> "https://" + value.removePrefix("http://")
        value.startsWith("https://") -> value
        else -> return null
    }
    // A cached album may still hold a CDN address the site has retired; the live one
    // serves the same /uploads/ tree, so the name is swapped on the way in.
    return Trust.cdnVariant(withScheme) ?: Trust.repairCdn(withScheme) ?: withScheme
}

/** One picture or video inside an album. */
data class MediaItem(
    val url: String,
    val kind: String = KIND_IMAGE,
    val poster: String? = null,
    val page: String? = null,
    val title: String? = null,
    /** True while [url] is only the grid thumbnail; the item page still has to be read. */
    val provisional: Boolean = false
) {
    val isVideo: Boolean get() = kind == KIND_VIDEO

    fun extension(): String {
        val path = Trust.parse(url)?.path ?: ""
        val raw = path.substringAfterLast('.', "").lowercase(Locale.US)
        if (raw.isNotEmpty()) {
            if (raw == "jpeg") return "jpg"
            if (IMAGE_EXTENSIONS.contains(raw) || VIDEO_EXTENSIONS.contains(raw) || STREAM_EXTENSIONS.contains(raw)) {
                return raw
            }
        }
        return if (isVideo) "mp4" else "jpg"
    }

    fun mimeType(): String {
        return when (extension()) {
            "jpg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "gif" -> "image/gif"
            "avif" -> "image/avif"
            "bmp" -> "image/bmp"
            "heic" -> "image/heic"
            "mp4" -> "video/mp4"
            "m4v" -> "video/mp4"
            "webm" -> "video/webm"
            "mov" -> "video/quicktime"
            "mkv" -> "video/x-matroska"
            "ts" -> "video/mp2t"
            "m3u8" -> "application/vnd.apple.mpegurl"
            "mpd" -> "application/dash+xml"
            else -> if (isVideo) "video/mp4" else "image/jpeg"
        }
    }

    fun isStreamManifest(): Boolean = STREAM_EXTENSIONS.contains(extension())

    fun thumbUrl(): String? {
        val candidate = poster
        if (!candidate.isNullOrBlank() && Trust.isMediaUrl(candidate)) return candidate
        if (!isVideo && Trust.isMediaUrl(url)) return url
        return null
    }

    /** 001_name.jpg style name so the album keeps its original order in a ZIP. */
    fun suggestedName(position: Int): String {
        val source = title?.takeIf { it.isNotBlank() } ?: rawName()
        var stem = sanitizeFileName(source)
        val dot = stem.lastIndexOf('.')
        if (dot > 0) stem = stem.substring(0, dot)
        if (stem.isBlank()) stem = if (isVideo) "video" else "photo"
        val numbered = String.format(Locale.US, "%03d_%s", position + 1, stem)
        return (numbered + "." + extension()).take(140)
    }

    private fun rawName(): String {
        val uri = Trust.parse(url) ?: return ""
        val last = uri.lastPathSegment ?: return ""
        return try {
            android.net.Uri.decode(last)
        } catch (error: Exception) {
            last
        }
    }

    fun toJson(): JSONObject {
        val json = JSONObject()
        json.put("url", url)
        json.put("kind", kind)
        if (!poster.isNullOrBlank()) json.put("poster", poster)
        if (!page.isNullOrBlank()) json.put("page", page)
        if (!title.isNullOrBlank()) json.put("title", title)
        if (provisional) json.put("prov", true)
        return json
    }

    companion object {
        fun fromJson(json: JSONObject?): MediaItem? {
            if (json == null) return null
            val url = canonicalMediaUrl(json.optString("url")) ?: return null
            val kind = if (json.optString("kind").equals(KIND_VIDEO, ignoreCase = true)) KIND_VIDEO else KIND_IMAGE
            val poster = json.optString("poster").takeIf { it.isNotBlank() }?.let { canonicalMediaUrl(it) }
            val page = json.optString("page").takeIf { it.isNotBlank() }
            val title = json.optString("title").takeIf { it.isNotBlank() }
            val provisional = json.optBoolean("prov", false)
            return MediaItem(
                url = url,
                kind = kind,
                poster = poster,
                page = page,
                title = title,
                provisional = provisional
            )
        }

        fun listFromJson(array: JSONArray?): List<MediaItem> {
            if (array == null) return emptyList()
            val items = ArrayList<MediaItem>()
            var index = 0
            while (index < array.length() && items.size < 2000) {
                val item = fromJson(array.optJSONObject(index))
                if (item != null) items.add(item)
                index++
            }
            return items
        }
    }
}

/** Who uploaded an album: the name the page shows, and the profile it links to. */
data class Author(val name: String, val url: String) {

    fun toJson(): JSONObject = JSONObject().put("name", name).put("url", url)

    companion object {
        fun fromJson(json: JSONObject?): Author? {
            if (json == null) return null
            val url = json.optString("url").takeIf { it.isNotBlank() } ?: return null
            if (!Trust.isSiteUrl(url)) return null
            val name = json.optString("name").takeIf { it.isNotBlank() } ?: "Uploader"
            return Author(name, url)
        }
    }
}

/** Everything the gallery needs to know about the page it was opened from. */
data class AlbumPayload(
    val title: String,
    val pageUrl: String,
    val items: List<MediaItem>,
    /** Author, tags and counts scraped from the album page; empty when unknown. */
    val details: String = "",
    /** The uploader, when the page says who it was. */
    val author: Author? = null
) {
    fun toJson(): JSONObject {
        val array = JSONArray()
        for (item in items) array.put(item.toJson())
        return JSONObject()
            .put("title", title)
            .put("pageUrl", pageUrl)
            .put("details", details)
            .put("author", author?.toJson())
            .put("items", array)
    }
}

/** One album card on the home feed. */
data class AlbumCard(
    val url: String,
    val title: String,
    val cover: String? = null,
    val count: Int = 0
) {
    fun toJson(): JSONObject {
        return JSONObject()
            .put("url", url)
            .put("title", title)
            .put("cover", cover ?: "")
            .put("count", count)
    }

    companion object {
        fun fromJson(json: JSONObject?): AlbumCard? {
            if (json == null) return null
            val url = json.optString("url")
            if (!Trust.isSiteUrl(url)) return null
            val title = json.optString("title").ifBlank { "Album" }
            val cover = canonicalMediaUrl(json.optString("cover"))
                ?.takeIf { Trust.isMediaUrl(it) }
            return AlbumCard(url = url, title = title, cover = cover, count = json.optInt("count", 0))
        }
    }
}

/**
 * One entry of an album grid: the item page plus the thumbnail shown for it.
 * The real file URL only exists after that item page has been read.
 */
data class AlbumLink(
    val page: String,
    val thumb: String? = null,
    val kind: String = KIND_IMAGE,
    val title: String? = null
) {
    fun toJson(): JSONObject {
        return JSONObject()
            .put("page", page)
            .put("thumb", thumb ?: "")
            .put("kind", kind)
            .put("title", title ?: "")
    }

    companion object {
        fun fromJson(json: JSONObject?): AlbumLink? {
            if (json == null) return null
            val page = json.optString("page").trim()
            if (page.isEmpty()) return null
            val thumb = canonicalMediaUrl(json.optString("thumb"))
            val kind = if (json.optString("kind").equals(KIND_VIDEO, true)) KIND_VIDEO else KIND_IMAGE
            val title = json.optString("title").takeIf { it.isNotBlank() }
            return AlbumLink(page = page, thumb = thumb, kind = kind, title = title)
        }
    }
}

/** Hand-off object between activities; avoids putting megabytes into an Intent. */
object AlbumBus {
    var pending: AlbumPayload? = null
    var last: AlbumPayload? = null
    var feed: List<AlbumCard> = emptyList()
    var feedIndex: Int = 0
    var readerItems: List<MediaItem> = emptyList()
    var readerIndex: Int = 0
    var readerTitle: String = "HotPic album"
    var readerPageUrl: String = Trust.HOME_URL
}

object MediaMerge {

    private val sizeSuffix = Regex("[-_](?:\\d{2,4})x(?:\\d{2,4})(?=\\.[a-z0-9]{2,5}$)", RegexOption.IGNORE_CASE)
    private val thumbMarker = Regex("(?:thumb|thumbnail|small|tiny|preview|lowres|watermark)", RegexOption.IGNORE_CASE)
    private val variantMarker = Regex("[-_](?:thumb|thumbnail|small|tiny|preview|lowres)(?=[-_.])", RegexOption.IGNORE_CASE)

    /**
     * Combines media found in the page (DOM/JSON-LD) with media the WebView
     * actually requested. The first list wins when both describe the same file.
     */
    fun merge(primary: List<MediaItem>, extra: List<MediaItem>): List<MediaItem> {
        val merged = LinkedHashMap<String, Pair<MediaItem, Int>>()
        for (item in primary) add(merged, item)
        for (item in extra) add(merged, item)
        return merged.values.map { it.first }
    }

    private fun add(target: LinkedHashMap<String, Pair<MediaItem, Int>>, item: MediaItem) {
        if (!Trust.isMediaUrl(item.url)) return
        if (item.url.length > 2048) return
        val key = keyOf(item)
        val score = scoreOf(item)
        val existing = target[key]
        if (existing == null || score > existing.second) {
            val poster = item.poster ?: existing?.first?.poster
            val page = item.page ?: existing?.first?.page
            val title = item.title ?: existing?.first?.title
            target[key] = Pair(item.copy(poster = poster, page = page, title = title), maxOf(score, existing?.second ?: score))
        }
    }

    private fun keyOf(item: MediaItem): String {
        val path = Trust.parse(item.url)?.path ?: item.url
        var name = path.substringAfterLast('/', path).lowercase(Locale.US)
        name = sizeSuffix.replace(name, "")
        name = variantMarker.replace(name, "")
        return item.kind + "|" + name
    }

    private fun scoreOf(item: MediaItem): Int {
        var score = 0
        if (!item.page.isNullOrBlank()) score += 4
        if (!item.poster.isNullOrBlank()) score += 2
        val path = Trust.parse(item.url)?.path.orEmpty()
        if (path.startsWith("/uploads/")) score += 3
        if (thumbMarker.containsMatchIn(path)) score -= 5
        if (item.url.startsWith("https://")) score += 1
        return score
    }
}

fun sanitizeFileName(input: String): String {
    val cleaned = input
        .replace(Regex("[\\\\/:*?\"<>|\\r\\n\\t]"), "_")
        .replace(Regex("\\s+"), " ")
        .trim()
        .trimEnd('.')
    return cleaned.take(90)
}

/** Best-effort media kind from the URL extension (images and videos only). */
fun detectMediaKind(url: String): String? {
    if (!Trust.isMediaUrl(url)) return null
    val path = Trust.parse(url)?.path?.lowercase(Locale.US) ?: return null
    val ext = path.substringAfterLast('.', "")
    return when (ext) {
        "jpg", "jpeg", "png", "webp", "gif", "avif", "bmp", "heic" -> KIND_IMAGE
        "mp4", "webm", "mov", "m4v", "mkv", "ts", "m3u8", "mpd" -> KIND_VIDEO
        else -> null
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/MediaCache.kt`

```kotlin
package cc.hotpic.browser

import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

/**
 * The video cache.
 *
 * Every clip played in the reader is written to disk as it streams, so a second
 * watch costs no data and seeking is immediate. Size is set in the settings screen
 * (default 2 GB); the cache stays in the app's cache directory, so the system can
 * still take it back if the phone runs out of space.
 *
 * A [SimpleCache] may only be open once per directory per process, which is why this
 * is an object with a single instance behind a lock.
 */
object MediaCache {

    private const val DIR = "hp-video"
    private const val MAX_MB = 8000

    private var cache: SimpleCache? = null
    private var database: StandaloneDatabaseProvider? = null
    private val lock = Any()

    /**
     * Playback holds the cache open. A settings change must not yank SQLite out from
     * under a running player, so a requested close waits for the last release().
     */
    private var users = 0
    private var closePending = false

    private fun limitBytes(): Long {
        val mb = Settings.videoCacheMb.coerceIn(100, MAX_MB)
        return mb.toLong() * 1024L * 1024L
    }

    private fun open(): SimpleCache? {
        cache?.let { return it }
        synchronized(lock) {
            cache?.let { return it }
            val context = HotPicApp.instance ?: return null
            val dir = File(context.cacheDir, DIR)
            return try {
                dir.mkdirs()
                val provider = StandaloneDatabaseProvider(context)
                database = provider
                SimpleCache(dir, LeastRecentlyUsedCacheEvictor(limitBytes()), provider).also { cache = it }
            } catch (error: Throwable) {
                CrashGuard.note("video-cache-failed")
                null
            }
        }
    }

    /** Wraps the network source so anything read is also kept on disk. */
    fun wrap(upstream: DataSource.Factory): DataSource.Factory {
        val open = open() ?: return upstream
        return try {
            CacheDataSource.Factory()
                .setCache(open)
                .setUpstreamDataSourceFactory(upstream)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
        } catch (error: Throwable) {
            upstream
        }
    }

    fun sizeBytes(): Long {
        val open = open() ?: return 0L
        return try {
            open.cacheSpace
        } catch (error: Throwable) {
            0L
        }
    }

    /** Wipes the cache without closing it, so playback keeps working. */
    fun clear() {
        val open = open() ?: return
        try {
            for (key in open.keys.toList()) {
                try {
                    open.removeResource(key)
                } catch (ignored: Throwable) {
                    // One locked entry is not worth failing the whole clear.
                }
            }
        } catch (error: Throwable) {
            CrashGuard.note("video-cache-clear-failed")
        }
    }

    /** A screen started using the cache (the reader calls this while it is alive). */
    fun beginUse() {
        synchronized(lock) { users++ }
    }

    /** The last user left; a pending close is applied now. */
    fun endUse() {
        val close = synchronized(lock) {
            users = (users - 1).coerceAtLeast(0)
            if (users == 0 && closePending) {
                closePending = false
                true
            } else {
                false
            }
        }
        if (close) release()
    }

    /** Closes the cache; the next playback reopens it with the current size limit. */
    fun release() {
        synchronized(lock) {
            if (users > 0) {
                // Someone is playing: close it when they are done.
                closePending = true
                return
            }
            val open = cache ?: return
            cache = null
            try {
                open.release()
            } catch (error: Throwable) {
                CrashGuard.note("video-cache-release-failed")
            }
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/MediaGridAdapter.kt`

```kotlin
package cc.hotpic.browser

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView

/**
 * Grid of pictures and videos inside one album.
 *
 * Two rules kept the grid from feeling broken:
 *
 * * a cell is only rebound when the picture it should draw has changed — a full
 *   `notifyDataSetChanged` on every merge (which happens every four resolved pages)
 *   cancelled the requests in flight and left the screen flashing;
 * * a cell never keeps the previous item's bitmap: every bind writes the address it is
 *   asking for into the view, so a recycled cell that is handed a different file shows
 *   the placeholder until that file arrives, not the album that was scrolled away from.
 */
class MediaGridAdapter(
    private val grid: GridView,
    private val referer: () -> String,
    private val onClick: (Int) -> Unit,
    private val onLongClick: (Int) -> Unit
) : BaseAdapter() {

    /** Per-file download state, keyed by media URL. */
    var downloads: Map<String, DownloadStore.Entry> = emptyMap()
        set(value) {
            field = value
            // A progress tick every 300 ms must not rebind the grid: that made a running
            // download look like the album was reloading itself. Only the cells whose
            // state changed are touched.
            refreshSaveStates()
        }

    private fun refreshSaveStates() {
        val first = grid.firstVisiblePosition
        for (index in 0 until grid.childCount) {
            val position = first + index
            val item = items.getOrNull(position) ?: continue
            val child = grid.getChildAt(index) ?: continue
            if (child.getTag(R.id.saveBar) != saveStamp(item)) populate(child, position)
        }
    }

    private fun saveStamp(item: MediaItem): String {
        val state = downloads[item.url] ?: return "none"
        return "${state.state}:${state.progress}:${state.total}"
    }

    private var items: List<MediaItem> = emptyList()

    var data: List<MediaItem>
        get() = items
        set(value) {
            items = value
            notifyDataSetChanged()
        }

    /**
     * Takes a new item list and rebinds **only** the cells whose picture changed.
     *
     * Resolution arrives in batches while the user is scrolling; a full rebind there
     * reloaded every visible thumbnail and made the grid look like it was repeating
     * itself. When the number of items changes the grid has to be re-laid out, so that
     * case falls back to a normal refresh.
     */
    fun update(value: List<MediaItem>) {
        if (value.size != items.size) {
            data = value
            return
        }
        items = value
        val first = grid.firstVisiblePosition
        for (index in 0 until grid.childCount) {
            val position = first + index
            if (position !in value.indices) continue
            val child = grid.getChildAt(index) ?: continue
            val drawn = child.getTag(R.id.thumb) as? String
            if (drawn != value[position].pictureKey()) populate(child, position)
        }
    }

    /** True when both lists would draw the same pictures in the same order. */
    fun samePictures(other: List<MediaItem>): Boolean {
        if (other === data) return true
        if (other.size != data.size) return false
        for (index in data.indices) {
            if (other[index].pictureKey() != data[index].pictureKey()) return false
        }
        return true
    }

    override fun getCount(): Int = data.size

    override fun getItem(position: Int): Any = data[position]

    override fun getItemId(position: Int): Long = data[position].url.hashCode().toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView
            ?: LayoutInflater.from(grid.context).inflate(R.layout.item_media, parent, false)
        if (position !in data.indices) return view
        populate(view, position)
        return view
    }

    /** The five views a cell draws into, looked up once per view instead of per bind. */
    private class Cell(
        val thumb: ImageView,
        val play: ImageView,
        val label: TextView,
        val saveBar: ProgressBar,
        val saveLabel: TextView
    )

    /**
     * Finds (or builds) the cell's views and installs the click handlers.
     *
     * This used to happen inside every bind: five `findViewById` calls and two new
     * lambdas per tile. While scrolling a 400-item album that is thousands of allocations
     * and a handful of traversals per frame, for a row whose layout never changes.
     */
    private fun cellOf(view: View): Cell {
        (view.tag as? Cell)?.let { return it }
        val cell = Cell(
            thumb = view.findViewById(R.id.thumb),
            play = view.findViewById(R.id.kindIcon),
            label = view.findViewById(R.id.kindLabel),
            saveBar = view.findViewById(R.id.saveBar),
            saveLabel = view.findViewById(R.id.saveLabel)
        )
        view.tag = cell
        view.setOnClickListener {
            val position = grid.getPositionForView(view)
            if (position != GridView.INVALID_POSITION) onClick(position)
        }
        view.setOnLongClickListener {
            val position = grid.getPositionForView(view)
            if (position != GridView.INVALID_POSITION) onLongClick(position)
            true
        }
        return cell
    }

    private fun populate(view: View, position: Int) {
        val item = data.getOrNull(position) ?: return
        val columns = if (grid.numColumns > 0) grid.numColumns else 3
        val available = grid.width - grid.paddingLeft - grid.paddingRight
        val cellSize = if (available > 0) available / columns else 110
        val params = view.layoutParams
        if (params == null || params.height != cellSize) {
            // Assigning this on every bind asks the grid to lay out again, which
            // re-binds every cell and cancels the image requests in flight.
            view.layoutParams = AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cellSize)
        }

        val cell = cellOf(view)
        val thumb = cell.thumb
        val play = cell.play
        val label = cell.label
        view.setTag(R.id.thumb, item.pictureKey())

        play.visibility = if (item.isVideo) View.VISIBLE else View.GONE
        // The extension of every tile ("JPG", "WEBP") was noise on a grid of pictures —
        // it said nothing the picture itself did not. The corner label is now reserved
        // for the two things worth reading: a save in progress, and a tile that has no
        // address yet.
        label.visibility = View.GONE

        val saveBar = cell.saveBar
        val saveLabel = cell.saveLabel
        view.setTag(R.id.saveBar, saveStamp(item))
        val state = downloads[item.url]
        when {
            state == null -> {
                saveBar.visibility = View.GONE
                saveLabel.visibility = View.GONE
            }
            state.state == DownloadStore.STATE_DONE -> {
                saveBar.visibility = View.GONE
                saveLabel.visibility = View.VISIBLE
                saveLabel.text = "SAVED"
            }
            state.state == DownloadStore.STATE_FAILED -> {
                saveBar.visibility = View.GONE
                saveLabel.visibility = View.VISIBLE
                saveLabel.text = "FAILED"
            }
            else -> {
                saveBar.visibility = View.VISIBLE
                saveBar.progress = state.progress
                saveLabel.visibility = View.VISIBLE
                saveLabel.text = if (state.total > 0) "${state.progress}%" else "…"
            }
        }

        val image = item.thumbUrl()
        val side = if (cellSize > 0) cellSize else 220
        // Pictures fall back to the full file when the thumbnail itself is missing; a
        // video cannot, so it keeps the CDN copy of its poster — and, failing that, a
        // frame grabbed from the clip itself.
        val alternate = if (item.isVideo) Trust.originalVariant(image) else item.url
        // A saved album has its files, its covers and its pages on the phone; ask for the
        // item page and let the loader answer from disk instead of waiting for a network
        // read that cannot happen.
        val savedPage = if (image == null) item.page?.takeIf { Offline.localFor(it) != null } else null
        if (savedPage != null) {
            Thumbs.load(thumb, savedPage, null, referer(), side)
        } else if (image == null) {
            // Nothing to draw: this tile is an item page whose file has not been read yet.
            // Ask for that page now instead of waiting behind the rest of the album, and
            // say so, rather than leaving a blank square that never explains itself.
            label.text = "…"
            label.visibility = View.VISIBLE
            if (item.isVideo) {
                Thumbs.load(thumb, null, item.page, referer(), side, frameFrom = item.page)
            } else {
                Thumbs.load(thumb, null, null, referer(), side)
            }
            Repository.prioritise(item.page, referer())
        } else {
            Thumbs.load(
                view = thumb,
                primary = image,
                alternate = alternate,
                referer = referer(),
                sizePx = side,
                frameFrom = if (item.isVideo) item.url else null
            )
        }

    }
}

/** What a cell draws: the address of the picture, which is what a rebind is decided on. */
private fun MediaItem.pictureKey(): String =
    (thumbUrl() ?: page ?: url) + "@" + if (isVideo) "v" else "p"
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/MediaProbe.kt`

```kotlin
package cc.hotpic.browser

import android.os.Handler
import android.os.Looper
import okhttp3.Request
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Explains why a picture or a clip would not load.
 *
 * "Thumb doesn't work, player and photos too" has one of a few causes, and they are
 * indistinguishable on screen: the CDN moved to a host the app refuses, the CDN answers
 * 403 to a foreign Referer, the file is gone, or the network simply cannot reach the host.
 * Each of those is a different request. This makes them — with the referer, without it,
 * on the site host, on the CDN host — and prints the status, content type, the first bytes
 * and the exception name for each, so the answer is a copy rather than a guess.
 */
object MediaProbe {

    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    fun report(pageUrl: String, items: List<MediaItem>, callback: (String) -> Unit) {
        val sample = ArrayList<MediaItem>(3)
        items.firstOrNull { !it.isVideo }?.let { sample.add(it) }
        items.firstOrNull { it.isVideo }?.let { sample.add(it) }
        for (item in items) {
            if (sample.size >= 3) break
            if (sample.none { it.url == item.url }) sample.add(item)
        }
        val referer = pageUrl.ifBlank { Trust.HOME_URL }
        worker.execute {
            val text = StringBuilder()
            text.append("HotPic ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) media probe\n")
            text.append(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())).append('\n')
            text.append("page: ").append(referer).append('\n')
            text.append("session cookies: ")
                .append(Http.cookiesFor(referer).let { if (it.isBlank()) "none" else "${it.length} chars" })
                .append('\n')
            text.append("\n== images the app tried ==\n").append(ImageLog.summary())
            text.append("\n== videos the app tried ==\n").append(VideoLog.summary())

            text.append("\n== cdn ==\n")
            Trust.refreshCdnHost()
            text.append("live cdn host: ").append(Trust.liveCdnHost() ?: "not resolved yet").append('\n')
            text.append("\n== dns ==\n").append(HostResolver.summary())

            if (sample.isEmpty()) {
                text.append("\n== urls ==\nnothing on this album to probe (no items loaded yet)\n")
                main.post { callback(text.toString()) }
                return@execute
            }
            text.append("\n== urls ==\n")
            for (item in sample) {
                text.append(if (item.isVideo) "video " else "picture ")
                    .append(item.url).append('\n')
                val thumb = item.thumbUrl()
                if (thumb != null && thumb != item.url) {
                    text.append("  thumb: ").append(thumb).append('\n')
                }
                val variants = LinkedHashSet<String>()
                variants.add(item.url)
                Trust.originalVariant(item.url)?.let { variants.add(it) }
                Trust.cdnVariant(item.url)?.let { variants.add(it) }
                for (url in variants) probe(url, referer, text)
            }

            // Last, and only for the hosts that could not be reached: every resolver
            // method on its own. This is the block that says whether a name is blocked
            // or gone.
            val broken = LinkedHashSet<String>()
            for (item in sample) {
                for (candidate in listOfNotNull(item.url, item.thumbUrl())) {
                    val host = Trust.hostOf(candidate) ?: continue
                    if (broken.size >= 1) break
                    if (broken.contains(host)) continue
                    val reachable = try {
                        HostResolver.systemOnly(host).isNotEmpty()
                    } catch (error: Throwable) {
                        false
                    }
                    if (!reachable) broken.add(host)
                }
            }
            for (host in broken) {
                text.append("\n== resolvers for ").append(host).append(" ==\n")
                text.append(HostResolver.diagnose(host))
                text.append("\n== other names in that zone ==\n")
                text.append(HostResolver.siblings(host))
            }

            // Which hosts the page itself mentions, and how it asks for its pictures.
            // If the site has moved its storage, the new name is in this HTML.
            text.append("\n== hosts on the page ==\n").append(pageHosts(referer))
            main.post { callback(text.toString()) }
        }
    }

    /** Distinct hosts in the page's HTML, with how often each appears and a sample path. */
    private fun pageHosts(pageUrl: String): String {
        val result = try {
            Http.get(pageUrl, pageUrl)
        } catch (error: Throwable) {
            null
        } ?: return "page not fetched\n"
        val html = result.body
        val counts = LinkedHashMap<String, Int>()
        val samples = HashMap<String, String>()
        val pattern = Regex("https?://([a-zA-Z0-9.\\-]+)(/[^\"'\\s<>]*)")
        for (match in pattern.findAll(html)) {
            val host = match.groupValues[1].lowercase()
            counts[host] = (counts[host] ?: 0) + 1
            samples.putIfAbsent(host, match.groupValues[2].take(60))
        }
        if (counts.isEmpty()) return "no absolute URLs in the page\n"
        val text = StringBuilder()
        for ((host, count) in counts.entries.sortedByDescending { it.value }.take(12)) {
            text.append("  ").append(host).append(" x").append(count)
                .append("  ").append(samples[host] ?: "").append('\n')
        }
        return text.toString()
    }

    private fun probe(url: String, referer: String, text: StringBuilder) {
        val host = Trust.hostOf(url)
        if (host != null) {
            val looked = try {
                // The system resolver only: the full fallback chain is printed once, at
                // the end, for the hosts that actually failed.
                val addresses = HostResolver.systemOnly(host)
                if (addresses.isEmpty()) "no addresses" else addresses.joinToString(", ") { it.hostAddress.orEmpty() }
            } catch (error: Throwable) {
                "FAILED (${error.javaClass.simpleName})"
            }
            text.append("   dns ").append(host).append(": ").append(looked).append('\n')
        }
        val allowed = Trust.isMediaUrl(url)
        text.append("\n-- ").append(url).append('\n')
        text.append("   allowed by the app: ").append(if (allowed) "yes" else "NO (host not known)")
            .append('\n')
        attempt(url, referer, "with referer", text)
        attempt(url, null, "no referer", text)
    }

    private fun attempt(url: String, referer: String?, label: String, text: StringBuilder) {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", SiteEngine.USER_AGENT)
            .header("Range", "bytes=0-4095")
        if (referer != null) builder.header("Referer", referer)
        val started = System.currentTimeMillis()
        try {
            Http.downloadClient.newCall(builder.build()).execute().use { response ->
                val took = System.currentTimeMillis() - started
                text.append("   ").append(label).append(": HTTP ").append(response.code)
                    .append(" in ").append(took).append(" ms\n")
                text.append("     type: ")
                    .append(response.header("Content-Type") ?: "none")
                    .append(", length: ")
                    .append(response.header("Content-Length") ?: "unknown").append('\n')
                val server = response.header("Server")
                if (server != null) text.append("     server: ").append(server).append('\n')
                val mitigated = response.header("cf-mitigated")
                if (mitigated != null) text.append("     cf-mitigated: ").append(mitigated).append('\n')
                val location = response.header("Location")
                if (location != null) text.append("     location: ").append(location).append('\n')
                val body = response.body
                if (body == null) {
                    text.append("     body: none\n")
                } else {
                    val buffer = ByteArray(96)
                    val read = try {
                        body.byteStream().read(buffer)
                    } catch (error: Throwable) {
                        text.append("     read failed: ").append(error.javaClass.simpleName)
                            .append('\n')
                        -1
                    }
                    if (read > 0) {
                        val head = String(buffer, 0, minOf(read, 96), Charsets.ISO_8859_1)
                            .replace(Regex("[^\\x20-\\x7e]"), ".")
                        text.append("     first bytes: ").append(head.take(72)).append('\n')
                    }
                }
            }
        } catch (error: Throwable) {
            val took = System.currentTimeMillis() - started
            text.append("   ").append(label).append(": FAILED after ").append(took).append(" ms — ")
                .append(error.javaClass.name)
            val message = error.message
            if (!message.isNullOrBlank()) text.append(": ").append(message.take(120))
            text.append('\n')
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/MediaSniff.kt`

```kotlin
package cc.hotpic.browser

import java.io.File

/**
 * Tells a video file from a picture file without decoding either.
 *
 * A saved album is only as good as its files. When an item page answers with the clip's
 * poster, the poster is what gets saved — and handing a JPEG to the player produces
 * exactly what the user sees: the picture on screen, `0:00 / 0:00`, a play button, and no
 * error, because the player did decode something. This check is what turns that silent
 * nothing into a decision the app can act on: throw the bad file away and read the real
 * one from the network.
 *
 * Only the first bytes are read, so it costs one 16-byte read per file.
 */
object MediaSniff {

    enum class Kind { VIDEO, PICTURE, AUDIO, UNKNOWN }

    /** Smallest file worth handing to a player, in bytes. */
    private const val MIN_BYTES = 4 * 1024L

    fun of(file: File?): Kind {
        if (file == null) return Kind.UNKNOWN
        if (!file.isFile || file.length() < MIN_BYTES) return Kind.UNKNOWN
        val head = ByteArray(16)
        val read = try {
            file.inputStream().use { it.read(head) }
        } catch (error: Throwable) {
            return Kind.UNKNOWN
        }
        return sniff(head, read, file.length())
    }

    /**
     * Classifies bytes that are already in hand — a response's first bytes, or the head of
     * a file another app hands over — without touching the disk.
     *
     * @param head at least the first eight bytes of the content
     * @param read how many of [head] are real
     * @param total the whole length, when known; below [MIN_BYTES] nothing is trusted
     */
    fun sniff(head: ByteArray, read: Int, total: Long = Long.MAX_VALUE): Kind {
        if (read < 8) return Kind.UNKNOWN
        if (total < MIN_BYTES) return Kind.UNKNOWN
        return classify(head)
    }

    /** True only for a file that is both big enough and a real video container. */
    fun isPlayableVideo(file: File?): Boolean = of(file) == Kind.VIDEO

    fun isPicture(file: File?): Boolean = of(file) == Kind.PICTURE

    fun isPictureBytes(head: ByteArray, read: Int, total: Long = Long.MAX_VALUE): Boolean =
        sniff(head, read, total) == Kind.PICTURE

    private fun classify(bytes: ByteArray): Kind {
        fun at(index: Int): Int = bytes[index].toInt() and 0xFF
        fun ascii(from: Int, to: Int): String =
            String(bytes, from, to - from + 1, Charsets.ISO_8859_1)

        // MP4 family: the box type sits at offset 4. Brands tell HEIC apart from MP4.
        if (ascii(4, 7) == "ftyp" && bytes.size >= 12) {
            val brand = ascii(8, 11).lowercase()
            return if (brand in HEIF_BRANDS) Kind.PICTURE else Kind.VIDEO
        }
        // Matroska / WebM.
        if (at(0) == 0x1A && at(1) == 0x45 && at(2) == 0xDF && at(3) == 0xA3) return Kind.VIDEO
        if (ascii(0, 3) == "RIFF") {
            val form = ascii(8, 11)
            return when {
                form == "AVI " -> Kind.VIDEO
                form == "WEBP" -> Kind.PICTURE
                else -> Kind.UNKNOWN
            }
        }
        if (ascii(0, 3) == "OggS") return Kind.VIDEO
        if (ascii(0, 2) == "FLV") return Kind.VIDEO
        // MPEG transport / program streams.
        if (at(0) == 0x47) return Kind.VIDEO
        if (at(0) == 0x00 && at(1) == 0x00 && at(2) == 0x01 && (at(3) == 0xBA || at(3) == 0xB3)) {
            return Kind.VIDEO
        }
        if (ascii(0, 2) == "fLaC") return Kind.AUDIO
        if (ascii(0, 2) == "ID3") return Kind.AUDIO
        if (at(0) == 0xFF && at(1) and 0xE0 == 0xE0) return Kind.AUDIO
        // Pictures.
        if (at(0) == 0xFF && at(1) == 0xD8 && at(2) == 0xFF) return Kind.PICTURE
        if (at(0) == 0x89 && ascii(1, 3) == "PNG") return Kind.PICTURE
        if (ascii(0, 3) == "GIF8") return Kind.PICTURE
        if (ascii(0, 1) == "BM") return Kind.PICTURE
        return Kind.UNKNOWN
    }

    private val HEIF_BRANDS = setOf("heic", "heix", "hevc", "hevx", "heim", "heis", "mif1", "msf1", "avif")
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/MediaTypes.kt`

```kotlin
package cc.hotpic.browser

import okhttp3.Request

/**
 * What kind of file an address really is.
 *
 * The player can guess, and usually does. Where it does not — an `.mp4` served as
 * `application/octet-stream`, a `.mov` that is really an MP4, a clip behind
 * `?download=1` with no extension at all, an `.m3u8` playlist, a `.ts` segment — the
 * guess is what turns "video fails" into "the app is broken". These helpers answer the
 * question from the address first and from the response second.
 */
object MediaTypes {

    /** The mime a file extension promises, or null when the extension says nothing. */
    fun of(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val path = Trust.parse(url)?.path.orEmpty()
        val extension = path.substringAfterLast('.', "").lowercase()
        if (extension.isEmpty() || extension.length > 5) return null
        return byExtension(extension)
    }

    fun byExtension(extension: String): String? = when (extension.lowercase()) {
        "mp4", "m4v" -> "video/mp4"
        "webm" -> "video/webm"
        "mkv" -> "video/x-matroska"
        "mov" -> "video/quicktime"
        "ts", "m2ts" -> "video/mp2t"
        "3gp" -> "video/3gpp"
        "mpg", "mpeg" -> "video/mpeg"
        "m3u8" -> "application/vnd.apple.mpegurl"
        "mpd" -> "application/dash+xml"
        "ogg", "ogv" -> "video/ogg"
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        "gif" -> "image/gif"
        "avif" -> "image/avif"
        "avi" -> "video/x-msvideo"
        "wmv", "asf" -> "video/x-ms-wmv"
        "flv" -> "video/x-flv"
        "m4a" -> "audio/mp4"
        "aac" -> "audio/aac"
        "mp3" -> "audio/mpeg"
        "ogg" -> "audio/ogg"
        else -> null
    }

    /**
     * Asks the server what the file is, with a one-byte range request.
     *
     * Blocking; call it off the main thread. Returns a mime the player understands, or
     * null when the answer is useless (`application/octet-stream`, `text/html`, nothing).
     */
    fun probe(url: String, referer: String): String? {
        if (!Trust.isMediaUrl(url)) return null
        val request = Request.Builder()
            .url(url)
            .header("Referer", referer)
            .header("User-Agent", SiteEngine.USER_AGENT)
            .header("Accept", "*/*")
            .header("Range", "bytes=0-0")
            .build()
        return try {
            Http.imageClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful && response.code != 206) return null
                val declared = response.header("Content-Type").orEmpty()
                    .substringBefore(';')
                    .trim()
                    .lowercase()
                if (declared.startsWith("video/") || declared.startsWith("audio/")) return declared
                if (declared == "application/vnd.apple.mpegurl") return declared
                if (declared == "application/dash+xml") return declared
                // A generic answer: the extension is a better hint than the header.
                if (declared.endsWith("octet-stream") || declared.isEmpty()) of(url) else null
            }
        } catch (error: Throwable) {
            null
        }
    }

    /**
     * The containers the in-app player knows.
     *
     * Everything else — AVI, WMV, FLV, and whatever the site serves under an extension
     * nobody documented — is handed to the phone's own player instead of being fed to a
     * demuxer that will only report "unsupported" after ten seconds of black screen.
     */
    private val IN_APP = setOf(
        "video/mp4", "video/webm", "video/x-matroska", "video/quicktime", "video/mp2t",
        "video/3gpp", "video/mpeg", "video/ogg",
        "audio/mp4", "audio/mpeg", "audio/aac", "audio/ogg", "audio/webm",
        "application/vnd.apple.mpegurl", "application/dash+xml"
    )

    fun playableInApp(url: String?, probed: String? = null): Boolean {
        val mime = probed ?: of(url) ?: return true
        return IN_APP.contains(mime)
    }

    /**
     * Errors that mean "this device cannot decode this", rather than "the network failed".
     *
     * Those deserve a different answer: the phone's own player, or a clear statement that
     * the phone has no decoder for the format — not another retry of the same request.
     */
    fun isDecoderProblem(errorCode: Int): Boolean = when (errorCode) {
        4001, // ERROR_CODE_PARSING_CONTAINER_MALFORMED
        4002, // ERROR_CODE_PARSING_MANIFEST_MALFORMED
        4003, // ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED
        4004, // ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED
        4005, // ERROR_CODE_DECODER_INIT_FAILED
        4006, // ERROR_CODE_DECODER_QUERY_FAILED
        4007, // ERROR_CODE_DECODING_FAILED
        4008, // ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES
        4009, // ERROR_CODE_DECODING_FORMAT_UNSUPPORTED
        4010, // ERROR_CODE_AUDIO_TRACK_INIT_FAILED
        4101, // ERROR_CODE_DRM_UNSPECIFIED
        -> true
        else -> false
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Offline.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/**
 * One file kept on the phone for an album the user favourited.
 *
 * [page] and [poster] matter for offline use: an album's tiles are item *pages*
 * (`/i/<id>`) until their file has been read, and the reader reaches those items by page.
 * Recording the page makes "this tile is this file" answerable without the network.
 */
data class OfflineFile(
    val url: String,
    val name: String,
    val bytes: Long,
    val kind: String,
    val page: String? = null,
    val poster: String? = null,
    val title: String? = null,
    /** File name of the saved cover, when one was kept. */
    val cover: String? = null
)

/** One album the app holds offline: its files, where they are, and how far it got. */
data class OfflineAlbum(
    val url: String,
    val title: String,
    val dir: String,
    val pageUrl: String,
    val savedAt: Long,
    val complete: Boolean,
    val items: List<OfflineFile>
) {
    val bytes: Long get() = items.fold(0L) { sum, item -> sum + item.bytes }

    fun toJson(): JSONObject {
        val array = JSONArray()
        for (item in items) {
            array.put(
                JSONObject()
                    .put("url", item.url)
                    .put("name", item.name)
                    .put("bytes", item.bytes)
                    .put("kind", item.kind)
                    .put("page", item.page ?: "")
                    .put("poster", item.poster ?: "")
                    .put("title", item.title ?: "")
                    .put("cover", item.cover ?: "")
            )
        }
        return JSONObject()
            .put("url", url)
            .put("title", title)
            .put("dir", dir)
            .put("pageUrl", pageUrl)
            .put("savedAt", savedAt)
            .put("complete", complete)
            .put("items", array)
    }

    companion object {
        fun fromJson(raw: JSONObject?): OfflineAlbum? {
            if (raw == null) return null
            val url = raw.optString("url").takeIf { it.isNotBlank() } ?: return null
            val dir = raw.optString("dir").takeIf { it.isNotBlank() } ?: return null
            val items = ArrayList<OfflineFile>()
            val array = raw.optJSONArray("items")
            if (array != null) {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val file = item.optString("name").takeIf { it.isNotBlank() } ?: continue
                    items.add(
                        OfflineFile(
                            url = item.optString("url"),
                            name = file,
                            bytes = item.optLong("bytes", 0L),
                            kind = item.optString("kind", KIND_IMAGE),
                            page = item.optString("page").takeIf { it.isNotBlank() },
                            poster = item.optString("poster").takeIf { it.isNotBlank() },
                            title = item.optString("title").takeIf { it.isNotBlank() },
                            cover = item.optString("cover").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
            return OfflineAlbum(
                url = url,
                title = raw.optString("title", "HotPic album"),
                dir = dir,
                pageUrl = raw.optString("pageUrl", url),
                savedAt = raw.optLong("savedAt", 0L),
                complete = raw.optBoolean("complete", false),
                items = items
            )
        }
    }
}

/**
 * Favourited albums kept on the phone.
 *
 * The files live in the app's own private storage (`filesDir/offline/<hash>/`), which no
 * other app, no file manager and no gallery can see — this is the counterpart to
 * [DownloadService], which writes into `Download/HotPic/` on purpose. Nothing here is a
 * cache: the app never evicts an offline album on its own, it only goes when the user
 * un-favourites it or asks for it to be removed.
 *
 * One index (`index.json`) describes every album, so the reader can answer "is this media
 * file already on the phone?" with one map lookup rather than a directory scan.
 */
object Offline {

    private const val INDEX = "index.json"

    private val lock = Any()
    private var cached: MutableList<OfflineAlbum>? = null
    /** Media path → local file, rebuilt whenever the index changes. */
    private var files: MutableMap<String, File> = HashMap()

    /** Media path → saved cover file (the album tile's picture, kept for offline). */
    private var covers: MutableMap<String, File> = HashMap()

    private fun root(): File? {
        val base = HotPicApp.instance?.filesDir ?: return null
        val root = File(base, "offline")
        if (!root.isDirectory && !root.mkdirs()) return null
        return root
    }

    fun indexFile(): File? {
        val root = root() ?: return null
        return File(root, INDEX)
    }

    /**
     * What a media address is matched on: the path, not the host.
     *
     * The site moves its files between numbered CDN names (cdn3 → cdn5 was one such move),
     * and an offline copy must still be found after that, so the host is ignored. Two
     * different files never share a path on this site, and the same path is the same file.
     */
    fun key(url: String?): String {
        if (url.isNullOrBlank()) return ""
        val path = Trust.parse(url)?.path ?: return url
        return path.ifBlank { url }
    }

    fun dirFor(albumUrl: String): File? {
        val root = root() ?: return null
        return File(root, folderName(albumUrl))
    }

    /** A short, stable, filesystem-safe name for an album address. */
    fun folderName(albumUrl: String): String {
        val digest = try {
            MessageDigest.getInstance("SHA-256").digest(albumUrl.toByteArray())
        } catch (error: Throwable) {
            return Integer.toHexString(albumUrl.hashCode())
        }
        val hex = StringBuilder(16)
        for (byte in digest) {
            if (hex.length >= 16) break
            hex.append(String.format("%02x", byte))
        }
        return hex.toString()
    }

    fun all(): List<OfflineAlbum> = synchronized(lock) { load().toList() }

    fun get(albumUrl: String): OfflineAlbum? = synchronized(lock) {
        val list = load()
        list.firstOrNull { it.url == albumUrl } ?: run {
            // An album saved from `hotpic3.cc` or with a trailing slash is the same album.
            val wanted = canonical(albumUrl)
            list.firstOrNull { canonical(it.url) == wanted }
        }
    }

    /** An album address reduced to the part that identifies the album. */
    fun canonical(url: String?): String {
        if (url.isNullOrBlank()) return ""
        val uri = Trust.parse(url) ?: return url.trimEnd('/')
        val host = uri.host?.lowercase().orEmpty()
        val normalizedHost = when {
            host == "hotpic3.cc" || host.endsWith(".hotpic3.cc") -> "hotpic.cc"
            host == "www.hotpic.cc" -> "hotpic.cc"
            else -> host
        }
        return normalizedHost + uri.path.orEmpty().trimEnd('/')
    }

    /** True for albums whose files were saved before pages and covers were recorded. */
    fun needsRepair(album: OfflineAlbum): Boolean {
        if (album.items.isEmpty()) return false
        return album.items.any { it.page == null || it.cover == null }
    }

    fun isSaved(albumUrl: String): Boolean = get(albumUrl)?.items?.isNotEmpty() == true

    fun isComplete(albumUrl: String): Boolean = get(albumUrl)?.complete == true

    fun albumCount(): Int = synchronized(lock) { load().size }

    fun totalBytes(): Long = synchronized(lock) {
        load().fold(0L) { sum, album -> sum + album.bytes }
    }

    /** The file on the phone for this media address, or null when it was never saved. */
    fun localFor(url: String?): File? {
        if (url.isNullOrBlank()) return null
        val lookup = key(url)
        if (lookup.isBlank()) return null
        synchronized(lock) {
            load()
            val file = files[lookup] ?: return null
            return if (file.isFile && file.length() > 0) file else null
        }
    }

    fun isLocal(url: String?): Boolean = localFor(url) != null

    /**
     * Forgets a saved file that turned out to be unusable, and reopens its album for repair.
     *
     * The case this exists for: an item page answered with the clip's poster, so the poster
     * was what got saved under that position. Handing a picture to the player shows the
     * picture, `0:00 / 0:00` and no error at all. The file is deleted, the index entry goes
     * with it, and the album is marked incomplete so the next sync or launch re-reads that
     * file from the network.
     */
    fun markBroken(file: File?) {
        if (file == null) return
        val parent = file.parentFile?.name
        try {
            file.delete()
        } catch (error: Throwable) {
            CrashGuard.note("offline-broken-delete-failed")
        }
        synchronized(lock) {
            val list = load()
            val kept = ArrayList<OfflineAlbum>(list.size)
            var changed = false
            for (album in list) {
                if (album.dir != parent) {
                    kept.add(album)
                    continue
                }
                val rest = album.items.filter { it.name != file.name }
                if (rest.size == album.items.size) {
                    kept.add(album)
                    continue
                }
                changed = true
                // Nothing left at all: the album entry goes too, so it can be saved again.
                if (rest.isEmpty()) continue
                kept.add(album.copy(items = rest, complete = false))
            }
            if (!changed) return
            pendingWrites = 0
            store(kept)
        }
    }

    /** Starts (or restarts) an album entry. Existing files are kept and skipped. */
    fun begin(albumUrl: String, title: String, pageUrl: String): File? {
        val dir = dirFor(albumUrl) ?: return null
        if (!dir.isDirectory && !dir.mkdirs()) return null
        synchronized(lock) {
            val list = load()
            val existing = list.indexOfFirst { it.url == albumUrl }
            val entry = if (existing >= 0) {
                list[existing]
            } else {
                OfflineAlbum(
                    url = albumUrl,
                    title = title,
                    dir = folderName(albumUrl),
                    pageUrl = pageUrl,
                    savedAt = System.currentTimeMillis(),
                    complete = false,
                    items = emptyList()
                )
            }
            val updated = entry.copy(
                title = title.ifBlank { entry.title },
                pageUrl = pageUrl.ifBlank { entry.pageUrl },
                complete = false
            )
            if (existing >= 0) list[existing] = updated else list.add(0, updated)
            store(list)
        }
        return dir
    }

    /** Files recorded since the last index write; see [add]. */
    private var pendingWrites = 0

    /**
     * Deletes files and entries the album no longer has.
     *
     * Called after a full re-read: an album whose files changed (a video replaced, an item
     * removed) must not keep the old ones on the phone for ever.
     */
    fun reconcile(albumUrl: String, keep: Set<String>) {
        synchronized(lock) {
            val list = load()
            var index = list.indexOfFirst { it.url == albumUrl }
            if (index < 0) {
                val wanted = canonical(albumUrl)
                index = list.indexOfFirst { canonical(it.url) == wanted }
            }
            if (index < 0) return
            val album = list[index]
            val dir = dirFor(album.url)
            val stale = album.items.filter { it.name !in keep }
            if (stale.isEmpty()) return
            for (item in stale) {
                if (dir == null) break
                try {
                    File(dir, item.name).delete()
                    item.cover?.let { cover -> File(dir, cover).delete() }
                } catch (error: Throwable) {
                    CrashGuard.note("offline-delete-failed")
                }
            }
            list[index] = album.copy(items = album.items.filter { it.name in keep })
            store(list)
        }
    }

    /**
     * Records one finished file, so a half-downloaded album still opens offline.
     *
     * The index is rewritten every ten files rather than on every one: a 400-file album
     * would otherwise serialise the whole growing list 400 times.
     */
    fun add(albumUrl: String, item: OfflineFile) {
        synchronized(lock) {
            val list = load()
            val index = list.indexOfFirst { it.url == albumUrl }
            if (index < 0) return
            val album = list[index]
            val items = album.items.toMutableList()
            items.removeAll { it.name == item.name }
            items.add(item)
            list[index] = album.copy(items = items.sortedBy { it.name })
            pendingWrites++
            if (pendingWrites >= 10) {
                pendingWrites = 0
                store(list)
            } else {
                rebuildFiles(list)
            }
        }
    }

    /** Writes the index now, whatever the batching counted. */
    fun flush() {
        synchronized(lock) {
            pendingWrites = 0
            store(load())
        }
    }

    fun finish(albumUrl: String, complete: Boolean) {
        synchronized(lock) {
            val list = load()
            val index = list.indexOfFirst { it.url == albumUrl }
            if (index < 0) return
            list[index] = list[index].copy(complete = complete)
            pendingWrites = 0
            store(list)
        }
    }

    /** What a per-file check of one saved album found. */
    data class Audit(val total: Int, val ok: Int, val missing: Int, val damaged: Int) {
        /** Files that are not usable as they stand. */
        val bad: Int get() = missing + damaged
    }

    /**
     * Checks **every file** an album should have on this phone, one by one.
     *
     * "Is the album saved" is not the question the user is asking when a video will not
     * play: the album can be saved and one file inside it can be missing, truncated, or
     * the item page's poster saved under a clip's name. Each expected file is looked up,
     * measured against the size the index recorded, and sniffed for what it really is;
     * anything unusable is deleted (so the re-save fetches it again) and counted.
     *
     * Blocking: reads a few bytes per file, but call it off the main thread anyway.
     */
    fun audit(albumUrl: String, items: List<MediaItem>): Audit {
        val album = get(albumUrl) ?: return Audit(items.size, 0, items.size, 0)
        // The size the index recorded for each address, so a truncated download is caught.
        val declared = HashMap<String, Long>(album.items.size * 2)
        for (file in album.items) {
            if (file.bytes <= 0) continue
            declared[key(file.url)] = file.bytes
            file.page?.let { declared[key(it)] = file.bytes }
        }
        var ok = 0
        var missing = 0
        var damaged = 0
        for (item in items) {
            // An unresolved tile is addressed by its thumbnail, and the thumbnail has a
            // saved *cover* under it. Looking that up first would check the cover and call
            // the clip healthy, so the item page — which the index maps to the media file
            // — is asked first whenever the item is still provisional.
            val file = if (item.provisional && item.page != null) {
                localFor(item.page) ?: localFor(item.url)
            } else {
                localFor(item.url) ?: localFor(item.page)
            }
            if (file == null) {
                missing++
                continue
            }
            var good = file.length() >= MIN_FILE_BYTES
            if (good) {
                val want = if (item.provisional && item.page != null) {
                    declared[key(item.page)] ?: declared[key(item.url)]
                } else {
                    declared[key(item.url)] ?: item.page?.let { declared[key(it)] }
                }
                // A file that lost a fifth of its bytes is a dropped download, not a file.
                if (want != null && want > MIN_FILE_BYTES && file.length() * 5 < want * 4) good = false
            }
            if (good) {
                when (MediaSniff.of(file)) {
                    // A clip must be a clip; a picture saved under a clip's name plays as a
                    // still frame with a 0:00 duration and no error at all.
                    MediaSniff.Kind.PICTURE -> if (item.isVideo) good = false
                    MediaSniff.Kind.VIDEO -> if (!item.isVideo) good = false
                    // Unknown containers are left alone: refusing to keep a file we cannot
                    // identify is how a working copy gets deleted and re-downloaded forever.
                    else -> Unit
                }
            }
            if (good) {
                ok++
            } else {
                damaged++
                markBroken(file)
            }
        }
        return Audit(total = items.size, ok = ok, missing = missing, damaged = damaged)
    }

    /** Smallest file that is still worth keeping, in bytes. */
    private const val MIN_FILE_BYTES = 1024L

    /** Deletes one album's files. @return true when something was removed. */
    fun remove(albumUrl: String): Boolean {
        val dir = dirFor(albumUrl)
        synchronized(lock) {
            val list = load()
            val index = list.indexOfFirst { it.url == albumUrl }
            if (index < 0) {
                val gone = dir?.deleteRecursively() == true
                return gone
            }
            list.removeAt(index)
            store(list)
        }
        return dir?.deleteRecursively() == true || dir == null
    }

    /** Removes albums that are no longer favourited. @return how many albums went. */
    fun removeUnfavourited(): Int {
        val saved = all()
        var gone = 0
        for (album in saved) {
            if (Bookmarks.has(album.url)) continue
            if (remove(album.url)) gone++
        }
        return gone
    }

    fun removeAll(): Int {
        val count = synchronized(lock) { load().size }
        root()?.listFiles()?.forEach { file -> if (file.name != INDEX) file.deleteRecursively() }
        synchronized(lock) {
            cached = ArrayList()
            files = HashMap()
            try {
                indexFile()?.writeText("[]")
            } catch (error: Throwable) {
                CrashGuard.note("offline-index-write-failed")
            }
        }
        return count
    }

    /**
     * Resumes work after a restart: anything favourited but incomplete is queued again.
     * Silently does nothing when offline saving is switched off.
     */
    @Volatile
    private var lastResume = 0L
    private const val RESUME_GAP_MS = 60_000L

    fun resume(context: Context, force: Boolean = false) {
        if (!Settings.offlineFavourites) return
        val now = System.currentTimeMillis()
        if (!force && now - lastResume < RESUME_GAP_MS) return
        lastResume = now
        // Called from a screen (never from Application.onCreate): a foreground service
        // may only be started while the app is actually in the foreground, and the index
        // read is not worth a frame either.
        val app = context.applicationContext
        Thread {
            val pending = try {
                // Unfinished work, plus albums saved by a build that did not record pages
                // and covers: those play, but their grids cannot draw offline. Capped like
                // the list below, so a first launch after an update does not start every
                // album at once; the next launch continues.
                all().filter { !it.complete || needsRepair(it) }.take(MAX_RESUME_ALBUMS)
            } catch (error: Throwable) {
                emptyList()
            }
            for (album in pending) {
                OfflineService.request(app, album.url, album.title)
            }
            // A bookmark with no copy at all is the most urgent thing this app can do,
            // so it goes first; the cap keeps one launch from turning into a gigabyte of
            // downloading, and the next launch picks up where this one stopped.
            val missing = try {
                Bookmarks.all()
                    .filter { bookmarked ->
                        val saved = get(bookmarked.url)
                        saved == null || saved.items.isEmpty()
                    }
                    .take(MAX_RESUME_ALBUMS)
            } catch (error: Throwable) {
                emptyList()
            }
            for (card in missing) {
                OfflineService.request(app, card.url, card.title)
            }
        }.start()
    }

    /** Kicks off saving for a newly favourited album. */
    fun enqueue(context: Context, albumUrl: String, title: String) {
        if (!Settings.offlineFavourites) return
        if (!Trust.isSiteUrl(albumUrl)) return
        OfflineService.request(context, albumUrl, title)
    }

    fun isBusy(): Boolean = OfflineService.isRunning()

    /** Albums a single launch will queue to catch up on bookmarks that have no copy. */
    private const val MAX_RESUME_ALBUMS = 8

    private fun load(): MutableList<OfflineAlbum> {
        cached?.let { return it }
        val list = ArrayList<OfflineAlbum>()
        val raw = try {
            indexFile()?.takeIf { it.isFile }?.readText()
        } catch (error: Throwable) {
            null
        }
        if (!raw.isNullOrBlank()) {
            try {
                val array = JSONArray(raw)
                for (index in 0 until array.length()) {
                    OfflineAlbum.fromJson(array.optJSONObject(index))?.let { list.add(it) }
                }
            } catch (error: Throwable) {
                CrashGuard.note("offline-index-unreadable")
            }
        }
        cached = list
        rebuildFiles(list)
        return list
    }

    private fun rebuildFiles(list: List<OfflineAlbum>) {
        val map = HashMap<String, File>(list.size * 4)
        val coverMap = HashMap<String, File>(list.size)
        val root = root()
        if (root != null) {
            for (album in list) {
                val dir = File(root, album.dir)
                for (item in album.items) {
                    val file = File(dir, item.name)
                    // The file answers to its own address and to the item page it belongs
                    // to, which is what an unresolved tile and the reader know about it.
                    put(map, item.url, file)
                    put(map, item.page, file)
                    val cover = item.cover?.let { File(dir, it) }?.takeIf { it.isFile }
                    if (cover != null) {
                        val coverKey = key(item.url)
                        if (coverKey.isNotBlank() && !coverMap.containsKey(coverKey)) {
                            coverMap[coverKey] = cover
                        }
                        // A tile asks for the thumbnail address; answer with the saved
                        // thumbnail rather than decoding the full picture for a grid.
                        put(map, item.poster, cover)
                    } else {
                        put(map, item.poster, file)
                    }
                }
            }
        }
        files = map
        covers = coverMap
    }

    private fun put(map: MutableMap<String, File>, url: String?, file: File) {
        val lookup = key(url)
        if (lookup.isBlank()) return
        if (!map.containsKey(lookup)) map[lookup] = file
    }

    /** The saved cover for a media address, when one was kept. */
    fun coverFor(url: String?): File? {
        if (url.isNullOrBlank()) return null
        val lookup = key(url)
        synchronized(lock) {
            load()
            val file = covers[lookup] ?: return null
            return if (file.isFile && file.length() > 0) file else null
        }
    }

    /**
     * The saved album as a payload the album screen can draw.
     *
     * This is the last line of offline defence: the page cannot be read without a network,
     * and the cached copy of the album lives in the picture cache, which "clear cache"
     * deletes. The files are still in private storage, so the album is rebuilt from them.
     */
    fun albumPayload(albumUrl: String): AlbumPayload? {
        val album = get(albumUrl) ?: return null
        if (album.items.isEmpty()) return null
        val items = album.items.map { item ->
            MediaItem(
                url = item.url,
                kind = item.kind,
                poster = item.poster,
                page = item.page,
                title = item.title,
                provisional = false
            )
        }
        return AlbumPayload(
            title = album.title.ifBlank { "HotPic album" },
            pageUrl = album.pageUrl.ifBlank { album.url },
            items = items,
            details = "Saved offline · ${items.size} files · ${Settings.formatBytes(album.bytes)}"
        )
    }

    /** True when this album can be opened with no connection at all. */
    fun canOpenOffline(albumUrl: String?): Boolean {
        if (albumUrl.isNullOrBlank()) return false
        return get(albumUrl)?.items?.isNotEmpty() == true
    }

    private fun store(list: List<OfflineAlbum>) {
        val array = JSONArray()
        for (album in list) {
            try {
                array.put(album.toJson())
            } catch (error: Throwable) {
                CrashGuard.note("offline-entry-failed")
            }
        }
        try {
            indexFile()?.writeText(array.toString())
        } catch (error: Throwable) {
            CrashGuard.note("offline-index-write-failed")
        }
        rebuildFiles(list)
    }

    /** One line for the album screen: "Offline · 24 files · 118 MB" (or a progress note). */
    fun describe(albumUrl: String): String? {
        val album = get(albumUrl) ?: return null
        if (album.items.isEmpty()) {
            return if (OfflineService.isQueued(albumUrl)) "Saving…" else null
        }
        val head = if (album.complete) "Offline" else "Offline (partly)"
        val size = Settings.formatBytes(album.bytes)
        return "$head · ${album.items.size} files · $size"
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/OfflineService.kt`

```kotlin
package cc.hotpic.browser

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import okhttp3.Request
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingDeque
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Saves favourited albums into the app's private storage.
 *
 * Deliberately *not* [DownloadService]: nothing here touches MediaStore, the gallery or
 * `Download/`. The pictures and clips end up in `filesDir/offline/<album>/`, which is
 * unreadable to other apps, invisible to the gallery and survives "clear cache" — the
 * point is to have the album with you, not to export it.
 *
 * Work is queued by album address, three files at a time, and a file already on the phone
 * is skipped, so re-favouriting (or a restart) continues instead of starting again.
 */
class OfflineService : Service() {

    private val cancelled = java.util.concurrent.atomic.AtomicBoolean(false)
    private val running = java.util.concurrent.atomic.AtomicBoolean(false)
    private val active = java.util.Collections.synchronizedSet(HashSet<okhttp3.Call>())

    override fun onCreate() {
        super.onCreate()
        CrashGuard.note("offline-service")
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                cancelled.set(true)
                for (call in active.toList()) {
                    try {
                        call.cancel()
                    } catch (error: Throwable) {
                        // Already finished.
                    }
                }
                notifyText("Offline saving stopped")
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val url = intent.getStringExtra(EXTRA_URL)
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "HotPic album"
                if (url.isNullOrBlank() || !Trust.isSiteUrl(url)) {
                    // A malformed intent is not a reason to stop: other albums may be
                    // queued behind it, and stopping here left them queued forever.
                    CrashGuard.note("offline-bad-intent")
                } else {
                    enqueue(url, title)
                }
            }
        }
        startForegroundNotice()
        if (!running.get()) startWorker()
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        // The process may keep running long after this service does. Anything left in the
        // queue is work nobody will do, and an album left in `known` can never be
        // requested again - so both are emptied here.
        alive = false
        running.set(false)
        known.clear()
        queue.clear()
        super.onDestroy()
    }

    private fun startWorker() {
        running.set(true)
        alive = true
        cancelled.set(false)
        Thread {
            try {
                while (!cancelled.get()) {
                    val job = queue.pollFirst() ?: break
                    save(job.first, job.second)
                }
            } catch (error: Throwable) {
                CrashGuard.report(this, error)
            } finally {
                running.set(false)
                if (!cancelled.get() && queue.isNotEmpty()) {
                    // A job arrived while this one was finishing; keep the service up.
                    startWorker()
                } else {
                    alive = false
                    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
                    stopSelf()
                }
            }
        }.start()
    }

    // ------------------------------------------------------------------ saving

    private fun save(albumUrl: String, title: String) {
        val dir = Offline.begin(albumUrl, title, albumUrl)
        if (dir == null) {
            finished(albumUrl)
            notifyText("Could not save $title: no storage")
            return
        }
        notifyProgress("Saving $title", 0, 0, 0)

        val collected = collectMedia(albumUrl)
        val media = collected.entries
        if (media.isEmpty()) {
            // Nothing came back. Only drop the entry when there was nothing saved in the
            // first place — a repair pass that ran without a network must not delete an
            // album the user has already got, files and all.
            if (!Offline.isSaved(albumUrl)) {
                Offline.remove(albumUrl)
                notifyText("Nothing to save in $title")
            } else {
                notifyText("$title kept as it was")
            }
            finished(albumUrl)
            return
        }

        val total = media.size
        val done = AtomicInteger(0)
        val bytes = AtomicLong(0)
        val latch = CountDownLatch(total)
        val workers = Executors.newFixedThreadPool(WORKERS)

        for ((index, entry) in media.withIndex()) {
            workers.execute {
                try {
                    if (cancelled.get()) return@execute
                    val item = entry.media
                    val name = "%03d.%s".format(index, item.extension())
                    val target = File(dir, name)
                    val size = if (target.isFile && target.length() > 0) {
                        target.length()
                    } else {
                        fetch(item.url, albumUrl, target)
                    }
                    // A video's bytes must be a video. Some item pages answer with the
                    // clip's poster, and saving that produced a "video" that plays as a
                    // still picture with a 0:00 duration. Drop it and let the album be
                    // marked incomplete so the real file is fetched next time.
                    // Only a *confident* picture is refused: an unfamiliar container must
                    // still be kept, or a working clip would be re-fetched forever.
                    val keep = size > 0 && (item.kind != KIND_VIDEO || !MediaSniff.isPicture(target))
                    if (size > 0 && !keep) {
                        target.delete()
                        CrashGuard.note("offline-poster-for-video")
                    }
                    if (keep) {
                        // The cover as well: without it a saved album's grid needs the
                        // network for every tile, which is the one thing "offline" is not.
                        val coverName = "cover-%03d.webp".format(index)
                        val cover = File(dir, coverName)
                        val coverSize = if (cover.isFile && cover.length() > 0) {
                            cover.length()
                        } else {
                            val poster = entry.poster
                            if (poster.isNullOrBlank()) 0L else fetch(poster, albumUrl, cover)
                        }
                        Offline.add(
                            albumUrl,
                            OfflineFile(
                                url = item.url,
                                name = name,
                                bytes = size,
                                kind = item.kind,
                                page = entry.page,
                                poster = entry.poster,
                                title = entry.title,
                                cover = if (coverSize > 0) coverName else null
                            )
                        )
                        bytes.addAndGet(size + coverSize)
                    }
                } catch (error: Throwable) {
                    CrashGuard.note("offline-file-failed")
                } finally {
                    val count = done.incrementAndGet()
                    if (count % 3 == 0 || count == total) {
                        notifyProgress(
                            "Saving $title",
                            count,
                            total,
                            (count * 100) / total.coerceAtLeast(1)
                        )
                    }
                    latch.countDown()
                }
            }
        }
        try {
            latch.await()
        } catch (error: Throwable) {
            CrashGuard.note("offline-wait-failed")
        }
        workers.shutdown()

        // The index is written in batches while files land; make sure the last batch is on
        // disk before the entry is marked finished.
        Offline.flush()
        val complete = !cancelled.get() && done.get() >= total
        if (complete && collected.complete) {
            // A full re-read: drop whatever the album no longer has, so a sync really
            // updates the copy instead of only ever adding to it.
            val names = media.mapIndexed { index, entry ->
                "%03d.%s".format(index, entry.media.extension())
            }.toSet()
            Offline.reconcile(albumUrl, names)
        }
        Offline.finish(albumUrl, complete)
        val saved = Offline.get(albumUrl)
        val size = saved?.bytes ?: bytes.get()
        val files = saved?.items?.size ?: done.get()
        if (complete) {
            notifyText("$title saved offline · $files files · ${Settings.formatBytes(size)}")
        } else {
            notifyText("$title partly saved · $files files")
        }
        // Let the same album be requested again after a partial run or a new page.
        finished(albumUrl)
    }

    /** What a page turned out to contain, and whether that is the whole album. */
    private class Collected(val entries: List<Entry>, val complete: Boolean)

    /** One thing to save: the file, the page it belongs to, and its cover. */
    private class Entry(
        val media: MediaItem,
        val page: String?,
        val poster: String?,
        val title: String?
    )

    /**
     * Every real file on the album page — and, when the page is only an index of
     * sub-albums, the files the first few of those carry.
     *
     * The album's own gallery record lists the files in order while the grid lists the
     * pages, so the two are paired here: that pairing is what later lets the app answer
     * "this `/i/<id>` tile is this file on the phone".
     */
    private fun collectMedia(albumUrl: String): Collected {
        val fetched = try {
            AlbumFetcher.fetch(albumUrl, Trust.HOME_URL)
        } catch (error: Throwable) {
            null
        } ?: return Collected(emptyList(), false)
        val out = LinkedHashMap<String, Entry>()
        addEntries(out, fetched)
        var complete = true
        if (out.isEmpty() && fetched.links.isNotEmpty()) {
            if (fetched.links.size > MAX_CHILD_ALBUMS) complete = false
            var read = 0
            for (link in fetched.links.take(MAX_CHILD_ALBUMS)) {
                if (cancelled.get()) {
                    complete = false
                    break
                }
                val child = try {
                    AlbumFetcher.fetch(link.page, albumUrl)
                } catch (error: Throwable) {
                    null
                }
                if (child == null) {
                    complete = false
                    continue
                }
                read++
                addEntries(out, child)
            }
            if (read == 0) complete = false
        }
        return Collected(out.values.toList(), complete)
    }

    private fun addEntries(out: MutableMap<String, Entry>, fetched: AlbumFetcher.Fetched) {
        val files = fetched.media
        val links = fetched.links
        if (links.isNotEmpty()) {
            for ((index, link) in links.withIndex()) {
                val file = files.getOrNull(index) ?: continue
                if (file.isStreamManifest()) continue
                val media = if (file.kind == link.kind) file else MediaItem(url = file.url, kind = link.kind)
                out[Offline.key(media.url)] = Entry(media, link.page, link.thumb, link.title)
            }
        }
        for (item in files) {
            if (item.isStreamManifest()) continue
            val key = Offline.key(item.url)
            if (out.containsKey(key)) continue
            out[key] = Entry(item, item.page, item.poster, item.title)
        }
    }

    /** @return bytes written, or 0 when the answer was not a file. */
    private fun fetch(url: String, referer: String, target: File): Long {
        if (!Trust.isSiteUrl(url) && !Trust.isMediaUrl(url)) return 0
        target.parentFile?.mkdirs()
        val request = Request.Builder()
            .url(url)
            .header("Referer", if (Trust.isSiteUrl(referer)) referer else Trust.HOME_URL)
            .header("User-Agent", SiteEngine.USER_AGENT)
            .header("Accept", "*/*")
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        val call = Http.downloadClient.newCall(request)
        active.add(call)
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) return 0
                val type = response.header("Content-Type")?.lowercase() ?: ""
                // The site answers a missing file with a page, not an error: never keep that.
                if (type.contains("text/html")) return 0
                val body = response.body ?: return 0
                val length = body.contentLength()
                if (length == 0L) return 0
                val part = File(target.parentFile, target.name + ".part")
                val written = body.byteStream().use { input ->
                    BufferedOutputStream(FileOutputStream(part)).use { output ->
                        input.copyTo(output, 128 * 1024)
                        output.flush()
                    }
                    part.length()
                }
                if (written <= 0) {
                    part.delete()
                    return 0
                }
                if (target.isFile) target.delete()
                return if (part.renameTo(target)) written else 0
            }
        } catch (error: Throwable) {
            CrashGuard.note("offline-http-failed")
            return 0
        } finally {
            active.remove(call)
        }
    }

    // ------------------------------------------------------------------ notice

    private fun startForegroundNotice() {
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            build("Saving for offline", "Starting…", 0, 0, 0),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            } else {
                0
            }
        )
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(CHANNEL_ID, "Offline albums", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Albums kept on the phone for watching without a connection"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun notifyProgress(title: String, done: Int, total: Int, progress: Int) {
        try {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            manager.notify(
                NOTIFICATION_ID,
                build(title, if (total > 0) "$done of $total files" else "Reading album…", done, total, progress)
            )
        } catch (error: Throwable) {
            CrashGuard.note("offline-notify-failed")
        }
    }

    private fun notifyText(text: String) {
        try {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val done = NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle(text)
                .setAutoCancel(true)
                .setSilent(true)
                .build()
            manager.notify(NOTIFICATION_ID + 1, done)
        } catch (error: Throwable) {
            CrashGuard.note("offline-notify-failed")
        }
    }

    private fun build(title: String, text: String, done: Int, total: Int, progress: Int): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, DownloadsActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cancel = PendingIntent.getService(
            this,
            1,
            Intent(this, OfflineService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(text)
            .setProgress(100, progress, progress <= 0)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(open)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancel)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "offline"
        private const val NOTIFICATION_ID = 4207
        private const val WORKERS = 3

        /** A page that is only an index of sub-albums: how many children to read. */
        private const val MAX_CHILD_ALBUMS = 12

        const val ACTION_START = "cc.hotpic.browser.OFFLINE_START"
        const val ACTION_CANCEL = "cc.hotpic.browser.OFFLINE_CANCEL"
        const val EXTRA_URL = "album_url"
        const val EXTRA_TITLE = "album_title"

        private val queue = LinkedBlockingDeque<Pair<String, String>>()
        private val known = java.util.Collections.synchronizedSet(HashSet<String>())

        @Volatile
        private var alive = false

        fun isRunning(): Boolean = alive

        fun isQueued(albumUrl: String): Boolean = known.contains(albumUrl)

        /** Queues an album and makes sure the service is up. Safe to call repeatedly. */
        fun request(context: Context, albumUrl: String, title: String) {
            if (!Trust.isSiteUrl(albumUrl)) return
            // De-duplicate only while a worker is actually running. The old check trusted
            // `known` on its own, so one cancelled or killed run left every album it had
            // touched marked "queued" for the life of the process - starring an album
            // then did nothing at all, which is what "auto save doesn't work" looked like.
            if (alive && known.contains(albumUrl)) return
            known.add(albumUrl)
            queue.addLast(albumUrl to title.ifBlank { "HotPic album" })
            try {
                val intent = Intent(context, OfflineService::class.java)
                    .setAction(ACTION_START)
                    .putExtra(EXTRA_URL, albumUrl)
                    .putExtra(EXTRA_TITLE, title)
                ContextCompat.startForegroundService(context, intent)
            } catch (error: Throwable) {
                known.remove(albumUrl)
                CrashGuard.note("offline-start-failed")
            }
        }

        /** Called by the service once a job is finished or given up on. */
        fun finished(albumUrl: String) {
            known.remove(albumUrl)
        }
    }

    private fun enqueue(url: String, title: String) {
        // onStartCommand carries the job itself; the queue is filled by request().
        if (known.add(url)) queue.addLast(url to title.ifBlank { "HotPic album" })
        alive = true
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/OkHttpDataSource.kt`

```kotlin
package cc.hotpic.browser

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.HttpDataSource
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.io.InputStream

/**
 * The player's byte source, on the app's own OkHttp client.
 *
 * ExoPlayer's own HTTP source resolves names with the system resolver, and the network this
 * was reported from cannot resolve the media CDN at all — which is why every clip stopped
 * with `HttpDataSourceException` while the pages kept working. Going through [Http] means
 * the player shares the app's cookies, headers and the DNS-over-HTTPS fallback in
 * [HostResolver], and a `Range` request for seeking is written the same way everywhere.
 */
class OkHttpDataSource(
    private val headers: Map<String, String>,
    private val userAgent: String
) : BaseDataSource(true) {

    class Factory(
        private val headers: Map<String, String>,
        private val userAgent: String
    ) : DataSource.Factory {
        override fun createDataSource(): DataSource = OkHttpDataSource(headers, userAgent)
    }

    private var call: okhttp3.Call? = null
    private var response: Response? = null
    private var stream: InputStream? = null
    private var spec: DataSpec? = null
    private var currentUri: Uri? = null
    private var headersSeen: Map<String, List<String>> = emptyMap()
    private var bytesRemaining = C.LENGTH_UNSET.toLong()
    private var opened = false

    override fun open(dataSpec: DataSpec): Long {
        spec = dataSpec
        currentUri = dataSpec.uri
        transferInitializing(dataSpec)

        val scheme = dataSpec.uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") {
            // Never let this source see anything but http(s): OkHttp answers a `file://` or
            // `content://` address with an IllegalArgumentException, which the player
            // reports as an unhelpful "UnexpectedLoaderException" instead of a clear error.
            throw HttpDataSource.HttpDataSourceException(
                "not an http address: ${dataSpec.uri}".take(200),
                dataSpec,
                PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                HttpDataSource.HttpDataSourceException.TYPE_OPEN
            )
        }
        val builder = try {
            Request.Builder()
                .url(dataSpec.uri.toString())
                .header("User-Agent", userAgent)
        } catch (error: IllegalArgumentException) {
            throw HttpDataSource.HttpDataSourceException(
                "malformed address: ${dataSpec.uri}".take(200),
                dataSpec,
                PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                HttpDataSource.HttpDataSourceException.TYPE_OPEN
            )
        }
        builder
            // Ranges over a gzip body make no sense; ask for the bytes as they are.
            .header("Accept-Encoding", "identity")
        for ((name, value) in headers) builder.header(name, value)
        val position = dataSpec.position
        val length = dataSpec.length
        if (position > 0L || length != C.LENGTH_UNSET.toLong()) {
            val last = if (length == C.LENGTH_UNSET.toLong()) "" else (position + length - 1).toString()
            builder.header("Range", "bytes=$position-$last")
        }

        val request = try {
            builder.build()
        } catch (error: IllegalArgumentException) {
            throw HttpDataSource.HttpDataSourceException(
                "unusable request: ${error.message}".take(200),
                dataSpec,
                PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                HttpDataSource.HttpDataSourceException.TYPE_OPEN
            )
        }
        val made = Http.client.newCall(request)
        call = made
        val answer = try {
            made.execute()
        } catch (error: IOException) {
            throw HttpDataSource.HttpDataSourceException.createForIOException(
                error, dataSpec, HttpDataSource.HttpDataSourceException.TYPE_OPEN
            )
        }
        response = answer
        headersSeen = answer.headers.toMultimap()
        if (!answer.isSuccessful) {
            val code = answer.code
            val message = answer.message
            answer.close()
            response = null
            throw HttpDataSource.InvalidResponseCodeException(
                code, message, null, headersSeen, dataSpec, ByteArray(0)
            )
        }
        val body = answer.body
        if (body == null) {
            answer.close()
            response = null
            throw HttpDataSource.HttpDataSourceException(
                "empty body",
                dataSpec,
                PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                HttpDataSource.HttpDataSourceException.TYPE_OPEN
            )
        }
        stream = body.byteStream()
        val contentLength = body.contentLength()
        bytesRemaining = when {
            length != C.LENGTH_UNSET.toLong() -> length
            answer.code == 206 && contentLength >= 0 -> contentLength
            contentLength >= 0 -> contentLength - position
            else -> C.LENGTH_UNSET.toLong()
        }
        opened = true
        transferStarted(dataSpec)
        return bytesRemaining
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (bytesRemaining == 0L) return C.RESULT_END_OF_INPUT
        val want = if (bytesRemaining == C.LENGTH_UNSET.toLong()) {
            length
        } else {
            minOf(bytesRemaining, length.toLong()).toInt()
        }
        val current = stream
        val read = try {
            current?.read(buffer, offset, want) ?: C.RESULT_END_OF_INPUT
        } catch (error: IOException) {
            val dataSpec = spec ?: DataSpec(Uri.EMPTY)
            throw HttpDataSource.HttpDataSourceException.createForIOException(
                error, dataSpec, HttpDataSource.HttpDataSourceException.TYPE_READ
            )
        }
        if (read == C.RESULT_END_OF_INPUT) return C.RESULT_END_OF_INPUT
        if (bytesRemaining != C.LENGTH_UNSET.toLong()) bytesRemaining -= read
        bytesTransferred(read)
        return read
    }

    override fun getUri(): Uri? = currentUri

    override fun getResponseHeaders(): Map<String, List<String>> = headersSeen

    override fun close() {
        try {
            stream?.close()
        } catch (error: IOException) {
            // Nothing useful to do with it.
        }
        stream = null
        try {
            response?.close()
        } catch (error: Throwable) {
            // Already closed.
        }
        response = null
        call?.cancel()
        call = null
        if (opened) {
            opened = false
            transferEnded()
        }
        currentUri = null
        spec = null
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/PagerProbe.kt`

```kotlin
package cc.hotpic.browser

import android.os.Handler
import android.os.Looper
import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Reports how a list page pages — from both sides.
 *
 * "Next page doesn't work" can mean three different things: the site has no pager at all
 * (infinite scroll), it has a link whose address the app never guessed, or it has a button
 * drawn by script. A static parse can only see the first two, and from a screenshot all
 * three look identical. This prints the plain HTTP view and then the *live* page's own
 * elements, so the answer can be copied off the phone instead of guessed at.
 */
object PagerProbe {

    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    fun report(url: String, engine: SiteEngine?, callback: (String) -> Unit) {
        val target = url.ifBlank { Trust.HOME_URL }
        worker.execute {
            val head = describeHttp(target)
            main.post {
                if (engine == null) {
                    callback(head + "\n== live page ==\nengine is not ready\n")
                } else {
                    val started = System.currentTimeMillis()
                    engine.pagerReport(target) { live ->
                        val took = System.currentTimeMillis() - started
                        callback(head + "\n== live page (${took} ms) ==\n" + live + "\n")
                    }
                }
            }
        }
    }

    private fun describeHttp(url: String): String {
        val text = StringBuilder()
        text.append("HotPic ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) pager probe\n")
        text.append(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())).append('\n')
        text.append("list: ").append(url).append('\n')
        text.append(Repository.pagerDebug).append('\n')
        text.append("\n== speed ==\n").append(Perf.summary()).append('\n')

        val started = System.currentTimeMillis()
        val result = Http.get(url, Trust.HOME_URL)
        val took = System.currentTimeMillis() - started
        text.append("== http ==\n")
        if (result == null) {
            text.append("no answer at all (timeout, DNS or TLS)\n")
            return text.toString()
        }
        text.append("code ").append(result.code).append(", ").append(result.bytes)
            .append(" bytes in ").append(took).append(" ms, type ")
            .append(result.contentType.ifBlank { "unknown" }).append('\n')
        text.append("served from: ").append(result.finalUrl).append('\n')

        val document = try {
            Jsoup.parse(result.body, url)
        } catch (error: Throwable) {
            null
        }
        if (document == null) {
            text.append("not parseable as HTML\n")
            return text.toString()
        }
        val anchors = document.select("a[href]")
        val nextNamed = anchors.filter { link ->
            val words = (link.text() + " " + link.attr("rel") + " " + link.attr("aria-label"))
                .lowercase()
            Regex("next|more|older|page|\\u203a|\\u00bb").containsMatchIn(words)
        }
        text.append("title: ").append(document.title().take(80)).append('\n')
        val albumLinks = anchors.count { it.absUrl("href").contains("/album/") }
        text.append("anchors: ").append(anchors.size)
            .append(", album links: ").append(albumLinks)
            .append(", pager-ish: ").append(nextNamed.size).append('\n')
        if (nextNamed.isNotEmpty()) {
            text.append("forward candidates in the HTML:\n")
            for (link in nextNamed.take(10)) {
                text.append("  ").append(link.tagName().lowercase())
                val classes = link.className().trim()
                if (classes.isNotEmpty()) text.append('.').append(classes.replace(" ", ".").take(40))
                text.append(" \"").append(link.text().take(28)).append("\"")
                val rel = link.attr("rel")
                if (rel.isNotEmpty()) text.append(" rel=").append(rel)
                text.append(" -> ").append(link.absUrl("href").takeLast(60)).append('\n')
            }
        } else {
            text.append("forward candidates in the HTML: none\n")
        }
        return text.toString()
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Perf.kt`

```kotlin
package cc.hotpic.browser

import java.util.Locale

/**
 * A handful of timings, so "it feels slow" can be argued with numbers.
 *
 * The values are shown in Menu → Diagnostics; each is the last measurement of that kind
 * and the count of how often it ran, which is enough to tell an HTTP read from a WebView
 * navigation without a profiler.
 */
object Perf {

    private class Sample(val millis: Long, val count: Int)

    private val samples = LinkedHashMap<String, Sample>()

    fun record(name: String, millis: Long) {
        synchronized(samples) {
            val previous = samples[name]
            val count = (previous?.count ?: 0) + 1
            // Keep a moving average so one slow first request does not define the number.
            val average = if (previous == null) {
                millis
            } else {
                ((previous.millis * previous.count) + millis) / (previous.count + 1)
            }
            samples[name] = Sample(average, count)
        }
    }

    fun summary(): String {
        val copy = synchronized(samples) { LinkedHashMap(samples) }
        if (copy.isEmpty()) return "nothing measured yet\n"
        val out = StringBuilder()
        for ((name, sample) in copy) {
            out.append(name)
                .append(": ")
                .append(String.format(Locale.US, "%d ms", sample.millis))
                .append(" (x")
                .append(sample.count)
                .append(")\n")
        }
        return out.toString()
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Provided.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * One FileProvider for everything the app hands to other apps: saved clips for the
 * system player and update APKs for the package installer. The authority is declared
 * in the manifest as `${applicationId}.files`.
 */
object Provided {

    private const val SUFFIX = ".files"

    fun uri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, context.packageName + SUFFIX, file)
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/ReaderActivity.kt`

```kotlin
package cc.hotpic.browser

import android.app.Activity
import android.app.AlertDialog
import android.app.PictureInPictureParams
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Rational
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import androidx.media3.common.C
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.mediacodec.MediaCodecInfo
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import java.util.Locale
import androidx.media3.common.MediaItem as ExoItem

/**
 * The app's own player: photo pager and video player in one surface.
 *
 * Pictures zoom with a pinch, double-tap and swipe down to close. Videos use
 * Media3 with the HotPic referer, so the CDN serves them, and support tap to
 * reveal controls, double-tap to jump, sideways drag to seek and vertical drag
 * for brightness/volume.
 */
class ReaderActivity : Activity(), GestureOverlay.Listener {

    private lateinit var pager: ViewPager2
    private lateinit var adapter: ReaderAdapter
    private lateinit var chromeTop: View
    private lateinit var chromeBottom: LinearLayout
    private lateinit var hud: TextView
    private lateinit var loading: ProgressBar
    private lateinit var seekBar: SeekBar
    private lateinit var timeLabel: TextView
    private lateinit var btnPlay: ImageView
    private lateinit var btnSpeed: TextView
    private lateinit var btnPip: ImageView
    private lateinit var titleView: TextView
    private lateinit var counterView: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val resolver = java.util.concurrent.Executors.newFixedThreadPool(2)
    private var items: List<MediaItem> = emptyList()

    /** One retry on the other host per page, so a broken clip cannot loop. */
    private var triedAlternate = false
    /** Whether the album's own gallery record has been tried for this clip. */
    private var triedGallery = false

    /** And one without a Referer, which some CDNs require to be absent. */
    private var triedNoReferer = false
    private var index = 0
    private var player: ExoPlayer? = null
    private var videoAspect: Rational? = null
    private var controlsVisible = true
    private var gestureSeekBase = -1L
    private var gestureVolumeBase = -1
    private var gestureBrightnessBase = -1f
    private var speed = 1f
    private var dragging = false
    /** Picture state for the clip on screen: used to tell "buffering" from "black". */
    private var renderedFirstFrame = false
    private var sawVideoTrack = false
    private var softwareOnly = false
    private var softwareRetried = false
    /** A cache that failed once is left out, so playback still has a plain path. */
    private var cacheDisabled = false
    /** True while a clip is being fetched for another app. */
    private var savingClip = false
    /** True while the player is reading the copy on the phone rather than the site. */
    private var playingLocal = false
    /** A saved file that failed once is not tried again for this page. */
    private var localRefused = false
    /** Set once the item page has been re-read because its saved file was unusable. */
    private var resolvedAfterDrop = false
    /** Set once the server has been asked what the file actually is. */
    private var triedProbe = false
    /** Set once the clip has been handed to the phone's own player. */
    private var triedHandoff = false
    /** A mime the server stated, used for the next prepare. */
    private var probedMime: String? = null
    /** How many watchdog rounds a clip has spent buffering without a first frame. */
    private var bufferingWaits = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("reader-screen")
        setContentView(R.layout.activity_reader)
        items = AlbumBus.readerItems
        if (items.isEmpty()) {
            finish()
            return
        }
        index = AlbumBus.readerIndex.coerceIn(0, items.size - 1)

        pager = findViewById(R.id.pager)
        chromeTop = findViewById(R.id.chromeTop)
        chromeBottom = findViewById(R.id.chromeBottom)
        hud = findViewById(R.id.hud)
        loading = findViewById(R.id.loading)
        seekBar = findViewById(R.id.seek)
        timeLabel = findViewById(R.id.time)
        btnPlay = findViewById(R.id.btnPlay)
        btnSpeed = findViewById(R.id.btnSpeed)
        btnPip = findViewById(R.id.btnPip)
        titleView = findViewById(R.id.readerTitle)
        counterView = findViewById(R.id.readerCounter)

        titleView.text = AlbumBus.readerTitle.ifBlank { "HotPic album" }
        // Touch the album name to see who uploaded it, and to reach their profile.
        titleView.setOnClickListener { showUploader() }
        MediaCache.beginUse()
        buildPlayer()

        adapter = ReaderAdapter()
        pager.adapter = adapter
        pager.offscreenPageLimit = 1
        pager.setCurrentItem(index, false)
        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                index = position
                onPageChanged(position)
                preloadNeighbours(position)
            }
        })

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.btnSave).setOnClickListener { saveCurrent() }
        findViewById<ImageView>(R.id.btnMore).setOnClickListener { showMenu() }
        btnPlay.setOnClickListener { togglePlay() }
        btnSpeed.setOnClickListener { cycleSpeed() }
        btnPip.setOnClickListener { enterPip() }
        btnPip.visibility = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) View.VISIBLE else View.GONE

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) player?.seekTo(progress.toLong())
            }

            override fun onStartTrackingTouch(bar: SeekBar) {
                dragging = true
            }

            override fun onStopTrackingTouch(bar: SeekBar) {
                dragging = false
            }
        })

        onPageChanged(index)
        preloadNeighbours(index)
        handler.post(ticker)
        if (!isVideoAt(index)) scheduleHide()
    }

    override fun onResume() {
        super.onResume()
        if (isVideoAt(index)) player?.playWhenReady = true
    }

    override fun onPause() {
        if (!isInPictureInPictureMode) player?.pause()
        super.onPause()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        resolver.shutdownNow()
        pager.adapter = null
        player?.release()
        player = null
        MediaCache.endUse()
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        DownloadFlow.handleResult(this, requestCode, grantResults)
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        if (isInPictureInPictureMode) {
            chromeTop.visibility = View.GONE
            chromeBottom.visibility = View.GONE
            hud.visibility = View.GONE
        } else {
            chromeTop.visibility = View.VISIBLE
            applyChrome()
        }
    }

    // ------------------------------------------------------------------ player

    private fun buildPlayer(software: Boolean = Settings.softwareVideo, noReferer: Boolean = false) {
        softwareOnly = software
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        val headers = HashMap<String, String>()
        // A CDN that refuses a foreign Referer answers 403, which the player reports as
        // HttpDataSourceException — indistinguishable from a dead link. The retry drops
        // this header entirely, which is a different request rather than the same one again.
        if (!noReferer) headers["Referer"] = referer
        headers["User-Agent"] = SiteEngine.USER_AGENT
        headers["Accept"] = "*/*"
        headers["Accept-Language"] = "en-US,en;q=0.9"

        // The player goes through the app's OkHttp client, so a network whose resolver
        // cannot see the media CDN still plays: same cookies, same headers, same
        // DNS-over-HTTPS fallback as the thumbnails and downloads.
        val http: androidx.media3.datasource.DataSource.Factory =
            OkHttpDataSource.Factory(headers, SiteEngine.USER_AGENT)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(15000, 60000, 1000, 2000)
            .build()

        // Software decoders as a fallback: some phone-shot clips only play when the
        // hardware path is refused, and a black video with running audio is exactly
        // what a failed decoder looks like.
        val renderers = DefaultRenderersFactory(this)
            .setEnableDecoderFallback(true)
        if (software) {
            // Only the platform's own (c2.android / OMX.google) decoders. Slower, but
            // it draws picture on phones whose hardware decoder advertises a format
            // it cannot actually render.
            renderers.setMediaCodecSelector { mimeType, requiresSecure, requiresTunneling ->
                val all = MediaCodecSelector.DEFAULT
                    .getDecoderInfos(mimeType, requiresSecure, requiresTunneling)
                val soft = all.filter { info: MediaCodecInfo -> info.softwareOnly }
                if (soft.isNotEmpty()) soft else all
            }
        }
        // A file on the phone (a saved album) is opened through DefaultDataSource, which
        // knows how to read `file://` and `content://` and only hands http(s) to the app's
        // OkHttp source. Without this wrapper the player pushed a `file://` URI through an
        // HTTP client, which threw IllegalArgumentException — reported to the user as the
        // very unhelpful "UnexpectedLoaderException".
        val sources = if (cacheDisabled) {
            DefaultMediaSourceFactory(androidx.media3.datasource.DefaultDataSource.Factory(this, http))
        } else {
            DefaultMediaSourceFactory(
                MediaCache.wrap(androidx.media3.datasource.DefaultDataSource.Factory(this, http))
            )
        }
        val built = ExoPlayer.Builder(this, renderers)
            .setMediaSourceFactory(sources)
            .setLoadControl(loadControl)
            .build()
        built.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                updatePlayUi()
                updateLoading()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updatePlayUi()
                if (isPlaying) scheduleHide() else handler.removeCallbacks(hideChrome)
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    videoAspect = Rational(videoSize.width, videoSize.height)
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                for (group in tracks.groups) {
                    if (group.type != C.TRACK_TYPE_VIDEO) continue
                    for (track in 0 until group.length) {
                        if (!group.isTrackSupported(track)) continue
                        sawVideoTrack = true
                        val format = group.getTrackFormat(track)
                        VideoLog.track(
                            "${format.sampleMimeType ?: "?"} ${format.codecs ?: "?"} " +
                                "${format.width}x${format.height}"
                        )
                    }
                }
            }

            /** The moment a picture exists; until this fires the surface is black. */
            override fun onRenderedFirstFrame() {
                renderedFirstFrame = true
                VideoLog.firstFrame()
                handler.removeCallbacks(frameWatchdog)
                handler.removeCallbacks(stallWatchdog)
                hideIssue()
            }

            override fun onPlayerError(error: PlaybackException) {
                updateLoading()
                handler.removeCallbacks(frameWatchdog)
                handler.removeCallbacks(stallWatchdog)
                if (playingLocal) {
                    // The file on the phone is the problem, not the network.
                    playingLocal = false
                    localRefused = true
                    val item = items.getOrNull(index)
                    val bad = if (item == null) null else {
                        Offline.localFor(item.url) ?: Offline.localFor(item.page)
                    }
                    if (bad != null) Offline.markBroken(bad)
                    if (item != null) {
                        VideoLog.failure("saved file failed to play — reading it from the site")
                        startPlayback(item)
                        return
                    }
                }
                if (!cacheDisabled && error.cause?.javaClass?.name?.contains("Cache", true) == true) {
                    // Retrying over the network alone is better than no playback at all.
                    cacheDisabled = true
                    CrashGuard.note("video-cache-bypassed")
                }
                val reason = error.cause?.javaClass?.simpleName ?: error.javaClass.simpleName
                VideoLog.failure("$reason (code ${error.errorCode})")
                val itemNow = items.getOrNull(index)
                // "This video fails" is usually one of two things: the file is not what its
                // address promised, or the phone has no decoder for it. Both are answered
                // without asking the user to try again.
                if (MediaTypes.isDecoderProblem(error.errorCode) && itemNow != null) {
                    // 1. What did the server actually send?
                    if (!triedProbe) {
                        triedProbe = true
                        probeMimeThenRetry(itemNow)
                        return
                    }
                    // 2. Hand it to the phone's own player, which uses a different engine
                    //    (and honours formats the in-app decoder list does not list).
                    if (!triedHandoff) {
                        triedHandoff = true
                        CrashGuard.note("video-handoff")
                        VideoLog.failure("handing the clip to the phone's player")
                        handOff(itemNow)
                        return
                    }
                }
                // The site lists media on its own host but serves it from a CDN (and the
                // other way round). A refusal on one host is often a working file on the
                // other, so try that before telling the user the clip is broken.
                val current = items.getOrNull(index)
                if (!triedAlternate && current != null) {
                    val alternate = Trust.cdnVariant(current.url) ?: Trust.originalVariant(current.url)
                    if (alternate != null && alternate != current.url) {
                        triedAlternate = true
                        CrashGuard.note("video-alternate-host")
                        VideoLog.failure("retrying on the other host")
                        startPlayback(current.copy(url = alternate))
                        return
                    }
                }
                if (!triedNoReferer && current != null) {
                    triedNoReferer = true
                    CrashGuard.note("video-no-referer")
                    VideoLog.failure("retrying without a referer")
                    rebuildPlayerWithoutReferer()
                    startPlayback(current)
                    return
                }
                // Last resort that is not the user's problem: the file the album itself
                // listed for this position, even if this item's page disagreed.
                if (!triedGallery) {
                    val own = Repository.galleryFileAt(AlbumBus.readerPageUrl, index)
                    if (own != null && own != current?.url) {
                        triedGallery = true
                        CrashGuard.note("video-gallery-fallback")
                        VideoLog.failure("retrying with the album's own file")
                        startPlayback((current ?: itemForFallback(own)).copy(url = own))
                        return
                    }
                }
                val host = Trust.hostOf(current?.url)
                val detail = if (host != null && HostResolver.state(host) == "failed") {
                    "The site's media host ($host) has no address on this network — the system " +
                        "resolver, Google, Cloudflare and Quad9 all answered nothing. That is the " +
                        "site's storage being unreachable, not the clip being broken. Open it in " +
                        "the site view to confirm."
                } else {
                    "This clip won't play here ($reason).\nThe link may have expired, or the " +
                        "format isn't supported."
                }
                showIssue(detail)
            }
        })
        player = built
    }

    private fun isVideoAt(position: Int): Boolean = items.getOrNull(position)?.isVideo == true

    /**
     * Fetches the pictures either side of this one at full size, because that is what a
     * swipe draws next. Without it the neighbour starts its request only after the swipe,
     * which is exactly the half-second of empty screen people call "slow".
     */
    private fun preloadNeighbours(position: Int) {
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        // Two ahead (a fast swipe usually goes one further than expected) and one back.
        for (offset in intArrayOf(1, 2, -1)) {
            val neighbour = items.getOrNull(position + offset) ?: continue
            if (neighbour.isVideo) continue
            val url = Trust.originalVariant(neighbour.url) ?: neighbour.url
            if (!Trust.isMediaUrl(url)) continue
            Thumbs.prefetch(url, referer)
        }
    }

    /** Only the page the user is looking at may own the player's surface. */
    private fun attachPlayer(position: Int, attempt: Int = 0) {
        val built = player ?: return
        if (position != index) return
        val recycler = pager.getChildAt(0) as? androidx.recyclerview.widget.RecyclerView
        val holder = recycler?.findViewHolderForAdapterPosition(position) as? VideoHolder
        if (holder == null) {
            // The page may still be laying out; without a surface the audio plays
            // while the picture has nowhere to go, so keep asking briefly.
            if (attempt < 4) handler.postDelayed({ attachPlayer(position, attempt + 1) }, 120L)
            return
        }
        holder.attach(built)
    }

    private fun onPageChanged(position: Int) {
        index = position
        counterView.text = String.format(Locale.US, "%d / %d", position + 1, items.size)
        val item = items.getOrNull(position)
        if (item == null) {
            finish()
            return
        }
        if (item.isVideo) {
            attachPlayer(position)
            pager.post { attachPlayer(position) }
            softwareRetried = false
            prepare(item)
            chromeBottom.visibility = if (controlsVisible) View.VISIBLE else View.GONE
            loading.visibility = View.VISIBLE
        } else {
            player?.pause()
            chromeBottom.visibility = View.GONE
            loading.visibility = View.GONE
            if (!controlsVisible) applyChrome()
        }
        prefetchNeighbours(position)
    }

    /**
     * Album grids only give thumbnails; the real file is on the item page. Resolve it
     * off the UI thread before showing or playing, and fall back to what we have.
     */
    private fun resolveItem(item: MediaItem, onReady: (MediaItem) -> Unit) {
        val page = item.page
        if (!item.provisional || page == null) {
            onReady(item)
            return
        }
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        try {
            resolver.execute {
                val hit = ItemResolver.resolve(page, referer)
                val ready = if (hit != null) {
                    item.copy(url = hit.url, kind = hit.kind, provisional = false)
                } else {
                    item
                }
                handler.post { onReady(ready) }
            }
        } catch (error: Throwable) {
            // Activity is going away; show what we already have.
            onReady(item)
        }
    }

    /**
     * Replaces the player with one that sends no Referer, keeping the page on screen.
     *
     * Header choice lives in the data source, so the only way to change it is a new
     * player; the visible holder is re-pointed at it before playback restarts.
     */
    private fun rebuildPlayerWithoutReferer() {
        val old = player
        player = null
        try {
            old?.release()
        } catch (error: Throwable) {
            CrashGuard.note("video-release-failed")
        }
        buildPlayer(softwareOnly, noReferer = true)
        attachPlayer(index)
    }

    private fun prepare(item: MediaItem) {
        localRefused = false
        resolvedAfterDrop = false
        triedProbe = false
        triedHandoff = false
        probedMime = null
        triedAlternate = false
        triedNoReferer = false
        triedGallery = false
        loading.visibility = View.VISIBLE
        val position = index
        // A saved album needs no page read: the file is on the phone, and the page that
        // would say so is exactly what an offline app cannot fetch.
        if (Offline.localFor(item.url) != null || Offline.localFor(item.page) != null) {
            startPlayback(item)
            return
        }
        resolveItem(item) { ready ->
            if (index != position) return@resolveItem
            startPlayback(ready)
        }
    }

    /** Asks the server for the real content type, then plays again with it stated. */
    private fun probeMimeThenRetry(item: MediaItem) {
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        setIssueText("Checking what kind of file this is…")
        try {
            resolver.execute {
                val probed = try {
                    MediaTypes.probe(item.url, referer)
                } catch (error: Throwable) {
                    null
                }
                handler.post {
                    if (isFinishing || isDestroyed) return@post
                    val declared = probed
                    val promised = MediaTypes.of(item.url)
                    if (declared != null && declared != promised) {
                        VideoLog.note("server says $declared")
                        probedMime = declared
                        hideIssue()
                        startPlayback(item)
                        return@post
                    }
                    // Nothing new to learn: go straight to the second engine.
                    if (!triedHandoff) {
                        triedHandoff = true
                        CrashGuard.note("video-handoff")
                        handOff(item)
                    } else {
                        showIssue(
                            "This clip's format isn't supported here" +
                                (if (declared != null) " ($declared)" else "") +
                                ".\nThe phone's own player may open it — use \"Another app\"."
                        )
                    }
                }
            }
        } catch (error: Throwable) {
            handOff(item)
        }
    }

    /**
     * The second engine: save the clip with the right headers and open it in whatever
     * player the phone has.
     *
     * The in-app player has one decoder pipeline; the system one has another (and the
     * user may well have VLC). A clip that will not play here frequently plays there, and
     * that is a better answer than a black screen with a button.
     */
    private fun handOff(item: MediaItem) {
        if (savingClip) return
        if (item.isStreamManifest()) {
            showIssue("A streaming clip can only be played here, and this one won't start.")
            return
        }
        setIssueText("Opening this clip with your phone's player…")
        savingClip = true
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        Clips.fetch(
            context = this,
            item = item,
            referer = referer,
            position = index,
            progress = { written, total -> setIssueText(Clips.caption(written, total)) },
            done = { file ->
                savingClip = false
                VideoLog.note("handoff ready: ${file.name}")
                launchClip(file, item)
            },
            fail = { message ->
                savingClip = false
                VideoLog.failure("handoff: $message")
                showIssue(
                    "This clip can't be played on this phone ($message).\n" +
                        "The phone's own player could not open it either."
                )
            }
        )
    }

    private fun startPlayback(item: MediaItem, startAt: Long = 0L) {
        val built = player ?: return
        bufferingWaits = 0
        // An album kept offline plays from the phone; no CDN, no referer, no network.
        // The file is looked up by its address and by the item page it belongs to, so an
        // item that was never resolved still finds its own file.
        var kept = if (localRefused) null else Offline.localFor(item.url) ?: Offline.localFor(item.page)
        if (kept != null && item.isVideo && !MediaSniff.isPlayableVideo(kept)) {
            // The file on the phone is a poster, not a clip: some item pages answer with
            // the preview image, and that image was what got saved. Playing it shows the
            // picture with a 0:00 duration and no error at all. Throw it away, mark the
            // album for repair, and read the real file from the site instead.
            VideoLog.failure("saved file is not a video (${kept.name}) — dropped")
            Offline.markBroken(kept)
            kept = null
            // The tile may still be unresolved, in which case its address is the poster
            // too. Reading the item page again is the only way to reach the real clip.
            if (!resolvedAfterDrop && item.provisional && item.page != null) {
                resolvedAfterDrop = true
                loading.visibility = View.VISIBLE
                val at = index
                resolveItem(item) { ready ->
                    if (index != at) return@resolveItem
                    startPlayback(ready)
                }
                return
            }
        }
        if (kept != null) {
            playingLocal = true
            loading.visibility = View.VISIBLE
            renderedFirstFrame = false
            sawVideoTrack = false
            hideIssue()
            VideoLog.start("offline:${kept.name}")
            val uri = android.net.Uri.fromFile(kept)
            built.setMediaItem(ExoItem.Builder().setUri(uri).build())
            if (startAt > 0) built.seekTo(startAt)
            built.prepare()
            built.playWhenReady = true
            armWatchdog()
            armStallWatchdog()
            return
        }
        playingLocal = false
        // A "video" whose address ends in .jpg/.webp is a page's preview image, not a
        // clip: handing it to the player only produces a decoder error that reads like a
        // broken file. Say what actually happened instead.
        val playable = Trust.repairCdn(item.url) ?: item.url
        if (item.isVideo && PICTURE_EXTENSION.containsMatchIn(playable)) {
            // Some item pages answer with the clip's poster instead of the clip. The album
            // page itself still lists the real file, so play that rather than giving up.
            val fallback = Repository.galleryFileAt(AlbumBus.readerPageUrl, index)
            if (!triedGallery && fallback != null && !PICTURE_EXTENSION.containsMatchIn(fallback)) {
                triedGallery = true
                VideoLog.failure("resolved to a picture; playing the album's own file")
                startPlayback(item.copy(url = fallback))
                return
            }
            VideoLog.failure("resolved to a picture: ${item.url}")
            showIssue(
                "This clip's address came back as a picture, so there is nothing to play.\n" +
                    "Try again, or open the page in the site view."
            )
            return
        }
        val earlyMime = probedMime ?: MediaTypes.of(playable)
        if (earlyMime != null && !MediaTypes.playableInApp(playable, earlyMime) && !triedHandoff) {
            triedHandoff = true
            VideoLog.failure("container not handled in-app ($earlyMime)")
            CrashGuard.note("video-handoff-container")
            handOff(item)
            return
        }
        loading.visibility = View.VISIBLE
        renderedFirstFrame = false
        sawVideoTrack = false
        hideIssue()
        VideoLog.start(playable)
        val exo = ExoItem.Builder().setUri(playable)
        // Say what the file is instead of making the player guess. A `.mp4` behind
        // `?download=1`, a `.mov` that is really an MP4 and a segment served as
        // octet-stream are all things the sniffer gets wrong and an explicit mime fixes.
        val mime = earlyMime
        if (mime != null) {
            exo.setMimeType(mime)
        } else if (playable.contains(".m3u8", ignoreCase = true)) {
            exo.setMimeType(MimeTypes.APPLICATION_M3U8)
        }
        built.setMediaItem(exo.build())
        if (startAt > 0) built.seekTo(startAt)
        built.prepare()
        built.playWhenReady = true
        armWatchdog()
        armStallWatchdog()
    }

    /**
     * Catches the clip that never starts at all.
     *
     * A picture handed to the player — a saved poster, or an item page that answered with
     * one — reaches READY with no duration and no position, so nothing here is buffering
     * and nothing is slow: it is already over. The frame watchdog cannot see this, because
     * it only judges a clip that is actually playing. Six seconds of that is long enough.
     */
    private fun armStallWatchdog() {
        handler.removeCallbacks(stallWatchdog)
        handler.postDelayed(stallWatchdog, 6000L)
    }

    private val stallWatchdog: Runnable = Runnable {
        val built = player ?: return@Runnable
        if (!isVideoAt(index)) return@Runnable
        if (renderedFirstFrame || sawVideoTrack) return@Runnable
        if (built.playbackState == Player.STATE_BUFFERING) {
            // Buffering is not a failure *yet* - but it used to be rescheduled forever, so
            // a clip whose bytes never arrive showed a spinner and nothing else, for as
            // long as the screen stayed open. Six rounds is eighteen seconds: past that,
            // something is wrong and the ladder runs.
            bufferingWaits++
            if (bufferingWaits <= BUFFERING_ROUNDS) {
                handler.postDelayed(stallWatchdog, 3000L)
                return@Runnable
            }
            bufferingWaits = 0
            val stuck = items.getOrNull(index) ?: return@Runnable
            VideoLog.failure("buffering for ${(BUFFERING_ROUNDS + 1) * 3}s, no frame")
            escalateStalled(stuck)
            return@Runnable
        }
        if (built.playbackState != Player.STATE_READY && built.playbackState != Player.STATE_IDLE) {
            return@Runnable
        }
        if (built.currentPosition > 400) return@Runnable
        handler.removeCallbacks(frameWatchdog)
        val item = items.getOrNull(index) ?: return@Runnable
        VideoLog.failure("stalled: state ${built.playbackState}, duration ${built.duration}")
        if (playingLocal) {
            // The copy on the phone is what failed; the site may still have the clip.
            playingLocal = false
            localRefused = true
            val bad = Offline.localFor(item.url) ?: Offline.localFor(item.page)
            if (bad != null) Offline.markBroken(bad)
            VideoLog.failure("local file stalled — reading it from the site")
            startPlayback(item)
            return@Runnable
        }
        if (!triedGallery) {
            val own = Repository.galleryFileAt(AlbumBus.readerPageUrl, index)
            if (own != null && own != item.url) {
                triedGallery = true
                VideoLog.failure("stalled — trying the album's own file")
                startPlayback(item.copy(url = own, provisional = false))
                return@Runnable
            }
        }
        showIssue(
            "This clip's address came back as a picture, so there is nothing to play.\n" +
                "Re-save the album, or open the page in the site view."
        )
    }

    /**
     * A clip that will never start: try the other host, then no Referer, then the phone's
     * own player - instead of waiting for a timeout that never fires.
     */
    private fun escalateStalled(item: MediaItem) {
        if (!triedAlternate) {
            val alternate = Trust.cdnVariant(item.url) ?: Trust.originalVariant(item.url)
            if (alternate != null && alternate != item.url) {
                triedAlternate = true
                CrashGuard.note("video-alternate-host")
                VideoLog.failure("stalled on ${Trust.hostOf(item.url)} - trying ${Trust.hostOf(alternate)}")
                startPlayback(item.copy(url = alternate))
                return
            }
        }
        if (!triedNoReferer) {
            triedNoReferer = true
            CrashGuard.note("video-no-referer")
            VideoLog.failure("stalled - retrying without a referer")
            rebuildPlayerWithoutReferer()
            startPlayback(item)
            return
        }
        if (!triedProbe) {
            triedProbe = true
            probeMimeThenRetry(item)
            return
        }
        if (!triedHandoff) {
            triedHandoff = true
            CrashGuard.note("video-handoff-stalled")
            VideoLog.failure("stalled - handing the clip to the phone's player")
            handOff(item)
            return
        }
        val host = Trust.hostOf(item.url)
        showIssue(
            "This clip never starts downloading" +
                (if (host != null) " from $host" else "") +
                ".\nThe file may be gone, or the media host unreachable on this network."
        )
    }

    // ---------------------------------------------------------- picture check

    /**
     * Audio without picture is the one failure that looks like a frozen app: the
     * player reports playing, the surface stays black and nothing ever complains.
     * This watchdog catches exactly that and does something about it.
     */
    private fun armWatchdog() {
        handler.removeCallbacks(frameWatchdog)
        handler.postDelayed(frameWatchdog, 3200L)
    }

    private val frameWatchdog: Runnable = Runnable { checkPicture() }

    private fun checkPicture() {
        val built = player ?: return
        if (!isVideoAt(index) || renderedFirstFrame) return
        if (!built.isPlaying) return
        if (built.playbackState != Player.STATE_READY) return
        // Only judge a clip that is really running; a slow start is not a failure.
        if (built.currentPosition < 900) {
            handler.postDelayed(frameWatchdog, 1400L)
            return
        }
        // Nothing to draw is a decode problem, not a missing surface: retry once with
        // the platform decoders, then say so instead of staying black and silent.
        if (!softwareRetried) {
            softwareRetried = true
            switchToSoftware()
            return
        }
        VideoLog.failure("playing with no picture after 3s (software=$softwareOnly)")
        if (!sawVideoTrack) {
            showIssue("This file has no picture track — the site served it without video.")
        } else {
            showIssue(
                "This clip's picture can't be decoded on this phone.\n" +
                    "Sound plays, the frame stays black. Try another app from here."
            )
        }
    }

    private fun switchToSoftware() {
        VideoLog.note("no frame yet — retrying with software decoders")
        val position = player?.currentPosition ?: 0L
        toast("No picture — trying software decoding")
        rebuildPlayer(software = true, startAt = position)
    }

    /** Replaces the player without touching the pager, keeping the play position. */
    private fun rebuildPlayer(software: Boolean = softwareOnly, startAt: Long = 0L) {
        val old = player
        player = null
        try {
            old?.release()
        } catch (error: Throwable) {
            CrashGuard.note("player-release-failed")
        }
        buildPlayer(software)
        attachPlayer(index)
        pager.post { attachPlayer(index) }
        val item = items.getOrNull(index) ?: return
        if (item.isVideo) startPlayback(item, startAt)
    }

    private fun retryVideo() {
        hideIssue()
        softwareRetried = false
        localRefused = false
        // "Try again" is a fresh start: the whole ladder runs again.
        triedAlternate = false
        triedNoReferer = false
        rebuildPlayer(software = softwareOnly, startAt = player?.currentPosition ?: 0L)
        toast("Retrying")
    }

    /** A bare item for the gallery fallback when nothing else is known. */
    private fun itemForFallback(url: String): MediaItem = MediaItem(url = url, kind = KIND_VIDEO)

    private fun showIssue(text: String) {
        val recycler = pager.getChildAt(0) as? RecyclerView
        val holder = recycler?.findViewHolderForAdapterPosition(index) as? VideoHolder
        if (holder != null) {
            holder.showIssue(text)
        } else {
            toast(text.lineSequence().firstOrNull().orEmpty())
        }
    }

    private fun hideIssue() {
        val recycler = pager.getChildAt(0) as? RecyclerView ?: return
        (recycler.findViewHolderForAdapterPosition(index) as? VideoHolder)?.hideIssue()
    }

    /**
     * Last resort: fetch the clip with the right headers and hand the file to whatever
     * player the phone has. A plain remote link is not enough — the media host needs
     * the HotPic referer, which no external app sends.
     */
    private fun openExternally() {
        val item = items.getOrNull(index) ?: return
        if (savingClip) return
        if (item.isStreamManifest()) {
            toast("A streaming clip can't be handed to another app")
            return
        }
        savingClip = true
        setIssueText("Saving the clip for your gallery app…")
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        Clips.fetch(
            context = this,
            item = item,
            referer = referer,
            position = index,
            progress = { written, total -> setIssueText(Clips.caption(written, total)) },
            done = { file ->
                savingClip = false
                launchClip(file, item)
            },
            fail = { message ->
                savingClip = false
                VideoLog.failure("clip handoff: $message")
                setIssueText("Couldn't save the clip ($message).\nOpening the link instead.")
                openRemote(item)
            }
        )
    }

    private fun launchClip(file: java.io.File, item: MediaItem) {
        handler.post {
            try {
                val intent = Intent(Intent.ACTION_VIEW)
                    .setDataAndType(Clips.uri(this, file), MediaTypes.of(item.url) ?: item.mimeType())
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                startActivity(intent)
                hideIssue()
            } catch (error: Throwable) {
                toast("No video app answered")
                openRemote(item)
            }
        }
    }

    /** Plain remote link: works only when the host does not insist on a referer. */
    private fun openRemote(item: MediaItem) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(item.url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (error: Throwable) {
            toast("No video app answered")
        }
    }

    /** Rewrites the text on the video's problem panel (any thread). */
    private fun setIssueText(text: String) {
        handler.post {
            val recycler = pager.getChildAt(0) as? RecyclerView
            val holder = recycler?.findViewHolderForAdapterPosition(index) as? VideoHolder
            holder?.showIssue(text)
        }
    }

    private fun prefetchNeighbours(position: Int) {
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        for (offset in listOf(1, -1, 2)) {
            val neighbour = items.getOrNull(position + offset) ?: continue
            if (neighbour.isVideo) continue
            Thumbs.prefetch(neighbour.url, referer)
        }
    }

    private fun showUploader() {
        val author = Repository.cached(AlbumBus.readerPageUrl)?.author
        if (author == null) {
            toast("This album doesn't name its uploader")
            return
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(author.name)
            .setMessage("Uploaded this album.\n\n" + author.url)
            .setPositiveButton("View profile") { _, _ ->
                startActivity(
                    Intent(this, HomeActivity::class.java)
                        .putExtra(HomeActivity.EXTRA_SECTION, author.url)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                )
            }
            .setNeutralButton("Copy link") { _, _ ->
                val clipboard = getSystemService(ClipboardManager::class.java)
                clipboard?.setPrimaryClip(ClipData.newPlainText("HotPic", author.url))
                toast("Copied")
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun togglePlay() {
        val built = player ?: return
        if (built.isPlaying) built.pause() else {
            if (built.playbackState == Player.STATE_IDLE || built.playbackState == Player.STATE_ENDED) {
                val item = items.getOrNull(index)
                if (item != null) prepare(item)
            } else {
                built.play()
            }
        }
        updatePlayUi()
    }

    private fun cycleSpeed() {
        speed = when (speed) {
            1f -> 1.25f
            1.25f -> 1.5f
            1.5f -> 2f
            2f -> 0.5f
            else -> 1f
        }
        player?.setPlaybackSpeed(speed)
        btnSpeed.text = if (speed == speed.toInt().toFloat()) "${speed.toInt()}x" else "${speed}x"
    }

    private fun enterPip() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val aspect = videoAspect ?: Rational(16, 9)
        val params = PictureInPictureParams.Builder()
            .setAspectRatio(aspect)
            .build()
        try {
            enterPictureInPictureMode(params)
        } catch (error: Exception) {
            toast("Picture in picture isn't available")
        }
    }

    private fun updatePlayUi() {
        val built = player
        val playing = built?.isPlaying == true
        btnPlay.setImageResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play)
        val holder = (pager.getChildAt(0) as? RecyclerView)?.findViewHolderForAdapterPosition(index)
        if (holder is VideoHolder) holder.setPlaying(playing)
    }

    private fun updateLoading() {
        val built = player ?: return
        val busy = built.playbackState == Player.STATE_BUFFERING || built.playbackState == Player.STATE_IDLE
        loading.visibility = if (busy && isVideoAt(index)) View.VISIBLE else View.GONE
    }

    private fun updateProgress() {
        val built = player ?: return
        if (!isVideoAt(index)) return
        val duration = built.duration.coerceAtLeast(0)
        if (duration > 0 && !dragging && seekBar.max != duration.toInt()) {
            seekBar.max = duration.toInt()
        }
        if (!dragging) {
            seekBar.progress = built.currentPosition.coerceIn(0, seekBar.max.toLong()).toInt()
        }
        timeLabel.text = "${format(built.currentPosition)} / ${format(duration)}"
        updateLoading()
    }

    private val ticker = object : Runnable {
        override fun run() {
            updateProgress()
            handler.postDelayed(this, 500)
        }
    }

    // ------------------------------------------------------------------ chrome

    private fun toggleChrome() {
        controlsVisible = !controlsVisible
        applyChrome()
    }

    private fun applyChrome() {
        val video = isVideoAt(index)
        fade(chromeTop, controlsVisible)
        fade(chromeBottom, controlsVisible && video)
        if (controlsVisible) scheduleHide() else handler.removeCallbacks(hideChrome)
    }

    /**
     * Shows or hides a bar by fading it.
     *
     * `visibility = GONE` on a tap produced the hard cut between "controls" and "picture"
     * that reads as flicker. 150 ms of alpha is the same information without the blink.
     */
    private fun fade(view: View, show: Boolean) {
        view.animate().cancel()
        if (show) {
            if (view.visibility != View.VISIBLE || view.alpha < 1f) {
                view.visibility = View.VISIBLE
                view.alpha = 0f
                view.animate().alpha(1f).setDuration(150L).start()
            }
        } else if (view.visibility == View.VISIBLE) {
            view.animate().alpha(0f).setDuration(130L).start()
            handler.postDelayed({ if (!controlsVisible) view.visibility = View.GONE }, 140L)
        }
    }

    private fun scheduleHide() {
        handler.removeCallbacks(hideChrome)
        if (isVideoAt(index)) handler.postDelayed(hideChrome, 3500)
    }

    private val hideChrome = Runnable {
        if (player?.isPlaying == true) {
            controlsVisible = false
            fade(chromeTop, false)
            fade(chromeBottom, false)
        }
    }

    private fun showHud(text: String) {
        hud.text = text
        hud.visibility = View.VISIBLE
        handler.removeCallbacks(hideHud)
        handler.postDelayed(hideHud, 900)
    }

    private val hideHud = Runnable { hud.visibility = View.GONE }

    private fun saveCurrent() {
        val item = items.getOrNull(index) ?: return
        if (item.isStreamManifest()) {
            toast("Streaming videos can't be saved as a file")
            return
        }
        DownloadFlow.start(
            this,
            "${AlbumBus.readerTitle} – file",
            AlbumBus.readerPageUrl,
            listOf(item)
        )
    }

    private fun showMenu() {
        val item = items.getOrNull(index) ?: return
        val options = arrayOf("Copy link", "Open item page", "Open album page")
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("HotPic", item.url))
                        toast("Copied")
                    }
                    1 -> item.page?.let { openBrowser(it) } ?: toast("No page link for this item")
                    2 -> openBrowser(AlbumBus.readerPageUrl)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun openBrowser(url: String) {
        if (!Trust.isSiteUrl(url)) {
            toast("That link isn't on HotPic")
            return
        }
        startActivity(Intent(this, BrowserActivity::class.java).putExtra(BrowserActivity.EXTRA_URL, url))
    }

    // ------------------------------------------------------------------ gestures

    override fun onTap() {
        val built = player
        if (built != null && isVideoAt(index) && !built.isPlaying) {
            // Tapping a stopped clip means "play it" — the chrome is a second thought.
            togglePlay()
            return
        }
        toggleChrome()
    }

    override fun onDoubleTap(x: Float) {
        val built = player ?: return
        if (!isVideoAt(index)) return
        val delta = if (x < pager.width / 2f) -10000 else 10000
        val target = (built.currentPosition + delta).coerceIn(0, built.duration.coerceAtLeast(0))
        built.seekTo(target)
        showHud(if (delta < 0) "« 10s" else "10s »")
    }

    override fun onSeek(totalMs: Long, finished: Boolean) {
        val built = player ?: return
        if (gestureSeekBase < 0) gestureSeekBase = built.currentPosition
        val target = (gestureSeekBase + totalMs).coerceIn(0, built.duration.coerceAtLeast(0))
        if (!finished) {
            showHud("${format(target)}  (${if (totalMs >= 0) "+" else "−"}${Math.abs(totalMs / 1000)}s)")
        } else {
            built.seekTo(target)
            gestureSeekBase = -1
            hideHud.run()
        }
    }

    override fun onVolume(deltaPercent: Float, finished: Boolean) {
        val audio = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (gestureVolumeBase < 0) gestureVolumeBase = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        val target = (gestureVolumeBase + (deltaPercent * max)).toInt().coerceIn(0, max)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        showHud("Volume ${(target * 100 / max.coerceAtLeast(1))}%")
        if (finished) gestureVolumeBase = -1
    }

    override fun onBrightness(deltaPercent: Float, finished: Boolean) {
        val attributes = window.attributes
        val current = if (attributes.screenBrightness < 0f) 0.5f else attributes.screenBrightness
        if (gestureBrightnessBase < 0) gestureBrightnessBase = current
        val target = (gestureBrightnessBase + deltaPercent).coerceIn(0.05f, 1f)
        attributes.screenBrightness = target
        window.attributes = attributes
        showHud("Brightness ${(target * 100).toInt()}%")
        if (finished) gestureBrightnessBase = -1f
    }

    // ------------------------------------------------------------------ adapter

    private inner class ReaderAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        override fun getItemCount(): Int = items.size

        override fun getItemViewType(position: Int): Int {
            return if (items[position].isVideo) TYPE_VIDEO else TYPE_PHOTO
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val inflater = LayoutInflater.from(parent.context)
            return if (viewType == TYPE_VIDEO) {
                VideoHolder(inflater.inflate(R.layout.item_reader_video, parent, false))
            } else {
                PhotoHolder(inflater.inflate(R.layout.item_reader_photo, parent, false))
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val item = items[position]
            when (holder) {
                is PhotoHolder -> holder.bind(item)
                is VideoHolder -> holder.bind(item)
            }
        }

        /**
         * The surface only exists once the page is attached to the window. Attaching
         * the player during bind alone left pages that were bound while offscreen
         * with a running audio track and no video surface at all.
         */
        override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
            super.onViewAttachedToWindow(holder)
            if (holder is VideoHolder && holder.bindingAdapterPosition == index) {
                holder.attach(player)
            }
        }

        override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
            if (holder is VideoHolder) holder.release()
            if (holder is PhotoHolder) holder.clear()
        }
    }

    private inner class PhotoHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val photo: ZoomImageView = view.findViewById(R.id.photo)
        private var boundUrl: String? = null

        fun bind(item: MediaItem) {
            photo.onTap = { toggleChrome() }
            photo.onDismiss = { finish() }
            boundUrl = item.url
            if (item.provisional) loading.visibility = View.VISIBLE
            resolveItem(item) { ready ->
                if (boundUrl != item.url) return@resolveItem
                val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
                Thumbs.load(photo, ready.url, Trust.originalVariant(ready.url), referer, 0) { bitmap ->
                    if (boundUrl != item.url) return@load
                    // The spinner used to be cleared only when a picture arrived, so a
                    // failed load left it turning over a black page for as long as the
                    // page stayed open - a picture that "fails" and never says so.
                    loading.visibility = View.GONE
                    if (bitmap != null) {
                        photo.setImageBitmap(bitmap)
                    } else {
                        VideoLog.failure("picture not loaded: ${ready.url}")
                        showHud("This picture didn't load")
                    }
                }
            }
        }

        fun clear() {
            photo.onTap = null
            photo.onDismiss = null
            boundUrl = null
            // A recycled page must not keep the previous photo behind whatever arrives
            // next: the zoom view would show the old picture under the new one.
            photo.setImageDrawable(null)
        }
    }

    private inner class VideoHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val playerView: PlayerView = view.findViewById(R.id.player)
        private val gestures: GestureOverlay = view.findViewById(R.id.gestures)
        private val badge: ImageView = view.findViewById(R.id.videoBadge)
        private val issue: LinearLayout = view.findViewById(R.id.videoIssue)
        private val issueText: TextView = view.findViewById(R.id.videoIssueText)
        private val issueRetry: Button = view.findViewById(R.id.videoRetry)
        private val issueExternal: Button = view.findViewById(R.id.videoExternal)

        fun bind(item: MediaItem) {
            playerView.useController = false
            playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            gestures.listener = this@ReaderActivity
            hideIssue()
            issueRetry.setOnClickListener { retryVideo() }
            issueExternal.setOnClickListener { openExternally() }
            // The big centre button is the obvious way to start a clip.
            badge.setOnClickListener {
                val built = player
                if (built == null) return@setOnClickListener
                if (!built.isPlaying) togglePlay()
            }
            // Bind happens for preloaded neighbours too; only the visible page takes
            // the surface, otherwise the picture lands on an offscreen view.
            if (bindingAdapterPosition == index) attach(player)
            setPlaying(player?.isPlaying == true)
        }

        fun attach(p: androidx.media3.exoplayer.ExoPlayer?) {
            if (playerView.player !== p) playerView.player = p
        }

        fun showIssue(text: String) {
            issueText.text = text
            issue.visibility = View.VISIBLE
        }

        fun hideIssue() {
            issue.visibility = View.GONE
        }

        fun setPlaying(playing: Boolean) {
            badge.visibility = if (playing) View.GONE else View.VISIBLE
        }

        fun release() {
            playerView.player = null
            gestures.listener = null
        }
    }

    private fun format(millis: Long): String {
        if (millis <= 0) return "0:00"
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%d:%02d", minutes, seconds)
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    companion object {
        /** Watchdog rounds (3 s each) a clip may spend buffering before it is a stall. */
        private const val BUFFERING_ROUNDS = 6

        private const val TYPE_PHOTO = 0
        private const val TYPE_VIDEO = 1
        private val PICTURE_EXTENSION =
            Regex("\\.(?:jpe?g|png|webp|gif|avif|bmp|jfif)$", RegexOption.IGNORE_CASE)
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Repository.kt`

```kotlin
package cc.hotpic.browser

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import org.jsoup.Jsoup
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * The app's memory of HotPic.
 *
 * One headless [SiteEngine] serves every screen, the home feed is kept in
 * order, and recently opened albums stay in an LRU so paging back and forth is
 * instant. Everything here runs on the main thread.
 */
object Repository {

    private const val SECTION_TTL_MS = 5L * 60L * 1000L

    private const val FEED_SCROLL_LIMIT = 8
    /** How long one "load more" may spend guessing addresses before giving up. */
    /** How long the paging lock may be held before it is treated as lost. */
    private const val PAGING_LEASE_MS = 25_000L
    private const val PAGE_BUDGET_MS = 12_000L
    /** The whole site-search sweep gets this long before it reports what it tried. */
    private const val SEARCH_BUDGET_MS = 15_000L
    private const val ALBUM_CACHE_SIZE = 24
    private const val MAX_ITEMS_TO_RESOLVE = 400
    /** Automatic retries of item pages that answered with nothing. */
    private const val MAX_RESOLVE_RETRIES = 3

    /** Pages an on-screen tile asked for ahead of the album's own queue. */
    private val urgentTargets: MutableSet<String> = Collections.synchronizedSet(HashSet<String>())
    private const val ENGINE_FALLBACK_MS = 30000L
    private const val MAX_ENGINE_RESOLVE = 24

    private val handler = Handler(Looper.getMainLooper())

    @Volatile
    private var engine: SiteEngine? = null

    private var appContext: Context? = null

    /** Human readable reason the engine could not be created, if any. */
    @Volatile
    var initError: String? = null
        private set

    val feed = ArrayList<AlbumCard>()
    var feedTitle: String = "HotPic"
        private set
    var feedUrl: String = Trust.HOME_URL
        private set
    var nav: Map<String, String> = emptyMap()
        private set

    private var feedScrolls = 0

    /** Where the home list continues, and which page we are on. */
    private var nextPageUrl: String? = null
    private var pageNumber = 1

    /**
     * The next home page, fetched quietly in advance.
     *
     * The list pages are server-rendered and the reader is usually a whole page away from
     * the bottom, so the page after the last one can be ready before it is asked for.
     * Nothing is shown from it until "load more": it is a warm cache, not a change.
     */
    private val pendingPages = ArrayDeque<FeedFetcher.Page>(2)
    private var warmingPage = false

    /**
     * True while the grid shows a *view* — bookmarks, a page read in the site view —
     * rather than one of the site's own paged lists.
     */
    private var feedIsView = false

    /**
     * What the list on screen is, and therefore what "more" means.
     *
     * Every caller of [loadMoreFeed] (the home grid, the album pager) used to get the
     * home list's next page, whatever was actually on screen: after a search, scrolling
     * to the bottom appended the front page's albums under the results. The source is
     * recorded when the list is installed, and the paging follows it.
     */
    enum class Source { HOME, SECTION, SEARCH, VIEW }

    private var feedSource = Source.HOME

    /** What the list on screen is, for screens that need to know how it pages. */
    val source: Source get() = feedSource

    /** The search address that answered, and where it continues. */
    private var searchBase: String? = null
    private var searchNext: String? = null
    private var searchPages = 0
    private var searchQuery: String = ""

    /** The same, per section: which page each open section is showing. */
    private val sectionPages = HashMap<String, Int>()
    private var feedLoading = false
    private var pagingSince = 0L

    /**
     * Takes the "a page is loading" lock, and breaks it when it has been held too long.
     *
     * Every paging call answers `false, null` while `feedLoading` is set, so a single
     * callback that never arrives - a thread that died, an engine job dropped during a
     * rotation - locked paging for the rest of the session: the grid simply stopped
     * growing and nothing on screen said why. A lease expires; a lock does not.
     */
    private fun beginPaging(): Boolean {
        val now = System.currentTimeMillis()
        if (feedLoading) {
            if (now - pagingSince < PAGING_LEASE_MS) return false
            CrashGuard.note("paging-lease-expired")
        }
        feedLoading = true
        pagingSince = now
        return true
    }
    private var feedError: String? = null

    private class Section(
        val title: String,
        val cards: List<AlbumCard>,
        val nav: Map<String, String>,
        val at: Long,
        /** The site's own next-page link for this list, when it has one. */
        val next: String? = null
    )

    /** Section pages already read, so tapping between categories is instant. */
    private val sections = object : LinkedHashMap<String, Section>(12, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Section>?): Boolean =
            size > 12
    }

    /** Sections that answered nothing; their chip is hidden instead of failing again. */
    private val deadSections = HashMap<String, Long>()

    /** A section that failed twice is skipped for a while, not forever. */
    private const val DEAD_FOR_MS = 10 * 60 * 1000L
    private val sectionFailures = HashMap<String, Int>()

    private var tagsSeen: List<TagLink> = emptyList()

    /** Tags the site exposed on the last page it loaded. */
    /**
     * Adds tags seen on a page to the list the app offers.
     *
     * The home page only advertises a few; every album page carries its own, and those are
     * what make the tag list useful instead of decorative.
     */
    fun learnTags(found: List<TagLink>) {
        if (found.isEmpty()) return
        val known = LinkedHashMap<String, TagLink>()
        for (tag in tagsSeen) known[tag.url] = tag
        var changed = false
        for (tag in found) {
            if (tag.url.isBlank() || tag.label.isBlank()) continue
            if (known.containsKey(tag.url)) continue
            known[tag.url] = tag
            changed = true
        }
        if (!changed) return
        tagsSeen = known.values.take(60)
        val snapshot = tagsSeen
        resolver.execute { FeedStore.saveTags(snapshot) }
    }

    fun tags(): List<TagLink> {
        if (tagsSeen.isNotEmpty()) return tagsSeen
        return engine?.tags.orEmpty()
    }

    /** Paging state, printed by the pager probe. */
    val pagerDebug: String
        get() = "page number: $pageNumber, next page url: ${nextPageUrl ?: "not known"}, " +
            "feed url: ${feedUrl.ifBlank { "-" }}"

    /** The hidden engine, for screens that need to ask the live page a question. */
    val engineHandle: SiteEngine? get() = engine

    fun isDeadSection(url: String): Boolean {
        val until = deadSections[url] ?: return false
        if (System.currentTimeMillis() < until) return true
        deadSections.remove(url)
        return false
    }

    data class Suggestion(
        val label: String,
        val subtitle: String,
        val query: String,
        val url: String?
    )

    /**
     * What the phone already knows about a query: its tags and the albums it has seen.
     * Suggestions are free — no request — which is what makes the search screen feel
     * instant even before anything is typed.
     */
    fun suggestions(text: String): List<Suggestion> {
        val needle = text.trim().lowercase()
        if (needle.isEmpty()) return emptyList()
        val out = ArrayList<Suggestion>()
        for (tag in tags()) {
            if (!tag.label.lowercase().contains(needle)) continue
            out.add(Suggestion(tag.label, "Tag on HotPic", tag.label, tag.url))
            if (out.size >= 6) break
        }
        val seen = HashSet<String>()
        val pools = ArrayList<Collection<AlbumCard>>()
        for (card in Bookmarks.all()) {
            if (!card.title.lowercase().contains(needle)) continue
            if (!seen.add(card.url)) continue
            out.add(Suggestion(card.title, "Bookmark", card.title, card.url))
        }
        pools.add(feed)
        for (section in sections.values) pools.add(section.cards)
        for (pool in pools) {
            for (card in pool) {
                if (!card.title.lowercase().contains(needle)) continue
                if (!seen.add(card.url)) continue
                out.add(Suggestion(card.title, "Album", card.title, card.url))
                if (out.size >= 16) break
            }
        }
        return out
    }

    private val albums = object : LinkedHashMap<String, AlbumPayload>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, AlbumPayload>?): Boolean {
            if (size <= ALBUM_CACHE_SIZE) return false
            // The side tables are keyed by the same addresses; leaving them behind was a
            // slow leak of one URL per album per session, plus a list of file URLs each.
            eldest?.let { entry ->
                forget(entry.key)
                forget(entry.value.pageUrl)
            }
            return true
        }
    }

    private fun forget(url: String) {
        galleryFiles.remove(url)
        resolved.remove(url)
        progress.remove(url)
        if (resolved.size > 400) resolved.clear()
    }

    private val waiting = HashMap<String, MutableList<(AlbumPayload?) -> Unit>>()
    private val prefetching = HashSet<String>()

    /** Item pages are read off the main thread; six at a time is plenty. */
    private val resolver = Executors.newFixedThreadPool(8)

    /**
     * Two more threads for a page the user is looking at right now.
     *
     * Without them a tile the user is staring at waits behind the 399 other pages of the
     * same album, which is what a blank grid after scrolling actually is.
     */
    private val urgent = Executors.newFixedThreadPool(2)

    /**
     * Album pages get their own threads.
     *
     * Resolving an album's item pages can queue hundreds of reads; when those shared the
     * pool with the album read itself, opening an album waited behind the resolution of
     * the album before it — "swipe, then wait, then reload". Four threads, separate.
     */
    private val albumsPool = Executors.newFixedThreadPool(4)

    /**
     * One thread for album-cache writes.
     *
     * A resolved album is rewritten several times while it fills in, and a payload of a
     * few hundred items is a few hundred kilobytes of JSON. Doing that on the main thread
     * (where `merge` runs) was a stutter per merge.
     */
    private val disk = Executors.newSingleThreadExecutor()
    private val resolving = HashSet<String>()
    private val resolved = HashSet<String>()
    private val progress = HashMap<String, Pair<Int, Int>>()
    private val albumListeners = CopyOnWriteArrayList<(String) -> Unit>()
    private val galleryFiles = HashMap<String, List<String>>()
    /** Search route learned from the site's own form, filled lazily. */
    @Volatile
    private var searchTemplate: String? = Settings.searchTemplate

    fun init(context: Context) {
        if (engine != null) return
        CrashGuard.note("repository-init")
        appContext = context.applicationContext
        try {
            SiteEngine.warmHosts()
            engine = SiteEngine(WebView(context))
            initError = null
            hydrate()
            // Learn the site's search form now, off the main thread, so the first search
            // is one request instead of a sweep of twelve guessed addresses.
            resolver.execute { rememberSearchTemplate() }
            // Which numbered CDN answers today: asked in the background and remembered, so
            // no grid, tile or clip ever waits on a DNS lookup to find out.
            Trust.refreshCdnHost()
        } catch (error: Throwable) {
            engine = null
            initError = "${error.javaClass.simpleName}: ${error.message ?: "no details"}"
        }
    }

    /** Paints the last feed from disk before any network request is made. */
    private fun hydrate() {
        if (feed.isNotEmpty()) return
        if (tagsSeen.isEmpty()) tagsSeen = try { FeedStore.tags() } catch (error: Throwable) { emptyList() }
        if (nav.isEmpty()) nav = try { FeedStore.nav() } catch (error: Throwable) { emptyMap() }
        val snapshot = try {
            FeedStore.last()
        } catch (error: Throwable) {
            null
        } ?: return
        feed.clear()
        feed.addAll(snapshot.cards)
        feedTitle = snapshot.title
        feedUrl = snapshot.url
        nav = if (snapshot.nav.isNotEmpty()) snapshot.nav else FeedStore.nav()
        sections[snapshot.url] = Section(snapshot.title, snapshot.cards, snapshot.nav, snapshot.at)
        tagsSeen = if (snapshot.tags.isNotEmpty()) snapshot.tags else FeedStore.tags()
        CrashGuard.note("feed-hydrated")
    }

    /**
     * Moves the engine WebView into a screen's hidden host.
     *
     * The engine only needs to be attached to a window for layout-sensitive
     * page scripts (lazy loading, scroll handlers); it is always invisible.
     */
    fun host(container: ViewGroup) {
        var current = engine
        val owner = current?.webView?.context as? Activity
        if (owner != null && owner.isDestroyed) {
            // The screen that created the engine is gone; its WebView must go too.
            current?.destroy()
            engine = null
            try {
                current = SiteEngine(WebView(container.context))
                engine = current
                initError = null
            } catch (error: Throwable) {
                engine = null
                current = null
                initError = "${error.javaClass.simpleName}: ${error.message ?: "no details"}"
            }
        }
        val view = current?.webView ?: return
        (view.parent as? ViewGroup)?.removeView(view)
        container.removeAllViews()
        view.alpha = 0f
        container.addView(
            view,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
    }

    /**
     * Removes the shared engine from [container], and only from that container.
     *
     * The WebView is one instance moved between screens. The old version removed it from
     * whatever parent it had, so a screen being destroyed could pull the engine out of the
     * screen that was still visible (and still using it).
     */
    fun detach(container: View?) {
        val view = engine?.webView ?: return
        val parent = view.parent
        if (container != null) {
            if (parent !== container) return
        }
        (parent as? ViewGroup)?.removeView(view)
    }

    val isReady: Boolean get() = engine != null
    val blockedCount: Int get() = AdBlocker.blockCount.get()

    fun cached(url: String?): AlbumPayload? {
        if (url == null) return null
        return albums[url]
    }

    fun put(payload: AlbumPayload) {
        albums[payload.pageUrl] = payload
    }

    /** True while a first feed page has never arrived. */
    val feedEmpty: Boolean get() = feed.isEmpty()

    /**
     * Loads (or extends) the home feed. [refresh] starts over from the site's
     * home page; otherwise the current list page is scrolled further down.
     */
    fun loadFeed(refresh: Boolean, callback: (Boolean, String?) -> Unit) {
        val engine = engine ?: run {
            callback(false, "Engine not ready")
            return
        }
        if (!beginPaging()) {
            callback(false, null)
            return
        }
        if (refresh || feed.isEmpty()) {
            feedScrolls = 0
            // A list page is server-rendered: read the HTML instead of paying for a
            // WebView navigation, a settle delay and a script injection.
            val startedAt = System.currentTimeMillis()
            resolver.execute {
                val fast = try {
                    FeedFetcher.fetch(Trust.HOME_URL, Trust.HOME_URL)
                } catch (error: Throwable) {
                    null
                }
                handler.post {
                    if (fast != null && fast.cards.size >= 2) {
                        install(fast.cards, fast.title, fast.url, fast.nav, fast.tags)
                        nextPageUrl = fast.next
                        pageNumber = 1
                        feedLoading = false
                        feedError = null
                        Perf.record("feed-http", System.currentTimeMillis() - startedAt)
                        warmNextPage()
                        callback(true, null)
                    } else {
                        loadFeedFromEngine(engine, callback)
                    }
                }
            }
            return
        }

        feedScrolls = (feedScrolls + 1).coerceAtMost(FEED_SCROLL_LIMIT)
        // The engine path pages by scrolling; the HTTP next-page link does not apply.
        nextPageUrl = null
        val onPage: (SiteEngine.Page?) -> Unit = { page ->
            feedLoading = false
            if (page == null) {
                callback(false, "Can't load more right now.")
            } else {
                val added = merge(page.albums)
                if (added > 0) prefetchNewAlbums()
                callback(added > 0, if (added == 0) "No more albums." else null)
            }
        }
        val current = engine.currentUrl
        if (current != null && samePage(current, feedUrl)) {
            engine.more(1, onPage)
        } else {
            engine.request(feedUrl, feedScrolls, SiteEngine.PRIORITY_HIGH, onPage)
        }
    }

    /** The old path, kept for pages that are rendered by script after all. */
    /**
     * The next page of the home list.
     *
     * The site publishes a pager, so "load more" is a page request, not a scroll: the
     * link the page itself carries (`rel=next`, a pager link, or the next number in the
     * pager) is fetched over plain HTTP and merged into the feed. Only when the site
     * offers no pageable list at all does the engine's scrolling path get a turn, which
     * keeps lazily-loaded lists working. Each page read is written to the structure
     * cache, so a page visited once is never fetched twice.
     */
    /**
     * Fetches the next page of the home list in the background.
     *
     * Only the home list is warmed, and only from the addresses the site itself uses
     * (`rel=next`, then `?page=N`, `/page/N`), so a section or a search never receives
     * the front page's cards. Failure is silent: the button still works on its own.
     */
    fun warmNextPage() {
        if (warmingPage || pendingPages.size >= 2) return
        if (feed.isEmpty() || feedIsView) return
        // Only the home list is warmed: a section or a search has its own next page, and
        // warming the front pages there is exactly how the wrong albums got appended.
        if (feedSource != Source.HOME) return
        val listUrl = feedUrl.ifBlank { Trust.HOME_URL }
        if (!samePage(listUrl, Trust.HOME_URL)) return
        warmingPage = true
        val candidates = LinkedHashSet<String>()
        nextPageUrl?.let { candidates.add(it) }
        val from = pageNumber + 1
        val base = listUrl.trimEnd('/')
        for (number in from..(from + 2)) {
            candidates.addAll(pagedVariants(base, number))
            candidates.add("$base/page/$number")
            candidates.add("$base/page/$number/")
        }
        val referer = listUrl
        resolver.execute {
            var found: FeedFetcher.Page? = null
            val deadline = System.currentTimeMillis() + PAGE_BUDGET_MS
            for (url in candidates) {
                if (System.currentTimeMillis() > deadline) break
                if (!Trust.isSiteUrl(url)) continue
                val page = try {
                    FeedFetcher.fetch(url, referer)
                } catch (error: Throwable) {
                    null
                }
                if (page == null || page.cards.isEmpty()) continue
                // The first page and the home page are the same list: not "more".
                if (samePage(page.url, listUrl)) continue
                found = page
                break
            }
            val result = found
            handler.post {
                if (!samePage(feedUrl.ifBlank { Trust.HOME_URL }, listUrl)) {
                    // The list changed while this ran; the page belongs to another list.
                    pendingPages.clear()
                } else if (result != null && pendingPages.none { samePage(it.url, result.url) }) {
                    // Keep up to two pages ready: two presses of "more" without a wait.
                    if (pendingPages.size >= 2) pendingPages.removeFirst()
                    pendingPages.addLast(result)
                }
                warmingPage = false
            }
        }
    }

    /**
     * The addresses a list could continue at, for one page number.
     *
     * An address that already carries a query string needs `&page=`, not `?page=` — the
     * old builder produced `/search?q=x?page=2`, which is a search for the literal text
     * "x?page=2". Both spellings and both `/page/N` shapes are offered, because the site
     * has used each of them at some point.
     */
    private fun pagedVariants(url: String, number: Int): List<String> {
        if (url.isBlank()) return emptyList()
        val out = LinkedHashSet<String>()
        val trimmed = url.trimEnd('/')
        if (url.contains('?')) {
            out.add("$url&page=$number")
            out.add("$url&p=$number")
            out.add("$trimmed/page/$number")
            out.add("$trimmed/page/$number/")
        } else {
            out.add("$url?page=$number")
            out.add("$url?p=$number")
            out.add("$trimmed/page/$number")
            out.add("$trimmed/page/$number/")
            out.add("$trimmed/?page=$number")
        }
        return out.toList()
    }

    /** What "more" means depends on the list that is on screen. */
    fun loadMoreFeed(callback: (Boolean, String?) -> Unit) {
        when (feedSource) {
            Source.SEARCH -> loadMoreSearch(callback)
            Source.SECTION -> {
                val section = feedUrl.ifBlank { Trust.HOME_URL }
                if (sections.containsKey(section)) loadMoreSection(section, callback)
                else pageWithEngine(section, callback)
            }
            Source.VIEW -> pageWithEngine(feedUrl.ifBlank { Trust.HOME_URL }, callback)
            Source.HOME -> loadMoreHome(callback)
        }
    }

    /** The next page of the search results on screen. */
    private fun loadMoreSearch(callback: (Boolean, String?) -> Unit) {
        val base = searchBase
        if (base == null || !Trust.isSiteUrl(base)) {
            callback(false, "No more results.")
            return
        }
        if (!beginPaging()) {
            callback(false, null)
            return
        }
        val number = searchPages + 1
        val candidates = LinkedHashSet<String>()
        searchNext?.let { candidates.add(it) }
        candidates.addAll(pagedVariants(base, number))
        CrashGuard.note("search-more")
        resolver.execute {
            var found: FeedFetcher.Page? = null
            val deadline = System.currentTimeMillis() + PAGE_BUDGET_MS
            for (url in candidates) {
                if (System.currentTimeMillis() > deadline) break
                if (!Trust.isSiteUrl(url)) continue
                val page = try {
                    FeedFetcher.fetch(url, Trust.HOME_URL)
                } catch (error: Throwable) {
                    null
                }
                if (page == null || page.cards.isEmpty()) continue
                found = page
                break
            }
            val result = found
            handler.post {
                feedLoading = false
                if (result == null) {
                    callback(false, "No more results.")
                    return@post
                }
                searchPages = number
                searchNext = result.next
                if (result.url.isNotBlank()) searchBase = result.url
                val added = merge(result.cards)
                if (added > 0) {
                    prefetchNewAlbums()
                    prefetchCovers()
                }
                lastSearchReport += "\nmore: ${result.url.substringAfter("hotpic.cc")} -> ${result.cards.size}"
                callback(added > 0, if (added == 0) "No more results." else null)
            }
        }
    }

    private fun loadMoreHome(callback: (Boolean, String?) -> Unit) {
        if (feedIsView) {
            callback(false, "No more albums.")
            return
        }
        val warmed = pendingPages.removeFirstOrNull()
        if (warmed != null && !feedLoading) {
            if (!beginPaging()) {
                callback(false, null)
                return
            }
            applyFeedPage(warmed, callback)
            return
        }
        if (!beginPaging()) {
            callback(false, null)
            return
        }
        val candidates = LinkedHashSet<String>()
        nextPageUrl?.let { candidates.add(it) }
        val from = pageNumber + 1
        val base = feedUrl.ifBlank { Trust.HOME_URL }.trimEnd('/')
        for (number in from..(from + 2)) {
            candidates.addAll(pagedVariants(base, number))
            candidates.add("$base/page/$number")
            candidates.add("$base/page/$number/")
        }
        val referer = feedUrl.ifBlank { Trust.HOME_URL }
        resolver.execute {
            var found: FeedFetcher.Page? = null
            val deadline = System.currentTimeMillis() + PAGE_BUDGET_MS
            for (url in candidates) {
                if (System.currentTimeMillis() > deadline) break
                if (!Trust.isSiteUrl(url)) continue
                val started = System.currentTimeMillis()
                val page = try {
                    FeedFetcher.fetch(url, referer)
                } catch (error: Throwable) {
                    null
                }
                if (page == null || page.cards.isEmpty()) continue
                Perf.record("page-http", System.currentTimeMillis() - started)
                found = page
                break
            }
            val result = found
            handler.post {
                if (result == null) {
                    feedLoading = false
                    // Nothing answered over HTTP. A list that pages by script has only
                    // one honest reader: the page itself.
                    pageWithEngine(feedUrl, callback)
                    return@post
                }
                applyFeedPage(result, callback)
            }
        }
    }

    /** Merges one already-fetched list page into the feed and caches it. */
    private fun applyFeedPage(page: FeedFetcher.Page, callback: (Boolean, String?) -> Unit) {
        feedLoading = false
        pageNumber += 1
        nextPageUrl = page.next
        val added = merge(page.cards)
        if (added > 0) {
            prefetchNewAlbums()
            prefetchCovers()
        }
        val url = page.url
        val title = page.title
        val cards = page.cards
        val navLinks = page.nav
        val tags = page.tags
        resolver.execute { FeedStore.savePage(url, title, cards, navLinks, tags) }
        // Warm the page after this one, so the next "load more" is ready too.
        warmNextPage()
        handler.post { callback(added > 0, if (added == 0) "No more albums." else null) }
    }

    /**
     * The fallback pager: let the engine find the way forward on the real page.
     *
     * It tries the site's pager link, then a "load more" button, then a scroll, and
     * reports which one worked. When it navigated to a link, the page it landed on is
     * read over HTTP in the background so the next "load more" can skip the engine.
     */
    private fun pageWithEngine(listUrl: String, callback: (Boolean, String?) -> Unit) {
        val engine = engine ?: run {
            callback(false, "No more albums.")
            return
        }
        CrashGuard.note("page-engine")
        val started = System.currentTimeMillis()
        val run: () -> Unit = {
            engine.nextPage { page, method ->
                val cards = page?.albums.orEmpty()
                Perf.record("page-" + method, System.currentTimeMillis() - started)
                if (cards.isEmpty()) {
                    // "busy"/"error" are transient: reporting them as the end of the list
                    // is what made one busy moment stop the grid from ever growing again.
                    val transient = method == "busy" || method == "error"
                    callback(false, if (transient) "Couldn't load more right now." else "No more albums.")
                    return@nextPage
                }
                val added = merge(cards)
                if (added > 0) {
                    prefetchNewAlbums()
                    prefetchCovers()
                }
                val landed = page?.url
                if (method == "link" && landed != null && Trust.isSiteUrl(landed)) {
                    val referer = feedUrl
                    resolver.execute {
                        val next = try {
                            FeedFetcher.fetch(landed, referer)?.next
                        } catch (error: Throwable) {
                            null
                        }
                        if (next != null) handler.post { nextPageUrl = next }
                    }
                }
                callback(added > 0, if (added == 0) "No more albums." else null)
            }
        }
        val current = engine.currentUrl
        if (current != null && samePage(current, listUrl)) {
            run()
        } else {
            // The engine is showing something else: point it at the list first, so the
            // pager it finds belongs to this list and not to another screen.
            engine.request(listUrl, 0, SiteEngine.PRIORITY_HIGH) { opened ->
                if (opened == null) {
                    callback(false, "Couldn't load more right now.")
                } else {
                    run()
                }
            }
        }
    }

    private fun loadFeedFromEngine(engine: SiteEngine, callback: (Boolean, String?) -> Unit) {
        val startedAt = System.currentTimeMillis()
        engine.request(Trust.HOME_URL, 0, SiteEngine.PRIORITY_HIGH) { home ->
            if (home == null) {
                feedLoading = false
                feedError = "Can't reach HotPic. Check the connection and retry."
                callback(false, feedError)
                return@request
            }
            // The home page may be a hero page with a single featured album; in that
            // case follow its own "albums" navigation entry.
            val direct = home.albums
            if (direct.size >= 2) {
                install(direct, home.title, home.url, home.nav, home.tags)
                feedLoading = false
                Perf.record("feed-engine", System.currentTimeMillis() - startedAt)
                callback(true, null)
                return@request
            }
            val next = albumListLink(home.nav)
            if (next == null) {
                feedLoading = false
                feedError = "No albums found on the home page."
                callback(false, feedError)
                return@request
            }
            engine.request(next, 0, SiteEngine.PRIORITY_HIGH) { list ->
                feedLoading = false
                if (list == null) {
                    feedError = "Can't load the album list."
                    callback(false, feedError)
                } else {
                    install(list.albums, list.title, list.url, list.nav, list.tags)
                    feedError = if (feed.isEmpty()) "No albums found." else null
                    Perf.record("feed-engine", System.currentTimeMillis() - startedAt)
                    callback(feed.isNotEmpty(), feedError)
                }
            }
        }
    }

    /** The site's own link to the full album list, under whatever name it uses. */
    private fun albumListLink(nav: Map<String, String>): String? {
        val preferred = listOf(
            "albums", "album", "all", "latest", "recent", "new", "gallery", "popular", "explore"
        )
        for (key in preferred) {
            nav[key]?.let { return it }
        }
        return nav.entries.firstOrNull { it.key.contains("album") }?.value
    }

    private fun install(
        cards: List<AlbumCard>,
        title: String,
        url: String,
        links: Map<String, String>,
        tags: List<TagLink> = emptyList(),
        /** Search results are a view, not a new home feed: never overwrite the snapshot. */
        persist: Boolean = true,
        source: Source = Source.HOME
    ) {
        // Warmed pages belong to the list they were fetched for.
        pendingPages.clear()
        feedSource = source
        feedIsView = source == Source.VIEW || !persist
        feed.clear()
        merge(cards)
        prefetchCovers()
        prefetchAlbums()
        if (searchTemplate == null) resolver.execute { rememberSearchTemplate() }
        if (title.isNotBlank()) feedTitle = title
        if (!persist) {
            nav = links
            return
        }
        feedUrl = if (url.isNotBlank()) url else Trust.HOME_URL
        nav = links
        if (tags.isNotEmpty()) tagsSeen = tags
        if (cards.isNotEmpty()) {
            val savedTitle = feedTitle
            val savedUrl = feedUrl
            val savedNav = links
            val savedTags = tagsSeen
            val snapshot = cards.toList()
            resolver.execute {
                FeedStore.save(savedUrl, savedTitle, snapshot, savedNav, savedTags)
            }
        }
    }

    /**
     * Draws a list the app already has — bookmarks, for instance — in the album grid.
     * Like search, this is a view: it never replaces the saved home feed.
     */
    fun showCards(cards: List<AlbumCard>, title: String) {
        if (cards.isEmpty()) return
        install(cards, title, "", nav, persist = false, source = Source.VIEW)
    }

    /** Fetches the first few albums in the background: opening them then costs nothing. */
    private fun prefetchAlbums(limit: Int = 8) {
        if (!Settings.preload) return
        val targets = feed.take(limit).map { it.url }.filter { !albums.containsKey(it) }
        val referer = feedUrl
        for (url in targets) {
            if (!prefetching.add(url)) continue
            resolver.execute {
                val fetched = try {
                    AlbumFetcher.fetch(url, referer)
                } catch (error: Throwable) {
                    null
                }
                handler.post {
                    prefetching.remove(url)
                    if (fetched == null || albums.containsKey(url)) return@post
                    val payload = payloadFrom(url, fetched)
                    if (payload.items.isEmpty()) return@post
                    albums[url] = payload
                    cacheWrite(payload)
                    prefetchImages(payload.items, 18, url)
                }
            }
        }
    }

    /** Warms the first screenful of covers so the grid paints as it scrolls in. */
    fun prefetchCovers(limit: Int = 40) {
        if (!Settings.preload) return
        val items = feed.mapNotNull { card ->
            val cover = card.cover ?: return@mapNotNull null
            MediaItem(url = cover, kind = KIND_IMAGE, title = card.title)
        }
        if (items.isEmpty()) return
        prefetchImages(items, limit, feedUrl)
    }

    /**
     * Runs a search and installs the result as the feed.
     *
     * This used to be engine-first, which was the wrong order: the hidden WebView cannot
     * be asked a question cheaply and a wrong guess looked exactly like "no results".
     * Now the order is the one the site itself rewards:
     *
     *  1. **Tag pages over plain HTTP.** Categories are read this way and always work, so
     *     any tag whose name contains the query is a real result set — the site is tag
     *     driven, this is its native search.
     *  2. **Site search URLs over HTTP** (`/search?q=`, `?s=`, … and a template learned
     *     from an earlier success). The first one that answers with albums wins and its
     *     shape is remembered, so the next search is a single request.
     *  3. **Albums already on the phone** whose title matches.
     *  4. The hidden engine, only as the last resort.
     *
     * Every attempt is recorded in [lastSearchReport]; the status panel and Diagnostics
     * print it, so an empty search states what was tried instead of guessing.
     */
    fun search(query: String, callback: (Boolean, String?) -> Unit) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            callback(false, "Type something to search for.")
            return
        }
        CrashGuard.note("search")
        // A new query starts its own paging: the previous search's next page belongs to
        // the previous search.
        searchBase = null
        searchNext = null
        searchPages = 0
        resolver.execute {
            // One home-page read now saves a sweep of guessed URLs below. Cheap, cached by
            // the disk cache, and only until it succeeds.
            if (searchTemplate == null) rememberSearchTemplate()
            val trace = ArrayList<String>()
            val found = LinkedHashMap<String, AlbumCard>()
            val needle = trimmed.lowercase()
            val slug = slugOf(trimmed)

            // 1. Tag pages. A near-exact tag match is the site's own answer.
            val tagHits = tags().filter { tag ->
                val name = tag.label.lowercase()
                val tail = tag.url.trimEnd('/').substringAfterLast('/').lowercase()
                name.contains(needle) || (slug.isNotEmpty() && tail == slug) ||
                    (needle.length >= 3 && name.contains(needle, ignoreCase = true))
            }.sortedBy { if (it.label.equals(trimmed, true)) 0 else 1 }.take(3)
            for (tag in tagHits) {
                val page = FeedFetcher.fetch(tag.url, Trust.HOME_URL)
                val cards = page?.cards.orEmpty()
                trace.add("tag ${tag.label}: ${cards.size} albums")
                if (cards.isNotEmpty()) {
                    // A tag page is a paged list like any other: remember it so "more"
                    // can continue the results instead of appending the front page.
                    searchBase = page?.url?.takeIf { it.isNotBlank() } ?: tag.url
                    searchNext = page?.next
                    searchPages = 1
                }
                for (card in cards) found.putIfAbsent(card.url, card)
            }

            // 2. Site search URLs — only if the tags did not already answer. The whole
            //    sweep is budgeted: a search must answer or fail, never hang.
            if (found.isEmpty()) {
                val deadline = System.currentTimeMillis() + SEARCH_BUDGET_MS
                for (url in searchCandidates(trimmed).take(8)) {
                    if (System.currentTimeMillis() > deadline) {
                        trace.add("stopped after ${SEARCH_BUDGET_MS / 1000}s")
                        break
                    }
                    val page = FeedFetcher.fetch(url, Trust.HOME_URL)
                    val cards = page?.cards.orEmpty()
                    trace.add("${url.substringAfter("hotpic.cc").ifBlank { url }} -> ${cards.size}")
                    if (cards.isNotEmpty()) {
                        rememberSearchTemplate(url, trimmed)
                        searchBase = page?.url?.takeIf { it.isNotBlank() } ?: url
                        searchNext = page?.next
                        searchPages = 1
                        for (card in cards) found.putIfAbsent(card.url, card)
                        break
                    }
                }
            }

            // 3. Albums already on this phone.
            if (found.isEmpty()) {
                val local = localMatches(trimmed)
                if (local.isNotEmpty()) {
                    trace.add("on this phone: ${local.size} albums")
                    for (card in local) found.putIfAbsent(card.url, card)
                }
            }

            lastSearchReport = "\"$trimmed\"\n" + trace.joinToString("\n")

            if (found.isNotEmpty()) {
                val cards = found.values.toList()
                searchQuery = trimmed
                if (searchPages == 0) searchPages = 1
                handler.post {
                    install(
                        cards, "Search: $trimmed", "", nav,
                        persist = false, source = Source.SEARCH
                    )
                    callback(true, null)
                }
                return@execute
            }

            // 4. The hidden engine, last.
            val engine = engine
            if (engine == null) {
                handler.post {
                    callback(
                        false,
                        "Nothing found for \"$trimmed\".\nTried:\n" +
                            trace.joinToString("\n") + "\n\nThe reader was not ready."
                    )
                }
                return@execute
            }
            handler.post {
                engineSearch(engine, searchCandidates(trimmed), trimmed) { ok, message ->
                    if (ok) {
                        lastSearchReport = "\"$trimmed\" (engine)\n" + trace.joinToString("\n")
                        callback(true, null)
                    } else {
                        val list = trace.takeIf { it.isNotEmpty() }?.joinToString("\n") ?: "engine only"
                        callback(
                            false,
                            "Nothing found for \"$trimmed\".\nTried:\n$list\n\n" +
                                "If the site asks for an account, sign in from the menu."
                        )
                    }
                }
            }
        }
    }

    /** Remembers a search address that the site itself produced (from the site view). */
    fun learnSearchAddress(template: String) {
        if (!Trust.isSiteUrl(template.replace("%s", "x"))) return
        saveTemplate(template)
        lastSearchReport = "learned from the site: $template"
        CrashGuard.note("search-template-learned")
    }

    /** Last search: the query and what each attempt answered (Diagnostics). */
    var lastSearchReport: String = "no search yet"

    private fun slugOf(query: String): String =
        query.trim().lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

    /**
     * Keeps the shape of a search URL that worked, so the next search is one request.
     * Only the query part is replaced, and the result must still be a HotPic address.
     */
    private fun rememberSearchTemplate(working: String, query: String) {
        val encoded = try {
            java.net.URLEncoder.encode(query, "UTF-8")
        } catch (error: Throwable) {
            query
        }
        val slug = slugOf(query)
        val template = when {
            encoded.isNotEmpty() && working.contains(encoded) -> working.replace(encoded, "%s")
            slug.isNotEmpty() && working.contains(slug) -> working.replace(slug, "%s")
            else -> return
        }
        if (template == working || template == searchTemplate) return
        if (!Trust.isSiteUrl(template.replace("%s", "x"))) return
        saveTemplate(template)
    }

    private fun engineSearch(
        engine: SiteEngine,
        candidates: List<String>,
        query: String,
        callback: (Boolean, String?) -> Unit
    ) {
        engine.search(query) { page ->
            val albums = page?.albums.orEmpty()
            if (albums.isNotEmpty()) {
                searchBase = page?.url?.takeIf { it.isNotBlank() } ?: searchBase
                searchPages = 1
                install(albums, "Search: $query", page?.url ?: "", page?.nav.orEmpty(),
                    persist = false, source = Source.SEARCH)
                callback(true, null)
                return@search
            }
            // Some searches answer with individual pictures instead of albums.
            val items = page?.items.orEmpty()
                .mapNotNull { link ->
                    if (!Trust.isSiteUrl(link.page)) return@mapNotNull null
                    AlbumCard(
                        url = link.page,
                        title = link.title ?: query,
                        cover = link.thumb,
                        count = 1
                    )
                }
            // One stray thumbnail is not a result; two links that share the query page
            // are worth showing.
            if (items.size >= 2) {
                searchPages = 1
                install(items, "Search: $query", page?.url ?: "", page?.nav.orEmpty(),
                    persist = false, source = Source.SEARCH)
                callback(true, null)
                return@search
            }
            // A script-rendered search can finish after the first settle: read the page
            // once more before declaring the engine empty-handed.
            handler.postDelayed({
                engine.more(0) { again ->
                    val late = again?.albums.orEmpty()
                    if (late.isNotEmpty()) {
                        install(late, "Search: $query", again?.url ?: "", again?.nav.orEmpty(), persist = false)
                        callback(true, null)
                    } else {
                        trySearch(engine, candidates, query, 0, ArrayList(), callback)
                    }
                }
            }, 1500L)
        }
    }

    private fun trySearch(
        engine: SiteEngine,
        candidates: List<String>,
        query: String,
        index: Int,
        tried: MutableList<String>,
        callback: (Boolean, String?) -> Unit
    ) {
        if (index >= candidates.size) {
            // Last resort: match what is already on the phone. Better than an empty
            // grid, and it costs no data.
            val local = localMatches(query)
            if (local.isNotEmpty()) {
                install(local, "Search: $query (from loaded albums)", feedUrl, nav,
                    source = Source.VIEW)
                callback(true, null)
                return
            }
            val list = tried.joinToString("\n") { it.substringAfter("hotpic.cc") }
            callback(
                false,
                "Nothing found for \"$query\".\nTried:\n$list\n\n" +
                    "If the site asks for an account, sign in from the menu."
            )
            return
        }
        val url = candidates[index]
        tried.add(url)
        engine.request(url, 0, SiteEngine.PRIORITY_HIGH) { page ->
            if (page != null && page.albums.isNotEmpty()) {
                searchBase = page.url
                searchPages = 1
                install(page.albums, "Search: $query", page.url, page.nav,
                    persist = false, source = Source.SEARCH)
                callback(true, null)
            } else {
                trySearch(engine, candidates, query, index + 1, tried, callback)
            }
        }
    }

    /** Album titles already in memory that contain the query. */
    private fun localMatches(query: String): List<AlbumCard> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return emptyList()
        val out = LinkedHashMap<String, AlbumCard>()
        val pools = ArrayList<Collection<AlbumCard>>()
        pools.add(feed)
        for (section in sections.values) pools.add(section.cards)
        for (payload in albums.values) {
            for (item in payload.items) {
                val title = item.title ?: continue
                if (!title.lowercase().contains(needle)) continue
                val page = item.page ?: continue
                out[page] = AlbumCard(url = page, title = title, cover = item.thumbUrl(), count = 1)
            }
        }
        for (pool in pools) {
            for (card in pool) {
                if (card.title.lowercase().contains(needle) && !out.containsKey(card.url)) {
                    out[card.url] = card
                }
            }
        }
        return out.values.take(60)
    }

    /** Every plausible way this site might answer a query, best first. */
    private fun searchCandidates(query: String): List<String> {
        val encoded = try {
            java.net.URLEncoder.encode(query, "UTF-8")
        } catch (error: Throwable) {
            query
        }
        val slug = query.trim().lowercase().replace(Regex("\\s+"), "-")
        val out = LinkedHashSet<String>()
        searchTemplate?.let { template -> out.add(template.replace("%s", encoded)) }
        out.add("https://hotpic.cc/search?q=$encoded")
        out.add("https://hotpic.cc/search/?q=$encoded")
        out.add("https://hotpic.cc/search/$encoded")
        out.add("https://hotpic.cc/s?q=$encoded")
        out.add("https://hotpic.cc/t/$encoded")
        out.add("https://hotpic.cc/t/$slug")
        out.add("https://hotpic.cc/tags/$slug")
        out.add("https://hotpic.cc/tag/$slug")
        out.add("https://hotpic.cc/search?q=$encoded&type=album")
        // Common CMS shapes, in case this is not a bespoke route.
        out.add("https://hotpic.cc/?s=$encoded")
        out.add("https://hotpic.cc/index.php?s=$encoded")
        out.add("https://hotpic.cc/search?keyword=$encoded")
        return out.toList()
    }

    /**
     * The site's search form, read from the front page.
     *
     * It used to read `feedUrl`, which is empty on a fresh install - `Http.get("")` answers
     * null, the function gave up, and every search after that had to guess twelve URL
     * shapes because the one address the site actually uses was never learned. It also
     * took the first `input[name]` in the form, which on a form with a hidden token is not
     * the query field.
     *
     * Retried until it succeeds, and written to Settings so a restart keeps the answer.
     */
    private fun rememberSearchTemplate() {
        if (searchTemplate != null) return
        val home = try {
            Http.get(Trust.HOME_URL, Trust.HOME_URL)?.body
        } catch (error: Throwable) {
            null
        }
        if (!home.isNullOrBlank()) {
            try {
                val document = Jsoup.parse(home, Trust.HOME_URL)
                val form = document.selectFirst(
                    "form[role=search], form[action~=(?i)search], form[action~=(?i)find], form#search, .search form"
                )
                if (form != null) {
                    var action = form.absUrl("action")
                    if (action.isEmpty()) action = form.attr("action")
                    val field = searchFieldName(form)
                    if (action.startsWith("http")) {
                        val template = if (action.contains("?")) "$action&$field=%s" else "$action?$field=%s"
                        if (Trust.isSiteUrl(template.replace("%s", "x"))) {
                            saveTemplate(template)
                            return
                        }
                    }
                }
                // No form: the site's own navigation may still name its search page.
                val navSearch = document.selectFirst("a[href~=(?i)/search], a[href~=(?i)/find]")
                    ?.absUrl("href")
                if (!navSearch.isNullOrBlank() && Trust.isSiteUrl(navSearch)) {
                    saveTemplate(navSearch.trimEnd('/') + "?q=%s")
                    return
                }
            } catch (error: Throwable) {
                // Fall back to the fixed candidates; the next call tries again.
            }
        }
        val named = nav["search"]
        if (named != null && Trust.isSiteUrl(named)) {
            saveTemplate(named.trimEnd('/') + "?q=%s")
        }
    }

    /** The query field of a form: its search input, not its first hidden token. */
    private fun searchFieldName(form: org.jsoup.nodes.Element): String {
        val preferred = listOf(
            "input[type=search][name]", "input[name=q]", "input[name=s]",
            "input[name=query]", "input[name=keyword]", "input[name=term]", "input[name=search]"
        )
        for (selector in preferred) {
            val name = form.selectFirst(selector)?.attr("name")
            if (!name.isNullOrBlank()) return name
        }
        val text = form.select("input[type=text], input:not([type])").firstOrNull { input ->
            val name = input.attr("name")
            val lower = name.lowercase()
            name.isNotBlank() && !lower.startsWith("_") &&
                !lower.contains("token") && !lower.contains("csrf")
        }
        return text?.attr("name")?.ifBlank { null } ?: "q"
    }

    private fun saveTemplate(template: String) {
        if (template == searchTemplate) return
        searchTemplate = template
        Settings.searchTemplate = template
        CrashGuard.note("search-template")
    }

    /** Loads an arbitrary site page (a navigation chip, a random album list). */
    fun loadFeedFrom(url: String, callback: (Boolean, String?) -> Unit) {
        val engine = engine ?: run {
            callback(false, "Engine not ready")
            return
        }
        if (!Trust.isSiteUrl(url)) {
            callback(false, "That is not a HotPic link.")
            return
        }
        if (feedLoading) {
            callback(false, null)
            return
        }
        feedLoading = true
        feedScrolls = 0
        engine.request(url, 0, SiteEngine.PRIORITY_HIGH) { page ->
            feedLoading = false
            if (page == null) {
                callback(false, "Can't load that page.")
            } else {
                install(page.albums, page.title, page.url, page.nav, source = Source.VIEW)
                callback(feed.isNotEmpty(), if (feed.isEmpty()) "No albums on that page." else null)
            }
        }
    }

    /**
     * Opens one of the site's sections, trying the obvious variants of its address.
     *
     * The chips are built from the site's own navigation, but a guessed route such as
     * `/videos/` may really live at `/t/videos`. Trying both, then remembering which one
     * answered, is what makes a category work every time instead of most of the time.
     */
    fun loadSection(url: String, callback: (Boolean, String?, String?) -> Unit) {
        if (!Trust.isSiteUrl(url)) {
            callback(false, "That is not a HotPic link.", null)
            return
        }
        val cached = sections[url]
        if (cached != null) {
            val startedAt = System.currentTimeMillis()
            install(cached.cards, cached.title, url, cached.nav, source = Source.SECTION)
            Perf.record("section-cache", System.currentTimeMillis() - startedAt)
            callback(true, null, url)
            // A five-minute-old copy is good enough to show; refresh it quietly.
            if (System.currentTimeMillis() - cached.at > SECTION_TTL_MS) refreshSection(url)
            return
        }
        val stored = try {
            FeedStore.readPage(url)
        } catch (error: Throwable) {
            null
        }
        if (stored != null && stored.cards.isNotEmpty()) {
            sections[url] = Section(stored.title, stored.cards, stored.nav, stored.at)
            install(stored.cards, stored.title, url, stored.nav, stored.tags, source = Source.SECTION)
            Perf.record("section-disk", 0L)
            callback(true, null, url)
            // Older than half an hour: show it now, replace it quietly.
            if (System.currentTimeMillis() - stored.at > FeedStore.FRESH_MS) refreshSection(url)
            return
        }
        val engine = engine ?: run {
            callback(false, "Engine not ready", null)
            return
        }
        CrashGuard.note("section-open")
        trySection(engine, url, sectionAlternates(url), 0, callback)
    }

    /**
     * The next page of the section that is on screen.
     *
     * A section pages exactly like the home list — the site's own next link when it
     * publishes one, then the numbered guesses — but the result is merged into that
     * section's cache so the copy on disk keeps growing instead of being replaced.
     */
    fun loadMoreSection(url: String, callback: (Boolean, String?) -> Unit) {
        if (!Trust.isSiteUrl(url)) {
            callback(false, "That is not a HotPic link.")
            return
        }
        val section = sections[url] ?: run {
            callback(false, "Open the section again to page it.")
            return
        }
        if (!beginPaging()) {
            callback(false, null)
            return
        }
        CrashGuard.note("section-more")
        val number = (sectionPages[url] ?: 1) + 1
        val base = url.trimEnd('/')
        val candidates = LinkedHashSet<String>()
        section.next?.let { candidates.add(it) }
        candidates.addAll(pagedVariants(base, number))
        val referer = if (Trust.isSiteUrl(feedUrl)) feedUrl else Trust.HOME_URL
        resolver.execute {
            var found: FeedFetcher.Page? = null
            val deadline = System.currentTimeMillis() + PAGE_BUDGET_MS
            for (candidate in candidates) {
                if (System.currentTimeMillis() > deadline) break
                val page = try {
                    FeedFetcher.fetch(candidate, referer)
                } catch (error: Throwable) {
                    null
                }
                if (page == null || page.cards.isEmpty()) continue
                found = page
                break
            }
            val result = found
            handler.post {
                feedLoading = false
                if (result == null) {
                    // Sections page the same way: the engine finds the pager on the page.
                    pageWithEngine(url) { ok, _ ->
                        callback(ok, if (ok) null else "No more albums in this section.")
                    }
                    return@post
                }
                sectionPages[url] = number
                val current = sections[url] ?: section
                val merged = LinkedHashMap<String, AlbumCard>()
                for (card in current.cards) merged[card.url] = card
                for (card in result.cards) if (!merged.containsKey(card.url)) merged[card.url] = card
                sections[url] = Section(
                    current.title,
                    merged.values.toList(),
                    current.nav,
                    System.currentTimeMillis(),
                    result.next
                )
                if (sectionPages.size > 60) sectionPages.clear()
                val added = merge(result.cards)
                if (added > 0) prefetchNewAlbums()
                val page = result
                resolver.execute { FeedStore.savePage(page.url, page.title, page.cards, page.nav, page.tags) }
                callback(added > 0, if (added == 0) "No more albums in this section." else null)
            }
        }
    }

    private fun trySection(
        engine: SiteEngine,
        original: String,
        candidates: List<String>,
        index: Int,
        callback: (Boolean, String?, String?) -> Unit
    ) {
        if (index >= candidates.size) {
            val failures = (sectionFailures[original] ?: 0) + 1
            sectionFailures[original] = failures
            if (failures >= 2) deadSections[original] = System.currentTimeMillis() + DEAD_FOR_MS
            callback(false, "Nothing at that section.", null)
            return
        }
        val url = candidates[index]
        val startedAt = System.currentTimeMillis()
        resolver.execute {
            val fast = try {
                FeedFetcher.fetch(url, feedUrl)
            } catch (error: Throwable) {
                null
            }
            handler.post {
                if (fast != null && fast.cards.size >= 2) {
                    val title = fast.title.ifBlank { url.substringAfterLast('/') }
                    install(fast.cards, title, url, fast.nav, fast.tags, source = Source.SECTION)
                    remember(original, url, fast.cards, fast.nav, fast.next)
                    Perf.record("section-http", System.currentTimeMillis() - startedAt)
                    callback(true, null, url)
                } else {
                    engine.request(url, 0, SiteEngine.PRIORITY_HIGH) { page ->
                        if (page != null && page.albums.isNotEmpty()) {
                            val title = page.title.ifBlank { url.substringAfterLast('/') }
                            install(page.albums, title, page.url.ifBlank { url }, page.nav, page.tags,
                                source = Source.SECTION)
                            remember(original, url, page.albums, page.nav)
                            Perf.record("section-engine", System.currentTimeMillis() - startedAt)
                            callback(true, null, url)
                        } else {
                            trySection(engine, original, candidates, index + 1, callback)
                        }
                    }
                }
            }
        }
    }

    private fun remember(
        original: String,
        working: String,
        cards: List<AlbumCard>,
        nav: Map<String, String>,
        next: String? = null
    ) {
        val title = feedTitle
        val section = Section(title, cards.toList(), nav, System.currentTimeMillis(), next)
        sections[working] = section
        if (original != working) sections[original] = section
        sectionFailures.remove(original)
        deadSections.remove(original)
        deadSections.remove(original)
    }

    /** The address as given, plus the forms the site is known to use. */
    private fun sectionAlternates(url: String): List<String> {
        val out = LinkedHashSet<String>()
        val base = Trust.HOME_URL.trimEnd('/')
        out.add(url)
        val clean = url.trimEnd('/')
        out.add(clean)
        out.add("$clean/")
        val path = Trust.parse(clean)?.path.orEmpty()
        when {
            path.startsWith("/t/") && path.length > 3 -> out.add(base + path.removePrefix("/t"))
            path.length > 1 && path.trim('/').isNotEmpty() && !path.trim('/').contains('/') ->
                out.add("$base/t/" + path.trim('/'))
        }
        return out.filter { Trust.isSiteUrl(it) }
    }

    private fun refreshSection(url: String) {
        val engine = engine ?: return
        val cached = sections[url] ?: return
        engine.request(url, 0, SiteEngine.PRIORITY_LOW) { page ->
            if (page == null || page.albums.isEmpty()) return@request
            val title = page.title.ifBlank { cached.title }
            sections[url] = Section(title, page.albums.toList(), page.nav, System.currentTimeMillis())
            FeedStore.savePage(url, title, page.albums, page.nav, page.tags)
        }
    }

    private fun merge(cards: List<AlbumCard>): Int {
        val seen = feed.mapTo(HashSet(feed.size + cards.size)) { it.url }
        var added = 0
        for (card in cards) {
            if (seen.add(card.url)) {
                feed.add(card)
                added++
            }
        }
        return added
    }

    /** Reads the next few albums of a freshly extended feed in the background. */
    private fun prefetchNewAlbums() {
        if (!Settings.preload) return
        val pending = feed.filter { !albums.containsKey(it.url) }.take(2)
        if (pending.isEmpty()) return
        val referer = feedUrl
        for (card in pending) {
            if (!prefetching.add(card.url)) continue
            albumsPool.execute {
                val fetched = try {
                    AlbumFetcher.fetch(card.url, referer)
                } catch (error: Throwable) {
                    null
                }
                handler.post {
                    prefetching.remove(card.url)
                    if (fetched == null || albums.containsKey(card.url)) return@post
                    val payload = payloadFrom(card.url, fetched)
                    if (payload.items.isEmpty()) return@post
                    albums[card.url] = payload
                    cacheWrite(payload)
                    prefetchImages(payload.items, 20, card.url)
                }
            }
        }
    }

    /**
     * Fetches one album.
     *
     * The album grid only carries thumbnails, so the first callback is deliberately
     * fast: every entry shows its picture straight away and the real file URLs are
     * filled in by reading the item pages in the background. [loadProgress] reports
     * that second phase so the album screen can show "resolving 12/60".
     */
    fun loadAlbum(url: String?, callback: (AlbumPayload?) -> Unit) {
        CrashGuard.note("album-load")
        if (url == null || !Trust.isSiteUrl(url)) {
            callback(null)
            return
        }
        val cached = albums[url]
        // An entry with no items is not an answer. It used to be served as one (an album
        // whose page read had failed earlier), so the screen sat on an empty grid and only
        // "reload" — which re-reads the page — brought the album back.
        if (cached != null && cached.items.isNotEmpty()) {
            prefetchNeighbours(url)
            callback(cached)
            startResolving(url, cached)
            return
        }
        if (cached != null) albums.remove(url)
        val queue = waiting[url]
        if (queue != null) {
            queue.add(callback)
            return
        }
        waiting[url] = mutableListOf(callback)
        // The stored copy is read off the main thread: an album of a few hundred items is
        // real JSON, and parsing it on the very tap that opens the album is a stutter the
        // user feels as "the app is slow to open things".
        albumsPool.execute {
            // Disk cache first, then the album the user actually saved. "Clear cache"
            // deletes the cached description, so without this a favourited album had its
            // files on the phone and no way to list them.
            val stored = AlbumCache.read(url) ?: Offline.albumPayload(url)
            handler.post {
                if (stored != null) {
                    deliverCached(url, stored)
                } else {
                    fetchAlbum(url)
                }
            }
        }
    }

    /** Serves an album that was on disk: paint it, then re-read the page underneath it. */
    private fun deliverCached(url: String, stored: AlbumPayload) {
        albums[url] = stored
        albums[stored.pageUrl] = stored
        prefetchNeighbours(url)
        val callbacks = waiting.remove(url).orEmpty()
        for (entry in callbacks) entry(stored)
        prefetchImages(stored.items, 120, stored.pageUrl)
        startResolving(url, stored)
        refreshInBackground(url)
    }

    private fun fetchAlbum(url: String) {
        val referer = feedUrl

        // Album pages are server-rendered, so read the HTML directly: no WebView
        // navigation slot to wait for, no 22 s engine timeout to sit through.
        val albumStarted = System.currentTimeMillis()
        albumsPool.execute {
            val fetched = try {
                AlbumFetcher.fetch(url, referer)
            } catch (error: Throwable) {
                CrashGuard.note("album-fetch-failed")
                null
            }
            handler.post {
                Perf.record("album-http", System.currentTimeMillis() - albumStarted)
                val payload = fetched?.let { payloadFrom(url, it) }
                if (payload != null && payload.items.isNotEmpty()) {
                    deliver(url, payload)
                    return@post
                }
                // Nothing usable in the HTML: fall back to the engine, in case the
                // page is rendered by script after all.
                val engine = engine
                if (engine == null) {
                    deliver(url, null)
                    return@post
                }
                CrashGuard.note("album-engine-fallback")
                var answered = false
                val watchdog = Runnable {
                    if (answered) return@Runnable
                    answered = true
                    CrashGuard.note("album-engine-timeout")
                    deliver(url, null)
                }
                handler.postDelayed(watchdog, ENGINE_FALLBACK_MS)
                engine.request(url, 1, SiteEngine.PRIORITY_HIGH) { page ->
                    if (answered) return@request
                    answered = true
                    handler.removeCallbacks(watchdog)
                    val built = page?.let { albumFrom(it) }
                    deliver(url, if (built != null && built.items.isNotEmpty()) built else null)
                }
            }
        }
    }

    private fun cacheWrite(payload: AlbumPayload) {
        disk.execute {
            try {
                AlbumCache.write(payload)
            } catch (error: Throwable) {
                CrashGuard.note("album-cache-write-failed")
            }
        }
    }

    /** Re-reads an album that came from disk cache, without blocking the screen. */
    private fun refreshInBackground(url: String) {
        if (!prefetching.add(url)) return
        val referer = feedUrl
        albumsPool.execute {
            val fetched = try {
                AlbumFetcher.fetch(url, referer)
            } catch (error: Throwable) {
                null
            }
            handler.post {
                prefetching.remove(url)
                if (fetched == null) return@post
                val payload = payloadFrom(url, fetched)
                if (payload.items.isEmpty()) return@post
                val previous = albums[url]
                albums[url] = payload
                albums[payload.pageUrl] = payload
                cacheWrite(payload)
                if (previous == null || previous.items.size != payload.items.size) notifyAlbum(url)
            }
        }
    }

    /**
     * True when [served] may be shown as [requested].
     *
     * Same address, or the same album id with a cosmetic difference. Anything else is a
     * different album and must never be delivered under this one's name.
     */
    private fun sameAlbum(requested: String, served: String): Boolean {
        if (served.isBlank()) return true
        if (served.trimEnd('/').equals(requested.trimEnd('/'), ignoreCase = true)) return true
        val a = albumIdOf(requested) ?: return true
        val b = albumIdOf(served) ?: return true
        return a == b
    }

    private fun albumIdOf(url: String): String? {
        val path = Trust.parse(url)?.path ?: return null
        return Regex("^/album/([A-Za-z0-9_-]+)/?$").find(path)?.groupValues?.getOrNull(1)
    }

    private fun deliver(url: String, payload: AlbumPayload?) {
        if (payload != null && !sameAlbum(url, payload.pageUrl)) {
            // Refuse rather than mislabel: a wrong album on screen is worse than an error.
            CrashGuard.note("album-mismatch")
            deliver(url, null)
            return
        }
        if (payload != null) {
            albums[url] = payload
            albums[payload.pageUrl] = payload
            cacheWrite(payload)
            prefetchImages(payload.items, 120, payload.pageUrl)
        }
        val callbacks = waiting.remove(url) ?: mutableListOf()
        for (entry in callbacks) entry(payload)
        if (payload != null) startResolving(url, payload)
    }

    private fun payloadFrom(url: String, fetched: AlbumFetcher.Fetched): AlbumPayload {
        learnTags(fetched.tags)
        val items = ArrayList<MediaItem>(fetched.links.size + fetched.media.size)
        val files = fetched.media
        // Keep the gallery record around: if an item page cannot be read, this is the
        // file that album itself declared, so downloads still get full-size media.
        galleryFiles[url] = files.map { it.url }
        for ((index, link) in fetched.links.withIndex()) {
            // The album's own gallery record already lists the files: use it when the
            // grid only carries a link, so downloads work even if a page is unreadable.
            val file = files.getOrNull(index)?.url
            val poster = link.thumb ?: if (link.kind == KIND_IMAGE) file else null
            items.add(
                MediaItem(
                    url = link.thumb ?: link.page,
                    kind = link.kind,
                    poster = poster,
                    page = link.page,
                    title = link.title,
                    provisional = true
                )
            )
        }
        if (items.isEmpty()) {
            items.addAll(fetched.media)
        }
        return AlbumPayload(
            author = fetched.author,
            title = fetched.title.ifBlank { "HotPic album" },
            pageUrl = url,
            items = items,
            details = fetched.details
        )
    }

    /**
     * The file the album's own gallery record lists at [index].
     *
     * Some item pages answer with the clip's *poster* instead of the clip, and the album
     * page itself still lists the real file. This is the fallback for exactly that case.
     */
    fun galleryFileAt(albumUrl: String?, index: Int): String? {
        if (albumUrl == null) return null
        val files = galleryFiles[albumUrl] ?: return null
        val file = files.getOrNull(index) ?: return null
        return file.takeIf { Trust.isMediaUrl(it) }
    }

    /**
     * Re-reads one album from the site, blocking the calling thread, and replaces what the
     * app knows about it.
     *
     * Used by the favourites sync: that runs on its own thread, and it needs the answer
     * before it can decide whether anything changed. The in-memory state is written on the
     * main thread, exactly as a normal album load does.
     *
     * @return the album as the site now describes it, or null when it could not be read.
     */
    fun refreshAlbumNow(url: String?, resolve: Boolean = true): AlbumPayload? {
        if (url == null || !Trust.isSiteUrl(url)) return null
        val referer = feedUrl
        val fetched = try {
            AlbumFetcher.fetch(url, referer)
        } catch (error: Throwable) {
            CrashGuard.note("favourite-refresh-failed")
            null
        } ?: return null
        val payload = try {
            payloadFrom(url, fetched)
        } catch (error: Throwable) {
            null
        }
        if (payload == null || payload.items.isEmpty()) return null
        val latch = CountDownLatch(1)
        handler.post {
            try {
                albums[url] = payload
                albums[payload.pageUrl] = payload
                // New pages have to be read again: this is a different list of items.
                resolved.remove(url)
                progress.remove(url)
                cacheWrite(payload)
                notifyAlbum(url)
                // A favourite sync re-reads fifty albums; resolving every item page of
                // every one of them is a thousand requests nobody is looking at. The
                // album resolves its own pages when it is opened.
                if (resolve) startResolving(url, payload)
            } catch (error: Throwable) {
                CrashGuard.note("favourite-refresh-apply-failed")
            } finally {
                latch.countDown()
            }
        }
        try {
            latch.await(4, TimeUnit.SECONDS)
        } catch (error: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        return payload
    }

    /** Count of resolved item pages, e.g. 12 to 60, while an album is being read. */
    fun loadProgress(url: String): Pair<Int, Int>? = progress[url]

    /** Plain-text description of one cached album, for the album probe. */
    fun describe(url: String): String {
        val payload = albums[url] ?: return "album not cached\n"
        val text = StringBuilder()
        text.append("items: ").append(payload.items.size)
        text.append(", with thumb: ").append(payload.items.count { it.poster != null })
        text.append(", provisional: ").append(payload.items.count { it.provisional }).append('\n')
        progress[url]?.let { text.append("resolving: ").append(it.first).append('/').append(it.second).append('\n') }
        for (item in payload.items.take(8)) {
            text.append("  ").append(item.kind).append(' ')
                .append(if (item.provisional) "page" else "file")
                .append(" poster=").append(item.poster != null)
                .append(' ').append(item.url.takeLast(46)).append('\n')
        }
        return text.toString()
    }

    fun addAlbumListener(listener: (String) -> Unit) {
        albumListeners.add(listener)
    }

    fun removeAlbumListener(listener: (String) -> Unit) {
        albumListeners.remove(listener)
    }

    private fun startResolving(url: String, payload: AlbumPayload) {
        if (resolved.contains(url) || resolving.contains(url)) return
        val targets = payload.items
            .filter { item ->
                item.page != null && (item.provisional || (item.kind == KIND_VIDEO && item.poster == null))
            }
            .take(MAX_ITEMS_TO_RESOLVE)
        if (targets.isEmpty()) {
            resolved.add(url)
            return
        }
        resolving.add(url)
        progress[url] = 0 to targets.size
        val total = targets.size
        val done = AtomicInteger(0)
        val found = ConcurrentHashMap<String, MediaItem>()
        for (target in targets) {
            val pageUrl = target.page ?: continue
            resolver.execute {
                // A parsing fault on one page must never take the app down.
                val item = try {
                    ItemResolver.resolve(pageUrl, url)
                } catch (error: Throwable) {
                    ResolveLog.note(pageUrl, "crash: ${error.javaClass.simpleName}")
                    null
                }
                if (item != null) found[pageUrl] = item
                val count = done.incrementAndGet()
                handler.post {
                    try {
                        progress[url] = count to total
                        if (count == total) {
                            finishResolving(url, found)
                        } else if (count % 4 == 0) {
                            // Show what has arrived so far instead of holding the whole
                            // album back until the last page lands.
                            merge(url, HashMap(found))
                        }
                    } catch (error: Throwable) {
                        CrashGuard.note("album-update-${error.javaClass.simpleName}")
                    }
                }
            }
        }
    }

    /**
     * Resolves one item page now, because a tile is on screen without a picture.
     *
     * Called from the grid adapter; cheap to call repeatedly for the same page.
     */
    fun prioritise(pageUrl: String?, albumUrl: String?) {
        if (pageUrl.isNullOrBlank()) return
        // Nothing to resolve: the file for this page is already on the phone.
        if (Offline.localFor(pageUrl) != null) return
        if (albumUrl.isNullOrBlank() || !Trust.isSiteUrl(pageUrl)) return
        val payload = albums[albumUrl] ?: return
        val item = payload.items.firstOrNull { it.page == pageUrl } ?: return
        if (!item.provisional) return
        if (!urgentTargets.add(pageUrl)) return
        urgent.execute {
            val resolved = try {
                ItemResolver.resolve(pageUrl, albumUrl)
            } catch (error: Throwable) {
                null
            } finally {
                urgentTargets.remove(pageUrl)
            }
            if (resolved == null) return@execute
            handler.post {
                val still = albums[albumUrl]?.items?.any { it.page == pageUrl && it.provisional } == true
                if (!still) return@post
                merge(albumUrl, mapOf(pageUrl to resolved))
            }
        }
    }

    /** Resolve attempts per album, so a page that never answers is retried, not latched. */
    private val resolveRetries: MutableMap<String, Int> = Collections.synchronizedMap(HashMap())

    private fun finishResolving(url: String, found: Map<String, MediaItem>) {
        resolving.remove(url)
        progress.remove(url)
        merge(url, found)
        val payload = albums[url]
        val pending = payload?.items?.count { it.provisional } ?: 0
        val tries = resolveRetries[url] ?: 0
        if (pending > 0 && tries < MAX_RESOLVE_RETRIES) {
            // Nothing (or not everything) came back: the tiles are still blank, so retry
            // on our own. Marking the album resolved here is what left a grid of empty
            // squares until the user reloaded the album by hand.
            resolveRetries[url] = tries + 1
            CrashGuard.note("resolve-retry")
            handler.postDelayed({
                val again = albums[url] ?: return@postDelayed
                if (resolving.contains(url)) return@postDelayed
                startResolving(url, again)
            }, 2500L * (tries + 1))
        } else {
            resolved.add(url)
            resolveRetries.remove(url)
        }
        startEngineVideoPass(url)
    }

    private fun merge(url: String, found: Map<String, MediaItem>) {
        val current = albums[url] ?: return
        val files = galleryFiles[url].orEmpty()
        val updated = current.items.mapIndexed { index, item ->
            val hit = item.page?.let { found[it] }
            if (hit != null) {
                return@mapIndexed item.copy(
                    url = hit.url,
                    kind = hit.kind,
                    poster = item.poster ?: hit.poster,
                    provisional = false
                )
            }
            // Fall back to the file the album's own gallery record listed.
            val file = files.getOrNull(index)
            if (item.provisional && file != null && detectMediaKind(file) == item.kind) {
                item.copy(url = file, provisional = false)
            } else {
                item
            }
        }
        val payload = current.copy(items = updated)
        albums[url] = payload
        albums[payload.pageUrl] = payload
        cacheWrite(payload)
        notifyAlbum(url)
        prefetchImages(updated, 20, url)
    }

    /**
     * Video pages build the file URL in script, so no static scan can see it. The
     * hidden engine makes the same requests a browser would, and every media request
     * it performs is captured - that is the last reliable way to get a video file.
     */
    private fun startEngineVideoPass(url: String) {
        val engine = engine ?: return
        val current = albums[url] ?: return
        val pending = current.items
            .filter { it.provisional && it.page != null }
            .take(MAX_ENGINE_RESOLVE)
        if (pending.isEmpty()) return
        val found = ConcurrentHashMap<String, MediaItem>()
        val queue = ArrayDeque(pending)
        CrashGuard.note("video-pass-${pending.size}")

        fun step() {
            val item = queue.removeFirstOrNull()
            if (item == null) {
                if (found.isNotEmpty()) merge(url, found)
                return
            }
            val page = item.page
            if (page == null) {
                step()
                return
            }
            engine.request(page, 0, SiteEngine.PRIORITY_HIGH) { result ->
                val media = result?.media.orEmpty()
                val hit = media.firstOrNull { it.isVideo } ?: media.firstOrNull()
                if (hit != null) found[page] = hit
                handler.postDelayed({ step() }, 120)
            }
        }
        step()
    }

    private fun notifyAlbum(url: String) {
        for (listener in albumListeners) {
            try {
                listener(url)
            } catch (error: Throwable) {
                // A screen may be gone; ignore it.
            }
        }
    }

    private fun albumFrom(page: SiteEngine.Page): AlbumPayload {
        val items = ArrayList<MediaItem>(page.items.size + page.media.size)
        if (page.items.isNotEmpty()) {
            for (link in page.items) {
                val thumb = link.thumb
                items.add(
                    MediaItem(
                        url = thumb ?: link.page,
                        kind = link.kind,
                        poster = thumb,
                        page = link.page,
                        title = link.title,
                        provisional = true
                    )
                )
            }
        } else {
            items.addAll(page.media)
        }
        return AlbumPayload(
            title = page.title.ifBlank { "HotPic album" },
            pageUrl = page.url,
            items = items
        )
    }

    /** Quietly loads albums that the user is likely to swipe to next. */
    fun prefetch(urls: List<String>) {
        val engine = engine ?: return
        for (url in urls) {
            if (url.isBlank() || !Trust.isSiteUrl(url)) continue
            if (albums.containsKey(url)) continue
            if (!prefetching.add(url)) continue
            engine.request(url, 0, SiteEngine.PRIORITY_LOW) { page ->
                prefetching.remove(url)
                val payload = page?.let { albumFrom(it) } ?: return@request
                if (payload.items.isEmpty()) return@request
                albums[url] = payload
                albums[payload.pageUrl] = payload
                prefetchImages(payload.items, 6, payload.pageUrl)
            }
        }
    }

    /**
     * Reads the albums around the one on screen.
     *
     * Two in each direction, because a fast swipe can overshoot one: by the time the
     * pager settles, the neighbour is usually already in memory.
     */
    fun prefetchAround(index: Int) {
        if (feed.isEmpty()) return
        val urls = ArrayList<String>(6)
        for (step in 1..3) {
            if (index + step < feed.size) urls.add(feed[index + step].url)
        }
        for (step in 1..3) {
            if (index - step >= 0) urls.add(feed[index - step].url)
        }
        prefetch(urls)
    }

    private fun prefetchNeighbours(url: String) {
        val index = feed.indexOfFirst { it.url == url }
        if (index >= 0) prefetchAround(index)
    }

    /** Warms the picture cache so a grid appears without a spinner. */
    /** When each picture was last queued for preloading, so merges do not repeat it. */
    private val queuedAt = HashMap<String, Long>()

    fun prefetchImages(items: List<MediaItem>, limit: Int = 24, referer: String = Trust.HOME_URL) {
        if (!Settings.preload) return
        val count = limit.coerceAtMost(items.size)
        // Spaced out rather than fired at once: 120 simultaneous thumbnail requests is how
        // a CDN starts answering 429 to everything, including the tiles on screen.
        for (index in 0 until count) {
            val item = items[index]
            val data = item.thumbUrl()
            if (data == null || !Trust.isMediaUrl(data)) continue
            // An album is merged several times while it resolves, and each merge used to
            // queue the same 120 pictures again. One queue per picture per ten seconds.
            val now = System.currentTimeMillis()
            val queued = queuedAt[data]
            if (queued != null && now - queued < 10_000L) continue
            if (queuedAt.size > 4000) queuedAt.clear()
            queuedAt[data] = now
            val delay = (index * 25L).coerceAtMost(4000L)
            if (delay <= 0L) {
                Thumbs.prefetch(data, referer)
            } else {
                handler.postDelayed({
                    Thumbs.prefetch(data, referer)
                }, delay)
            }
        }
    }

    fun backToTop(): Boolean {
        if (feed.isEmpty()) {
            loadFeed(true) { _, _ -> }
            return true
        }
        val engine = engine ?: return false
        engine.request(feedUrl, 0, SiteEngine.PRIORITY_HIGH) { page ->
            if (page != null && page.albums.isNotEmpty()) {
                feed.clear()
                merge(page.albums)
            }
        }
        return true
    }

    private fun samePage(left: String, right: String): Boolean {
        val a = Trust.parse(left)
        val b = Trust.parse(right)
        if (a?.host != b?.host) return false
        return a?.path?.trimEnd('/') == b?.path?.trimEnd('/')
    }

    /** Releases engine resources when the app goes away. */
    fun shutdown() {
        handler.removeCallbacksAndMessages(null)
        engine?.destroy()
        engine = null
        waiting.clear()
        prefetching.clear()
        albums.clear()
        feed.clear()
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/SearchActivity.kt`

```kotlin
package cc.hotpic.browser

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView

/**
 * The search screen.
 *
 * Opening it puts the cursor in the field and raises the keyboard, with the saved
 * searches underneath. Typing filters tags and albums already on the phone, so a search
 * can finish without a network round trip — and "Search the site for …" is always the
 * first row for anything else.
 */
class SearchActivity : Activity() {

    private class Row(
        val label: String,
        val subtitle: String,
        val query: String,
        val url: String?,
        /** True when this row should run the site's own search in the site view. */
        val onSite: Boolean = false
    )

    private lateinit var input: EditText
    private lateinit var list: ListView
    private lateinit var label: TextView
    private lateinit var empty: TextView
    private val adapter = RowAdapter()
    private var rows: List<Row> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("search-screen")
        setContentView(R.layout.activity_search)
        input = findViewById(R.id.searchInput)
        list = findViewById(R.id.searchList)
        label = findViewById(R.id.listLabel)
        empty = findViewById(R.id.searchEmpty)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.btnClear).setOnClickListener {
            input.setText("")
            refresh()
        }
        list.adapter = adapter
        list.setOnItemClickListener { _, _, position, _ ->
            rows.getOrNull(position)?.let { row ->
                when {
                    row.onSite -> setResult(
                        RESULT_OK,
                        Intent().putExtra(EXTRA_QUERY, row.query).putExtra(EXTRA_SITE, true)
                    )
                    row.url != null -> setResult(RESULT_OK, Intent().putExtra(EXTRA_URL, row.url))
                    else -> setResult(RESULT_OK, Intent().putExtra(EXTRA_QUERY, row.query))
                }
                finish()
            }
        }
        input.setOnEditorActionListener { _, actionId, event ->
            val pressed = event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN
            if (actionId == EditorInfo.IME_ACTION_SEARCH || pressed) {
                submit()
                true
            } else {
                false
            }
        }
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(text: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(text: Editable?) {
                refresh()
            }
        })

        refresh()
        input.requestFocus()
        // The keyboard only follows focus once the window is laid out.
        input.postDelayed({
            try {
                val manager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                manager.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT)
            } catch (error: Throwable) {
                CrashGuard.note("keyboard-failed")
            }
        }, 220L)
    }

    private fun submit() {
        val text = input.text.toString().trim()
        if (text.isEmpty()) return
        setResult(RESULT_OK, Intent().putExtra(EXTRA_QUERY, text))
        finish()
    }

    private fun refresh() {
        val text = input.text.toString().trim()
        val out = ArrayList<Row>()
        if (text.isNotEmpty()) {
            out.add(Row("Search the site for \u201c$text\u201d", "Fetches results from HotPic", text, null))
            // The escape hatch: the site's own page always searches, because it is the
            // site doing it. Its address is learned and used natively from then on.
            out.add(Row("Open the site's search", "Always works — runs in the site view", text, null, onSite = true))
            for (suggestion in Repository.suggestions(text)) {
                out.add(Row(suggestion.label, suggestion.subtitle, suggestion.query, suggestion.url))
            }
            label.text = "Suggestions"
        } else {
            for (recent in recents()) {
                out.add(Row(recent, "Recent search", recent, null))
            }
            // The site's tags are the other half of its catalogue: list the ones this
            // phone has seen, so a tag can be opened without typing its name.
            for (tag in Repository.tags().take(12)) {
                out.add(Row(tag.label, "Tag", tag.label, tag.url))
            }
            label.text = "Recent searches and tags"
        }
        rows = out
        adapter.notifyDataSetChanged()
        empty.visibility = if (out.isEmpty()) View.VISIBLE else View.GONE
        list.visibility = if (out.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun recents(): List<String> {
        val prefs = Settings.prefs(this)
        val raw = prefs.getString("recent_searches", null) ?: return emptyList()
        return raw.split("\n").map { it.trim() }.filter { it.isNotEmpty() }.take(8)
    }

    private inner class RowAdapter : BaseAdapter() {
        override fun getCount(): Int = rows.size
        override fun getItem(position: Int): Any = rows[position]
        override fun getItemId(position: Int): Long = rows[position].label.hashCode().toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: layoutInflater.inflate(R.layout.item_section, parent, false)
            val row = rows[position]
            view.findViewById<TextView>(R.id.sectionTitle).text = row.label
            view.findViewById<TextView>(R.id.sectionSubtitle).text = row.subtitle
            return view
        }
    }

    companion object {
        const val EXTRA_QUERY = "search_query"
        const val EXTRA_SITE = "search_on_site"
        const val EXTRA_URL = "search_url"
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Settings.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import android.content.SharedPreferences

/**
 * One place for the app's preferences.
 *
 * The cache sizes live here because two very different stores read them: the picture
 * cache ([DiskCache]) and the video cache ([MediaCache]). Both watch these values, so
 * a change in the settings screen takes effect without restarting the app.
 */
object Settings {

    private const val PREFS = "hotpic"
    private const val KEY_IMAGE_MB = "cache_image_mb"
    private const val KEY_VIDEO_MB = "cache_video_mb"
    private const val KEY_SOFTWARE_VIDEO = "video_software"
    private const val KEY_PRELOAD = "preload_albums"
    private const val KEY_OFFLINE_FAVOURITES = "offline_favourites"
    private const val KEY_SEARCH_TEMPLATE = "search_template"
    private const val KEY_LIVE_CDN = "live_cdn"
    private const val KEY_APP_LOCK = "app_lock"
    private const val KEY_PARALLEL_FETCH = "parallel_fetch"
    private const val KEY_AUTO_UPDATE = "auto_update"
    private const val KEY_UPDATE_TOKEN = "update_token"

    /** Picture bytes on disk: thumbnails and the full-size pictures already opened. */
    private val IMAGE_STEPS = intArrayOf(300, 750, 1500, 3000, 6000)
    /** Video bytes on disk: anything watched is kept, so a rewatch is instant. */
    private val VIDEO_STEPS = intArrayOf(500, 1000, 2000, 4000, 8000)

    const val DEFAULT_IMAGE_MB = 1500
    const val DEFAULT_VIDEO_MB = 2000

    private fun prefs(): SharedPreferences? {
        val context = HotPicApp.instance ?: return null
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var imageCacheMb: Int
        get() = (prefs()?.getInt(KEY_IMAGE_MB, DEFAULT_IMAGE_MB) ?: DEFAULT_IMAGE_MB).coerceAtLeast(100)
        set(value) {
            prefs()?.edit()?.putInt(KEY_IMAGE_MB, value.coerceAtLeast(100))?.apply()
            DiskCache.forgetTrim()
        }

    var videoCacheMb: Int
        get() = (prefs()?.getInt(KEY_VIDEO_MB, DEFAULT_VIDEO_MB) ?: DEFAULT_VIDEO_MB).coerceAtLeast(100)
        set(value) {
            prefs()?.edit()?.putInt(KEY_VIDEO_MB, value.coerceAtLeast(100))?.apply()
            // The evictor's limit is fixed when the cache opens, so drop it and let
            // the next playback reopen it at the new size.
            MediaCache.release()
        }

    /** Some phones advertise a hardware video decoder that never draws a frame. */
    var softwareVideo: Boolean
        get() = prefs()?.getBoolean(KEY_SOFTWARE_VIDEO, false) ?: false
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_SOFTWARE_VIDEO, value)?.apply()
        }

    /** Look for a new release in the background (at most every few hours). */
    var autoUpdate: Boolean
        get() = prefs()?.getBoolean(KEY_AUTO_UPDATE, true) ?: true
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_AUTO_UPDATE, value)?.apply()
        }

    /**
     * Optional GitHub token for a private repository.
     *
     * This repository is private, and GitHub answers 404 to anonymous requests for a
     * private repository — on purpose, so it cannot be discovered. A fine-grained token
     * limited to this repository with read-only contents is enough to check releases and
     * download the APK. Left blank, updates are only found for a public repository.
     */
    var updateToken: String
        get() = prefs()?.getString(KEY_UPDATE_TOKEN, "").orEmpty()
        set(value) {
            prefs()?.edit()?.putString(KEY_UPDATE_TOKEN, value.trim())?.apply()
        }

    /**
     * A search address that is known to work, with `%s` where the query goes.
     *
     * Discovered on the device the first time a search URL answers with albums, then
     * kept, so later searches cost exactly one request.
     */
    /** The numbered CDN that answered last time, so a restart need not probe again. */
    var liveCdn: String?
        get() = prefs()?.getString(KEY_LIVE_CDN, null)?.takeIf { it.isNotBlank() }
        set(value) {
            val editor = prefs()?.edit() ?: return
            if (value.isNullOrBlank()) editor.remove(KEY_LIVE_CDN) else editor.putString(KEY_LIVE_CDN, value)
            editor.apply()
        }

    var searchTemplate: String?
        get() = prefs()?.getString(KEY_SEARCH_TEMPLATE, null)
        set(value) {
            prefs()?.edit()?.putString(KEY_SEARCH_TEMPLATE, value)?.apply()
        }

    /**
     * Fetch one file over several connections.
     *
     * The CDN honours `Range`, and a phone with a fast link usually reaches its ceiling
     * per connection rather than in total; three ranges on one file is worth roughly
     * three times one connection. Off only for a network that dislikes it.
     */
    var parallelFetch: Boolean
        get() = prefs()?.getBoolean(KEY_PARALLEL_FETCH, true) ?: true
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_PARALLEL_FETCH, value)?.apply()
        }

    /** Ask for fingerprint, face or PIN when the app comes back. Off unless asked. */
    var appLock: Boolean
        get() = prefs()?.getBoolean(KEY_APP_LOCK, false) ?: false
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_APP_LOCK, value)?.apply()
        }

    /**
     * Keep favourited albums on the phone, in private storage.
     *
     * On by default: a favourite is meant to still be there when the network is not. The
     * files never appear in the gallery or in `Download/`, and clearing the caches does
     * not touch them.
     */
    var offlineFavourites: Boolean
        get() = prefs()?.getBoolean(KEY_OFFLINE_FAVOURITES, true) ?: true
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_OFFLINE_FAVOURITES, value)?.apply()
        }

    /** Read the next few albums before the user gets to them. */
    var preload: Boolean
        get() = prefs()?.getBoolean(KEY_PRELOAD, true) ?: true
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_PRELOAD, value)?.apply()
        }

    fun nextImageStep(current: Int): Int = next(IMAGE_STEPS, current)

    fun nextVideoStep(current: Int): Int = next(VIDEO_STEPS, current)

    private fun next(steps: IntArray, current: Int): Int {
        for (step in steps) if (step > current) return step
        return steps.last()
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0) return "empty"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(java.util.Locale.US, "%.0f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(java.util.Locale.US, "%.0f MB", mb)
        return String.format(java.util.Locale.US, "%.1f GB", mb / 1024.0)
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/SettingsActivity.kt`

```kotlin
package cc.hotpic.browser

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import java.util.concurrent.Executors

/**
 * Storage and playback settings.
 *
 * The caches are the reason the app feels fast, so they are worth showing: how much
 * is on disk, how much may be, and one tap to get the space back.
 */
class SettingsActivity : Activity() {

    private lateinit var imageUsage: TextView
    private lateinit var videoUsage: TextView
    private lateinit var cacheNote: TextView
    private lateinit var offlineUsage: TextView
    private lateinit var updateStatus: TextView
    private lateinit var tokenStatus: TextView
    private val worker = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("settings-screen")
        setContentView(R.layout.activity_settings)

        imageUsage = findViewById(R.id.imageUsage)
        videoUsage = findViewById(R.id.videoUsage)
        cacheNote = findViewById(R.id.cacheNote)
        offlineUsage = findViewById(R.id.offlineUsage)
        updateStatus = findViewById(R.id.updateStatus)
        tokenStatus = findViewById(R.id.tokenStatus)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnImageLimit).setOnClickListener {
            chooseLimit(
                title = "Pictures on disk",
                current = Settings.imageCacheMb,
                steps = intArrayOf(300, 750, 1500, 3000, 6000)
            ) { chosen ->
                Settings.imageCacheMb = chosen
                refresh()
                worker.execute {
                    // Apply the new ceiling now rather than at the next write.
                    DiskCache.trimNow()
                }
            }
        }

        findViewById<Button>(R.id.btnVideoLimit).setOnClickListener {
            chooseLimit(
                title = "Videos on disk",
                current = Settings.videoCacheMb,
                steps = intArrayOf(500, 1000, 2000, 4000, 8000)
            ) { chosen ->
                Settings.videoCacheMb = chosen
                refresh()
            }
        }

        findViewById<Button>(R.id.btnClearPictures).setOnClickListener {
            confirm("Clear the picture cache?") {
                DiskCache.clear()
                Thumbs.forget()
                refresh()
                toast("Pictures cleared")
            }
        }

        findViewById<Button>(R.id.btnClearVideos).setOnClickListener {
            confirm("Clear the video cache?") {
                MediaCache.clear()
                Clips.clear(this)
                refresh()
                toast("Videos cleared")
            }
        }

        findViewById<Button>(R.id.btnClearAll).setOnClickListener {
            confirm("Clear every cache?") {
                DiskCache.clear()
                MediaCache.clear()
                Clips.clear(this)
                Thumbs.forget()
                refresh()
                toast("Cache cleared")
            }
        }

        val parallel = findViewById<CheckBox>(R.id.checkParallel)
        parallel.isChecked = Settings.parallelFetch
        parallel.setOnCheckedChangeListener { _, checked -> Settings.parallelFetch = checked }

        val lock = findViewById<CheckBox>(R.id.checkLock)
        val lockNote = findViewById<TextView>(R.id.lockNote)
        fun paintLock() {
            lock.isChecked = Settings.appLock
            lockNote.text = if (Settings.appLock) {
                "On. The app asks when it comes back to the front."
            } else {
                AppLock.echo(this)
            }
        }
        paintLock()
        lock.setOnCheckedChangeListener { _, checked ->
            if (checked && !AppLock.canUse(this)) {
                lock.isChecked = false
                toast(AppLock.echo(this))
                return@setOnCheckedChangeListener
            }
            Settings.appLock = checked
            if (checked) AppLock.markUnlocked()
            // Applies to this window immediately; every other screen picks it up when it
            // starts, so turning the lock off does not need a restart.
            AppLock.secure(this)
            paintLock()
            toast(if (checked) "App lock on" else "App lock off")
        }

        val software = findViewById<CheckBox>(R.id.checkSoftware)
        software.isChecked = Settings.softwareVideo
        software.setOnCheckedChangeListener { _, checked ->
            Settings.softwareVideo = checked
            toast(if (checked) "Software decoding on" else "Software decoding off")
        }

        val offline = findViewById<CheckBox>(R.id.checkOffline)
        offline.isChecked = Settings.offlineFavourites
        offline.setOnCheckedChangeListener { _, checked ->
            Settings.offlineFavourites = checked
            if (checked) Offline.resume(this)
            toast(if (checked) "Favourites are kept on the phone" else "Favourites stay online only")
        }
        findViewById<Button>(R.id.btnOfflinePrune).setOnClickListener {
            worker.execute {
                val gone = Offline.removeUnfavourited()
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    toast(if (gone > 0) "Removed $gone album${if (gone == 1) "" else "s"}" else "Nothing to remove")
                    refresh()
                }
            }
        }
        findViewById<Button>(R.id.btnClearOffline).setOnClickListener {
            confirm("Remove every offline copy?") {
                worker.execute {
                    val gone = Offline.removeAll()
                    runOnUiThread {
                        if (isFinishing || isDestroyed) return@runOnUiThread
                        toast(if (gone > 0) "Removed $gone album${if (gone == 1) "" else "s"}" else "Nothing to remove")
                        refresh()
                    }
                }
            }
        }

        val updates = findViewById<CheckBox>(R.id.checkUpdates)
        updates.isChecked = Settings.autoUpdate
        updates.setOnCheckedChangeListener { _, checked -> Settings.autoUpdate = checked }
        updateStatus.text = "This build: ${Updater.currentVersion()}"
        findViewById<Button>(R.id.btnCheckUpdates).setOnClickListener { checkForUpdates() }
        findViewById<Button>(R.id.btnUpdateToken).setOnClickListener { askForToken() }
        findViewById<Button>(R.id.btnReleasesPage).setOnClickListener { openReleases() }
        showTokenState()

        val preload = findViewById<CheckBox>(R.id.checkPreload)
        preload.isChecked = Settings.preload
        preload.setOnCheckedChangeListener { _, checked -> Settings.preload = checked }

        refresh()
    }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }

    private fun chooseLimit(
        title: String,
        current: Int,
        steps: IntArray,
        apply: (Int) -> Unit
    ) {
        val labels = steps.map { mb ->
            val gb = mb / 1024f
            val size = if (mb >= 1024) String.format(java.util.Locale.US, "%.1f GB", gb)
            else "$mb MB"
            if (mb == current) "$size  (current)" else size
        }.toTypedArray()
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(title)
            .setItems(labels) { _, which -> apply(steps[which]) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun confirm(message: String, run: () -> Unit) {
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(message)
            .setPositiveButton("Clear") { _, _ -> run() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    /** Sizes are measured on disk, so they happen off the main thread. */
    private fun refresh() {
        val imageLimit = Settings.imageCacheMb
        val videoLimit = Settings.videoCacheMb
        imageUsage.text = "Up to ${Settings.formatBytes(imageLimit.toLong() * 1024 * 1024)}…"
        videoUsage.text = "Up to ${Settings.formatBytes(videoLimit.toLong() * 1024 * 1024)}…"
        worker.execute {
            val pictures = DiskCache.sizeBytes()
            val count = DiskCache.count()
            val videos = MediaCache.sizeBytes() + Clips.sizeBytes(this@SettingsActivity)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                imageUsage.text =
                    "${Settings.formatBytes(pictures)} used of " +
                        Settings.formatBytes(imageLimit.toLong() * 1024 * 1024) +
                        "  ·  $count files"
                videoUsage.text =
                    "${Settings.formatBytes(videos)} used of " +
                        Settings.formatBytes(videoLimit.toLong() * 1024 * 1024)
                val offlineAlbums = Offline.albumCount()
                val offlineBytes = Offline.totalBytes()
                offlineUsage.text = if (offlineAlbums <= 0) {
                    "No albums saved offline yet — starring one saves it."
                } else {
                    "$offlineAlbums album${if (offlineAlbums == 1) "" else "s"} kept offline · " +
                        Settings.formatBytes(offlineBytes) + " · private to this app"
                }
                cacheNote.text =
                    "Clearing a cache never touches what you downloaded: those files live in " +
                        "Download/HotPic and stay until you delete them."
            }
        }
    }

    private fun showTokenState() {
        tokenStatus.text = if (Settings.updateToken.isBlank()) {
            "No access token — only a public repository can be checked."
        } else {
            "Access token saved — private repository updates work."
        }
    }

    private fun askForToken() {
        val input = android.widget.EditText(this)
        input.setSingleLine(true)
        input.hint = "github_pat_…"
        input.setText(Settings.updateToken)
        val pad = (16 * resources.displayMetrics.density).toInt()
        input.setPadding(pad, pad, pad, pad)
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("GitHub access token")
            .setMessage("A fine-grained token for ZahidIUBAT/Hpic with read-only Contents.")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                Settings.updateToken = input.text.toString()
                showTokenState()
                updateStatus.text = "Checking…"
                // Prove the token immediately instead of leaving the old error on screen.
                checkForUpdates()
            }
            .setNeutralButton("Clear") { _, _ ->
                Settings.updateToken = ""
                showTokenState()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun openReleases() {
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, android.net.Uri.parse(RELEASES_PAGE))
            )
        } catch (error: Throwable) {
            toast("No browser answered")
        }
    }

    private fun checkForUpdates() {
        updateStatus.text = "Checking GitHub…"
        Updater.check(this) { release, problem ->
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (release != null) {
                    updateStatus.text = "Version ${release.version} is available"
                    promptUpdate(release)
                } else {
                    updateStatus.text = "Up to date (${Updater.currentVersion()})"
                    if (problem != null) updateStatus.text = "Couldn't check: $problem"
                }
            }
        }
    }

    private fun promptUpdate(release: Updater.Release) {
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Update ${release.version} available")
            .setMessage(release.notes.ifBlank { "A newer build is published on GitHub." })
            .setPositiveButton("Download & install") { _, _ -> installUpdate(release) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun installUpdate(release: Updater.Release) {
        if (!Updater.canInstall(this)) {
            Updater.askForInstallPermission(this)
            toast("Allow installs from HotPic, then tap Check now again")
            return
        }
        updateStatus.text = "Downloading ${release.version}…"
        Updater.download(
            context = this,
            release = release,
            progress = { written, total ->
                runOnUiThread {
                    if (!isFinishing) updateStatus.text = Updater.sizeLabel(written, total)
                }
            },
            done = { file ->
                runOnUiThread {
                    updateStatus.text = "Version ${release.version} downloaded"
                    Updater.install(this, file)
                }
            },
            fail = { message ->
                runOnUiThread { updateStatus.text = "Download failed: $message" }
            }
        )
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val RELEASES_PAGE = "https://github.com/ZahidIUBAT/Hpic/releases"

        fun open(activity: Activity) {
            try {
                activity.startActivity(Intent(activity, SettingsActivity::class.java))
            } catch (error: Throwable) {
                CrashGuard.note("settings-open-failed")
            }
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/SiteEngine.kt`

```kotlin
package cc.hotpic.browser

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject

/**
 * Headless HotPic engine.
 *
 * A WebView that never shows up on screen does all the talking to the site:
 * it loads a page, lets the site's own scripts run, optionally scrolls to force
 * lazy content into the DOM, then hands back a plain JSON description of that
 * page through [hotpic-page.js]. Every native screen works from that data, so
 * the app itself never has to render a web page.
 *
 * Callbacks are always delivered on the main thread, one job at a time.
 */
/** One of the site's own tag/category links. */
data class TagLink(val label: String, val url: String)

class SiteEngine(val webView: WebView) {

    data class Page(
        val url: String,
        val title: String,
        val pageType: String,
        val media: List<MediaItem>,
        val albums: List<AlbumCard>,
        val nav: Map<String, String>,
        val pages: List<String>,
        val items: List<AlbumLink>,
        val tags: List<TagLink> = emptyList()
    ) {
        val isAlbum: Boolean get() = pageType == "album" || (media.isNotEmpty() && albums.isEmpty())
    }

    private class Job(
        val url: String,
        val scrolls: Int,
        val priority: Int,
        val callback: (Page?) -> Unit,
        /** When set, this job types the query into the site's own search box first. */
        val query: String? = null
    ) {
        var submitted = false
        var rechecks = 0
    }

    private val pageScript: String by lazy { asset("hotpic-page.js") }
    private val guardScript: String by lazy { asset("hotpic-guard.js") }

    /**
     * The site's own search box, as one shared script (`hotpic-search.js`).
     *
     * It used to be an inline copy here *and* another one in the site view, which is how
     * the upload form kept receiving search queries after one of them was fixed. There is
     * one file now, and `tools/extractor-test/search.js` runs it against an upload form, a
     * header search box and a page with no box at all.
     */
    private val searchScript: String by lazy { asset("hotpic-search.js") }

    private val handler = Handler(Looper.getMainLooper())
    private val high = ArrayDeque<Job>()
    private val low = ArrayDeque<Job>()
    private var active: Job? = null
    private var scrollsLeft = 0
    /**
     * Media the WebView itself pulled in. Written from the WebView's IO threads and
     * read on the main thread, so every access is guarded: an unguarded copy threw
     * ArrayIndexOutOfBounds inside LinkedHashMap while a page was still loading.
     */
    private val captured = LinkedHashMap<String, MediaItem>()
    private val capturedLock = Any()

    private fun captureMedia(url: String, kind: String) {
        synchronized(capturedLock) {
            if (captured.size >= MAX_CAPTURE) return
            captured[url] = MediaItem(url = url, kind = kind)
        }
    }

    private fun drainCaptured(): List<MediaItem> {
        return synchronized(capturedLock) {
            val copy = captured.values.toList()
            captured.clear()
            copy
        }
    }

    private fun resetCaptured() {
        synchronized(capturedLock) { captured.clear() }
    }
    private var settling = false
    private var loadedUrl: String? = null
    private var lastNav: Map<String, String> = emptyMap()
    private var lastTags: List<TagLink> = emptyList()

    /** Tags the site exposed on the last page it loaded. */
    val tags: List<TagLink> get() = lastTags

    /** The site's own search page, as advertised by its navigation. */
    private fun searchPage(): String {
        val nav = lastNav
        for (key in listOf("search", "searchresults", "find", "explore")) {
            for ((name, url) in nav) if (name.lowercase() == key) return url
        }
        return Trust.HOME_URL.trimEnd('/') + "/search"
    }

    private val timeout = Runnable { failActive("The site took too long to answer.") }

    val blocked: Int get() = AdBlocker.blockCount.get()

    /** URL of the page currently sitting in the engine, if any. */
    val currentUrl: String? get() = loadedUrl

    init {
        CrashGuard.note("engine-create")
        configure()
        CrashGuard.note("engine-configured")
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configure() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadsImagesAutomatically = false
        settings.blockNetworkImage = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.setSupportMultipleWindows(false)
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.setGeolocationEnabled(false)
        settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.userAgentString = USER_AGENT
        webView.setBackgroundColor(0x00000000)
        webView.addJavascriptInterface(Bridge(), "HotPicNative")

        // A page that calls alert()/confirm() must never be able to pop a dialog:
        // this WebView is off-screen and must stay completely passive.
        webView.webChromeClient = object : WebChromeClient() {
            override fun onJsAlert(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                result?.cancel()
                return true
            }

            override fun onJsConfirm(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                result?.cancel()
                return true
            }

            override fun onJsPrompt(
                view: WebView?,
                url: String?,
                message: String?,
                defaultValue: String?,
                result: JsPromptResult?
            ): Boolean {
                result?.cancel()
                return true
            }

            override fun onShowFileChooser(
                view: WebView?,
                filePathCallback: android.webkit.ValueCallback<Array<android.net.Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                filePathCallback?.onReceiveValue(null)
                return true
            }

            override fun onPermissionRequest(request: PermissionRequest?) {
                request?.deny()
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {
                callback?.invoke(origin, false, false)
            }
        }

        // The guard runs before any page script, the same way the browser does it.
        try {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                WebViewCompat.addDocumentStartJavaScript(webView, guardScript, setOf("*"))
            }
        } catch (error: Throwable) {
            // Older or broken WebView: the native filter still does the blocking.
        }
        webView.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return true
                if (!request.isForMainFrame) return true
                if (!Trust.isSiteUrl(url)) return true
                return false
            }

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val uri = request?.url ?: return null
                val url = uri.toString()
                if (AdBlocker.isBlocked(uri)) {
                    AdBlocker.recordBlock(uri.host)
                    return emptyResponse()
                }
                val kind = detectMediaKind(url)
                if (kind != null && Trust.isMediaUrl(url)) {
                    Trust.registerMediaHost(Trust.hostOf(url))
                    captureMedia(url, kind)
                }
                return null
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                inject()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                // The engine needs its introspection hooks on every page, and a
                // late injection covers reloads that clear the context.
                inject()
                val job = active ?: return
                if (job.query != null && !job.submitted) {
                    // This load was only the search page; type the query in now.
                    submitSearch(job)
                    return
                }
                if (settling) {
                    // A settle is already on its way; make sure one really runs even
                    // if the earlier callback was cancelled.
                    handler.postDelayed({ settle(job) }, SETTLE_MS)
                    return
                }
                settling = true
                handler.removeCallbacks(timeout)
                handler.postDelayed({ settle(job) }, SETTLE_MS)
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: android.webkit.WebResourceError?
            ) {
                if (request?.isForMainFrame == true) failActive("Can't reach HotPic right now.")
            }
        }
    }

    fun request(url: String, scrolls: Int = 0, priority: Int = PRIORITY_HIGH, callback: (Page?) -> Unit) {
        CrashGuard.note("engine-load")
        if (!Trust.isSiteUrl(url)) {
            callback(null)
            return
        }
        val job = Job(url, scrolls.coerceIn(0, MAX_SCROLLS), priority, callback)
        if (priority >= PRIORITY_HIGH) high.addLast(job) else low.addLast(job)
        pump()
    }

    /**
     * Search through the site's own box.
     *
     * Guessing URL shapes is what made search return nothing: the site decides where
     * its results live. This loads its search page, fills the form the way a person
     * would and reads whatever page comes back.
     */
    fun search(query: String, callback: (Page?) -> Unit) {
        CrashGuard.note("engine-search")
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            callback(null)
            return
        }
        // The search box lives in the site's header, so use the page that is already
        // loaded — but only if that page can be a search page at all. An upload form
        // was being reused here, and the query landed in its "Album title" field.
        val current = loadedUrl
        val live = webView.url
        val formPage = (current != null && EDIT_PAGE.containsMatchIn(current)) ||
            (live != null && EDIT_PAGE.containsMatchIn(live))
        if (current != null && active == null && !formPage) {
            val job = Job(current, 0, PRIORITY_HIGH, callback, trimmed)
            active = job
            scrollsLeft = 0
            resetCaptured()
            settling = false
            handler.removeCallbacks(timeout)
            handler.postDelayed(timeout, TIMEOUT_MS)
            submitSearch(job)
            return
        }
        val job = Job(Trust.HOME_URL, 0, PRIORITY_HIGH, callback, trimmed)
        high.addLast(job)
        pump()
    }

    private fun submitSearch(job: Job) {
        val query = job.query ?: return
        job.submitted = true
        val literal = try {
            JSONObject.quote(query)
        } catch (error: Throwable) {
            "\"" + query.replace("\"", "") + "\""
        }
        handler.removeCallbacks(timeout)
        handler.postDelayed(timeout, TIMEOUT_MS)
        try {
            val script = searchScript + "\n;window.__hotpicSearch(" + literal + ");"
            webView.evaluateJavascript(script) { result ->
                if (active !== job) return@evaluateJavascript
                val outcome = result?.trim()?.trim('"').orEmpty()
                if (outcome == "skip") {
                    CrashGuard.note("search-form-skipped")
                }
                if (outcome != "submit" && outcome != "navigate") {
                    // No search box on that page: read what is already there instead
                    // of waiting for a navigation that will never come.
                    handler.postDelayed({ if (active === job) settle(job) }, 900L)
                } else {
                    // Form submitted: give the site time to render results in place.
                    handler.postDelayed({ if (active === job) settle(job) }, 2600L)
                }
            }
        } catch (error: Throwable) {
            settle(job)
        }
    }

    /**
     * Moves the list on screen to its next page.
     *
     * Three ways, in the order a person would try them: the site's own pager link, then
     * a "load more" style button, then a scroll for lists that simply append. The method
     * actually used is reported back, so the app can cache what worked and show it in
     * Diagnostics instead of guessing.
     */
    fun nextPage(callback: (Page?, String) -> Unit) = nextPage(callback, 0)

    /**
     * The list's next page.
     *
     * A busy engine used to answer "busy" immediately, and the caller reported that as
     * "No more albums." - so one unlucky scroll while another page was being read ended
     * the list for good, which is exactly what a grid that stops growing looks like. Now
     * the request waits for the engine (up to [PAGER_WAITS] short rounds) before it gives
     * up, and "no more albums" is only ever said about a page that really has no pager.
     */
    private fun nextPage(callback: (Page?, String) -> Unit, waits: Int) {
        val current = loadedUrl ?: webView.url
        if (current == null || !Trust.isSiteUrl(current)) {
            callback(null, "none")
            return
        }
        if (active != null) {
            if (waits >= PAGER_WAITS) {
                callback(null, "busy")
                return
            }
            handler.postDelayed({ nextPage(callback, waits + 1) }, PAGER_WAIT_MS)
            return
        }
        try {
            webView.evaluateJavascript(PAGER_SCRIPT) { raw ->
                val outcome = decodeJson(raw ?: "")
                when {
                    outcome == "none" -> callback(null, "none")
                    outcome == "button" -> handler.postDelayed({
                        more(2) { page -> callback(page, "button") }
                    }, 900L)
                    Trust.isSiteUrl(outcome) -> request(outcome, 0, PRIORITY_HIGH) { page ->
                        callback(page, "link")
                    }
                    else -> callback(null, "none")
                }
            }
        } catch (error: Throwable) {
            callback(null, "error")
        }
    }

    /**
     * Describes the forward controls on a list page as the page's live DOM sees them.
     *
     * Paging is the one thing that cannot be settled from a static parse: the control can
     * be a link, a button drawn by script, or an infinite scroll. This returns plain text
     * — every element whose text, class or label looks like "next"/"more"/"page", with its
     * tag, class, text and href — so the markup can be copied off the phone.
     */
    fun pagerReport(url: String, callback: (String) -> Unit) {
        if (!Trust.isSiteUrl(url)) {
            callback("not a site address: $url\n")
            return
        }
        request(url, 0, PRIORITY_HIGH) { page ->
            if (page == null) {
                callback("engine could not load $url\n")
                return@request
            }
            try {
                webView.evaluateJavascript(REPORT_SCRIPT) { raw ->
                    callback(decodeJson(raw ?: ""))
                }
            } catch (error: Throwable) {
                callback("script failed: ${error.javaClass.simpleName}\n")
            }
        }
    }

    /** Re-scrolls the page that is already loaded and extracts it again. */
    fun more(scrolls: Int = 2, callback: (Page?) -> Unit) {
        val current = loadedUrl ?: webView.url
        if (current == null || !Trust.isSiteUrl(current)) {
            callback(null)
            return
        }
        if (active != null) {
            request(current, scrolls, PRIORITY_HIGH, callback)
            return
        }
        val job = Job(current, scrolls.coerceIn(0, MAX_SCROLLS), PRIORITY_HIGH, callback)
        active = job
        scrollsLeft = job.scrolls
        resetCaptured()
        handler.postDelayed(timeout, TIMEOUT_MS)
        scrollsLeft++          // settle() consumes one step before scrolling
        settle(job)
    }

    fun stop() {
        handler.removeCallbacksAndMessages(null)
        webView.stopLoading()
        high.clear()
        low.clear()
        active = null
    }

    fun destroy() {
        stop()
        webView.destroy()
    }

    private fun pump() {
        if (active != null) return
        val job = high.removeFirstOrNull() ?: low.removeFirstOrNull() ?: return
        active = job
        scrollsLeft = job.scrolls
        resetCaptured()
        settling = false
        handler.postDelayed(timeout, TIMEOUT_MS)
        webView.loadUrl(job.url)
    }

    private fun settle(job: Job) {
        if (active !== job) return
        settling = false
        if (scrollsLeft > 0) {
            scrollsLeft--
            webView.evaluateJavascript("(function(){try{return window.__hotpicScroll(true)}catch(e){return 0}})()", null)
            handler.postDelayed({ settle(job) }, SCROLL_MS)
            return
        }
        handler.removeCallbacks(timeout)
        webView.evaluateJavascript(
            "(function(){try{if(window.__hotpicReset)window.__hotpicReset();" +
                "return window.__hotpicPage()}catch(e){return ''}})()"
        ) { raw ->
            if (active !== job) return@evaluateJavascript
            val page = parse(raw)
            val empty = page == null || (page.albums.isEmpty() && page.items.isEmpty() && page.media.isEmpty())
            if (empty && job.query != null && job.rechecks < 2) {
                // Results may still be arriving over XHR; read once more before giving up.
                job.rechecks++
                handler.postDelayed(timeout, TIMEOUT_MS)
                handler.postDelayed({ if (active === job) settle(job) }, 1400L)
                return@evaluateJavascript
            }
            finish(job, page)
        }
    }

    private fun parse(raw: String?): Page? {
        if (raw.isNullOrBlank()) return null
        val text = decodeJson(raw)
        if (text.isEmpty()) return null
        val json = try {
            JSONObject(text)
        } catch (error: Exception) {
            null
        } ?: return null

        val media = Linker.parseMedia(json.optJSONArray("media"))
        val albums = parseAlbums(json.optJSONArray("albums"))
        val nav = parseNav(json.optJSONObject("nav"))
        val pages = parseStrings(json.optJSONArray("pages")).filter { Trust.isSiteUrl(it) }
        val items = parseItems(json.optJSONArray("items"))
        val tags = parseTags(json.optJSONArray("tags"))
        val url = json.optString("url").ifBlank { webView.url ?: Trust.HOME_URL }
        val title = json.optString("title").ifBlank { "HotPic" }
        val type = json.optString("pageType").ifBlank { if (media.isEmpty()) "list" else "album" }

        val extra = drainCaptured()
        val merged = Linker.merge(media, extra)
        val resolved = when {
            type == "album" || type == "list" -> type
            merged.isNotEmpty() -> "album"
            albums.isNotEmpty() -> "list"
            else -> "other"
        }
        if (nav.isNotEmpty()) lastNav = nav
        if (tags.isNotEmpty()) lastTags = tags
        return Page(
            url = url,
            title = title,
            pageType = resolved,
            media = merged,
            albums = albums,
            nav = nav,
            pages = pages,
            items = if (items.isNotEmpty()) items else pages.map { AlbumLink(page = it) },
            tags = tags
        )
    }

    private fun parseAlbums(array: JSONArray?): List<AlbumCard> {
        if (array == null) return emptyList()
        val seen = HashSet<String>()
        val out = ArrayList<AlbumCard>(array.length())
        for (index in 0 until array.length()) {
            val card = AlbumCard.fromJson(array.optJSONObject(index)) ?: continue
            if (!seen.add(card.url)) continue
            out.add(card)
            if (out.size >= MAX_ALBUMS) break
        }
        return out
    }

    private fun parseNav(json: JSONObject?): Map<String, String> {
        if (json == null) return emptyMap()
        val out = LinkedHashMap<String, String>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val url = when (val value = json.opt(key)) {
                is JSONObject -> value.optString("url")
                is String -> value
                else -> ""
            }
            if (Trust.isSiteUrl(url)) out[key] = url
        }
        return out
    }

    private fun parseItems(array: JSONArray?): List<AlbumLink> {
        if (array == null) return emptyList()
        val seen = HashSet<String>()
        val out = ArrayList<AlbumLink>(array.length())
        for (index in 0 until array.length()) {
            val link = AlbumLink.fromJson(array.optJSONObject(index)) ?: continue
            if (!Trust.isSiteUrl(link.page)) continue
            if (!seen.add(link.page)) continue
            out.add(link)
            if (out.size >= MAX_ITEMS) break
        }
        return out
    }

    private fun parseTags(array: JSONArray?): List<TagLink> {
        if (array == null) return emptyList()
        val seen = HashSet<String>()
        val out = ArrayList<TagLink>(array.length())
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val url = item.optString("url")
            if (!Trust.isSiteUrl(url)) continue
            if (!seen.add(url)) continue
            val label = item.optString("label").ifBlank { url.substringAfterLast('/') }
            out.add(TagLink(label = label, url = url))
            if (out.size >= 120) break
        }
        return out
    }

    private fun parseStrings(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        val out = ArrayList<String>(array.length())
        for (index in 0 until array.length()) {
            val value = array.optString(index)
            if (value.isNotBlank()) out.add(value)
            if (out.size >= MAX_PAGES) break
        }
        return out
    }

    private fun finish(job: Job, page: Page?) {
        if (active !== job) return
        handler.removeCallbacks(timeout)
        settling = false
        active = null
        loadedUrl = if (page != null) job.url else loadedUrl
        try {
            job.callback(page)
        } catch (error: Throwable) {
            CrashGuard.note("callback-${error.javaClass.simpleName}")
        }
        pump()
    }

    private fun failActive(message: String) {
        val job = active ?: return
        handler.removeCallbacks(timeout)
        settling = false
        active = null
        try {
            job.callback(null)
        } catch (error: Throwable) {
            CrashGuard.note("callback-${error.javaClass.simpleName}")
        }
        pump()
    }

    /** Old browser-era hook: keeps any leftover in-page script from throwing. */
    private inner class Bridge {
        @JavascriptInterface
        fun post(payload: String?) {
            if (BuildConfig.DEBUG) android.util.Log.d("HotPicEngine", "bridge: ${payload?.take(120)}")
        }
    }

    private fun inject() {
        if (pageScript.isEmpty()) return
        try {
            webView.evaluateJavascript(pageScript, null)
        } catch (error: Throwable) {
            // A destroyed WebView or a hostile page; the job will time out anyway.
        }
    }

    private fun asset(name: String): String {
        return try {
            webView.context.assets.open(name).bufferedReader().use { it.readText() }
        } catch (error: Exception) {
            ""
        }
    }

    private fun emptyResponse(): WebResourceResponse {
        return WebResourceResponse("text/plain", "utf-8", "".byteInputStream())
    }

    companion object {
        const val PRIORITY_HIGH = 1
        const val PRIORITY_LOW = 0
        /**
         * Pages that are forms, not lists: filling a "search" box there means typing into
         * somebody's album title. The page itself checks this too; this is the backstop.
         */
        private val EDIT_PAGE = Regex(
            "/(?:upload|create|edit|new|settings|account|profile|login|register|signup|submit)(?:/|$)",
            RegexOption.IGNORE_CASE
        )
        private const val SETTLE_MS = 420L
        /** How long [nextPage] waits for a busy engine: 12 rounds of 400 ms. */
        private const val PAGER_WAITS = 12
        private const val PAGER_WAIT_MS = 400L
        private const val SCROLL_MS = 300L
        private const val TIMEOUT_MS = 22000L
        private const val MAX_SCROLLS = 12
        private const val MAX_CAPTURE = 1200
        private const val MAX_ALBUMS = 200
        private const val MAX_PAGES = 400
        private const val MAX_ITEMS = 1500

        /** Plain-text description of the live page's forward controls and size. */
        private val REPORT_SCRIPT = """
            (function(){
              try {
                var out = [];
                out.push('page: ' + location.href);
                out.push('title: ' + ((document.title || '').slice(0, 80)));
                out.push('document height: ' + document.documentElement.scrollHeight +
                         ', screen height: ' + window.innerHeight);
                out.push('anchors: ' + document.querySelectorAll('a[href]').length +
                         ', buttons: ' + document.querySelectorAll('button').length +
                         ', album links: ' + document.querySelectorAll('a[href*="/album/"]').length);
                var all = document.querySelectorAll('a[href], button, [role=button]');
                var shown = 0;
                for (var i = 0; i < all.length && shown < 14; i++) {
                  var el = all[i];
                  var text = (el.textContent || '').replace(/\s+/g, ' ').trim();
                  var cls = (el.className && el.className.toString) ? el.className.toString() : '';
                  var rel = el.getAttribute('rel') || '';
                  var label = el.getAttribute('aria-label') || '';
                  var probe = (text + ' ' + cls + ' ' + rel + ' ' + label).toLowerCase();
                  if (!/next|more|load|page|pager|older|forward|show/.test(probe)) continue;
                  shown++;
                  var line = '  ' + (el.tagName || '?').toLowerCase();
                  if (cls) line += '.' + cls.split(/\s+/).slice(0, 2).join('.');
                  if (el.id) line += '#' + el.id;
                  line += ' "' + text.slice(0, 32) + '"';
                  if (rel) line += ' rel=' + rel;
                  if (el.href) line += ' -> ' + el.href;
                  out.push(line);
                }
                if (shown === 0) out.push('  (nothing named next/more/page on this page)');
                return out.join('\n');
              } catch (e) { return 'report failed: ' + e; }
            })()
        """.trimIndent()

        /**
         * Finds the way forward on a list page: the pager link (returned as a URL), or a
         * button that loads more (clicked, returns "button"), or nothing.
         */
        private val PAGER_SCRIPT = """
            (function(){
              try {
                var links = document.querySelectorAll('a[href]');
                var next = null;
                for (var i = 0; i < links.length; i++) {
                  var a = links[i];
                  var rel = (a.getAttribute('rel') || '').toLowerCase();
                  var text = (a.textContent || '').trim().toLowerCase();
                  var label = (a.getAttribute('aria-label') || '').toLowerCase();
                  if (rel.indexOf('next') >= 0 || text === 'next' || text === '\u203a' ||
                      text === '\u00bb' || text === '>' || label.indexOf('next') >= 0) {
                    next = a; break;
                  }
                }
                if (!next) {
                  var pager = document.querySelectorAll(
                    '.pagination a, .pager a, .hp-pager a, [class*=pagination] a, [class*=pager] a');
                  for (var j = 0; j < pager.length; j++) {
                    if (pager[j].classList.contains('next') || pager[j].getAttribute('rel') === 'next') {
                      next = pager[j]; break;
                    }
                  }
                }
                if (next && next.href) return next.href;
                var buttons = document.querySelectorAll('button, a[role=button], [class*=more], [class*=load]');
                for (var k = 0; k < buttons.length; k++) {
                  var b = buttons[k];
                  var t = (b.textContent || '').trim().toLowerCase();
                  if (t.indexOf('more') >= 0 || t.indexOf('load') >= 0 || t.indexOf('next') >= 0 ||
                      t.indexOf('show') >= 0) {
                    try { b.click(); return 'button'; } catch (e) {}
                  }
                }
                return 'none';
              } catch (e) { return 'none'; }
            })()
        """.trimIndent()

        const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Chrome/124.0.0.0 Mobile Safari/537.36"

        /** Media hosts the site may hand us later; registered as they show up. */
        fun warmHosts() {
            Trust.registerMediaHost("hotpic.cc")
            // The numbered CDNs, in the order the site has used them. cdn3 is dead as of
            // 1.20.0 but stays listed: registering it costs nothing, and a stale name in
            // this list must never be the reason a live one is missing.
            Trust.registerMediaHost("cdn5.kiwi99.space")
            Trust.registerMediaHost("cdn6.kiwi99.space")
            Trust.registerMediaHost("cdn3.kiwi99.space")
            Trust.registerMediaHost("kiwi99.space")
        }

        private fun decodeJson(raw: String): String {
            var text = raw.trim()
            if (text.length >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
                text = try {
                    JSONObject("{\"v\":$text}").optString("v")
                } catch (error: Exception) {
                    text.substring(1, text.length - 1)
                }
            }
            return text.trim()
        }
    }
}

/** Turns the engine's JSON into the app's media model. */
internal object Linker {

    fun parseMedia(array: JSONArray?): List<MediaItem> {
        if (array == null) return emptyList()
        val out = ArrayList<MediaItem>(array.length())
        for (index in 0 until array.length()) {
            val item = MediaItem.fromJson(array.optJSONObject(index)) ?: continue
            out.add(item)
        }
        return out
    }

    fun merge(primary: List<MediaItem>, extra: List<MediaItem>): List<MediaItem> {
        if (extra.isEmpty()) return primary
        if (primary.isEmpty()) return extra
        val seen = HashSet<String>()
        val out = ArrayList<MediaItem>(primary.size + extra.size)
        for (item in primary) {
            if (seen.add(identity(item))) out.add(item)
        }
        for (item in extra) {
            if (seen.add(identity(item))) out.add(item)
        }
        return out
    }

    private fun identity(item: MediaItem): String {
        return Trust.parse(item.url)?.path ?: item.url
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Thumbs.kt`

```kotlin
package cc.hotpic.browser

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.widget.ImageView
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Last few image results, so a screen that shows nothing can explain itself.
 * A blocked host, a 404 and a broken file all look the same on screen.
 */
object ImageLog {

    private const val MAX = 24

    /**
     * One formatter per thread.
     *
     * This is called for every thumbnail the grid asks for - a new `SimpleDateFormat` per
     * picture was an allocation (and a locale lookup) per tile while scrolling.
     */
    private val stampFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("HH:mm:ss", Locale.US)
    }
    private val entries = Collections.synchronizedList(ArrayList<String>())
    private val counts = Collections.synchronizedMap(HashMap<String, Int>())

    fun ok(url: String, detail: String) = record("ok $detail", url)

    fun fail(url: String, detail: String) = record("fail $detail", url)

    fun skip(reason: String) = record("skip: $reason", "")

    private fun record(tag: String, url: String) {
        val host = if (url.isBlank()) "-" else Trust.hostOf(url) ?: "?"
        val key = "$host $tag"
        counts[key] = (counts[key] ?: 0) + 1
        if (entries.size >= MAX) entries.removeAt(0)
        val stamp = stampFormat.get()?.format(Date()) ?: ""
        entries.add("$stamp $tag ${shorten(url)}")
    }

    fun summary(): String {
        val lines = StringBuilder()
        val totals = synchronized(counts) { counts.entries.sortedByDescending { it.value } }
        if (totals.isEmpty()) {
            lines.append("no image requests recorded\n")
        } else {
            for (entry in totals.take(10)) lines.append(entry.key).append(": ").append(entry.value).append('\n')
        }
        val recent = synchronized(entries) { entries.toList() }
        if (recent.isNotEmpty()) {
            lines.append("recent:\n")
            for (line in recent.takeLast(10)) lines.append("  ").append(line).append('\n')
        }
        return lines.toString()
    }

    private fun shorten(url: String): String {
        if (url.isBlank()) return ""
        val clean = url.substringAfter("://", url)
        return if (clean.length <= 90) clean else clean.take(60) + "…" + clean.takeLast(24)
    }
}

/**
 * Thumbnail loader.
 *
 * Deliberately a plain HTTP GET plus BitmapFactory rather than an image library:
 * the app has to be able to report the exact status, content type and byte count of
 * every thumbnail it asks for, because "no pictures" on a page that loads in 300 ms
 * meant something the library was hiding.
 */
object Thumbs {

    // More decoders and a larger bitmap cache: the phone has the memory, and a grid
    // that waits for six threads is a grid that feels slow while scrolling.
    private val decoder = Executors.newFixedThreadPool(12)
    private val main = Handler(Looper.getMainLooper())
    private val cache = object : LruCache<String, Bitmap>(96 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    /**
     * Keys that will never work: a 404, an HTML answer, a file that is not a picture.
     * Asking again cannot change those, so they are not retried.
     */
    private val permanent = Collections.synchronizedSet(HashSet<String>())

    /** How many times a key has been attempted, so a stall gets one more chance. */
    private val attempts = Collections.synchronizedMap(HashMap<String, Int>())

    /** Prefetches already running, so a repeated request is not queued twice. */
    private val prefetching = Collections.synchronizedSet(HashSet<String>())
    private const val MAX_ATTEMPTS = 2

    fun load(
        view: ImageView,
        primary: String?,
        alternate: String?,
        referer: String,
        sizePx: Int = 0,
        /** A clip whose poster is missing: draw a frame of it instead. */
        frameFrom: String? = null,
        // Last, so a trailing lambda still means "here is the bitmap".
        onBitmap: ((Bitmap?) -> Unit)? = null
    ) {
        val candidates = ArrayList<String>(4)
        if (!primary.isNullOrBlank()) candidates.addAll(variants(primary))
        if (!alternate.isNullOrBlank()) {
            for (candidate in variants(alternate)) if (candidate !in candidates) candidates.add(candidate)
        }
        // Last chance before a cell is called blank: the site's own thumbnail for the
        // file, derived from its name (`/uploads/a/b/x.jpg` → `/thumb/x.webp`). Cheap,
        // small, and often the only address that answers.
        for (candidate in candidates.toList()) {
            Trust.thumbVariant(candidate)?.let { if (it !in candidates) candidates.add(it) }
        }
        if (candidates.isEmpty()) {
            // A tile with no address yet is normal while an album's pages are read.
            if (onBitmap != null) ImageLog.skip("no url")
            onBitmap?.invoke(null)
            return
        }
        val key = candidates.joinToString("|") + "@" + sizePx
        if (onBitmap == null && view.tag == key) return

        cache.get(key)?.let { cached ->
            show(view, cached)
            onBitmap?.invoke(cached)
            return
        }
        view.tag = key
        view.setImageResource(R.drawable.bg_photo_placeholder)

        decoder.execute {
            var bitmap: Bitmap? = null
            for (candidate in candidates) {
                bitmap = fetch(candidate, referer, sizePx)
                if (bitmap != null) break
            }
            if (bitmap == null && frameFrom != null && sizePx > 0) {
                bitmap = frame(frameFrom, referer, sizePx)
                if (bitmap != null) ImageLog.ok(frameFrom, "frame ${bitmap.width}x${bitmap.height}")
            }
            val result = bitmap
            main.post {
                if (result != null) {
                    cache.put(key, result)
                    if (onBitmap != null) {
                        onBitmap.invoke(result)
                    } else if (view.tag == key) {
                        show(view, result)
                    }
                    return@post
                }
                // Nothing arrived. A stalled, dropped or rate-limited request is worth one
                // more try; a 404 or an HTML answer is not. Leaving the tile latched with
                // a failed key is exactly what "scroll down and the files stop loading"
                // looked like: the tile can never ask again.
                if (onBitmap == null && view.tag == key) view.tag = null
                val hopeless = candidates.isNotEmpty() && candidates.all { permanent.contains(it) }
                val tries = (attempts[key] ?: 0) + 1
                if (attempts.size > 4000) attempts.clear()
                if (permanent.size > 6000) permanent.clear()
                attempts[key] = tries
                if (tries == MAX_ATTEMPTS && Trust.liveCdnHost() == null) {
                    // Every candidate failed and the CDN name is still the built-in guess:
                    // ask which numbered CDN answers, for the next attempt and the next
                    // screen. It runs in the background; nothing waits for it.
                    Trust.refreshCdnHost()
                }
                if (!hopeless && tries < MAX_ATTEMPTS) {
                    main.postDelayed({
                        val stillWanted = onBitmap != null || view.tag == null || view.tag == key
                        if (stillWanted) load(view, primary, alternate, referer, sizePx, frameFrom, onBitmap)
                    }, 1400L * tries)
                } else {
                    onBitmap?.invoke(null)
                }
            }
        }
    }

    /**
     * Puts a picture on screen without a flash.
     *
     * The decoder is asynchronous, so a recycled view would otherwise jump from the
     * placeholder straight to a full image. A short alpha ramp hides that jump; it is
     * cancelled the moment the view is rebound, so fast scrolling never shows stale art.
     */
    private fun show(view: ImageView, bitmap: Bitmap) {
        view.animate().cancel()
        view.alpha = 0.55f
        view.setImageBitmap(bitmap)
        view.animate().alpha(1f).setDuration(130L).start()
    }

    /** Drops the in-memory bitmaps so a cleared disk cache is really cleared. */
    fun forget() {
        cache.evictAll()
        permanent.clear()
        attempts.clear()
    }

    /** Warm the cache for a page the user is about to swipe to. */
    fun prefetch(url: String, referer: String) {
        // Nothing to warm from the network when the album is already here.
        if (Offline.isLocal(url)) return
        val key = variants(url).joinToString("|") + "@0"
        if (cache.get(key) != null) return
        // The album screen calls this again on every merge; without this set the same
        // picture was queued once per merge, so the pool spent its time re-fetching.
        if (!prefetching.add(key)) return
        decoder.execute {
            try {
                for (candidate in variants(url)) {
                    val bitmap = fetch(candidate, referer, 0) ?: continue
                    cache.put(key, bitmap)
                    return@execute
                }
            } finally {
                prefetching.remove(key)
            }
        }
    }

    /**
     * The address as given first, then the same path on the other host.
     *
     * The order matters: `hotpic.cc/uploads/...` answers with an HTML page of its own
     * (which is not a picture) on some networks, so asking the CDN copy first saves a
     * wasted round trip; on others the CDN name does not resolve at all and the site-host
     * copy, which redirects back to the CDN, is the one that works.
     */
    private fun variants(url: String): List<String> {
        val out = ArrayList<String>(2)
        // The CDN that is live today comes first: the site host answers /uploads/ with an
        // HTML page, and the retired CDN names do not resolve at all.
        val cdn = Trust.cdnVariant(url) ?: Trust.repairCdn(url)
        if (cdn != null && cdn != url) out.add(cdn)
        if (!out.contains(url)) out.add(url)
        Trust.originalVariant(url)?.let { if (!out.contains(it)) out.add(it) }
        return out
    }

    private fun fetch(rawUrl: String, referer: String, sizePx: Int): Bitmap? {
        // Any address still carrying a retired CDN name is moved to the live one first.
        val url = Trust.repairCdn(rawUrl) ?: rawUrl
        // A favourited album is on the phone: read that copy, never the network. This is
        // checked before the media-host rule, because a tile whose page has not been read
        // is addressed by its *page* ("/i/<id>"), which is not a media address at all —
        // and offline that tile still has a picture saved for it.
        Offline.localFor(url)?.let { file ->
            try {
                decode(file.readBytes(), sizePx)?.let { return it }
            } catch (error: Throwable) {
                CrashGuard.note("offline-read-failed")
            }
        }
        // A tile whose page has not been read yet is addressed by its *page*
        // (`/i/<id>`): that is not a file, and asking for it only ever answers HTML.
        // It is not a permanent failure either - the address changes as soon as the page
        // is read - so it is skipped without latching anything.
        if (Trust.isItemUrl(url)) {
            ImageLog.skip("item page, not a file")
            return null
        }
        if (!Trust.isMediaUrl(url)) {
            // Keep the host in the log: "which host was refused" is the one fact that
            // explains a whole grid of blank tiles.
            ImageLog.fail(url, "host not allowed")
            permanent.add(rawUrl)
            return null
        }
        val diskKey = "thumb:$url"
        DiskCache.readBytes(diskKey)?.let { bytes ->
            val cached = decode(bytes, sizePx)
            if (cached != null) return cached
        }
        // Three different requests before a tile is called blank: as-is, once more in
        // case the connection dropped, then without a Referer (some CDNs refuse a foreign
        // one). A real 404 is taken at face value — that answer will not change.
        var response: okhttp3.Response? = null
        var lastError: Throwable? = null
        val referers = arrayOf<String?>(referer, referer, null)
        for (attempt in referers.indices) {
            try {
                response = Http.imageClient
                    .newCall(Http.imageRequest(url, referers[attempt]))
                    .execute()
                val code = response.code
                if (code in 200..299 || code == 404) break
                response.close()
                response = null
                if (code == 403 || code == 401) lastError = java.io.IOException("HTTP $code")
            } catch (error: Throwable) {
                lastError = error
                response = null
            }
            if (attempt < referers.size - 1) {
                try {
                    Thread.sleep(220)
                } catch (ignored: InterruptedException) {
                    Thread.currentThread().interrupt()
                }
            }
        }
        if (response == null) {
            ImageLog.fail(url, lastError?.javaClass?.simpleName ?: "no answer")
            return null
        }
        response.use { res ->
            if (!res.isSuccessful) {
                ImageLog.fail(url, "HTTP ${res.code}")
                if (res.code == 404 || res.code == 410) permanent.add(rawUrl)
                return null
            }
            val type = res.header("Content-Type").orEmpty()
            val body = res.body ?: return null
            val bytes = try {
                body.bytes()
            } catch (error: Throwable) {
                ImageLog.fail(url, "read ${error.javaClass.simpleName}")
                return null
            }
            if (bytes.isEmpty()) {
                ImageLog.fail(url, "empty body")
                return null
            }
            // A block page arrives as HTML with a 200 status.
            if (!type.startsWith("image/") && type.isNotEmpty() && !type.contains("octet")) {
                ImageLog.fail(url, "${type.take(24)} ${bytes.size}b")
                permanent.add(rawUrl)
                return null
            }
            val bitmap = decode(bytes, sizePx)
            if (bitmap != null) DiskCache.writeBytes(diskKey, bytes)
            if (bitmap == null) {
                ImageLog.fail(url, "decode ${bytes.size}b ${type.take(16)}")
                permanent.add(rawUrl)
            } else {
                ImageLog.ok(url, "${bitmap.width}x${bitmap.height} ${bytes.size / 1024}kb")
            }
            return bitmap
        }
    }

    /**
     * A frame of a video, for grids whose poster is missing or broken.
     *
     * `MediaMetadataRetriever` takes headers, which this site requires: without the referer
     * the media host refuses the request, and the cell would stay blank forever. One frame
     * per address is enough — the result is cached like any other picture.
     */
    private fun frame(url: String, referer: String, sizePx: Int): Bitmap? {
        val key = "frame:$url@" + sizePx
        cache.get(key)?.let { return it }
        val local = Offline.localFor(url)
        val source = local?.absolutePath ?: (Trust.repairCdn(url) ?: url)
        if (local == null && !Trust.isMediaUrl(source)) return null
        val retriever = android.media.MediaMetadataRetriever()
        return try {
            if (local != null) {
                retriever.setDataSource(source)
            } else {
                val headers = HashMap<String, String>(2)
                headers["Referer"] = referer
                headers["User-Agent"] = SiteEngine.USER_AGENT
                retriever.setDataSource(source, headers)
            }
            val raw = retriever.getFrameAtTime(1_000_000L, android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
                ?: return null
            val width = if (raw.width > 0) raw.width else 1
            val target = if (sizePx > 0) sizePx else 512
            val height = (raw.height.toFloat() * target / width).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(raw, target, height, true)
            if (scaled !== raw) raw.recycle()
            cache.put(key, scaled)
            scaled
        } catch (error: Throwable) {
            ImageLog.fail(url, "frame ${error.javaClass.simpleName}")
            null
        } finally {
            try {
                retriever.release()
            } catch (error: Throwable) {
                // Nothing to report.
            }
        }
    }

    private fun decode(bytes: ByteArray, sizePx: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            // Never decode a full camera-sized image for a screen that cannot show it.
            val target = if (sizePx > 0) sizePx else 2048
            while (bounds.outWidth / (sample * 2) >= target) sample *= 2
            val options = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        } catch (error: Throwable) {
            null
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Trust.kt`

```kotlin
package cc.hotpic.browser

import android.net.Uri
import java.util.Collections

/**
 * Single source of truth for "is this URL part of HotPic?".
 *
 * The app only ever loads pages from the HotPic family of domains, and only ever
 * downloads media from those domains or a CDN host that was actually observed
 * while browsing a HotPic page.
 */
object Trust {

    const val HOME_URL = "https://hotpic.cc/"

    /** hotpic.cc, hotpic3.cc, m.hotpic.cc, cdn3.kiwi99.space ... */
    private val siteHostPattern = Regex(
        "^(?:[a-z0-9-]+\\.)*(?:hotpic\\d*\\.(?:cc|com|net)|kiwi99\\.space)$",
        RegexOption.IGNORE_CASE
    )

    private val extraMediaHosts: MutableSet<String> =
        Collections.synchronizedSet(HashSet<String>())

    fun isSiteHost(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        return siteHostPattern.matches(host)
    }

    fun isSiteUrl(raw: String?): Boolean {
        val uri = parse(raw) ?: return false
        val scheme = uri.scheme?.lowercase()
        return (scheme == "https" || scheme == "http") && isSiteHost(uri.host)
    }

    fun isMediaHost(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        val normalized = host.lowercase()
        if (siteHostPattern.matches(normalized)) return true
        return extraMediaHosts.contains(normalized)
    }

    /**
     * Remembers a CDN host that served real media while a HotPic page was open.
     * Blocked hosts are never remembered.
     */
    fun registerMediaHost(host: String?) {
        if (host.isNullOrBlank()) return
        val normalized = host.lowercase()
        if (siteHostPattern.matches(normalized)) return
        if (AdBlocker.isBlockedHost(normalized)) return
        if (extraMediaHosts.size > 64) return
        extraMediaHosts.add(normalized)
    }

    private val itemPath = Regex(
        "^/(?:i|x|v|p|pic|picture|image|photo|post|watch|view|video|videos)/[A-Za-z0-9_-]+/?$"
    )

    /** A single picture or video page (`/i/<id>`, `/v/<id>`), not an album. */
    fun isItemUrl(raw: String?): Boolean {
        if (!isSiteUrl(raw)) return false
        val path = parse(raw)?.path ?: return false
        return itemPath.matches(path)
    }

    /** A file extension that is only ever served as media, never as a page. */
    private val mediaFile = Regex(
        "\\.(?:jpe?g|png|webp|gif|avif|bmp|jfif|mp4|m4v|webm|mov|mkv|ts|m3u8|mpd|aac|m4a)$",
        RegexOption.IGNORE_CASE
    )

    /**
     * True for an address the app may fetch as media.
     *
     * A known HotPic/CDN host is enough. A host the app has not seen before is accepted
     * only when the address is plainly a media file — the site has moved its CDN before,
     * and refusing an unknown host is what turns every thumbnail, picture and clip blank
     * at once. Such a host is remembered, so later checks are a set lookup.
     */
    fun isMediaUrl(raw: String?): Boolean {
        val uri = parse(raw) ?: return false
        if (uri.scheme?.lowercase() != "https") return false
        val host = uri.host
        if (isMediaHost(host)) return true
        if (host.isNullOrBlank() || AdBlocker.isBlockedHost(host.lowercase())) return false
        val path = uri.path.orEmpty()
        val trailing = uri.toString().substringBefore('?')
        if (!mediaFile.containsMatchIn(path) && !mediaFile.containsMatchIn(trailing)) return false
        registerMediaHost(host)
        return true
    }

    /**
     * The site's own thumbnail for a media file: the same host, `/thumb/<name>.webp`.
     *
     * The album grid lists `/thumbs/...` for items it has previews for, but a resolved
     * item is often known only by its file (`/uploads/x/name.jpg`). Asking for the
     * derived thumbnail is what turns a grid of blank cells into a grid of pictures:
     * the file is several megabytes and often refused, while its 12 KB preview loads.
     */
    fun thumbVariant(raw: String?): String? {
        val uri = parse(raw) ?: return null
        if (uri.scheme?.lowercase() != "https") return null
        val host = uri.host ?: return null
        val path = uri.path.orEmpty()
        if (path.isBlank() || path.contains("/thumb")) return null
        val segment = path.substringAfterLast('/')
        if (segment.isBlank() || !segment.contains('.')) return null
        val name = segment.substringBeforeLast('.')
        if (name.isBlank()) return null
        val cleaned = Uri.encode(name)
        return "https://$host/thumb/$cleaned.webp"
    }

    fun hostOf(raw: String?): String? = parse(raw)?.host

    fun sameSiteAsHome(raw: String?): Boolean = isSiteUrl(raw)

    fun parse(raw: String?): Uri? {
        if (raw.isNullOrBlank()) return null
        return try {
            Uri.parse(raw)
        } catch (error: Exception) {
            null
        }
    }

    /** The numbered CDN names this site has used, the one in use today first. */
    private val cdnNames = listOf(
        "cdn5.kiwi99.space", "cdn6.kiwi99.space", "cdn4.kiwi99.space",
        "cdn1.kiwi99.space", "cdn3.kiwi99.space", "cdn2.kiwi99.space"
    )

    private val cdnHost = Regex("^cdn\\d+\\.kiwi99\\.space$", RegexOption.IGNORE_CASE)

    private val liveCdn = java.util.concurrent.atomic.AtomicReference<String?>(null)

    private val probing = java.util.concurrent.atomic.AtomicBoolean(false)

    /** The CDN name the site has used most recently, used only as a last guess. */
    const val DEFAULT_CDN = "cdn5.kiwi99.space"

    /**
     * The CDN host that actually answers, chosen once per session.
     *
     * The site moved its files to `cdn5.kiwi99.space` while the app kept rewriting every
     * upload path to `cdn3` — and `cdn2`/`cdn3` no longer have a DNS record at all, which is
     * why every thumbnail, picture and clip failed at the same moment. The page's own HTML
     * names `cdn5`; this asks the ordinary resolver which of the numbered names still
     * exists and remembers the answer.
     */
    fun liveCdnHost(): String? {
        liveCdn.get()?.let { return it }
        // Read on demand, not at class load: Trust can be touched before the app's
        // preferences exist, and a value read too early is a value lost for the session.
        val stored = Settings.liveCdn ?: return null
        liveCdn.compareAndSet(null, stored)
        return liveCdn.get()
    }

    /**
     * Looks up which numbered CDN answers, off the calling thread, at most once at a time.
     *
     * This used to resolve six names *inline*, and it is called from
     * [Media.playableUrl] and [Thumbs.variants] - which run on the main thread while a
     * grid binds. One slow or failing lookup therefore stalled the list under the user's
     * finger: the "scrolling sticks" report. The answer is also written to Settings, so a
     * restart does not have to ask again.
     */
    fun refreshCdnHost() {
        if (liveCdn.get() != null) return
        if (!probing.compareAndSet(false, true)) return
        val thread = Thread {
            try {
                for (name in cdnNames) {
                    val answers = try {
                        HostResolver.systemOnly(name)
                    } catch (error: Throwable) {
                        emptyList()
                    }
                    if (answers.isEmpty()) continue
                    liveCdn.set(name)
                    Settings.liveCdn = name
                    extraMediaHosts.add(name)
                    return@Thread
                }
                // Nothing answered. Keep the last known name (or the default) and let the
                // next app start ask again rather than hammering DNS on this one.
            } finally {
                probing.set(false)
            }
        }
        thread.isDaemon = true
        thread.name = "cdn-probe"
        thread.start()
    }

    /** Forget the chosen CDN host, and look again in the background. */
    fun resetCdnHost() {
        liveCdn.set(null)
        Settings.liveCdn = null
        refreshCdnHost()
    }

    /**
     * Rewrites a retired CDN name onto the live one, keeping the path.
     *
     * Everything the app shows is a `/uploads/...` path, and every numbered CDN serves the
     * same tree, so a cached album full of `cdn3` addresses keeps working after the move.
     */
    fun repairCdn(raw: String?): String? {
        if (raw.isNullOrBlank()) return raw
        val uri = parse(raw) ?: return raw
        val host = uri.host?.lowercase() ?: return raw
        if (!cdnHost.matches(host)) return raw
        // Only a *known* live name is worth rewriting to: guessing here would replace a
        // working address with a dead one.
        val live = liveCdnHost() ?: return raw
        if (live.equals(host, ignoreCase = true)) return raw
        return try {
            uri.buildUpon().authority(live).build().toString()
        } catch (error: Throwable) {
            raw
        }
    }

    /**
     * The site-host copy of a CDN URL, used as a second attempt for images.
     * Returns null when [raw] is not a CDN media URL.
     */
    fun originalVariant(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return try {
            val uri = Uri.parse(raw)
            val host = uri.host?.lowercase() ?: return null
            // Every numbered CDN is a sub-domain of the site's own zone, so "is this a
            // site host" is true for them too — what matters is that it is not the site
            // itself and that the path is one the site also serves.
            if (host == "hotpic.cc" || host == "www.hotpic.cc") return null
            if (!host.endsWith(".kiwi99.space")) return null
            val path = uri.path ?: return null
            if (!path.startsWith("/uploads/")) return null
            uri.buildUpon().authority("hotpic.cc").build().toString()
        } catch (error: Exception) {
            null
        }
    }

    /** Rewrites a HotPic /uploads/ path onto the CDN that is live today. */
    fun cdnVariant(raw: String): String? {
        return try {
            val uri = Uri.parse(raw)
            val host = uri.host?.lowercase() ?: return null
            if (!isSiteHost(host)) return null
            val path = uri.path ?: return null
            if (!path.startsWith("/uploads/")) return null
            val target = liveCdnHost() ?: DEFAULT_CDN
            uri.buildUpon().authority(target).build().toString()
        } catch (error: Exception) {
            null
        }
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Ui.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.widget.ImageView
import android.widget.Toast
import java.util.Locale

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.0f kB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
    return String.format(Locale.US, "%.2f GB", mb / 1024.0)
}

fun plural(count: Int, singular: String, plural: String): String {
    return if (count == 1) "$count $singular" else "$count $plural"
}

fun ImageView.showPlaceholder() {
    setImageDrawable(ColorDrawable(Color.parseColor("#1B1B23")))
}

fun hostLabel(url: String?): String {
    val host = Trust.hostOf(url) ?: return ""
    return if (host.startsWith("www.")) host.substring(4) else host
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/Updater.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * In-app updates.
 *
 * The releases in this repository are the distribution channel, so the app asks GitHub
 * for the newest release, compares its tag with the version it was built as, and — when
 * something is newer — downloads the `-release.apk` and hands it to the package
 * installer. Android will still ask the user to confirm the install (and once, for
 * permission to install from HotPic); that part cannot be automated without a system
 * signature.
 */
object Updater {

    data class Release(
        val tag: String,
        val version: String,
        val apkUrl: String,
        val apkSize: Long,
        val notes: String,
        /** Needed to download the asset of a private repository, see [openStream]. */
        val assetId: Long = 0L
    )

    private const val OWNER = "ZahidIUBAT"
    private const val REPO = "Hpic"
    private const val API = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
    private const val PREFS_CHECKED = "update_checked_at"
    private const val PREFS_SKIPPED = "update_skipped_tag"
    private const val CHECK_EVERY_MS = 6L * 60L * 60L * 1000L
    private const val MAX_NOTES = 1400

    private val work = Executors.newFixedThreadPool(2)
    private val client by lazy {
        Http.client.newBuilder()
            .readTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    /** Redirects are followed by hand: the signed download URL rejects our headers. */
    private val redirects by lazy {
        client.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    fun currentVersion(): String = BuildConfig.VERSION_NAME.substringBefore("-")

    private fun prefs(context: Context) = Settings.prefs(context.applicationContext)

    fun shouldAutoCheck(context: Context): Boolean {
        if (!Settings.autoUpdate) return false
        val last = prefs(context).getLong(PREFS_CHECKED, 0L)
        return System.currentTimeMillis() - last > CHECK_EVERY_MS
    }

    fun skipped(context: Context): String? = prefs(context).getString(PREFS_SKIPPED, null)

    fun skip(context: Context, tag: String) {
        prefs(context).edit().putString(PREFS_SKIPPED, tag).apply()
    }

    /** Checks the newest release; [release] is null when this build is already current. */
    fun check(context: Context, callback: (Release?, String?) -> Unit) {
        val app = context.applicationContext
        work.execute {
            var release: Release? = null
            var problem: String? = null
            try {
                fun apiRequest(withToken: Boolean): Request {
                    val builder = Request.Builder()
                        .url(API)
                        .header("Accept", "application/vnd.github+json")
                        .header("User-Agent", "HotPicBrowser/${BuildConfig.VERSION_NAME}")
                    val token = Settings.updateToken
                    if (withToken && token.isNotBlank()) {
                        builder.header("Authorization", "Bearer " + token)
                    }
                    return builder.build()
                }
                var call = client.newCall(apiRequest(withToken = true)).execute()
                if (!call.isSuccessful && (call.code == 401 || call.code == 403) &&
                    Settings.updateToken.isNotBlank()
                ) {
                    // The repository has been made public while an old token is still
                    // stored. A revoked token must not hide every release, so ask again
                    // without it.
                    call.close()
                    crashNote("update-check-anonymous")
                    call = client.newCall(apiRequest(withToken = false)).execute()
                }
                call.use { response ->
                    if (!response.isSuccessful) {
                        problem = when (response.code) {
                            404 -> "GitHub can't see this repository. It is private, so it needs " +
                                "a read-only token in Settings → Updates (or make the repo public)."
                            401, 403 -> "GitHub refused the token (HTTP ${response.code})."
                            else -> "GitHub answered HTTP ${response.code}"
                        }
                        return@use
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) {
                        problem = "Empty answer from GitHub"
                        return@use
                    }
                    val json = JSONObject(body)
                    val tag = json.optString("tag_name").trim()
                    val version = tag.removePrefix("v").removePrefix("V")
                    val assets = json.optJSONArray("assets")
                    var url = ""
                    var size = 0L
                    var assetId = 0L
                    if (assets != null) {
                        for (index in 0 until assets.length()) {
                            val asset = assets.optJSONObject(index) ?: continue
                            val name = asset.optString("name")
                            if (!name.endsWith("-release.apk", ignoreCase = true)) continue
                            url = asset.optString("browser_download_url")
                            size = asset.optLong("size", 0L)
                            assetId = asset.optLong("id", 0L)
                            break
                        }
                    }
                    if (version.isBlank() || url.isBlank()) {
                        problem = "No release APK published yet"
                        return@use
                    }
                    prefs(app).edit()
                        .putLong(PREFS_CHECKED, System.currentTimeMillis())
                        .apply()
                    if (isNewer(version, currentVersion())) {
                        release = Release(
                            tag = tag,
                            version = version,
                            apkUrl = url,
                            apkSize = size,
                            notes = trimNotes(json.optString("body")),
                            assetId = assetId
                        )
                    }
                }
            } catch (error: Throwable) {
                problem = error.message ?: error.javaClass.simpleName
            }
            val found = release
            val failure = problem
            CrashGuard.note("update-check")
            callback(found, failure)
        }
    }

    /** Semantic-ish compare: 1.5.2 beats 1.5.1, and 1.10 beats 1.9. */
    fun isNewer(candidate: String, current: String): Boolean {
        val left = numbers(candidate)
        val right = numbers(current)
        val size = maxOf(left.size, right.size)
        for (index in 0 until size) {
            val a = left.getOrElse(index) { 0 }
            val b = right.getOrElse(index) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    private fun numbers(version: String): List<Int> =
        version.split('.', '-', '+').mapNotNull { part -> part.toIntOrNull() }

    private fun trimNotes(raw: String): String {
        val text = raw.trim()
        if (text.length <= MAX_NOTES) return text
        return text.take(MAX_NOTES).trimEnd() + "…"
    }

    /** Downloads the release APK into the cache; [done] gets the file. */
    fun download(
        context: Context,
        release: Release,
        progress: (written: Long, total: Long) -> Unit,
        done: (File) -> Unit,
        fail: (String) -> Unit
    ) {
        val app = context.applicationContext
        work.execute {
            val folder = File(app.cacheDir, "updates").apply { mkdirs() }
            val name = "HotPicBrowser-${release.version}.apk"
            val target = File(folder, name)
            val part = File(folder, "$name.part")
            var failure: String? = null
            try {
                // A private repository's browser_download_url answers 404 even with a
                // token; the asset has to come through the API, which redirects to a
                // short-lived signed URL.
                val token = Settings.updateToken
                val viaApi = token.isNotBlank() && release.assetId > 0L
                val apiUrl =
                    "https://api.github.com/repos/$OWNER/$REPO/releases/assets/${release.assetId}"
                var problem = if (viaApi) {
                    fetchInto(apiUrl, withAuth = true, part = part, release = release, progress = progress)
                } else {
                    fetchInto(release.apkUrl, withAuth = false, part = part, release = release, progress = progress)
                }
                if (problem != null && viaApi) {
                    // Same story as the check: a stale token against a public repository.
                    part.delete()
                    crashNote("update-download-anonymous")
                    val plain = fetchInto(
                        release.apkUrl,
                        withAuth = false,
                        part = part,
                        release = release,
                        progress = progress
                    )
                    problem = if (plain == null) null else "$problem / $plain"
                    if (problem == null) failure = null
                }
                failure = problem ?: failure
                if (failure == null) {
                    if (!looksLikeApk(part)) {
                        failure = "that download wasn't an APK"
                    } else {
                        if (target.exists()) target.delete()
                        if (!part.renameTo(target)) {
                            part.copyTo(target, overwrite = true)
                            part.delete()
                        }
                    }
                }
            } catch (error: Throwable) {
                failure = error.message ?: error.javaClass.simpleName
            }
            val problem = failure
            if (problem != null) {
                part.delete()
                fail(problem)
            } else {
                done(target)
            }
        }
    }

    /**
     * Streams an APK into [part]. Returns null on success, or the reason it failed.
     *
     * Kept separate from [download] so the same file can be attempted twice — once through
     * the private-repository API, once as a plain public asset — without duplicating the
     * copy loop.
     */
    private fun fetchInto(
        url: String,
        withAuth: Boolean,
        part: File,
        release: Release,
        progress: (written: Long, total: Long) -> Unit
    ): String? {
        return try {
            openStream(url, withAuth).use { response ->
                if (!response.isSuccessful) {
                    return if (response.code == 404 && withAuth) {
                        "HTTP 404 - the release asset is not reachable with this token"
                    } else {
                        "HTTP ${response.code}"
                    }
                }
                val body = response.body ?: return "empty answer"
                val total = body.contentLength().takeIf { it > 0 } ?: release.apkSize
                var written = 0L
                body.byteStream().use { input ->
                    part.outputStream().use { output ->
                        val buffer = ByteArray(128 * 1024)
                        var last = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            written += read
                            val now = System.currentTimeMillis()
                            if (now - last > 350) {
                                last = now
                                progress(written, total)
                            }
                        }
                    }
                }
                if (written <= 0L) return "empty file"
                progress(written, total)
                null
            }
        } catch (error: Throwable) {
            error.message ?: error.javaClass.simpleName
        }
    }

    private fun crashNote(stage: String) {
        try {
            CrashGuard.note(stage)
        } catch (error: Throwable) {
            // Diagnostics is best-effort.
        }
    }

    /**
     * Opens the byte stream for an APK, following redirects by hand.
     *
     * The first hop carries the token; every later hop is a signed storage URL that
     * rejects a request with an Authorization header, so the header is dropped there.
     */
    private fun openStream(url: String, withAuth: Boolean): okhttp3.Response {
        var current = url
        var auth = withAuth
        var hops = 0
        while (true) {
            val builder = Request.Builder()
                .url(current)
                .header("Accept", "application/octet-stream")
                .header("User-Agent", "HotPicBrowser/${BuildConfig.VERSION_NAME}")
            if (auth) builder.header("Authorization", "Bearer " + Settings.updateToken)
            val response = redirects.newCall(builder.build()).execute()
            if (!response.isRedirect) return response
            val location = response.header("Location")
            try {
                response.close()
            } catch (ignored: Throwable) {
                // Already consumed.
            }
            if (location.isNullOrBlank() || hops >= 6) {
                throw java.io.IOException("the download redirected too many times")
            }
            current = location
            auth = false
            hops++
        }
    }

    /** A block page or an error document has no business being installed. */
    private fun looksLikeApk(file: File): Boolean {
        return try {
            file.inputStream().use { stream ->
                val head = ByteArray(2)
                stream.read(head) == 2 && head[0] == 'P'.code.toByte() && head[1] == 'K'.code.toByte()
            }
        } catch (error: Throwable) {
            false
        }
    }

    fun apkUri(context: Context, file: File): Uri = Provided.uri(context, file)

    fun canInstall(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                context.packageManager.canRequestPackageInstalls()
            } catch (error: Throwable) {
                true
            }
        } else {
            true
        }
    }

    /** Opens the one system screen that lets this app install packages. */
    fun askForInstallPermission(context: Context) {
        try {
            val intent = Intent(
                AndroidSettings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + context.packageName)
            )
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (error: Throwable) {
            CrashGuard.note("install-permission-screen-failed")
        }
    }

    fun install(context: Context, file: File) {
        try {
            val intent = Intent(Intent.ACTION_VIEW)
                .setDataAndType(apkUri(context, file), "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (error: Throwable) {
            CrashGuard.note("install-intent-failed")
        }
    }

    fun sizeLabel(bytes: Long, total: Long): String {
        val have = String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        if (total <= 0L) return "Downloading… $have"
        val percent = (bytes * 100 / total).coerceIn(0, 100)
        return "Downloading… $percent%  ($have of ${String.format(Locale.US, "%.1f MB", total / (1024.0 * 1024.0))})"
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/VideoLog.kt`

```kotlin
package cc.hotpic.browser

import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale

/**
 * What the player actually saw.
 *
 * A black video has several very different causes — no surface, a decoder that refused
 * the format, a stream the extractor could not parse — and they look identical on a
 * phone. This keeps the last few attempts (URL, track formats, whether a frame ever
 * rendered, which decoder path ran) so the diagnostics screen can show it without a
 * debugger.
 */
object VideoLog {

    /** One formatter per thread: the log is written on the player and network threads. */
    private val stampFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("HH:mm:ss", Locale.US)
    }

    private const val MAX = 14
    private val entries = Collections.synchronizedList(ArrayList<String>())

    fun start(url: String) {
        val host = Trust.hostOf(url) ?: "?"
        record("play $host ${shorten(url)}")
    }

    fun track(detail: String) = record("track $detail")

    fun firstFrame() = record("picture ok")

    fun note(detail: String) = record(detail)

    fun failure(detail: String) = record("failed $detail")

    private fun record(text: String) {
        if (entries.size >= MAX) entries.removeAt(0)
        val stamp = stampFormat.get()?.format(Date()) ?: ""
        entries.add("$stamp $text")
    }

    fun summary(): String {
        val recent = synchronized(entries) { entries.toList() }
        if (recent.isEmpty()) return "no video played yet\n"
        val out = StringBuilder()
        for (line in recent) out.append(line).append('\n')
        return out.toString()
    }

    private fun shorten(url: String): String {
        if (url.isBlank()) return ""
        val clean = url.substringAfter("://", url)
        return if (clean.length <= 80) clean else clean.take(56) + "…" + clean.takeLast(20)
    }
}
```

### `hotpic-browser-android/app/src/main/java/cc/hotpic/browser/ZoomImageView.kt`

```kotlin
package cc.hotpic.browser

import android.content.Context
import android.graphics.Matrix
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.widget.ImageView
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Minimal, dependency-free pinch/double-tap zoom for full-size photos.
 * Single taps are reported back so the viewer can navigate.
 */
class ZoomImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ImageView(context, attrs, defStyleAttr) {

    var onTap: ((Float) -> Unit)? = null

    /** Swipe down on an unzoomed picture asks the viewer to close. */
    var onDismiss: (() -> Unit)? = null

    /** When true the picture fills the view (crop) instead of fitting inside it. */
    var fill: Boolean = false
        set(value) {
            field = value
            resetToFit()
        }

    private val matrix = Matrix()
    private var scale = 1f
    private var baseScale = 1f
    private var translateX = 0f
    private var translateY = 0f
    private var laidOut = false
    private var dragY = 0f
    private var dismissing = false

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val factor = detector.scaleFactor
                if (factor.isNaN() || factor == 0f) return false
                val next = (scale * factor).coerceIn(1f, 8f)
                val ratio = next / scale
                if (ratio == 1f) return true
                translateX = (translateX - (detector.focusX - width / 2f)) * ratio + (detector.focusX - width / 2f)
                translateY = (translateY - (detector.focusY - height / 2f)) * ratio + (detector.focusY - height / 2f)
                scale = next
                applyTransform()
                return true
            }
        }
    )

    private val gestureDetector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(event: MotionEvent): Boolean = true

            override fun onDoubleTap(event: MotionEvent): Boolean {
                scale = if (scale > 1.2f) 1f else 3f
                if (scale == 1f) {
                    translateX = 0f
                    translateY = 0f
                }
                applyTransform()
                return true
            }

            override fun onScroll(
                first: MotionEvent?,
                current: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                if (scale <= 1.02f) {
                    // Not zoomed: let sideways swipes page, take vertical swipes.
                    if (abs(distanceY) <= abs(distanceX)) return false
                    dragY -= distanceY
                    dismissing = true
                    translationY = dragY
                    alpha = (1f - abs(dragY) / (height.coerceAtLeast(1) * 1.6f)).coerceIn(0.35f, 1f)
                    return true
                }
                translateX -= distanceX
                translateY -= distanceY
                applyTransform()
                return true
            }

            override fun onSingleTapConfirmed(event: MotionEvent): Boolean {
                onTap?.invoke(event.x)
                return true
            }

            override fun onFling(
                first: MotionEvent?,
                current: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean = false
        }
    )

    init {
        scaleType = ImageView.ScaleType.MATRIX
        isClickable = true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (scale > 1.02f) {
            // While zoomed the picture keeps the gesture; the pager must stand down.
            parent?.requestDisallowInterceptTouchEvent(true)
        }
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)
        if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
            if (dismissing) settleDrag()
            performClick()
        }
        return true
    }

    private fun settleDrag() {
        dismissing = false
        val threshold = height * 0.22f
        if (abs(dragY) > threshold) {
            onDismiss?.invoke()
            // Leave the picture where it is; the viewer is closing anyway.
        } else {
            animate().translationY(0f).alpha(1f).setDuration(180).start()
            dragY = 0f
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        laidOut = true
        resetToFit()
    }

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)
        if (laidOut) {
            resetToFit()
        } else {
            post { resetToFit() }
        }
    }

    fun resetToFit() {
        val picture = drawable ?: return
        val pictureWidth = picture.intrinsicWidth.toFloat()
        val pictureHeight = picture.intrinsicHeight.toFloat()
        if (pictureWidth <= 0f || pictureHeight <= 0f || width == 0 || height == 0) return
        baseScale = if (fill) {
            max(width / pictureWidth, height / pictureHeight)
        } else {
            min(width / pictureWidth, height / pictureHeight)
        }
        scale = 1f
        translateX = 0f
        translateY = 0f
        applyTransform()
    }

    private fun applyTransform() {
        val picture = drawable ?: return
        val pictureWidth = picture.intrinsicWidth.toFloat()
        val pictureHeight = picture.intrinsicHeight.toFloat()
        if (pictureWidth <= 0f || pictureHeight <= 0f) return

        val targetScale = baseScale * scale
        val contentWidth = pictureWidth * targetScale
        val contentHeight = pictureHeight * targetScale
        val maxX = max(0f, (contentWidth - width) / 2f)
        val maxY = max(0f, (contentHeight - height) / 2f)
        translateX = translateX.coerceIn(-maxX, maxX)
        translateY = translateY.coerceIn(-maxY, maxY)

        matrix.reset()
        matrix.postScale(targetScale, targetScale)
        matrix.postTranslate(
            (width - contentWidth) / 2f + translateX,
            (height - contentHeight) / 2f + translateY
        )
        imageMatrix = matrix
    }
}
```

---

## 4. Layouts

### `hotpic-browser-android/app/src/main/res/layout/activity_album_pager.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/hp_bg">

    <FrameLayout
        android:id="@+id/engineHost"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:alpha="0"
        android:clickable="false"
        android:focusable="false"
        android:importantForAccessibility="no" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="6dp"
        android:paddingEnd="6dp">

        <ImageView
            android:id="@+id/btnBack"
            style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
            android:contentDescription="@string/back"
            android:src="@drawable/ic_back" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="4dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/headerTitle"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:maxLines="1"
                android:textColor="@color/hp_text"
                android:textSize="16sp"
                android:fontFamily="sans-serif-medium" />

            <TextView
                android:id="@+id/headerCounter"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textColor="@color/hp_text_faint"
                android:textSize="11sp" />
        </LinearLayout>

        <ImageView
            android:id="@+id/btnSave"
            style="@style/IconButton"
            android:layout_width="44dp"
            android:layout_height="44dp"
            android:contentDescription="@string/bookmark"
            android:src="@drawable/ic_star" />

        <ImageView
            android:id="@+id/btnMenu"
            style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
            android:contentDescription="@string/more"
            android:src="@drawable/ic_more" />
    </LinearLayout>

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/pager"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:overScrollMode="never" />

        <LinearLayout
            android:id="@+id/pageStatus"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:gravity="center"
            android:visibility="gone"
            android:orientation="vertical"
            android:paddingStart="32dp"
            android:paddingEnd="32dp">

            <ProgressBar
                android:id="@+id/pageSpinner"
                android:layout_width="34dp"
                android:layout_height="34dp"
                android:indeterminateTint="@color/hp_accent" />

            <TextView
                android:id="@+id/pageStatusText"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:gravity="center"
                android:text="@string/loading_album"
                android:textColor="@color/hp_text_dim"
                android:textSize="13sp" />

            <Button
                android:id="@+id/btnPageRetry"
                style="@style/PillButton.Ghost"
                        android:layout_width="wrap_content"
                        android:layout_height="44dp"
                android:layout_marginTop="16dp"
                android:text="@string/retry"
                android:visibility="gone" />
        </LinearLayout>
    </FrameLayout>
    </LinearLayout>
</FrameLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/activity_browse.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/hp_black"
    android:orientation="vertical">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="12dp"
        android:paddingTop="18dp"
        android:paddingEnd="12dp"
        android:paddingBottom="10dp">

        <ImageView
            android:id="@+id/btnBack"
            style="@style/IconButton"
            android:layout_width="44dp"
            android:layout_height="44dp"
            android:contentDescription="@string/close"
            android:src="@drawable/ic_back"
            android:tint="@color/hp_text" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="6dp"
            android:layout_weight="1"
            android:text="Browse"
            android:textColor="@color/hp_text"
            android:textSize="19sp"
            android:textStyle="bold" />
    </LinearLayout>

    <ListView
        android:id="@+id/sections"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:divider="@null"
        android:dividerHeight="0dp"
        android:paddingStart="8dp"
        android:paddingEnd="8dp"
        android:scrollbars="none" />
</LinearLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/activity_browser.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/hp_bg"
    android:orientation="vertical">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="54dp"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="4dp"
        android:paddingEnd="4dp">

        <ImageView
            android:id="@+id/btnBack"
            style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
            android:contentDescription="@string/back"
            android:src="@drawable/ic_back" />

        <EditText
            android:id="@+id/address"
            android:layout_width="0dp"
            android:layout_height="40dp"
            android:layout_marginStart="4dp"
            android:layout_weight="1"
            android:background="@drawable/bg_address"
            android:hint="@string/address_hint"
            android:imeOptions="actionGo"
            android:inputType="textUri"
            android:maxLines="1"
            android:paddingStart="12dp"
            android:paddingEnd="12dp"
            android:textColor="@color/hp_text"
            android:textColorHint="@color/hp_text_faint"
            android:textSize="12sp" />

        <ImageView
            android:id="@+id/btnReload"
            style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
            android:contentDescription="@string/refresh"
            android:src="@drawable/ic_refresh" />

        <ImageView
            android:id="@+id/btnShield"
            style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
            android:contentDescription="@string/shield"
            android:src="@drawable/ic_shield" />
    </LinearLayout>

    <ProgressBar
        android:id="@+id/progress"
        style="?android:attr/progressBarStyleHorizontal"
        android:layout_width="match_parent"
        android:layout_height="2dp"
        android:indeterminate="false"
        android:max="100"
        android:progressTint="@color/hp_accent" />

    <WebView
        android:id="@+id/web"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:background="@color/hp_bg" />
</LinearLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/activity_crash.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/hp_bg"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:fontFamily="sans-serif-medium"
        android:text="@string/crash_title"
        android:textColor="@color/hp_accent"
        android:textSize="19sp" />

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="6dp"
        android:text="@string/crash_hint"
        android:textColor="@color/hp_text_dim"
        android:textSize="12sp" />

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_marginTop="12dp"
        android:layout_weight="1"
        android:background="@drawable/bg_card"
        android:padding="10dp">

        <TextView
            android:id="@+id/report"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:fontFamily="monospace"
            android:textColor="@color/hp_text"
            android:textIsSelectable="true"
            android:textSize="10sp" />
    </ScrollView>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="12dp"
        android:orientation="horizontal">

        <Button
            android:id="@+id/btnCopy"
            style="@style/PillButton.Ghost"
            android:layout_width="0dp"
            android:layout_height="44dp"
            android:layout_weight="1"
            android:text="@string/copy_report" />

        <Button
            android:id="@+id/btnRetry"
            style="@style/PillButton"
            android:layout_width="0dp"
            android:layout_height="44dp"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="@string/try_again" />

        <Button
            android:id="@+id/btnClose"
            style="@style/PillButton.Ghost"
            android:layout_width="0dp"
            android:layout_height="44dp"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="@string/close" />
    </LinearLayout>
</LinearLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/activity_downloads.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/hp_bg"
    android:orientation="vertical">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="56dp"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="6dp"
        android:paddingEnd="8dp">

        <ImageView
            android:id="@+id/btnBack"
            style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
            android:contentDescription="@string/back"
            android:src="@drawable/ic_back" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="4dp"
            android:layout_weight="1"
            android:fontFamily="sans-serif-medium"
            android:text="@string/downloads"
            android:textColor="@color/hp_text"
            android:textSize="17sp" />

        <ImageView
            android:id="@+id/btnFolder"
            style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
            android:contentDescription="@string/open_folder"
            android:src="@drawable/ic_folder" />
    </LinearLayout>

    <TextView
        android:id="@+id/summary"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingStart="20dp"
        android:paddingEnd="20dp"
        android:paddingBottom="10dp"
        android:textColor="@color/hp_text_faint"
        android:textSize="11sp" />

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/list"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:clipToPadding="false"
            android:paddingStart="12dp"
            android:paddingTop="2dp"
            android:paddingEnd="12dp"
            android:paddingBottom="16dp" />

        <TextView
            android:id="@+id/empty"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:gravity="center"
            android:paddingStart="36dp"
            android:paddingEnd="36dp"
            android:text="@string/no_downloads"
            android:textColor="@color/hp_text_dim"
            android:textSize="13sp" />
    </FrameLayout>
</LinearLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/activity_home.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/hp_bg">

    <!-- Headless engine host: the engine WebView is moved in here and never shown. -->
    <FrameLayout
        android:id="@+id/engineHost"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:alpha="0"
        android:clickable="false"
        android:focusable="false"
        android:importantForAccessibility="no" />

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="60dp"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingStart="16dp"
            android:paddingEnd="8dp">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="sans-serif-medium"
                android:letterSpacing="0.02"
                android:text="@string/app_short"
                android:textColor="@color/hp_accent"
                android:textSize="23sp" />

            <TextView
                android:id="@+id/blockChip"
                style="@style/Chip"
                        android:layout_width="wrap_content"
                        android:layout_height="34dp"
                android:layout_marginStart="10dp"
                android:background="@drawable/bg_chip_dark"
                android:textColor="@color/hp_teal"
                android:textSize="11sp"
                android:visibility="gone" />

            <Space
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_weight="1" />

            <ImageView
                android:id="@+id/btnBookmarks"
                style="@style/IconButton"
                android:layout_width="44dp"
                android:layout_height="44dp"
                android:contentDescription="@string/bookmarks"
                android:src="@drawable/ic_star" />

            <ImageView
                android:id="@+id/btnSearch"
                style="@style/IconButton"
                android:layout_width="44dp"
                android:layout_height="44dp"
                android:contentDescription="Search"
                android:src="@drawable/ic_search" />

            <ImageView
                android:id="@+id/btnDownloads"
                style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                android:contentDescription="@string/downloads"
                android:src="@drawable/ic_download" />

            <ImageView
                android:id="@+id/btnMenu"
                style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                android:layout_marginStart="4dp"
                android:contentDescription="@string/more"
                android:src="@drawable/ic_more" />
        </LinearLayout>

        <HorizontalScrollView
            android:id="@+id/navScroll"
            android:layout_width="match_parent"
            android:layout_height="46dp"
            android:clipToPadding="false"
            android:fillViewport="true"
            android:paddingStart="16dp"
            android:paddingEnd="16dp"
            android:scrollbars="none"
            android:visibility="gone">

            <LinearLayout
                android:id="@+id/navRow"
                android:layout_width="wrap_content"
                android:layout_height="match_parent"
                android:gravity="center_vertical"
                android:orientation="horizontal" />
        </HorizontalScrollView>

        <TextView
            android:id="@+id/feedTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingStart="18dp"
            android:paddingTop="2dp"
            android:paddingEnd="18dp"
            android:paddingBottom="6dp"
            android:textColor="@color/hp_text"
            android:textSize="15sp"
            android:textStyle="bold"
            android:visibility="gone" />

        <androidx.swiperefreshlayout.widget.SwipeRefreshLayout
            android:id="@+id/refresh"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1">

            <FrameLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent">

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/feed"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:clipToPadding="false"
                    android:paddingStart="6dp"
                    android:paddingTop="2dp"
                    android:paddingEnd="6dp"
                    android:paddingBottom="18dp"
                    android:scrollbars="none" />

                <LinearLayout
                    android:id="@+id/status"
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:gravity="center"
                    android:orientation="vertical"
                    android:paddingStart="32dp"
                    android:paddingEnd="32dp">

                    <ProgressBar
                        android:id="@+id/statusSpinner"
                        android:layout_width="34dp"
                        android:layout_height="34dp"
                        android:indeterminateTint="@color/hp_accent" />

                    <TextView
                        android:id="@+id/statusText"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:layout_marginTop="14dp"
                        android:gravity="center"
                        android:text="@string/loading_feed"
                        android:textColor="@color/hp_text_dim"
                        android:textSize="13sp" />

                    <Button
                        android:id="@+id/btnRetry"
                        style="@style/PillButton.Ghost"
                        android:layout_width="wrap_content"
                        android:layout_height="44dp"
                        android:layout_marginTop="16dp"
                        android:text="@string/retry"
                        android:visibility="gone" />
                </LinearLayout>
            </FrameLayout>
        </androidx.swiperefreshlayout.widget.SwipeRefreshLayout>
    </LinearLayout>
</FrameLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/activity_login.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/hp_bg"
    android:orientation="vertical">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="12dp"
        android:paddingTop="18dp"
        android:paddingEnd="12dp"
        android:paddingBottom="8dp">

        <ImageView
            android:id="@+id/btnClose"
            style="@style/IconButton"
            android:layout_width="44dp"
            android:layout_height="44dp"
            android:contentDescription="@string/close"
            android:src="@drawable/ic_close" />

        <TextView
            android:id="@+id/loginTitle"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:ellipsize="end"
            android:maxLines="1"
            android:text="Sign in"
            android:textColor="@color/hp_text"
            android:textSize="16sp"
            android:textStyle="bold" />

        <Button
            android:id="@+id/btnDone"
            style="@style/PillButton"
            android:layout_width="wrap_content"
            android:layout_height="40dp"
            android:text="Done" />
    </LinearLayout>

    <ProgressBar
        android:id="@+id/loginProgress"
        style="?android:attr/progressBarStyleHorizontal"
        android:layout_width="match_parent"
        android:layout_height="3dp"
        android:indeterminate="false"
        android:max="100"
        android:progressTint="@color/hp_accent" />

    <WebView
        android:id="@+id/loginWeb"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:background="@color/hp_bg" />
</LinearLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/activity_reader.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/hp_black">

    <androidx.viewpager2.widget.ViewPager2
        android:id="@+id/pager"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />

    <LinearLayout
        android:id="@+id/chromeTop"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_scrim_top"
        android:orientation="vertical"
        android:paddingStart="6dp"
        android:paddingTop="6dp"
        android:paddingEnd="6dp"
        android:paddingBottom="14dp">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="48dp"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <ImageView
                android:id="@+id/btnBack"
                style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                android:contentDescription="@string/back"
                android:src="@drawable/ic_back" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="4dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/readerTitle"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:ellipsize="end"
                    android:maxLines="1"
                    android:textColor="@color/hp_white"
                    android:textSize="14sp"
                    android:fontFamily="sans-serif-medium" />

                <TextView
                    android:id="@+id/readerCounter"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:textColor="@color/hp_text_dim"
                    android:textSize="11sp" />
            </LinearLayout>

            <ImageView
                android:id="@+id/btnSave"
                style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                android:contentDescription="@string/save"
                android:src="@drawable/ic_download" />

            <ImageView
                android:id="@+id/btnMore"
                style="@style/IconButton"
                        android:layout_width="44dp"
                        android:layout_height="44dp"
                android:contentDescription="@string/more"
                android:src="@drawable/ic_more" />
        </LinearLayout>

    </LinearLayout>

    <LinearLayout
        android:id="@+id/chromeBottom"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom"
        android:background="@drawable/bg_scrim_bottom"
        android:orientation="vertical"
        android:paddingStart="16dp"
        android:paddingTop="6dp"
        android:paddingEnd="16dp"
        android:paddingBottom="14dp"
        android:visibility="gone">

        <SeekBar
            android:id="@+id/seek"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:progressTint="@color/hp_accent"
            android:thumbTint="@color/hp_accent" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center_vertical"
            android:orientation="horizontal">

            <TextView
                android:id="@+id/time"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="monospace"
                android:textColor="@color/hp_text"
                android:textSize="11sp" />

            <ImageView
                android:id="@+id/btnPlay"
                android:layout_width="42dp"
                android:layout_height="42dp"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_icon_button"
                android:contentDescription="@string/play"
                android:padding="10dp"
                android:src="@drawable/ic_play"
                android:tint="@color/hp_white" />

            <Space
                android:layout_width="0dp"
                android:layout_height="1dp"
                android:layout_weight="1" />

            <TextView
                android:id="@+id/btnSpeed"
                style="@style/Chip"
                        android:layout_width="wrap_content"
                        android:layout_height="34dp"
                android:text="1x" />

            <ImageView
                android:id="@+id/btnPip"
                android:layout_width="40dp"
                android:layout_height="40dp"
                android:layout_marginStart="8dp"
                android:background="@drawable/bg_icon_button"
                android:contentDescription="@string/picture_in_picture"
                android:padding="9dp"
                android:src="@drawable/ic_pip"
                android:tint="@color/hp_text"
                android:visibility="gone" />
        </LinearLayout>
    </LinearLayout>

    <TextView
        android:id="@+id/hud"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center"
        android:background="@drawable/bg_badge"
        android:paddingStart="16dp"
        android:paddingTop="10dp"
        android:paddingEnd="16dp"
        android:paddingBottom="10dp"
        android:textColor="@color/hp_white"
        android:textSize="14sp"
        android:visibility="gone" />

    <ProgressBar
        android:id="@+id/loading"
        android:layout_width="38dp"
        android:layout_height="38dp"
        android:layout_gravity="center"
        android:indeterminateTint="@color/hp_accent"
        android:visibility="gone" />
</FrameLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/activity_search.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/hp_bg"
    android:orientation="vertical">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="8dp"
        android:paddingTop="18dp"
        android:paddingEnd="8dp"
        android:paddingBottom="6dp">

        <ImageView
            android:id="@+id/btnBack"
            style="@style/IconButton"
            android:layout_width="44dp"
            android:layout_height="44dp"
            android:contentDescription="@string/back"
            android:src="@drawable/ic_back" />

        <EditText
            android:id="@+id/searchInput"
            android:layout_width="0dp"
            android:layout_height="46dp"
            android:layout_marginStart="6dp"
            android:layout_weight="1"
            android:background="@drawable/bg_chip"
            android:hint="Search albums or tags"
            android:imeOptions="actionSearch"
            android:inputType="text"
            android:maxLines="1"
            android:paddingStart="14dp"
            android:paddingEnd="14dp"
            android:singleLine="true"
            android:textColor="@color/hp_text"
            android:textColorHint="@color/hp_text_faint"
            android:textSize="15sp" />

        <ImageView
            android:id="@+id/btnClear"
            style="@style/IconButton"
            android:layout_width="44dp"
            android:layout_height="44dp"
            android:layout_marginStart="4dp"
            android:contentDescription="@string/close"
            android:src="@drawable/ic_close" />
    </LinearLayout>

    <TextView
        android:id="@+id/listLabel"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingStart="18dp"
        android:paddingTop="10dp"
        android:paddingEnd="18dp"
        android:paddingBottom="4dp"
        android:textColor="@color/hp_text_dim"
        android:textSize="12sp" />

    <ListView
        android:id="@+id/searchList"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:divider="@null"
        android:dividerHeight="0dp"
        android:paddingStart="8dp"
        android:paddingEnd="8dp"
        android:scrollbars="none" />

    <TextView
        android:id="@+id/searchEmpty"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:paddingStart="18dp"
        android:paddingTop="20dp"
        android:paddingEnd="18dp"
        android:paddingBottom="24dp"
        android:gravity="center"
        android:text="No saved searches yet. Type to search the site."
        android:textColor="@color/hp_text_faint"
        android:textSize="12sp"
        android:visibility="gone" />
</LinearLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/activity_settings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/hp_bg"
    android:orientation="vertical">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:paddingStart="12dp"
        android:paddingTop="18dp"
        android:paddingEnd="12dp"
        android:paddingBottom="10dp">

        <ImageView
            android:id="@+id/btnBack"
            style="@style/IconButton"
            android:layout_width="44dp"
            android:layout_height="44dp"
            android:contentDescription="@string/back"
            android:src="@drawable/ic_back"
            android:tint="@color/hp_text" />

        <TextView
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="6dp"
            android:layout_weight="1"
            android:text="Storage &amp; cache"
            android:textColor="@color/hp_text"
            android:textSize="19sp"
            android:textStyle="bold" />
    </LinearLayout>

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:clipToPadding="false"
        android:paddingStart="16dp"
        android:paddingEnd="16dp"
        android:paddingBottom="24dp"
        android:scrollbars="none">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingBottom="28dp">

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:text="Cached media stays on the phone, so pictures open instantly and videos you already watched play without a network. The system can still reclaim it if storage runs low."
                android:textColor="@color/hp_text_dim"
                android:textSize="12sp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="22dp"
                android:text="Pictures"
                android:textColor="@color/hp_accent"
                android:textSize="12sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/imageUsage"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:text="…"
                android:textColor="@color/hp_text"
                android:textSize="14sp" />

            <Button
                android:id="@+id/btnImageLimit"
                style="@style/PillButton.Ghost"
                android:layout_width="match_parent"
                android:layout_height="46dp"
                android:layout_marginTop="8dp"
                android:text="Change picture limit" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="22dp"
                android:text="Videos"
                android:textColor="@color/hp_accent"
                android:textSize="12sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/videoUsage"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:text="…"
                android:textColor="@color/hp_text"
                android:textSize="14sp" />

            <Button
                android:id="@+id/btnVideoLimit"
                style="@style/PillButton.Ghost"
                android:layout_width="match_parent"
                android:layout_height="46dp"
                android:layout_marginTop="8dp"
                android:text="Change video limit" />

            <Button
                android:id="@+id/btnClearPictures"
                style="@style/PillButton.Ghost"
                android:layout_width="match_parent"
                android:layout_height="46dp"
                android:layout_marginTop="18dp"
                android:text="Clear picture cache" />

            <Button
                android:id="@+id/btnClearVideos"
                style="@style/PillButton.Ghost"
                android:layout_width="match_parent"
                android:layout_height="46dp"
                android:layout_marginTop="8dp"
                android:text="Clear video cache" />

            <CheckBox
                android:id="@+id/checkParallel"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:buttonTint="@color/hp_accent"
                android:text="Download with several connections"
                android:textColor="@color/hp_text"
                android:textSize="14sp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:text="Large files are fetched in three ranges at once, and four files are saved in parallel. Turn this off if your network dislikes it."
                android:textColor="@color/hp_text_faint"
                android:textSize="11sp" />

            <Button
                android:id="@+id/btnClearAll"
                style="@style/PillButton"
                android:layout_width="match_parent"
                android:layout_height="48dp"
                android:layout_marginTop="8dp"
                android:text="Clear everything" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="26dp"
                android:text="Playback"
                android:textColor="@color/hp_accent"
                android:textSize="12sp"
                android:textStyle="bold" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="26dp"
                android:text="Privacy"
                android:textColor="@color/hp_accent"
                android:textSize="12sp"
                android:textStyle="bold" />

            <CheckBox
                android:id="@+id/checkLock"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:buttonTint="@color/hp_accent"
                android:text="Lock with fingerprint, face or PIN"
                android:textColor="@color/hp_text"
                android:textSize="14sp" />

            <TextView
                android:id="@+id/lockNote"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:textColor="@color/hp_text_faint"
                android:textSize="11sp" />

            <CheckBox
                android:id="@+id/checkSoftware"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:buttonTint="@color/hp_accent"
                android:text="Force software video decoding"
                android:textColor="@color/hp_text"
                android:textSize="14sp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Use this if a video plays sound with a black picture. Slower, but it draws frames on phones whose hardware decoder lies about what it can play."
                android:textColor="@color/hp_text_dim"
                android:textSize="11sp" />

            <CheckBox
                android:id="@+id/checkPreload"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:buttonTint="@color/hp_accent"
                android:text="Preload the next albums"
                android:textColor="@color/hp_text"
                android:textSize="14sp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Reads the first albums and their thumbnails in the background so opening one is immediate. Costs some data."
                android:textColor="@color/hp_text_dim"
                android:textSize="11sp" />

            <CheckBox
                android:id="@+id/checkOffline"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="18dp"
                android:buttonTint="@color/hp_accent"
                android:text="Keep favourited albums on the phone"
                android:textColor="@color/hp_text"
                android:textSize="14sp" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Starring an album saves its pictures and clips into the app's own private storage, so it opens with no connection. Nothing goes into the gallery or the Downloads folder, no other app can see it, and clearing the caches leaves it alone."
                android:textColor="@color/hp_text_dim"
                android:textSize="11sp" />

            <TextView
                android:id="@+id/offlineUsage"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:text="…"
                android:textColor="@color/hp_text"
                android:textSize="14sp" />

            <Button
                android:id="@+id/btnOfflinePrune"
                style="@style/PillButton"
                android:layout_width="match_parent"
                android:layout_height="48dp"
                android:layout_marginTop="8dp"
                android:text="Remove offline copies of un-favourited albums" />

            <Button
                android:id="@+id/btnClearOffline"
                style="@style/PillButton"
                android:layout_width="match_parent"
                android:layout_height="48dp"
                android:layout_marginTop="8dp"
                android:text="Remove every offline copy" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="26dp"
                android:text="Updates"
                android:textColor="@color/hp_accent"
                android:textSize="12sp"
                android:textStyle="bold" />

            <CheckBox
                android:id="@+id/checkUpdates"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:buttonTint="@color/hp_accent"
                android:text="Check for new versions"
                android:textColor="@color/hp_text"
                android:textSize="14sp" />

            <TextView
                android:id="@+id/updateStatus"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="4dp"
                android:textColor="@color/hp_text_dim"
                android:textSize="12sp" />

            <Button
                android:id="@+id/btnCheckUpdates"
                style="@style/PillButton.Ghost"
                android:layout_width="match_parent"
                android:layout_height="46dp"
                android:layout_marginTop="8dp"
                android:text="Check now" />

            <TextView
                android:id="@+id/tokenStatus"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="14dp"
                android:textColor="@color/hp_text"
                android:textSize="13sp" />

            <Button
                android:id="@+id/btnUpdateToken"
                style="@style/PillButton.Ghost"
                android:layout_width="match_parent"
                android:layout_height="46dp"
                android:layout_marginTop="6dp"
                android:text="Set access token" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="The repository is private, and GitHub hides private repositories from apps without credentials. A fine-grained token for this repository with read-only Contents is enough; paste it here once."
                android:textColor="@color/hp_text_dim"
                android:textSize="11sp" />

            <Button
                android:id="@+id/btnReleasesPage"
                style="@style/PillButton.Ghost"
                android:layout_width="match_parent"
                android:layout_height="46dp"
                android:layout_marginTop="6dp"
                android:text="Open the releases page" />

            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="A new version installs over this app; nothing is lost. Android asks once for permission to install from HotPic."
                android:textColor="@color/hp_text_dim"
                android:textSize="11sp" />

            <TextView
                android:id="@+id/cacheNote"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="22dp"
                android:textColor="@color/hp_text_faint"
                android:textSize="11sp" />
        </LinearLayout>
    </ScrollView>
</LinearLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/item_album_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="@drawable/bg_card"
    android:foreground="?android:attr/selectableItemBackground"
    android:orientation="vertical"
    android:padding="6dp">

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="132dp">

        <ImageView
            android:id="@+id/cover"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:background="@drawable/bg_photo_placeholder"
            android:contentDescription="@string/album"
            android:scaleType="centerCrop" />

        <TextView
            android:id="@+id/count"
            android:layout_width="wrap_content"
            android:layout_height="20dp"
            android:layout_gravity="top|end"
            android:layout_margin="6dp"
            android:background="@drawable/bg_badge"
            android:gravity="center"
            android:includeFontPadding="false"
            android:paddingStart="7dp"
            android:paddingEnd="7dp"
            android:textColor="@color/hp_white"
            android:textSize="10sp"
            android:visibility="gone" />
    </FrameLayout>

    <TextView
        android:id="@+id/title"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:layout_marginStart="2dp"
        android:layout_marginEnd="2dp"
        android:ellipsize="end"
        android:maxLines="2"
        android:minLines="1"
        android:textColor="@color/hp_text"
        android:textSize="13sp" />
</LinearLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/item_album_page.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingStart="16dp"
        android:paddingTop="4dp"
        android:paddingEnd="16dp">

        <TextView
            android:id="@+id/albumTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:ellipsize="end"
            android:maxLines="2"
            android:textColor="@color/hp_text"
            android:textSize="14sp"
            android:visibility="gone" />

        <TextView
            android:id="@+id/albumSubtitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="2dp"
            android:textColor="@color/hp_text_faint"
            android:textSize="11sp" />
    </LinearLayout>

    <HorizontalScrollView
        android:layout_width="match_parent"
        android:layout_height="44dp"
        android:clipToPadding="false"
        android:paddingStart="16dp"
        android:paddingEnd="16dp"
        android:scrollbars="none">

        <LinearLayout
            android:id="@+id/chips"
            android:layout_width="wrap_content"
            android:layout_height="match_parent"
            android:gravity="center_vertical"
            android:orientation="horizontal" />
    </HorizontalScrollView>

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <GridView
            android:id="@+id/grid"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:clipToPadding="false"
            android:columnWidth="90dp"
            android:horizontalSpacing="4dp"
            android:numColumns="3"
            android:paddingStart="12dp"
            android:paddingTop="4dp"
            android:paddingEnd="12dp"
            android:paddingBottom="8dp"
            android:scrollbars="none"
            android:stretchMode="columnWidth"
            android:verticalSpacing="4dp" />

        <LinearLayout
            android:id="@+id/pageState"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:gravity="center"
            android:visibility="gone"
            android:orientation="vertical"
            android:paddingStart="24dp"
            android:paddingEnd="24dp">

            <ProgressBar
                android:id="@+id/pageProgress"
                android:layout_width="30dp"
                android:layout_height="30dp"
                android:indeterminateTint="@color/hp_accent" />

            <TextView
                android:id="@+id/pageMessage"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="12dp"
                android:gravity="center"
                android:text="@string/loading_album"
                android:textColor="@color/hp_text_dim"
                android:textSize="12sp" />

            <Button
                android:id="@+id/btnRetryAlbum"
                style="@style/PillButton"
                android:layout_width="wrap_content"
                android:layout_height="40dp"
                android:layout_marginTop="14dp"
                android:minWidth="120dp"
                android:text="Try again"
                android:visibility="gone" />
        </LinearLayout>
    </FrameLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:paddingStart="12dp"
        android:paddingTop="6dp"
        android:paddingEnd="12dp"
        android:paddingBottom="12dp">

        <Button
            android:id="@+id/btnFull"
            style="@style/PillButton"
            android:layout_width="0dp"
            android:layout_height="44dp"
            android:layout_weight="1"
            android:text="@string/full_album" />

        <Button
            android:id="@+id/btnPhotos"
            style="@style/PillButton.Ghost"
            android:layout_width="0dp"
            android:layout_height="44dp"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="@string/photos_only" />

        <Button
            android:id="@+id/btnVideos"
            style="@style/PillButton.Ghost"
            android:layout_width="0dp"
            android:layout_height="44dp"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="@string/videos_only" />
    </LinearLayout>
</LinearLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/item_download.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="8dp"
    android:background="@drawable/bg_card"
    android:orientation="vertical"
    android:padding="12dp">

    <TextView
        android:id="@+id/name"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:ellipsize="middle"
        android:maxLines="1"
        android:textColor="@color/hp_text"
        android:textSize="12sp" />

    <ProgressBar
        android:id="@+id/bar"
        style="?android:attr/progressBarStyleHorizontal"
        android:layout_width="match_parent"
        android:layout_height="3dp"
        android:layout_marginTop="8dp"
        android:max="100"
        android:progressTint="@color/hp_accent" />

    <TextView
        android:id="@+id/state"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="6dp"
        android:textColor="@color/hp_text_faint"
        android:textSize="10sp" />
</LinearLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/item_media.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:foreground="?android:attr/selectableItemBackground">

    <ImageView
        android:id="@+id/thumb"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@drawable/bg_photo_placeholder"
        android:contentDescription="@string/album"
        android:scaleType="centerCrop" />

    <!-- The play mark is the only thing on a video tile that says "video". At 30dp it
         was a dot in the middle of a dark cell; at 52dp it reads at a glance. -->
    <ImageView
        android:id="@+id/kindIcon"
        android:layout_width="52dp"
        android:layout_height="52dp"
        android:layout_gravity="center"
        android:background="@drawable/bg_play_circle"
        android:contentDescription="@string/play"
        android:padding="14dp"
        android:src="@drawable/ic_play"
        android:tint="@color/hp_white"
        android:visibility="gone" />

    <ProgressBar
        android:id="@+id/saveBar"
        style="?android:attr/progressBarStyleHorizontal"
        android:layout_width="match_parent"
        android:layout_height="3dp"
        android:layout_gravity="bottom"
        android:max="100"
        android:progressTint="@color/hp_accent"
        android:progressBackgroundTint="@color/hp_surface_high"
        android:visibility="gone" />

    <TextView
        android:id="@+id/saveLabel"
        android:layout_width="wrap_content"
        android:layout_height="18dp"
        android:layout_gravity="top|end"
        android:layout_margin="4dp"
        android:background="@drawable/bg_badge"
        android:gravity="center"
        android:includeFontPadding="false"
        android:paddingStart="6dp"
        android:paddingEnd="6dp"
        android:textColor="@color/hp_text"
        android:textSize="9sp"
        android:visibility="gone" />

    <TextView
        android:id="@+id/kindLabel"
        android:layout_width="wrap_content"
        android:layout_height="20dp"
        android:layout_gravity="bottom|start"
        android:layout_margin="4dp"
        android:background="@drawable/bg_badge"
        android:gravity="center"
        android:includeFontPadding="false"
        android:paddingStart="6dp"
        android:paddingEnd="6dp"
        android:textColor="@color/hp_text"
        android:textSize="9sp" />
</FrameLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/item_reader_photo.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <cc.hotpic.browser.ZoomImageView
        android:id="@+id/photo"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />
</FrameLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/item_reader_video.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/hp_black">

    <androidx.media3.ui.PlayerView
        android:id="@+id/player"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@color/hp_black"
        app:show_buffering="never"
        app:surface_type="texture_view"
        app:use_controller="false" />

    <cc.hotpic.browser.GestureOverlay
        android:id="@+id/gestures"
        android:layout_width="match_parent"
        android:layout_height="match_parent" />

    <!-- Big enough to hit with a thumb, and a button rather than a picture: tapping it
         starts the clip instead of only showing the chrome. -->
    <ImageView
        android:id="@+id/videoBadge"
        android:layout_width="76dp"
        android:layout_height="76dp"
        android:layout_gravity="center"
        android:background="@drawable/bg_play_circle"
        android:clickable="true"
        android:contentDescription="@string/play"
        android:focusable="true"
        android:foreground="?android:attr/selectableItemBackgroundBorderless"
        android:padding="22dp"
        android:src="@drawable/ic_play"
        android:tint="@color/hp_white" />
    <LinearLayout
        android:id="@+id/videoIssue"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_gravity="center"
        android:layout_marginStart="24dp"
        android:layout_marginEnd="24dp"
        android:background="@drawable/bg_card"
        android:gravity="center"
        android:orientation="vertical"
        android:padding="18dp"
        android:visibility="gone">

        <TextView
            android:id="@+id/videoIssueText"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:gravity="center"
            android:textColor="@color/hp_text"
            android:textSize="13sp" />

        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="14dp"
            android:orientation="horizontal">

            <Button
                android:id="@+id/videoRetry"
                style="@style/PillButton"
                android:layout_width="wrap_content"
                android:layout_height="42dp"
                android:text="Try again" />

            <Button
                android:id="@+id/videoExternal"
                style="@style/PillButton.Ghost"
                android:layout_width="wrap_content"
                android:layout_height="42dp"
                android:layout_marginStart="10dp"
                android:text="Another app" />
        </LinearLayout>
    </LinearLayout>
</FrameLayout>
```

### `hotpic-browser-android/app/src/main/res/layout/item_section.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:paddingStart="14dp"
    android:paddingTop="14dp"
    android:paddingEnd="14dp"
    android:paddingBottom="14dp">

    <TextView
        android:id="@+id/sectionTitle"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:textColor="@color/hp_text"
        android:textSize="16sp" />

    <TextView
        android:id="@+id/sectionSubtitle"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="2dp"
        android:textColor="@color/hp_text_dim"
        android:textSize="12sp" />
</LinearLayout>
```

---

## 5. Drawables

### `hotpic-browser-android/app/src/main/res/drawable/bg_address.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#26FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/hp_surface_high" />
            <corners android:radius="20dp" />
            <stroke android:width="1dp" android:color="@color/hp_stroke" />
        </shape>
    </item>
</ripple>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_badge.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#CC0A0A0E" />
    <corners android:radius="10dp" />
</shape>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_card.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/hp_surface" />
    <corners android:radius="18dp" />
    <stroke android:width="1dp" android:color="@color/hp_stroke" />
</shape>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_chip.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/hp_accent" />
            <corners android:radius="17dp" />
        </shape>
    </item>
    <item android:state_pressed="true">
        <shape android:shape="rectangle">
            <solid android:color="@color/hp_surface_high" />
            <corners android:radius="17dp" />
        </shape>
    </item>
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/hp_chip" />
            <corners android:radius="17dp" />
            <stroke android:width="1dp" android:color="@color/hp_stroke" />
        </shape>
    </item>
</selector>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_chip_dark.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#33FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="#B30A0A0E" />
            <corners android:radius="14dp" />
        </shape>
    </item>
</ripple>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_dialog.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/hp_surface" />
    <corners android:radius="20dp" />
    <stroke android:width="1dp" android:color="@color/hp_stroke" />
</shape>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_icon_button.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#33FFFFFF">
    <item>
        <shape android:shape="oval">
            <solid android:color="#00000000" />
        </shape>
    </item>
</ripple>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_nav_item.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#26FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="#00000000" />
            <corners android:radius="16dp" />
        </shape>
    </item>
</ripple>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_photo_placeholder.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="@color/hp_surface_high" />
    <corners android:radius="6dp" />
</shape>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_pill_ghost.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#33FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/hp_surface_high" />
            <corners android:radius="22dp" />
            <stroke android:width="1dp" android:color="@color/hp_stroke" />
        </shape>
    </item>
</ripple>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_pill_primary.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/hp_accent" />
            <corners android:radius="22dp" />
        </shape>
    </item>
</ripple>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_pill_teal.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <solid android:color="@color/hp_teal" />
            <corners android:radius="22dp" />
        </shape>
    </item>
</ripple>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_play_circle.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="oval">
    <solid android:color="#CC0A0A0E" />
</shape>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_scrim_bottom.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient
        android:angle="90"
        android:startColor="#E6000000"
        android:centerColor="#80000000"
        android:endColor="#00000000"
        android:type="linear" />
</shape>
```

### `hotpic-browser-android/app/src/main/res/drawable/bg_scrim_top.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient
        android:angle="270"
        android:startColor="#E6000000"
        android:centerColor="#80000000"
        android:endColor="#00000000"
        android:type="linear" />
</shape>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_account.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4 -4,1.79 -4,4 1.79,4 4,4zM12,14c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.33,-4 -8,-4z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_back.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_bug.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M20,8h-2.81c-0.45,-0.78 -1.07,-1.45 -1.82,-1.96L17,4.41 15.59,3l-2.17,2.17C12.96,5.06 12.49,5 12,5s-0.96,0.06 -1.41,0.17L8.41,3 7,4.41l1.62,1.63C7.88,6.55 7.26,7.22 6.81,8H4v2h2.09c-0.05,0.33 -0.09,0.66 -0.09,1v1H4v2h2v1c0,0.34 0.04,0.67 0.09,1H4v2h2.81c1.04,1.79 2.97,3 5.19,3s4.15,-1.21 5.19,-3H20v-2h-2.09c0.05,-0.33 0.09,-0.66 0.09,-1v-1h2v-2h-2v-1c0,-0.34 -0.04,-0.67 -0.09,-1H20V8zM14,16h-4v-2h4v2zM14,12h-4v-2h4v2z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_close.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M19,6.41L17.59,5 12,10.59 6.41,5 5,6.41 10.59,12 5,17.59 6.41,19 12,13.41 17.59,19 19,17.59 13.41,12z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_download.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M19,9h-4V3H9v6H5l7,7 7,-7zM5,18v2h14v-2H5z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_folder.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M10,4l2,2h8c1.1,0 2,0.9 2,2v10c0,1.1 -0.9,2 -2,2H4c-1.1,0 -2,-0.9 -2,-2V6c0,-1.1 0.9,-2 2,-2h6zM4,9v9h16V9H4z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_forward.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,4l-1.41,1.41L16.17,11H4v2h12.17l-5.58,5.59L12,20l8,-8z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_gear.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94s-0.02,-0.64 -0.07,-0.94l2.03,-1.58c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 -1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.74,8.87C2.62,9.08 2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 -0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61L19.14,12.94zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6 3.6,1.62 3.6,3.6 -1.62,3.6 -3.6,3.6z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_globe.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM11,19.93c-3.95,-0.49 -7,-3.85 -7,-7.93 0,-0.62 0.08,-1.21 0.21,-1.79L9,15v1c0,1.1 0.9,2 2,2v1.93zM17.9,17.39c-0.26,-0.81 -1,-1.39 -1.9,-1.39h-1v-3c0,-0.55 -0.45,-1 -1,-1L8,12v-2h2c0.55,0 1,-0.45 1,-1L11,7h2c1.1,0 2,-0.9 2,-2v-0.41c2.93,1.19 5,4.06 5,7.41 0,2.08 -0.8,3.97 -2.1,5.39z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_home.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_info.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M11,7h2v2h-2zM11,11h2v6h-2zM12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM12,20c-4.41,0 -8,-3.59 -8,-8s3.59,-8 8,-8 8,3.59 8,8 -3.59,8 -8,8z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_launcher_foreground.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <group
        android:scaleX="2.0"
        android:scaleY="2.0"
        android:translateX="30"
        android:translateY="30">
        <path
            android:fillColor="#FFFF3B6B"
            android:pathData="M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0.81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19.58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8.55,11.54L12,21.35z" />
    </group>
    <group
        android:scaleX="1.1"
        android:scaleY="1.1"
        android:translateX="40.8"
        android:translateY="58">
        <path
            android:fillColor="#FFFFFFFF"
            android:pathData="M8,5v14l11,-7z" />
    </group>
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_lock.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M18,8h-1V6c0,-2.76 -2.24,-5 -5,-5S7,3.24 7,6v2H6c-1.1,0 -2,0.9 -2,2v10c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V10c0,-1.1 -0.9,-2 -2,-2zM12,17c-1.1,0 -2,-0.9 -2,-2s0.9,-2 2,-2 2,0.9 2,2 -0.9,2 -2,2zM15.1,8H8.9V6c0,-1.71 1.39,-3.1 3.1,-3.1s3.1,1.39 3.1,3.1v2z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_more.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M6,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM18,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_pause.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M7,5h3.5v14H7zM13.5,5H17v14h-3.5z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_pip.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M4,5h16c1.1,0 2,0.9 2,2v10c0,1.1 -0.9,2 -2,2H4c-1.1,0 -2,-0.9 -2,-2V7c0,-1.1 0.9,-2 2,-2zM4,7v10h16V7H4zM12,12h6v4h-6z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_play.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M8,5v14l11,-7z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_refresh.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M17.65,6.35C16.2,4.9 14.21,4 12,4c-4.42,0 -7.99,3.58 -7.99,8s3.57,8 7.99,8c3.73,0 6.84,-2.55 7.73,-6h-2.08c-0.82,2.33 -3.04,4 -5.65,4 -3.31,0 -6,-2.69 -6,-6s2.69,-6 6,-6c1.66,0 3.14,0.69 4.22,1.78L13,11h7V4l-2.35,2.35z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_search.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24"
    android:tint="#FFFFFF">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.49,19l-4.99,-5zM9.5,14C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_shield.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFFFFFFF"
        android:pathData="M12,1L3,5v6c0,5.55 3.84,10.74 9,12 5.16,-1.26 9,-6.45 9,-12V5l-9,-4z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_star.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FFB9BEC7"
        android:pathData="M22,9.24l-7.19,-0.62L12,2 9.19,8.63 2,9.24l5.46,4.73L5.82,21 12,17.27 18.18,21l-1.63,-7.03L22,9.24zM12,15.4l-3.76,2.27 1,-4.28 -3.32,-2.88 4.38,-0.38L12,6.1l1.71,4.04 4.38,0.38 -3.32,2.88 1,4.28L12,15.4z" />
</vector>
```

### `hotpic-browser-android/app/src/main/res/drawable/ic_star_on.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@color/hp_teal"
        android:pathData="M12,17.27L18.18,21l-1.64,-7.03L22,9.24l-7.19,-0.61L12,2 9.19,8.63 2,9.24l5.46,4.73L5.82,21z" />
</vector>
```

---

## 6. Values, animations and XML resources

### `hotpic-browser-android/app/src/main/res/anim/hp_fade_in.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<alpha xmlns:android="http://schemas.android.com/apk/res/android"
    android:duration="170"
    android:fromAlpha="0.0"
    android:interpolator="@android:interpolator/decelerate_quint"
    android:toAlpha="1.0" />
```

### `hotpic-browser-android/app/src/main/res/anim/hp_fade_out.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<alpha xmlns:android="http://schemas.android.com/apk/res/android"
    android:duration="150"
    android:fromAlpha="1.0"
    android:interpolator="@android:interpolator/accelerate_quint"
    android:toAlpha="0.0" />
```

### `hotpic-browser-android/app/src/main/res/anim/hp_pop_in.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:interpolator="@android:interpolator/decelerate_cubic">
    <scale
        android:duration="180"
        android:fromXScale="0.94"
        android:fromYScale="0.94"
        android:pivotX="50%"
        android:pivotY="50%"
        android:toXScale="1.0"
        android:toYScale="1.0" />
    <alpha
        android:duration="150"
        android:fromAlpha="0.0"
        android:toAlpha="1.0" />
</set>
```

### `hotpic-browser-android/app/src/main/res/anim/hp_slide_in.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:interpolator="@android:interpolator/decelerate_quint">
    <translate
        android:duration="210"
        android:fromXDelta="7%p"
        android:toXDelta="0" />
    <alpha
        android:duration="170"
        android:fromAlpha="0.6"
        android:toAlpha="1.0" />
</set>
```

### `hotpic-browser-android/app/src/main/res/anim/hp_slide_out.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:interpolator="@android:interpolator/accelerate_quint">
    <translate
        android:duration="180"
        android:fromXDelta="0"
        android:toXDelta="7%p" />
    <alpha
        android:duration="160"
        android:fromAlpha="1.0"
        android:toAlpha="0.7" />
</set>
```

### `hotpic-browser-android/app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/hp_icon_bg" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
```

### `hotpic-browser-android/app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/hp_icon_bg" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
```

### `hotpic-browser-android/app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="hp_bg">#0A0A0E</color>
    <color name="hp_surface">#121218</color>
    <color name="hp_surface_high">#1B1B23</color>
    <color name="hp_stroke">#2A2A35</color>
    <color name="hp_accent">#FF3B6B</color>
    <color name="hp_accent_soft">#3A1524</color>
    <color name="hp_teal">#22D3A6</color>
    <color name="hp_text">#F4F4F7</color>
    <color name="hp_text_dim">#9A9AA8</color>
    <color name="hp_text_faint">#6B6B78</color>
    <color name="hp_black">#000000</color>
    <color name="hp_white">#FFFFFF</color>
    <color name="hp_scrim">#B3000000</color>
    <color name="hp_transparent">#00000000</color>
    <color name="hp_icon_bg">#12060B</color>
    <color name="hp_chip">#1F1F29</color>
    <color name="hp_chip_selected">#FF3B6B</color>
</resources>
```

### `hotpic-browser-android/app/src/main/res/values/strings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">HotPic</string>
    <string name="home">Home</string>
    <string name="album">Album</string>
    <string name="download">Download</string>
    <string name="shield">Shield</string>
    <string name="address_hint">hotpic.cc</string>
    <string name="open_url">Open HotPic URL</string>
    <string name="loading">Loading HotPic</string>
    <string name="filter_on">Pop-ups and ads blocked</string>
    <string name="album_zip">Download album</string>
    <string name="full_album">Full album</string>
    <string name="photos_only">Photos only</string>
    <string name="videos_only">Videos only</string>
    <string name="all">All</string>
    <string name="photos">Photos</string>
    <string name="videos">Videos</string>
    <string name="empty_album">Nothing captured yet.\nScroll the album so the page loads its media, then tap Album again.</string>
    <string name="empty_filter">No files of this type in the album</string>
    <string name="cancel">Cancel</string>
    <string name="save">Save</string>
    <string name="play">Play</string>
    <string name="view">View</string>
    <string name="copy_link">Copy link</string>
    <string name="open_page">Open page</string>
    <string name="resolve_hd">Resolve full resolution</string>
    <string name="refresh">Refresh</string>
    <string name="close">Close</string>
    <string name="bookmark">Bookmark</string>
    <string name="bookmarks">Bookmarks</string>
    <string name="saved_notice">Saving with the system picker</string>
    <string name="starting_download">Starting download</string>
    <string name="downloads">Downloads</string>
    <string name="shield_title">Shield &amp; filters</string>
    <string name="about_title">About HotPic Browser</string>
    <string name="app_short">HotPic</string>
    <string name="more">More</string>
    <string name="back">Back</string>
    <string name="retry">Retry</string>
    <string name="loading_feed">Finding albums…</string>
    <string name="loading_album">Loading album…</string>
    <string name="picture_in_picture">Picture in picture</string>
    <string name="open_folder">Open Downloads folder</string>
    <string name="no_downloads">Downloads you start will show up here, one file at a time.</string>
    <string name="blocked_count">%1$d blocked</string>
    <string name="files_saved">Saved %1$d file(s) · %2$d failed</string>
    <string name="open_in_browser">Open in browser</string>
    <string name="copy_album_link">Copy album link</string>
    <string name="download_single">Save this file</string>
    <string name="reader_hint">Double-tap to zoom · swipe down to close</string>
    <string name="video_hint">Tap for controls · swipe sideways to seek</string>
    <string name="browser_title">Site</string>
    <string name="open_app">Open in app</string>
    <string name="count_items">%1$d files</string>
    <string name="resolving_files">%1$d / %2$d files</string>
    <string name="album_failed">Could not read this album yet. Tap here to see what the app received, or swipe away and back to retry.</string>
    <string name="album_probe">Album probe</string>
    <string name="album_details">Album details</string>
    <string name="crash_title">HotPic closed unexpectedly</string>
    <string name="crash_hint">This is the report from the last crash. Tap Copy and paste it into the chat so it can be fixed.</string>
    <string name="copy_report">Copy report</string>
    <string name="try_again">Try again</string>
    <string name="diagnostics">Diagnostics</string>
</resources>
```

### `hotpic-browser-android/app/src/main/res/values/styles.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>

    <style name="AppTheme" parent="android:style/Theme.Material.NoActionBar">
        <item name="android:fontFamily">sans-serif</item>
        <item name="android:colorAccent">@color/hp_accent</item>
        <item name="android:colorPrimary">@color/hp_accent</item>
        <item name="android:colorPrimaryDark">@color/hp_surface</item>
        <item name="android:windowBackground">@color/hp_bg</item>
        <item name="android:statusBarColor">@color/hp_surface</item>
        <item name="android:navigationBarColor">@color/hp_bg</item>
        <item name="android:windowLightStatusBar">false</item>
        <item name="android:windowActionModeOverlay">true</item>
        <item name="android:alertDialogTheme">@style/HotPicDialog</item>
        <item name="android:windowContentTransitions">true</item>
        <item name="android:windowAnimationStyle">@style/HotPicWindowAnimations</item>
    </style>

    <!-- One transition, everywhere: short fades with a small horizontal push. -->
    <style name="HotPicWindowAnimations">
        <item name="android:activityOpenEnterAnimation">@anim/hp_slide_in</item>
        <item name="android:activityOpenExitAnimation">@anim/hp_fade_out</item>
        <item name="android:activityCloseEnterAnimation">@anim/hp_fade_in</item>
        <item name="android:activityCloseExitAnimation">@anim/hp_slide_out</item>
        <item name="android:windowEnterAnimation">@anim/hp_pop_in</item>
        <item name="android:windowExitAnimation">@anim/hp_fade_out</item>
    </style>

    <style name="AppTheme.Immersive" parent="AppTheme">
        <item name="android:windowBackground">@color/hp_black</item>
        <item name="android:statusBarColor">@color/hp_black</item>
        <item name="android:navigationBarColor">@color/hp_black</item>
        <item name="android:windowFullscreen">false</item>
    </style>

    <style name="HotPicDialog" parent="android:style/Theme.Material.Dialog.Alert">
        <item name="android:colorAccent">@color/hp_accent</item>
        <item name="android:windowBackground">@drawable/bg_dialog</item>
        <item name="android:textColorPrimary">@color/hp_text</item>
        <item name="android:textColorSecondary">@color/hp_text_dim</item>
        <item name="android:windowTitleStyle">@style/HotPicDialogTitle</item>
    </style>

    <style name="HotPicDialogTitle" parent="android:style/TextAppearance.Material.DialogWindowTitle">
        <item name="android:textColor">@color/hp_text</item>
        <item name="android:textSize">17sp</item>
        <item name="android:fontFamily">sans-serif-medium</item>
    </style>

    <style name="IconButton">
        <item name="android:layout_width">44dp</item>
        <item name="android:layout_height">44dp</item>
        <item name="android:background">@drawable/bg_icon_button</item>
        <item name="android:scaleType">centerInside</item>
        <item name="android:padding">10dp</item>
        <item name="android:tint">@color/hp_text</item>
    </style>

    <style name="PillButton" parent="android:style/Widget.Material.Button">
        <item name="android:layout_width">wrap_content</item>
        <item name="android:layout_height">44dp</item>
        <item name="android:background">@drawable/bg_pill_primary</item>
        <item name="android:textColor">@color/hp_white</item>
        <item name="android:textAllCaps">false</item>
        <item name="android:textSize">13sp</item>
        <item name="android:fontFamily">sans-serif-medium</item>
        <item name="android:minHeight">44dp</item>
        <item name="android:minWidth">0dp</item>
        <item name="android:paddingLeft">12dp</item>
        <item name="android:paddingRight">12dp</item>
        <item name="android:paddingTop">0dp</item>
        <item name="android:paddingBottom">0dp</item>
        <item name="android:stateListAnimator">@null</item>
        <item name="android:insetLeft">0dp</item>
        <item name="android:insetRight">0dp</item>
        <item name="android:insetTop">0dp</item>
        <item name="android:insetBottom">0dp</item>
    </style>

    <style name="PillButton.Ghost">
        <item name="android:background">@drawable/bg_pill_ghost</item>
        <item name="android:textColor">@color/hp_text</item>
    </style>

    <style name="PillButton.Teal">
        <item name="android:background">@drawable/bg_pill_teal</item>
        <item name="android:textColor">@color/hp_black</item>
    </style>

    <style name="Chip">
        <item name="android:layout_width">wrap_content</item>
        <item name="android:layout_height">34dp</item>
        <item name="android:gravity">center</item>
        <item name="android:paddingLeft">14dp</item>
        <item name="android:paddingRight">14dp</item>
        <item name="android:textSize">12sp</item>
        <item name="android:fontFamily">sans-serif-medium</item>
        <item name="android:textColor">@color/hp_text</item>
        <item name="android:background">@drawable/bg_chip</item>
        <item name="android:clickable">true</item>
        <item name="android:focusable">true</item>
        <item name="android:includeFontPadding">false</item>
    </style>

    <style name="NavItem">
        <item name="android:layout_width">0dp</item>
        <item name="android:layout_height">52dp</item>
        <item name="android:layout_weight">1</item>
        <item name="android:gravity">center</item>
        <item name="android:orientation">vertical</item>
        <item name="android:clickable">true</item>
        <item name="android:focusable">true</item>
        <item name="android:background">@drawable/bg_nav_item</item>
        <item name="android:paddingTop">6dp</item>
    </style>

</resources>
```

### `hotpic-browser-android/app/src/main/res/xml/clip_paths.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<paths>
    <!-- Clips fetched in the reader so an external player can open them. -->
    <cache-path name="clips" path="clips/" />
    <!-- Downloaded update APK handed to the package installer. -->
    <cache-path name="updates" path="updates/" />
    <!-- Favourites exported as a file and handed to another app. -->
    <cache-path name="exports" path="exports/" />
</paths>
```

### `hotpic-browser-android/app/src/main/res/xml/network_security_config.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <!-- Everything is HTTPS-only, except the HotPic origins themselves in case a
         mirror still serves plain HTTP for a legacy asset. -->
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="true">hotpic.cc</domain>
        <domain includeSubdomains="true">hotpic3.cc</domain>
        <domain includeSubdomains="true">kiwi99.space</domain>
    </domain-config>
</network-security-config>
```

---

## 7. In-WebView scripts

### `hotpic-browser-android/app/src/main/assets/hotpic-guard.js`

```javascript
/*
 * HotPic Browser - document-start guard.
 *
 * Registered through WebViewCompat.addDocumentStartJavaScript, so it runs before
 * any page script. It removes the usual pop-up/ad surfaces by CSS (cheap, and it
 * also applies to nodes injected later) and stubs the dialog APIs that these
 * sites abuse. Real request blocking happens natively in AdBlocker.kt.
 */
(function () {
  'use strict';

  if (window.top !== window) return;            // frames are handled natively
  if (window.__hpGuardInstalled) return;
  window.__hpGuardInstalled = true;

  var noop = function () {};

  try {
    window.open = function () { return null; };
    window.alert = noop;
    window.print = noop;
    window.confirm = function () { return false; };
  } catch (error) { /* some pages freeze these; ignore */ }

  // Kill "are you sure you want to leave?" traps without breaking real navigation.
  try {
    window.onbeforeunload = null;
    window.addEventListener('beforeunload', function (event) {
      if (event && typeof event.stopImmediatePropagation === 'function') {
        event.stopImmediatePropagation();
      }
    }, true);
  } catch (error) { /* ignore */ }

  // Token-prefixed matches only (`[class^="ad-"], [class*=" ad-"]`), never a bare
  // substring: `[class*="ad-container"]` also matches "downlo**ad-container**", which
  // hid the site's own download panel - and a hidden panel is a page that looks broken.
  var HIDE = [
    '.adsbygoogle',
    'ins.adsbygoogle',
    '[data-ad-slot]',
    '[data-ad-client]',
    '[id^="google_ads"]',
    '[id*="div-gpt-ad"]',
    '[class^="advert"]', '[class*=" advert"]',
    '[id^="advert"]', '[id*=" advert"]',
    '[class^="ad-banner"]', '[class*=" ad-banner"]',
    '[class^="ad-container"]', '[class*=" ad-container"]',
    '[class^="ad-wrapper"]', '[class*=" ad-wrapper"]',
    '[class^="ad-slot"]', '[class*=" ad-slot"]',
    '[class^="ad-unit"]', '[class*=" ad-unit"]',
    '[class^="adsbygoogle"]',
    '[class^="popunder"]', '[class*=" popunder"]', '[id^="popunder"]',
    '[class^="pop-up-ad"]', '[class*=" pop-up-ad"]',
    '[class^="popup-ad"]', '[class*=" popup-ad"]',
    '[class^="sticky-ad"]', '[class*=" sticky-ad"]',
    '[class^="sponsor-box"]', '[class*=" sponsor-box"]',
    '[class^="push-notification"]', '[class*=" push-notification"]',
    '[id^="push-notification"]',
    '[class^="notification-prompt"]', '[class*=" notification-prompt"]',
    '[class^="anti-adblock"]', '[class*=" anti-adblock"]', '[id^="anti-adblock"]',
    'iframe[src*="doubleclick"]',
    'iframe[src*="googlesyndication"]',
    'iframe[src*="adsterra"]',
    'iframe[src*="popads"]',
    'iframe[src*="popcash"]',
    'iframe[src*="propellerads"]',
    'iframe[src*="exoclick"]',
    'iframe[src*="trafficjunky"]',
    'iframe[src*="onclickads"]',
    'iframe[src*="hilltopads"]',
    'iframe[src*="pushground"]',
    'iframe[src*="adnxs"]'
  ];

  var AD_FRAME = /(doubleclick|googlesyndication|googleadservices|adnxs|adsterra|popads|popcash|propellerads|propellerclick|onclickads|exoclick|exosrv|trafficjunky|hilltopads|pushground|clickadu|adcash|zedo|taboola|outbrain|mgid|revcontent)/i;

  function installStyle() {
    if (document.getElementById('hp-guard-style')) return;
    var target = document.head || document.documentElement;
    if (!target) return;
    var style = document.createElement('style');
    style.id = 'hp-guard-style';
    style.type = 'text/css';
    style.textContent = HIDE.map(function (selector) {
      return selector + '{display:none !important;visibility:hidden !important;}';
    }).join('') + 'html{overscroll-behavior-y:none;}';
    target.appendChild(style);
  }

  function scrubFrames() {
    var removed = 0;
    var nodes = document.querySelectorAll('iframe[src], frame[src]');
    for (var i = 0; i < nodes.length && removed < 120; i++) {
      var node = nodes[i];
      var src = node.getAttribute('src') || '';
      if (!AD_FRAME.test(src)) continue;
      if (node.parentNode) node.parentNode.removeChild(node);
      removed++;
    }
    return removed;
  }

  installStyle();
  scrubFrames();

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', function () {
      installStyle();
      scrubFrames();
    }, { once: true });
  }

  // Catch late-injected ad frames for the first ~20 seconds, then stop.
  var rounds = 0;
  var timer = window.setInterval(function () {
    rounds++;
    installStyle();
    scrubFrames();
    if (rounds >= 10 || !document.documentElement) {
      window.clearInterval(timer);
    }
  }, 2000);
})();
```

### `hotpic-browser-android/app/src/main/assets/hotpic-page.js`

```javascript
/*
 * HotPic Browser - page introspection.
 *
 * Runs inside the hidden engine WebView (top frame, HotPic hosts only) and turns a
 * page into JSON for the native UI:
 *   - albums: album cards for the home feed (url, title, cover, count)
 *   - nav:    the site's own section links (Albums / Recent / Random ...)
 *   - media:  pictures and videos of the current album
 *   - pages:  item links, used to resolve full resolution
 *
 * __hotpicPage()        -> JSON string
 * __hotpicScroll(n)     -> scrolls the page to trigger lazy loading / infinite scroll
 */
(function () {
  'use strict';

  if (window.top !== window) return;
  var SITE = /(^|\.)(hotpic\d*\.(cc|com|net)|kiwi99\.space)$/i;
  if (!SITE.test(location.hostname)) return;

  var IMG_EXT = /^(jpe?g|png|webp|gif|avif|bmp|heic)$/i;
  var VID_EXT = /^(mp4|webm|mov|m4v|mkv|ts)$/i;
  var STREAM_EXT = /^(m3u8|mpd)$/i;
  // Item routes: /i/<id> and /v/<id> on the live site, plus the longer aliases.
  var ITEM_PATH = /\/(?:i|x|v|image|photo|photos|picture|pictures|images|video|videos|watch|post|posts|p|pic|view)\/[A-Za-z0-9_-]{2,}/i;
  var ALBUM_PATH = /\/album\//i;
  var JUNK_PATH = /\/(?:static|assets|theme|themes|logo|logos|icon|icons|avatar|avatars|emoji|smilies|banner|banners|sponsor|ads?)\//i;
  var THUMB_HINT = /(?:thumb|thumbnail|small|tiny|preview|lowres)/i;
  var MAX_MEDIA = 1500;
  var MAX_ALBUMS = 150;

  function isSiteUrl(value) {
    try {
      var url = new URL(value, location.href);
      return (url.protocol === 'https:' || url.protocol === 'http:') && SITE.test(url.hostname);
    } catch (error) {
      return false;
    }
  }

  function normalize(raw) {
    if (typeof raw !== 'string') return null;
    var text = raw.trim();
    if (!text || text.length > 2048) return null;
    if (/^(data|blob|javascript|about):/i.test(text)) return null;
    var url;
    try {
      url = new URL(text, location.href);
    } catch (error) {
      return null;
    }
    if (url.protocol === 'http:') url.protocol = 'https:';
    if (url.protocol !== 'https:' || !SITE.test(url.hostname)) return null;
    return url;
  }

  function extensionOf(url) {
    var match = url.pathname.match(/\.([a-z0-9]{2,5})$/i);
    return match ? match[1].toLowerCase() : '';
  }

  function kindOf(url) {
    var ext = extensionOf(url);
    if (IMG_EXT.test(ext)) return 'image';
    if (VID_EXT.test(ext) || STREAM_EXT.test(ext)) return 'video';
    return null;
  }

  function looksJunk(url) {
    if (JUNK_PATH.test(url.pathname)) return true;
    return /\.(svg|ico)$/i.test(url.pathname);
  }

  function textOf(node) {
    if (!node) return '';
    var value = node.textContent || '';
    return value.replace(/\s+/g, ' ').trim();
  }

  function firstFromSrcset(value) {
    if (!value) return null;
    var parts = String(value).split(',');
    for (var i = 0; i < parts.length; i++) {
      var candidate = parts[i].trim().split(/\s+/)[0];
      if (candidate) return candidate;
    }
    return null;
  }

  // ------------------------------------------------------------ media store

  function makeStore() {
    return { found: {}, order: [], count: 0 };
  }

  function addMedia(store, raw, kind, extra) {
    var url = normalize(raw);
    if (!url || looksJunk(url)) return;
    var finalKind = kindOf(url) || kind;
    if (!finalKind) return;
    var options = extra || {};
    var page = null;
    if (options.page && isSiteUrl(options.page)) page = String(options.page);
    var poster = options.poster ? normalize(options.poster) : null;
    var key = finalKind + '|' + url.pathname.toLowerCase();
    var existing = store.found[key];
    if (!existing) {
      if (store.count >= MAX_MEDIA) return;
      store.count++;
      store.found[key] = {
        url: url.href,
        kind: finalKind,
        poster: poster ? poster.href : null,
        page: page,
        title: options.title || null
      };
      store.order.push(key);
      return;
    }
    if (!existing.poster && poster) existing.poster = poster.href;
    if (!existing.page && page) existing.page = page;
    if (!existing.title && options.title) existing.title = options.title;
  }

  function collapseVariants(items) {
    var groups = {};
    var order = [];
    for (var i = 0; i < items.length; i++) {
      var item = items[i];
      var pathname = '';
      try { pathname = new URL(item.url).pathname; } catch (error) { pathname = item.url; }
      var key = item.kind + '|' + stripVariant(pathname);
      if (!groups[key]) {
        groups[key] = item;
        order.push(key);
        continue;
      }
      var existing = groups[key];
      var winner = quality(item) > quality(existing) ? item : existing;
      var loser = winner === item ? existing : item;
      groups[key] = {
        url: winner.url,
        kind: winner.kind,
        poster: winner.poster || loser.poster || null,
        page: winner.page || loser.page || null,
        title: winner.title || loser.title || null
      };
    }
    var result = [];
    for (var o = 0; o < order.length; o++) {
      if (groups[order[o]]) result.push(groups[order[o]]);
    }
    return result;
  }

  function stripVariant(pathname) {
    var name = String(pathname || '').toLowerCase();
    name = name.replace(/[-_](\d{2,4})x(\d{2,4})(?=\.[a-z0-9]{2,5}$)/, '');
    name = name.replace(/[-_](?:thumb|thumbnail|small|tiny|preview|lowres)(?=[-_.])/g, '');
    return name;
  }

  function quality(item) {
    var score = 0;
    if (!THUMB_HINT.test(item.url)) score += 4;
    if (item.page) score += 2;
    if (item.poster) score += 1;
    return score;
  }

  function dropPosters(items) {
    var posters = {};
    for (var i = 0; i < items.length; i++) {
      if (items[i].kind === 'video' && items[i].poster) posters[items[i].poster] = true;
    }
    var result = [];
    for (var j = 0; j < items.length; j++) {
      var item = items[j];
      if (item.kind === 'image' && posters[item.url]) continue;
      result.push(item);
    }
    return result;
  }

  // --------------------------------------------------------------- collectors

  function collectJsonLd(store) {
    var scripts = document.querySelectorAll('script[type="application/ld+json"]');
    for (var i = 0; i < scripts.length; i++) {
      var text = scripts[i].textContent || '';
      if (!text || text.length > 1500000) continue;
      var data;
      try { data = JSON.parse(text); } catch (error) { continue; }
      walkJsonLd(data, false, store, 0);
    }
  }

  function walkJsonLd(node, inCollection, store, depth) {
    if (!node || typeof node !== 'object' || depth > 12) return;
    if (Object.prototype.toString.call(node) === '[object Array]') {
      for (var i = 0; i < node.length; i++) walkJsonLd(node[i], inCollection, store, depth + 1);
      return;
    }
    var types = Array.isArray(node['@type']) ? node['@type'] : [node['@type']];
    var lowered = [];
    for (var t = 0; t < types.length; t++) {
      if (types[t]) lowered.push(String(types[t]).toLowerCase());
    }
    var isCollection = inCollection ||
      lowered.indexOf('collection') >= 0 ||
      lowered.indexOf('itemlist') >= 0 ||
      lowered.indexOf('imagegallery') >= 0 ||
      lowered.indexOf('mediagallery') >= 0;
    var isVideo = lowered.indexOf('videoobject') >= 0;
    var isImage = lowered.indexOf('imageobject') >= 0;

    if (isVideo || isImage) {
      var rawUrl = node.contentUrl || node.contentURL || node.embedUrl || node.url;
      var poster = node.thumbnailUrl || node.thumbnail || node.image || null;
      if (poster && typeof poster === 'object') poster = poster.url || poster.contentUrl || null;
      addMedia(store, rawUrl, isVideo ? 'video' : 'image', {
        poster: typeof poster === 'string' ? poster : null,
        title: typeof node.name === 'string' ? node.name : (typeof node.caption === 'string' ? node.caption : null),
        page: typeof node.mainEntityOfPage === 'string' ? node.mainEntityOfPage : null
      });
    }

    for (var key in node) {
      if (!Object.prototype.hasOwnProperty.call(node, key)) continue;
      if (key === '@context' || key === '@type') continue;
      var child = node[key];
      if (!child || typeof child !== 'object') continue;
      var follow = key === 'hasPart' || key === 'itemListElement' || key === 'associatedMedia' ||
        key === 'image' || key === 'video' || key === '@graph' || isCollection;
      if (follow) walkJsonLd(child, isCollection, store, depth + 1);
    }
  }

  function collectDom(store) {
    var images = document.querySelectorAll('img');
    for (var i = 0; i < images.length; i++) {
      var img = images[i];
      if (img.width > 0 && img.height > 0 && img.width < 48 && img.height < 48) continue;
      var link = img.closest ? img.closest('a[href]') : null;
      var page = link ? link.getAttribute('href') : null;
      var title = img.getAttribute('alt') || null;
      var candidates = [
        img.getAttribute('data-original'),
        img.getAttribute('data-full'),
        img.getAttribute('data-large'),
        img.getAttribute('data-src'),
        img.getAttribute('data-lazy-src'),
        img.currentSrc,
        img.getAttribute('src'),
        firstFromSrcset(img.getAttribute('srcset'))
      ];
      for (var c = 0; c < candidates.length; c++) {
        if (!candidates[c]) continue;
        addMedia(store, candidates[c], 'image', { poster: null, title: title, page: page });
      }
    }

    var videos = document.querySelectorAll('video');
    for (var v = 0; v < videos.length; v++) {
      var video = videos[v];
      var poster = video.getAttribute('poster');
      var anchor = video.closest ? video.closest('a[href]') : null;
      var pageForVideo = anchor ? anchor.getAttribute('href') : null;
      var sources = video.querySelectorAll('source');
      for (var s = 0; s < sources.length; s++) {
        addMedia(store, sources[s].getAttribute('src'), 'video', { poster: poster, page: pageForVideo, title: null });
      }
      addMedia(store, video.getAttribute('data-src'), 'video', { poster: poster, page: pageForVideo, title: null });
      addMedia(store, video.getAttribute('src'), 'video', { poster: poster, page: pageForVideo, title: null });
    }

    var dataNodes = document.querySelectorAll('[data-video],[data-file],[data-media],[data-play]');
    for (var d = 0; d < dataNodes.length; d++) {
      var node = dataNodes[d];
      var attrs = ['data-video', 'data-file', 'data-media', 'data-play'];
      for (var a = 0; a < attrs.length; a++) {
        var value = node.getAttribute(attrs[a]);
        if (!value) continue;
        var normalized = normalize(value);
        if (!normalized) continue;
        var kind = kindOf(normalized);
        if (kind) addMedia(store, value, kind, { poster: node.getAttribute('data-poster'), page: null, title: null });
      }
    }

    var styled = document.querySelectorAll('[style*="background-image"]');
    for (var b = 0; b < styled.length && b < 400; b++) {
      var style = styled[b].getAttribute('style') || '';
      var match = style.match(/url\((['"]?)([^'")]+)\1\)/i);
      if (match) addMedia(store, match[2], 'image', { poster: null, title: null, page: null });
    }
  }

  function collectMeta(store) {
    var props = [
      'og:image', 'og:image:secure_url', 'og:video', 'og:video:url',
      'og:video:secure_url', 'twitter:image', 'twitter:player:stream'
    ];
    for (var i = 0; i < props.length; i++) {
      var meta = document.querySelector('meta[property="' + props[i] + '"], meta[name="' + props[i] + '"]');
      if (!meta) continue;
      var content = meta.getAttribute('content');
      if (!content) continue;
      var isVideo = (i >= 2 && i <= 4) || i === 6;
      addMedia(store, content, isVideo ? 'video' : 'image', { poster: null, title: null, page: null });
    }
    var preloads = document.querySelectorAll('link[rel="preload"][as="video"], link[rel="preload"][as="image"]');
    for (var p = 0; p < preloads.length; p++) {
      var href = preloads[p].getAttribute('href');
      var preloadKind = preloads[p].getAttribute('as') === 'video' ? 'video' : 'image';
      addMedia(store, href, preloadKind, { poster: null, title: null, page: null });
    }
  }

  function collectScripts(store) {
    var scripts = document.querySelectorAll('script:not([src])');
    var budget = 4000000;
    var absolute = /(?:https?:)?\/\/[a-z0-9.\-]+(?::\d+)?\/[^"'\\\s<>()]+?\.(?:jpe?g|png|webp|gif|avif|mp4|webm|m3u8)(?:\?[^"'\\\s<>()]*)?/gi;
    var relative = /["'](\/(?!\/)[^"']+?\.(?:jpe?g|png|webp|gif|avif|mp4|webm|m3u8))(?:["'])/gi;
    for (var i = 0; i < scripts.length && budget > 0; i++) {
      var text = scripts[i].textContent || '';
      budget -= text.length;
      if (text.length < 8) continue;
      if (text.indexOf('\\/') >= 0) text = text.split('\\/').join('/');
      var match;
      absolute.lastIndex = 0;
      while ((match = absolute.exec(text)) !== null) {
        addMedia(store, match[0], null, { poster: null, title: null, page: null });
        if (store.count >= MAX_MEDIA) break;
      }
      relative.lastIndex = 0;
      while ((match = relative.exec(text)) !== null) {
        addMedia(store, match[1], null, { poster: null, title: null, page: null });
        if (store.count >= MAX_MEDIA) break;
      }
    }
  }

  // ------------------------------------------------------------ album cards

  function coverOf(anchor) {
    var img = anchor.querySelector('img');
    if (!img) {
      var parent = anchor.parentElement;
      if (parent) img = parent.querySelector('img');
    }
    if (!img) return null;
    var raw = img.getAttribute('data-src') || img.getAttribute('data-original') ||
      img.currentSrc || img.getAttribute('src') || firstFromSrcset(img.getAttribute('srcset'));
    var url = raw ? normalize(raw) : null;
    return url ? url.href : null;
  }

  function cleanTitle(value) {
    return String(value || '')
      .replace(/\s+/g, ' ')
      .replace(/^[\s·•|\-–—]+|[\s·•|\-–—]+$/g, '')
      .trim();
  }

  function countFrom(text) {
    var match = String(text || '').match(/(\d+)\s*(?:photos?|pics?|pictures?|images?|files?|videos?|items?|media)/i);
    if (match) return parseInt(match[1], 10) || 0;
    return 0;
  }

  function collectAlbums() {
    var found = {};
    var order = [];
    var anchors = document.querySelectorAll('a[href]');
    for (var i = 0; i < anchors.length && order.length < MAX_ALBUMS; i++) {
      var anchor = anchors[i];
      var href = anchor.getAttribute('href');
      if (!href || href.indexOf('/album/') < 0) continue;
      var url = normalize(href);
      if (!url || !ALBUM_PATH.test(url.pathname)) continue;
      if (url.pathname === location.pathname) continue;

      var heading = anchor.querySelector('h1,h2,h3,h4,h5,[class*="title"],[class*="name"]');
      var title = cleanTitle(
        anchor.getAttribute('title') ||
        textOf(heading) ||
        (anchor.querySelector('img') ? anchor.querySelector('img').getAttribute('alt') : '') ||
        textOf(anchor)
      );
      if (!title) title = 'Album';

      var label = textOf(anchor);
      var count = countFrom(label) || countFrom(title);
      var cover = coverOf(anchor);
      var key = url.pathname.toLowerCase();
      if (!found[key]) {
        found[key] = { url: url.href, title: title, cover: cover, count: count };
        order.push(key);
      } else {
        if (!found[key].cover && cover) found[key].cover = cover;
        if (found[key].count === 0 && count > 0) found[key].count = count;
        if ((!found[key].title || found[key].title === 'Album') && title !== 'Album') found[key].title = title;
      }
    }
    var albums = [];
    for (var o = 0; o < order.length; o++) albums.push(found[order[o]]);
    return albums;
  }

  function collectNav() {
    var wanted = /^(home|albums?|all|recent|latest|new|popular|trending|random|search|explore|gallery)$/i;
    var out = {};
    var anchors = document.querySelectorAll('a[href]');
    for (var i = 0; i < anchors.length; i++) {
      var label = cleanTitle(textOf(anchors[i]));
      if (!label || label.length > 24 || !wanted.test(label)) continue;
      var url = normalize(anchors[i].getAttribute('href'));
      if (!url) continue;
      var key = label.toLowerCase();
      if (!out[key]) out[key] = { label: label, url: url.href };
    }
    return out;
  }

  function pageTitle() {
    var heading = document.querySelector('.hp-album-head__title h1, main.hp-album-main h1, main h1, h1');
    var fromHeading = textOf(heading);
    if (fromHeading) return fromHeading;
    return cleanTitle(document.title || 'HotPic');
  }

  /**
   * Album grids link to item pages and only show a thumbnail. That link list is the
   * album's real table of contents, so the app reads each item page for the file.
   */
  function collectAlbumItems() {
    if (!ALBUM_PATH.test(location.pathname)) return [];
    var gallery = document.querySelector('main.hp-album-main .hp-album-grid') ||
      document.querySelector('.hp-album-main .hp-album-grid') ||
      document.querySelector('#album-grid, .album-grid, #album-images, .album-gallery');
    if (!gallery) return [];
    var out = [];
    var seen = {};
    var anchors = gallery.querySelectorAll('a[href]');
    for (var i = 0; i < anchors.length && out.length < 1500; i++) {
      var anchor = anchors[i];
      var url = normalize(anchor.getAttribute('href'));
      if (!url || !ITEM_PATH.test(url.pathname)) continue;
      if (seen[url.pathname]) continue;
      seen[url.pathname] = true;
      var img = anchor.querySelector('img');
      var thumb = null;
      if (img) {
        var nodes = [
          img.getAttribute('data-src'),
          img.getAttribute('data-original'),
          img.getAttribute('data-lazy-src'),
          img.currentSrc,
          img.getAttribute('src'),
          firstFromSrcset(img.getAttribute('srcset'))
        ];
        for (var c = 0; c < nodes.length; c++) {
          if (!nodes[c]) continue;
          var candidate = normalize(nodes[c]);
          if (candidate) { thumb = candidate.href; break; }
        }
      }
      out.push({
        page: url.href,
        thumb: thumb,
        kind: /^\/(v|video)\//i.test(url.pathname) ? 'video' : 'image',
        title: img ? (img.getAttribute('alt') || null) : null
      });
    }
    return out;
  }

  /**
   * Item links anywhere on the page.
   *
   * Album grids are handled by collectAlbumItems(), but a search result, a tag page or
   * a "related" strip lists item pages outside any grid. Those are still results, and
   * without this they were invisible to the app.
   */
  function collectAnyItems() {
    var out = [];
    var seen = {};
    var anchors = document.querySelectorAll('a[href]');
    for (var i = 0; i < anchors.length && out.length < 600; i++) {
      var anchor = anchors[i];
      var url = normalize(anchor.getAttribute('href'));
      if (!url) continue;
      if (!ITEM_PATH.test(url.pathname)) continue;
      if (seen[url.pathname]) continue;
      seen[url.pathname] = true;
      var img = anchor.querySelector('img');
      var thumb = null;
      if (img) {
        var nodes = [
          img.getAttribute('data-src'),
          img.getAttribute('data-original'),
          img.getAttribute('data-lazy-src'),
          img.currentSrc,
          img.getAttribute('src'),
          firstFromSrcset(img.getAttribute('srcset'))
        ];
        for (var c = 0; c < nodes.length; c++) {
          if (!nodes[c]) continue;
          var candidate = normalize(nodes[c]);
          if (candidate) { thumb = candidate.href; break; }
        }
      }
      out.push({
        page: url.href,
        thumb: thumb,
        kind: /^\/(v|video|watch)\//i.test(url.pathname) ? 'video' : 'image',
        title: cleanTitle(
          anchor.getAttribute('title') ||
          (img ? img.getAttribute('alt') : '') ||
          textOf(anchor)
        ) || null
      });
    }
    return out;
  }

  /** Tag / category links: the site's own filters, whatever route it uses. */
  function collectTags() {
    var out = [];
    var seen = {};
    var anchors = document.querySelectorAll('a[href]');
    for (var i = 0; i < anchors.length && out.length < 120; i++) {
      var anchor = anchors[i];
      var url = normalize(anchor.getAttribute('href'));
      if (!url) continue;
      var path = url.pathname.toLowerCase();
      var isTag = /^\/t\/[a-z0-9_-]+\/?$/.test(path) ||
        /^\/tags?\/[a-z0-9_-]+\/?$/.test(path) ||
        /\/tag\//.test(path);
      if (!isTag) continue;
      if (seen[path]) continue;
      seen[path] = true;
      var label = cleanTitle(anchor.getAttribute('title') || textOf(anchor));
      if (!label) label = path.split('/').filter(Boolean).pop();
      out.push({ label: label, url: url.href });
    }
    return out;
  }

  function collectMedia() {
    var store = makeStore();
    try { collectJsonLd(store); } catch (error) { }
    try { collectDom(store); } catch (error) { }
    try { collectMeta(store); } catch (error) { }
    try { collectScripts(store); } catch (error) { }
    var media = [];
    for (var o = 0; o < store.order.length; o++) {
      var value = store.found[store.order[o]];
      if (value) media.push(value);
    }
    return dropPosters(collapseVariants(media));
  }

  var cache = null;
  var cachedAt = 0;

  window.__hotpicPage = function () {
    var now = Date.now();
    if (cache && now - cachedAt < 1200) return JSON.stringify(cache);
    var media = [];
    var items = [];
    var albums = [];
    var nav = {};
    try { media = collectMedia(); } catch (error) { }
    try { items = collectAlbumItems(); } catch (error) { }
    if (!items.length) {
      // Not an album page: a search or tag page lists items directly.
      try { items = collectAnyItems(); } catch (error) { }
    }
    try { albums = collectAlbums(); } catch (error) { }
    try { nav = collectNav(); } catch (error) { }
    var tags = [];
    try { tags = collectTags(); } catch (error) { }

    // A list page shows album cards whose covers look like media; an album page
    // shows many media files that are not covers of other albums.
    var coverSet = {};
    for (var a = 0; a < albums.length; a++) {
      if (albums[a].cover) coverSet[albums[a].cover] = true;
    }
    var nonCoverMedia = 0;
    for (var m = 0; m < media.length; m++) {
      if (!coverSet[media[m].url]) nonCoverMedia++;
    }

    var type = 'other';
    if (ALBUM_PATH.test(location.pathname)) {
      type = 'album';
    } else if (albums.length >= 2 && nonCoverMedia <= albums.length) {
      type = 'list';
    } else if (media.length > 0) {
      type = 'album';
    } else if (albums.length > 0) {
      type = 'list';
    }

    var pages = [];
    if (type === 'album') {
      var seen = {};
      for (var i = 0; i < media.length && pages.length < 400; i++) {
        var page = media[i].page;
        if (!page) continue;
        var url = normalize(page);
        if (!url || url.pathname === location.pathname) continue;
        if (!ITEM_PATH.test(url.pathname) && !/\d/.test(url.pathname)) continue;
        if (seen[url.pathname]) continue;
        seen[url.pathname] = true;
        pages.push(url.href);
      }
    }

    cache = {
      pageType: type,
      url: location.href,
      title: pageTitle(),
      albums: albums,
      nav: nav,
      tags: tags,
      media: media,
      items: items,
      pages: pages,
      albumUrl: location.href
    };
    cachedAt = now;
    return JSON.stringify(cache);
  };

  /** Drops the short-lived extraction cache (used after a search is submitted). */
  window.__hotpicReset = function () {
    cache = null;
    cachedAt = 0;
    return true;
  };

  window.__hotpicCount = function () {
    try {
      var data = JSON.parse(window.__hotpicPage());
      return String(data.media.length);
    } catch (error) {
      return '0';
    }
  };

  window.__hotpicScroll = function (toEnd) {
    var target = toEnd === false ? 0 : 1;
    var best = null;
    var candidates = [document.scrollingElement, document.documentElement, document.body];
    var divs = document.querySelectorAll('div,main,section');
    for (var i = 0; i < divs.length && i < 600; i++) {
      candidates.push(divs[i]);
    }
    for (var c = 0; c < candidates.length; c++) {
      var node = candidates[c];
      if (!node || typeof node.scrollHeight !== 'number') continue;
      if (node.scrollHeight <= node.clientHeight + 4) continue;
      if (!best || node.scrollHeight > best.scrollHeight) best = node;
    }
    var height = 0;
    if (best) {
      best.scrollTop = target ? best.scrollHeight : 0;
      height = best.scrollHeight;
    }
    try { window.scrollTo(0, target ? document.body.scrollHeight : 0); } catch (error) { }
    return height;
  };

  window.__hotpicReady = true;
})();
```

### `hotpic-browser-android/app/src/main/assets/hotpic-search.js`

```javascript
/*
 * HotPic Browser - the site's own search box.
 *
 * The one rule this file exists to keep: a query may only ever be typed into a field
 * that is really a search box. "The first visible text input on the page" was the old
 * rule, and on the upload form that input is called "Album title" - so a search filled
 * in an album title and submitted the upload form.
 *
 * So an input is scored, and the best one is only used when the score says search:
 *
 *   input[type=search]                       50
 *   form action mentions search/find/query   40
 *   name/id/placeholder says q, query, ...   30
 *   inside [role=search], header or nav      20
 *   inside .search / [class*=search]         15
 *
 * Anything below SEARCH_MIN is refused, and so is every field inside an upload, create,
 * edit, settings, account, profile or login page, inside a form that carries a file
 * input, a textarea or a multipart body, or whose own label says title, description,
 * caption, comment, email, password or username. When nothing qualifies nothing is
 * typed anywhere and the answer is "none" (or "skip" on a form page).
 *
 * window.__hotpicSearch(query) returns:
 *   'submit'   - the box's form was submitted
 *   'navigate' - Enter/button pressed instead (a box without a form)
 *   'none'     - no search box on this page (nothing was touched)
 *   'skip'     - this page is a form, not a list (nothing was touched)
 *   'error'    - the script itself failed
 */
(function () {
  'use strict';

  var SEARCH_MIN = 25;

  /** How many plausible fields get the expensive visibility and form checks. */
  var MAX_CHECKS = 6;

  var FORM_PAGES = [
    'upload', 'create', 'edit', 'settings', 'account', 'profile',
    'login', 'register', 'signup', 'submit', 'new'
  ];

  var CONTENT_WORDS = /(title|description|caption|comment|email|password|passwd|username|login|album-name|album_title)/i;
  var SEARCH_WORDS = /(search|find|query|keyword|buscar|recherche|szukaj)/i;
  var SEARCH_NAMES = /^(q|s|query|keyword|keywords|k|term|search|searchterm|search_term|search-query|search_query|words|text)$/i;

  window.__hotpicSearchLast = null;

  function onFormPage() {
    var path = (location.pathname || '').toLowerCase();
    for (var i = 0; i < FORM_PAGES.length; i++) {
      var word = FORM_PAGES[i];
      if (path.indexOf('/' + word) >= 0 || path.indexOf(word + '/') === 0) return true;
    }
    return false;
  }

  function hiddenStyle(node) {
    if (!node) return false;
    if (node.hidden) return true;
    if ((node.getAttribute && node.getAttribute('aria-hidden')) === 'true') return true;
    var style = null;
    try {
      style = window.getComputedStyle ? window.getComputedStyle(node) : null;
    } catch (error) {
      style = null;
    }
    if (!style) return false;
    if (style.display === 'none') return true;
    if (style.visibility === 'hidden' || style.visibility === 'collapse') return true;
    if (style.opacity === '0') return true;
    return false;
  }

  /**
   * Whether a person could tap this field.
   *
   * Deliberately no layout metrics: a WebView reports offsetWidth/offsetHeight as 0
   * until the page has been laid out, and a `position: fixed` element has no offsetParent
   * at all - so the old "is it laid out yet" test called real header search boxes
   * invisible. What is left is the CSS that actually decides it, checked on the field and
   * on every ancestor (a field inside a collapsed panel is not usable).
   */
  function visible(el) {
    if (!el) return false;
    for (var node = el; node && node.nodeType === 1; node = node.parentElement) {
      if (hiddenStyle(node)) return false;
    }
    return true;
  }

  function usable(el) {
    if (!el) return false;
    var type = (el.type || 'text').toLowerCase();
    if (type !== 'text' && type !== 'search' && type !== '') return false;
    if (el.disabled || el.readOnly) return false;
    if (!visible(el)) return false;
    var form = el.form || el.closest('form');
    if (form) {
      var action = (form.getAttribute('action') || '').toLowerCase();
      for (var i = 0; i < FORM_PAGES.length; i++) {
        if (action.indexOf(FORM_PAGES[i]) >= 0) return false;
      }
      if (form.querySelector('input[type=file]')) return false;
      if (form.querySelector('textarea')) return false;
      var enctype = (form.getAttribute('enctype') || '').toLowerCase();
      if (enctype.indexOf('multipart') >= 0) return false;
    }
    var own = [
      el.name, el.id, el.className, el.getAttribute('placeholder'),
      el.getAttribute('aria-label'), el.getAttribute('title'), el.getAttribute('autocomplete')
    ].join(' ');
    if (CONTENT_WORDS.test(own) && !SEARCH_WORDS.test(own)) return false;
    return true;
  }

  /** The attributes that say what a field is, in one lowercase string. */
  function hintsOf(el) {
    return [
      el.name, el.id, el.className, el.getAttribute('placeholder'),
      el.getAttribute('aria-label'), el.getAttribute('title'), el.getAttribute('autocomplete')
    ].join(' ').toLowerCase();
  }

  /**
   * The cheap half of the score: attributes only.
   *
   * Nothing here touches layout or the selector engine, because this runs for *every*
   * input on the page - a busy page has hundreds. Measured at 344 ms for 500 inputs when
   * the expensive checks were done first (a `getComputedStyle` walk per input per
   * ancestor, plus two `closest()` calls with attribute selectors); at 2-5 ms this way.
   * Anything scoring 0 is not worth a second look.
   */
  function quickScore(el) {
    var type = (el.type || 'text').toLowerCase();
    if (type !== 'text' && type !== 'search' && type !== '') return 0;
    if (el.disabled || el.readOnly) return 0;
    var points = 0;
    if (type === 'search') points += 50;
    if (SEARCH_NAMES.test((el.name || '').trim())) points += 30;
    if (SEARCH_WORDS.test(hintsOf(el))) points += 30;
    var form = el.form;
    if (form) {
      var action = (form.getAttribute('action') || '').toLowerCase();
      if (SEARCH_WORDS.test(action) || action.indexOf('/search') >= 0) points += 40;
      if ((form.getAttribute('role') || '').toLowerCase() === 'search') points += 30;
    }
    return points;
  }

  /** The expensive half: is it near the search box, the header or the navigation? */
  function containerBonus(el) {
    var points = 0;
    if (el.closest('[role=search], [role=searchbox], header, nav')) points += 20;
    if (el.closest('.search, [class*=search], [id*=search], [class*=Search], [id*=Search]')) points += 15;
    return points;
  }

  function describe(el) {
    if (!el) return null;
    var form = el.form || el.closest('form');
    return {
      name: el.name || '',
      id: el.id || '',
      type: (el.type || 'text'),
      placeholder: el.getAttribute('placeholder') || '',
      action: form ? (form.getAttribute('action') || '') : ''
    };
  }

  function submit(el, query) {
    try { el.focus(); } catch (error) { /* not focusable, fine */ }
    el.value = query;
    try { el.dispatchEvent(new Event('input', { bubbles: true })); } catch (error) { /* older engines */ }
    try { el.dispatchEvent(new Event('change', { bubbles: true })); } catch (error) { /* older engines */ }
    var form = el.form || el.closest('form');
    if (form) {
      try {
        if (form.requestSubmit) {
          form.requestSubmit();
          return 'submit';
        }
      } catch (error) { /* fall through to submit() */ }
      try {
        form.submit();
        return 'submit';
      } catch (error) { /* fall through to the key events */ }
    }
    var keys = ['keydown', 'keypress', 'keyup'];
    for (var i = 0; i < keys.length; i++) {
      try {
        el.dispatchEvent(new KeyboardEvent(keys[i], {
          key: 'Enter', code: 'Enter', keyCode: 13, which: 13, bubbles: true
        }));
      } catch (error) { /* ignore */ }
    }
    var scope = el.closest('[role=search], form, header, nav, .search, [class*=search]') || document.body;
    var button = scope.querySelector(
      'button[type=submit], button.search, [class*=search] button, input[type=submit], button'
    );
    if (button) {
      try {
        button.click();
        return 'navigate';
      } catch (error) { /* ignore */ }
    }
    // The query is in the box and Enter was pressed: that is the box's own answer.
    return 'navigate';
  }

  window.__hotpicSearch = function (query) {
    try {
      var q = (query === null || query === undefined) ? '' : String(query);
      if (q.trim() === '') return 'none';
      if (onFormPage()) return 'skip';
      var inputs = document.querySelectorAll('input');
      var shortlist = [];
      for (var i = 0; i < inputs.length; i++) {
        var points = quickScore(inputs[i]);
        if (points > 0) shortlist.push({ el: inputs[i], points: points });
      }
      shortlist.sort(function (a, b) { return b.points - a.points; });
      var best = null;
      var bestScore = 0;
      var examined = 0;
      for (var k = 0; k < shortlist.length && examined < MAX_CHECKS; k++) {
        var el = shortlist[k].el;
        if (!usable(el)) continue;
        examined++;
        var total = shortlist[k].points + containerBonus(el);
        if (total > bestScore) {
          bestScore = total;
          best = el;
        }
      }
      if (!best || bestScore < SEARCH_MIN) return 'none';
      window.__hotpicSearchLast = describe(best);
      return submit(best, q);
    } catch (error) {
      return 'error';
    }
  };
})();
```

---

## 8. Repository tools

### `tools/audit-main-thread.py`

```python
#!/usr/bin/env python3
"""
Static audit for the two things a phone feels but a unit test cannot: work on the main
thread, and unbounded per-frame work.

It is deliberately conservative. "Hard" rules are the ones that are always a bug and are
currently at zero across the whole app, so CI can fail on them. Everything else is printed
as a finding with the line that caused it, and does not fail the build - a static check
that cries wolf gets switched off, and a check that is switched off catches nothing.

Usage:
    python3 tools/audit-main-thread.py            # report + fail on hard rules
    python3 tools/audit-main-thread.py --all      # include every finding
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "hotpic-browser-android/app/src/main/java/cc/hotpic/browser"

# Calls that reach the network or the file system.
BLOCKING = [
    "Http.get(", "Http.client", "Http.imageClient", "Http.downloadClient",
    "FeedFetcher.fetch(", "AlbumFetcher.fetch(", "ItemResolver.resolve(",
    "MediaTypes.probe(", "HostResolver.systemOnly(", "HostResolver.diagnose(",
    "Dns.SYSTEM", "InetAddress.getByName(", "URL(", "Thread.sleep(",
    ".readText()", ".writeText(", ".readBytes()", ".byteStream()",
    "BitmapFactory.decodeFile(", "MediaMetadataRetriever(",
    "getExternalFilesDir", "Environment.getExternalStorage",
]

# Functions that run on the main thread by definition.
MAIN_THREAD_FUNCS = re.compile(
    r"\b(?:override\s+)?fun\s+"
    r"(onCreate|onCreateView|onStart|onResume|onRestart|onNewIntent|onBind|onBindViewHolder|"
    r"getView|onDraw|onMeasure|onLayout|onScroll|onScrolled|onClick|onLongClick|"
    r"onPageSelected|onScrollStateChanged|onItemClick|onPrepareOptionsMenu|"
    r"onOptionsItemSelected|onActivityResult|onRequestPermissionsResult|"
    r"onSaveInstanceState|onKeyDown|onTouchEvent|onBackPressed)\s*\("
)

# Markers that the work was moved off the main thread inside this function.
OFFLOAD = re.compile(r"(Thread\s*\{|\.execute\s*\{|resolver\.execute|\.post\s*\{|postDelayed\s*\{|"
                     r"runOnUiThread|Thread\s*\(\s*\)|Executors\.)")

# Thread.sleep is not always wrong - a backoff on a worker thread is fine - so it is judged
# by *where* it is (see BLOCKING below, which reports it only inside main-thread functions).
HARD_RULES = [
    (re.compile(r"\brunBlocking\s*[\({]"), "runBlocking blocks the calling thread"),
]

SOFT_RULES = [
    (re.compile(r"notifyDataSetChanged\(\)"), "notifyDataSetChanged rebinds every row"),
    (re.compile(r"BitmapFactory\.decode(ByteArray|File|Stream)\("), "check for inSampleSize"),
    (re.compile(r"SimpleDateFormat\("), "SimpleDateFormat allocation - cache it or use a ThreadLocal"),
]


def functions(text: str):
    """Yields (name, start_line, body) for every `fun` with a brace body."""
    for match in re.finditer(r"\bfun\s+([A-Za-z_][A-Za-z0-9_]*)\s*\(", text):
        index = match.end() - 1
        depth = 0
        start = None
        while index < len(text):
            char = text[index]
            if char == "(":
                depth += 1
            elif char == ")":
                depth -= 1
                if depth == 0:
                    start = index
                    break
            index += 1
        if start is None:
            continue
        body_start = text.find("{", start)
        if body_start < 0:
            continue
        # A signature with `=` and no brace is an expression body.
        between = text[start:body_start]
        if "=" in between and "->" not in between:
            continue
        depth = 0
        index = body_start
        while index < len(text):
            if text[index] == "{":
                depth += 1
            elif text[index] == "}":
                depth -= 1
                if depth == 0:
                    break
            index += 1
        line = text.count("\n", 0, match.start()) + 1
        yield match.group(1), line, text[body_start:index]


def strip_comments(text: str) -> str:
    text = re.sub(r"/\*.*?\*/", lambda m: "\n" * m.group(0).count("\n"), text, flags=re.S)
    text = re.sub(r"//[^\n]*", "", text)
    return text


def main() -> int:
    verbose = "--all" in sys.argv
    hard: list[str] = []
    soft: list[str] = []
    files = sorted(SRC.glob("*.kt"))
    if not files:
        print(f"no sources under {SRC}")
        return 1

    for path in files:
        raw = path.read_text(encoding="utf-8")
        text = strip_comments(raw)
        name = path.name

        for pattern, message in HARD_RULES:
            for match in pattern.finditer(text):
                line = text.count("\n", 0, match.start()) + 1
                hard.append(f"{name}:{line}  {message}")

        for pattern, message in SOFT_RULES:
            for match in pattern.finditer(text):
                line = text.count("\n", 0, match.start()) + 1
                soft.append(f"{name}:{line}  {message}")

        for func, line, body in functions(text):
            if not MAIN_THREAD_FUNCS.search(f"fun {func}("):
                continue
            if OFFLOAD.search(body):
                # Work happens on another thread somewhere in here; check the blocking
                # calls only when they appear *before* the offload marker.
                first = OFFLOAD.search(body).start()
                body = body[:first]
            for call in BLOCKING:
                if call in body:
                    where = line + body[: body.index(call)].count("\n")
                    soft.append(f"{name}:{where}  {call} inside main-thread fun {func}()")

    def show(items, title):
        if not items:
            return
        print(f"\n{title} ({len(items)}):")
        for item in items:
            print("  " + item)

    print(f"audited {len(files)} Kotlin sources")
    show(hard, "HARD - always a bug")
    if verbose:
        show(soft, "findings")
    else:
        print(f"\nfindings: {len(soft)} (run with --all to list them)")

    if hard:
        print("\nFAILED: hard rules above must be fixed")
        return 1
    print("\nno hard violations")
    return 0


if __name__ == "__main__":
    sys.exit(main())
```

### `tools/check-layouts.py`

```python
#!/usr/bin/env python3
"""Fail the build when a layout view has no usable layout_width/layout_height.

LayoutParams are read from the tag's attributes (and from the view's style when
one is set). HotPic 1.1.0-1.1.3 shipped a Button whose size lived only in a
style that forgot those attributes, and the app died on every launch with
android.view.InflateException: "You must supply a layout_width attribute".

Usage: python3 tools/check-layouts.py
"""

import glob
import os
import re
import sys
import xml.etree.ElementTree as ET

ANDROID = "{http://schemas.android.com/apk/res/android}"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "hotpic-browser-android", "app", "src", "main", "res")


def style_sizes():
    sizes = {}
    for path in glob.glob(os.path.join(RES, "values", "*.xml")):
        text = open(path, encoding="utf-8").read()
        for name, body in re.findall(r'<style name="([\w.]+)"[^>]*>(.*?)</style>', text, re.S):
            sizes[name] = (
                "android:layout_width" in body,
                "android:layout_height" in body,
            )
    return sizes


def main():
    if not os.path.isdir(RES):
        print(f"no res directory at {RES}", file=sys.stderr)
        return 2
    styles = style_sizes()
    problems = []
    for path in sorted(glob.glob(os.path.join(RES, "layout", "*.xml"))):
        tree = ET.parse(path)
        for element in tree.getroot().iter():
            tag = element.tag.split("}")[-1]
            if tag in ("item", "requestFocus", "include", "merge"):
                continue
            has_width = ANDROID + "layout_width" in element.attrib
            has_height = ANDROID + "layout_height" in element.attrib
            style = (element.get("style") or "").replace("@style/", "")
            style_width, style_height = styles.get(style, (False, False))
            if not ((has_width or style_width) and (has_height or style_height)):
                problems.append(
                    (
                        os.path.basename(path),
                        tag,
                        element.get(ANDROID + "id") or "(no id)",
                        style or "(no style)",
                        has_width,
                        has_height,
                    )
                )
    if problems:
        print("Views without a usable layout_width/layout_height:", file=sys.stderr)
        for name, tag, ident, style, width, height in problems:
            print(
                f"  {name}: <{tag} {ident}> style={style} "
                f"width={'ok' if width else 'missing'} height={'ok' if height else 'missing'}",
                file=sys.stderr,
            )
        return 1
    print(f"layout check passed ({len(glob.glob(os.path.join(RES, 'layout', '*.xml')))} layouts)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
```

### `tools/check-resources.py`

```python
#!/usr/bin/env python3
"""
Checks that every screen, menu action and resource the code asks for actually exists.

A missing `R.id`, a `startActivity()` for a class that is not in the manifest, or a
drawable that was renamed is not a subtle bug: it is a crash, or a button that does
nothing, on the screen that uses it. Neither the compiler nor the layout checker catches
the manifest case, and a renamed drawable only fails on the screen that shows it - which
is exactly the sort of thing that ships.

Checks:
  * every `android:name=".Something"` in the manifest has a matching Kotlin class, and
    every Activity/Service class with `setContentView`/`onStartCommand` is declared;
  * every `R.layout.x`, `R.id.x`, `R.drawable.x`, `R.string.x`, `R.color.x`, `R.style.x`,
    `R.array.x`, `R.menu.x`, `R.xml.x` in the sources resolves to a file or a value;
  * every `Intent(this, SomeActivity::class.java)` names a declared component.

Usage: python3 tools/check-resources.py
"""
from __future__ import annotations

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
APP = ROOT / "hotpic-browser-android/app/src/main"
SRC = APP / "java/cc/hotpic/browser"
RES = APP / "res"
MANIFEST = APP / "AndroidManifest.xml"
PACKAGE = "cc.hotpic.browser"

ANDROID_NS = "{http://schemas.android.com/apk/res/android}"


def declared_names() -> dict[str, set[str]]:
    """Names declared in res/values/*.xml, keyed by resource type."""
    names: dict[str, set[str]] = {}
    for path in sorted((RES / "values").glob("*.xml")):
        try:
            tree = ET.parse(path)
        except ET.ParseError as error:
            print(f"FAIL  {path.name}: {error}")
            continue
        for node in tree.getroot():
            tag = node.tag
            if tag == "item":
                kind = node.attrib.get("type")
                name = node.attrib.get("name")
            else:
                kind, name = tag, node.attrib.get("name")
            if not kind or not name:
                continue
            names.setdefault(kind, set()).add(name)
    return names


def file_resources() -> dict[str, set[str]]:
    """Names that exist as files, keyed by resource type (layout, drawable, xml, ...)."""
    out: dict[str, set[str]] = {}
    for directory in sorted(RES.iterdir()):
        if not directory.is_dir() or not directory.name.startswith(("layout", "drawable", "xml", "menu", "anim", "mipmap", "raw")):
            continue
        kind = directory.name.split("-")[0]
        for file in directory.iterdir():
            if file.is_file():
                out.setdefault(kind, set()).add(file.stem)
    return out


def main() -> int:
    problems: list[str] = []

    sources = {path.stem: path for path in SRC.glob("*.kt")}

    # ---------------------------------------------------------------- manifest
    tree = ET.parse(MANIFEST)
    declared_components: list[str] = []
    for node in tree.iter():
        if node.tag not in {"activity", "service", "receiver", "provider", "application"}:
            continue
        name = node.attrib.get(ANDROID_NS + "name")
        if not name or name.startswith("android.") or name.startswith("androidx."):
            continue
        simple = name.lstrip(".").split(".")[-1]
        if simple not in sources:
            problems.append(f"AndroidManifest.xml: {name} has no Kotlin class")
        else:
            declared_components.append(simple)

    # every screen type must be declared, or startActivity throws
    for name, path in sources.items():
        text = path.read_text(encoding="utf-8")
        is_screen = re.search(r"class\s+%s\s*:\s*[A-Za-z.]*(Activity|Service)" % name, text)
        if is_screen and name not in declared_components:
            problems.append(f"{name}.kt: activity/service class is missing from AndroidManifest.xml")

    # ---------------------------------------------------------------- resources
    values = declared_names()
    files = file_resources()
    wanted = {
        "layout": files.get("layout", set()),
        "id": set(),
        "drawable": files.get("drawable", set()) | files.get("mipmap", set()),
        "mipmap": files.get("mipmap", set()),
        "xml": files.get("xml", set()) | values.get("xml", set()),
        "menu": files.get("menu", set()) | values.get("menu", set()),
        "anim": files.get("anim", set()),
        "string": values.get("string", set()),
        "color": values.get("color", set()),
        "style": values.get("style", set()) | values.get("theme", set()),
        "array": values.get("array", set()) | values.get("string-array", set()) | values.get("integer-array", set()),
        "dimen": values.get("dimen", set()),
        "integer": values.get("integer", set()),
        "bool": values.get("bool", set()),
        "plurals": values.get("plurals", set()),
    }

    # ids come from layouts and from values/ids.xml
    for path in (RES / "layout").glob("*.xml"):
        wanted["id"] |= set(re.findall(r'@\+id/([A-Za-z0-9_]+)', path.read_text(encoding="utf-8")))
    wanted["id"] |= values.get("id", set())

    # `android.R.*` and `androidx.R.*` are the platform's resources, not ours.
    use = re.compile(r"(?<!android\.)(?<!androidx\.)(?<![A-Za-z0-9_.])R\.([a-z]+)\.([A-Za-z0-9_]+)")
    for path in sorted(SRC.glob("*.kt")):
        text = path.read_text(encoding="utf-8")
        for kind, name in use.findall(text):
            if kind not in wanted:
                problems.append(f"{path.name}: unknown resource type R.{kind}.{name}")
                continue
            if name not in wanted[kind]:
                problems.append(f"{path.name}: R.{kind}.{name} does not exist")

    # ---------------------------------------------------------------- intents
    intent = re.compile(r"Intent\([^,)]*,\s*([A-Za-z0-9_]+)::class\.java")
    for path in sorted(SRC.glob("*.kt")):
        text = path.read_text(encoding="utf-8")
        for target in intent.findall(text):
            if target not in declared_components:
                problems.append(f"{path.name}: starts {target}, which is not in the manifest")

    # ------------------------------------------------- layout used by each screen
    # `findViewById(R.id.x)` on an id the screen's layout does not contain returns null,
    # and the next line (`lateinit` or `!!`) crashes on open. Ids are collected through
    # <include> too, because that is where half of a screen's views live.
    layout_ids = {path.stem: set(re.findall(r'@\+id/([A-Za-z0-9_]+)', path.read_text(encoding="utf-8")))
                  for path in (RES / "layout").glob("*.xml")}
    includes = {}
    for path in (RES / "layout").glob("*.xml"):
        includes[path.stem] = re.findall(r'<include[^>]*layout="@layout/([A-Za-z0-9_]+)"',
                                         path.read_text(encoding="utf-8"))

    def ids_of(layout: str, seen: set[str] | None = None) -> set[str]:
        seen = seen or set()
        if layout in seen:
            return set()
        seen.add(layout)
        found = set(layout_ids.get(layout, set()))
        for child in includes.get(layout, []):
            found |= ids_of(child, seen)
        return found

    for path in sorted(SRC.glob("*.kt")):
        text = path.read_text(encoding="utf-8")
        used_layouts = re.findall(r"R\.layout\.([A-Za-z0-9_]+)", text)
        if not used_layouts or len(used_layouts) > 4:
            continue
        allowed = set()
        for layout in used_layouts:
            allowed |= ids_of(layout)
        for name in re.findall(r"findViewById<[^>]*>\(R\.id\.([A-Za-z0-9_]+)\)", text):
            if name not in allowed:
                problems.append(
                    f"{path.name}: findViewById(R.id.{name}) is not in {', '.join(sorted(set(used_layouts)))}"
                )

    unique = sorted(set(problems))
    if unique:
        print(f"{len(unique)} problem(s):")
        for problem in unique:
            print("  " + problem)
        return 1
    print(f"resources ok ({len(sources)} sources, {len(declared_components)} declared components, "
          f"{len(wanted['layout'])} layouts, {len(wanted['id'])} ids)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
```

---

## 9. Page-script tests (jsdom)

### `tools/extractor-test/.gitignore`

```text
node_modules/
package-lock.json
```

### `tools/extractor-test/README.md`

````markdown
# Page engine test

`hotpic-browser-android/app/src/main/assets/hotpic-page.js` runs inside the hidden
WebView, so it is the one piece of the app that can be tested on a plain desktop. This
harness loads it into synthetic HotPic-style pages with
[jsdom](https://github.com/jsdom/jsdom) and checks what `__hotpicPage()` reports.

```bash
cd tools/extractor-test
npm install
node run.js
```

## `fixtures/album.html` → album page

* JSON-LD, DOM images, `<video>` sources, `data-*` attributes, CSS backgrounds, inline
  JSON blobs and `og:` meta tags are all found;
* thumbnail variants (`_thumb`, `300x300`) collapse into a single entry;
* video posters are not reported as separate photos;
* site chrome (`/static/logo.png`, 16x16 icons) is ignored;
* item-page links are collected.

## `fixtures/list.html` → home / list page

* album cards are read with title (attribute or heading), cover (`src`/`data-src`) and
  file count;
* cards are de-duplicated by URL and non-album links (`/photo/`, `/video/`) are ignored;
* the site's own nav links (`home`, `albums`, `random`, `search`) are returned as
  `{label, url}` objects;
* `pageType` distinguishes an album page from a list page.

Extend the fixtures whenever a new page pattern needs support; CI runs this suite before
building the APK.
````

### `tools/extractor-test/package.json`

```json
{
  "name": "hotpic-extractor-test",
  "version": "1.0.0",
  "private": true,
  "description": "jsdom smoke test for the HotPic Browser album extractor",
  "scripts": {
    "test": "node run.js"
  },
  "devDependencies": {
    "jsdom": "^24.1.3"
  }
}
```

### `tools/extractor-test/perf.js`

```javascript
#!/usr/bin/env node
/*
 * Budgets for the three page scripts the app ships.
 *
 * "Smooth and light" is measurable, even without a phone: these scripts run on the main
 * thread of the hidden WebView (and the guard on every page, before the site's own code),
 * so the cost of one call is the cost of one frame. jsdom is several times slower than a
 * phone WebView, which is why the budgets below are generous - they catch a script that
 * went from linear to quadratic, or one that started building a copy of the DOM per node,
 * not a ten percent wobble.
 *
 * Usage: node perf.js            (another argument makes it verbose)
 */
const fs = require('fs');
const path = require('path');
const { JSDOM, VirtualConsole } = require('jsdom');

const ASSETS = path.resolve(__dirname, '../../hotpic-browser-android/app/src/main/assets');
const read = (name) => fs.readFileSync(path.join(ASSETS, name), 'utf8');

const pageScript = read('hotpic-page.js');
const guardScript = read('hotpic-guard.js');
const searchScript = read('hotpic-search.js');

let failed = 0;
const rows = [];

function check(name, ok, detail) {
  rows.push(`${ok ? 'PASS' : 'FAIL'}  ${name}${detail ? '  (' + detail + ')' : ''}`);
  if (!ok) failed++;
  console.log(rows[rows.length - 1]);
}

function dom(html, url) {
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', (error) => console.error('jsdom error:', error.message));
  return new JSDOM(html, { url, runScripts: 'dangerously', pretendToBeVisual: true, virtualConsole });
}

function install(window, script) {
  const element = window.document.createElement('script');
  element.textContent = script;
  window.document.body.appendChild(element);
}

function median(values) {
  const sorted = [...values].sort((a, b) => a - b);
  return sorted[Math.floor(sorted.length / 2)];
}

function time(runs, block) {
  const samples = [];
  let last;
  for (let i = 0; i < runs; i++) {
    const started = process.hrtime.bigint();
    last = block();
    samples.push(Number(process.hrtime.bigint() - started) / 1e6);
  }
  return { ms: median(samples), value: last };
}

// ---------------------------------------------------------------- list page, 60 cards
const cards = [];
for (let i = 0; i < 60; i++) {
  cards.push(`<a class="hp-album-card" href="/album/abc${i}" title="Album ${i}">
    <img src="https://cdn5.kiwi99.space/uploads/2024/05/cover-${i}.jpg" alt="Album ${i}">
    <span class="count">${12 + i}</span></a>`);
}
const listHtml = `<html><body><header><a href="/">HotPic</a></header>
  <main class="hp-album-main"><div class="hp-album-grid">${cards.join('\n')}</div></main>
  <nav><a href="/albums">Albums</a><a href="/search">Search</a></nav></body></html>`;

{
  const page = dom(listHtml, 'https://hotpic.cc/');
  install(page.window, pageScript);
  const result = time(5, () => page.window.__hotpicPage());
  const parsed = JSON.parse(result.value);
  check('list page: 60 albums extracted', parsed.albums.length >= 55, `${parsed.albums.length} albums`);
  check('list page: extraction under 250 ms', result.ms < 250, `${result.ms.toFixed(1)} ms`);
  check('list page: payload under 60 KB', result.value.length < 60_000, `${(result.value.length / 1024).toFixed(1)} KB`);
  page.window.close();
}

// -------------------------------------------------------------- album page, 300 items
const items = [];
for (let i = 0; i < 300; i++) {
  items.push(`<a href="/i/abc${i}"><img data-src="https://cdn5.kiwi99.space/uploads/2024/05/thumb-${i}.webp"
    alt="Item ${i}"></a>`);
}
const albumHtml = `<html><head>
  <meta property="og:image" content="https://cdn5.kiwi99.space/uploads/2024/05/cover.jpg">
  </head><body><main class="hp-album-main">
  <h1>Big album</h1>
  <div class="hp-album-grid">${items.join('\n')}</div>
  <div class="pager"><a rel="next" href="/album/big?page=2">Next</a></div></main></body></html>`;

{
  const page = dom(albumHtml, 'https://hotpic.cc/album/big');
  install(page.window, pageScript);
  const result = time(5, () => page.window.__hotpicPage());
  const parsed = JSON.parse(result.value);
  check('album page: 300 item links read', parsed.items.length >= 295, `${parsed.items.length} items`);
  check('album page: extraction under 400 ms', result.ms < 400, `${result.ms.toFixed(1)} ms`);
  check('album page: payload under 200 KB', result.value.length < 200_000, `${(result.value.length / 1024).toFixed(1)} KB`);
  check('album page: no duplicate item pages',
    new Set(parsed.items.map((item) => item.page)).size === parsed.items.length);
  page.window.close();
}

// --------------------------------------------------------------- guard on a heavy page
{
  const blocks = [];
  for (let i = 0; i < 1500; i++) blocks.push(`<div class="row"><a href="/album/x${i}">x</a></div>`);
  for (let i = 0; i < 20; i++) blocks.push(`<iframe src="https://ads${i}.doubleclick.net/frame"></iframe>`);
  const heavy = `<html><head></head><body><main>${blocks.join('\n')}</main></body></html>`;
  const page = dom(heavy, 'https://hotpic.cc/albums');
  const result = time(3, () => install(page.window, guardScript));
  const left = page.window.document.querySelectorAll('iframe').length;
  check('guard: installs under 300 ms on 1500 nodes', result.ms < 300, `${result.ms.toFixed(1)} ms`);
  check('guard: all 20 ad frames removed', left === 0, `${left} left`);
  page.window.close();
}

// ------------------------------------------------------------- search on a busy page
{
  const inputs = [];
  for (let i = 0; i < 500; i++) inputs.push(`<input type="text" name="field${i}" placeholder="Field ${i}">`);
  const busy = `<html><body><header>
    <form action="/search" method="get"><input type="search" name="q" placeholder="Search albums"></form>
    </header><main>${inputs.join('\n')}</main></body></html>`;
  const page = dom(busy, 'https://hotpic.cc/');
  page.window.HTMLFormElement.prototype.requestSubmit = function () {
    this.setAttribute('data-submitted', 'yes');
  };
  install(page.window, searchScript);
  const result = time(5, () => page.window.__hotpicSearch('sunset'));
  const box = page.window.document.querySelector('input[name=q]');
  const form = page.window.document.querySelector('form');
  check('search: 500 inputs, right box found', result.value === 'submit' && form.getAttribute('data-submitted') === 'yes');
  check('search: query in the search box', box.value === 'sunset');
  check('search: answers under 40 ms', result.ms < 40, `${result.ms.toFixed(1)} ms`);
  page.window.close();
}

if (failed) {
  console.error(`\n${failed} budget check(s) failed`);
  process.exit(1);
}
console.log('\nAll budget checks passed');
```

### `tools/extractor-test/run.js`

```javascript
#!/usr/bin/env node
/*
 * Smoke tests for the HotPic page introspection script.
 *
 * Loads hotpic-page.js into two synthetic HotPic pages with jsdom:
 *   fixtures/album.html -> album media extraction
 *   fixtures/list.html  -> album cards, nav links, page type
 *
 * Usage: npm install && node run.js
 */
const fs = require('fs');
const path = require('path');
const { JSDOM, VirtualConsole } = require('jsdom');

const assetPath = path.resolve(__dirname, '../../hotpic-browser-android/app/src/main/assets/hotpic-page.js');
const script = fs.readFileSync(assetPath, 'utf8');

function load(fixture, url) {
  const html = fs.readFileSync(path.resolve(__dirname, 'fixtures', fixture), 'utf8');
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', (error) => console.error('jsdom error:', error.message));
  const dom = new JSDOM(html, {
    url,
    runScripts: 'dangerously',
    pretendToBeVisual: true,
    virtualConsole
  });
  const element = dom.window.document.createElement('script');
  element.textContent = script;
  dom.window.document.body.appendChild(element);
  const raw = dom.window.__hotpicPage();
  if (typeof raw !== 'string') throw new Error('__hotpicPage did not return a string');
  return JSON.parse(raw);
}

let failed = 0;
function check(name, ok) {
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}`);
  if (!ok) failed++;
}

// ---------------------------------------------------------------- album page
const album = load('album.html', 'https://hotpic.cc/album/4242');
const albumUrls = album.media.map((item) => item.url);
const has = (needle) => albumUrls.some((url) => url.includes(needle));

console.log('album page: ' + album.media.length + ' media, ' + album.pages.length + ' item pages');
album.media.forEach((item) => console.log(`  ${item.kind.padEnd(5)} ${item.url}`));

check('album page type', album.pageType === 'album');
check('json-ld image', has('aaa111.jpg'));
check('json-ld video', has('bbb222.mp4'));
check('dom image (cdn)', has('ccc333.jpg'));
check('data-video attribute', has('ddd444.mp4'));
check('css background image', has('eee555.webp'));
check('inline script image', has('ggg777.jpg'));
check('hls manifest', has('index.m3u8'));
check('og:image', has('cover_1200.jpg'));
check('item pages collected', album.pages.some((page) => page.includes('/photo/99812')));
check('logo ignored', !has('logo.png'));
check('icon ignored', !has('icon-heart.png'));
check('video poster kept', album.media.some((item) => item.kind === 'video' && item.poster && item.poster.includes('bbb222.jpg')));
check('album title', album.title === 'Sunset collection');
check('no duplicate media', new Set(albumUrls).size === albumUrls.length);

// ------------------------------------------------------- album grid with item pages
const grid = load('grid.html', 'https://hotpic.cc/album/4242');
console.log('\ngrid album: ' + grid.items.length + ' item links');
grid.items.forEach((item) => console.log(`  ${item.kind.padEnd(5)} ${item.page} thumb=${item.thumb}`));

check('grid items found', grid.items.length === 3);
check('grid item page', grid.items[0].page === 'https://hotpic.cc/i/4242aaa111');
check('grid item thumb from data-src', (grid.items[0].thumb || '').includes('thumb_aaa111.webp'));
check('grid item thumb from src', (grid.items[1].thumb || '').includes('thumb_bbb222.webp'));
check('grid item thumb from data-lazy-src', (grid.items[2].thumb || '').includes('thumb_ccc333.webp'));
check('grid item kind for video route', grid.items[2].kind === 'video');
check('grid items deduplicated', new Set(grid.items.map((item) => item.page)).size === grid.items.length);
check('grid item title kept', grid.items[0].title === 'First picture');
check('related album links excluded', !grid.items.some((item) => item.page.includes('/album/')));
check('grid page type', grid.pageType === 'album');

// ----------------------------------------------------------------- list page
const list = load('list.html', 'https://hotpic.cc/albums');
console.log('\nlist page: ' + list.albums.length + ' albums, nav: ' + Object.keys(list.nav).join(', '));
list.albums.forEach((item) => console.log(`  ${item.title} (${item.count}) ${item.cover}`));

check('list page type', list.pageType === 'list');
check('albums deduplicated by url', list.albums.length === 2);
check('album title from attribute', list.albums[0].title === 'Sunset collection');
check('album title from heading', list.albums[1].title === 'Night walk');
check('album cover from src', (list.albums[0].cover || '').includes('cover-one.jpg'));
check('album cover from data-src', (list.albums[1].cover || '').includes('cover-two.jpg'));
check('album counts parsed', list.albums[0].count === 24 && list.albums[1].count === 8);
check('photo links are not albums', !list.albums.some((item) => item.url.includes('/photo/')));
check('nav links found', ['albums', 'random', 'search', 'home'].every((key) => list.nav[key]));
check('nav albums url', (list.nav.albums || {}).url === 'https://hotpic.cc/albums');

if (failed) {
  console.error(`\n${failed} check(s) failed`);
  process.exit(1);
}
console.log('\nAll checks passed');
```

### `tools/extractor-test/search.js`

```javascript
#!/usr/bin/env node
/*
 * Tests for the two page scripts that decide what a tap on "search" does and what the
 * site's own page is allowed to look like.
 *
 * These run against the real asset files, not copies: `hotpic-search.js` and
 * `hotpic-guard.js` are exactly what the app ships, so a regression shows up here
 * instead of on a phone.
 *
 * The awkward case is the upload form. The site names its album-title field
 * `input[name=title]`, and the old script typed the query into "the first visible text
 * input" - which was that field. Every test below that says "title untouched" is the
 * same bug: a search must never write into a form that is not a search form.
 */
const fs = require('fs');
const path = require('path');
const { JSDOM, VirtualConsole } = require('jsdom');

const ASSETS = path.resolve(__dirname, '../../hotpic-browser-android/app/src/main/assets');
const searchScript = fs.readFileSync(path.join(ASSETS, 'hotpic-search.js'), 'utf8');
const guardScript = fs.readFileSync(path.join(ASSETS, 'hotpic-guard.js'), 'utf8');

function page(html, url) {
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', (error) => console.error('jsdom error:', error.message));
  const dom = new JSDOM(html, {
    url,
    runScripts: 'dangerously',
    pretendToBeVisual: true,
    virtualConsole
  });
  return dom;
}

function withSearch(html, url, query) {
  const dom = page(html, url);
  // jsdom has no navigation: record the submit instead of pretending a page load.
  const proto = dom.window.HTMLFormElement.prototype;
  proto.requestSubmit = function () { this.setAttribute('data-submitted', 'yes'); };
  proto.submit = function () { this.setAttribute('data-submitted', 'yes'); };
  const script = dom.window.document.createElement('script');
  script.textContent = searchScript;
  dom.window.document.body.appendChild(script);
  const outcome = dom.window.__hotpicSearch(query);
  const doc = dom.window.document;
  const form = doc.querySelector('form');
  return { outcome, doc, dom, submitted: form != null && form.getAttribute('data-submitted') === 'yes' };
}

let failed = 0;
function check(name, ok) {
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}`);
  if (!ok) failed++;
}

function untouched(result, selector) {
  const field = result.doc.querySelector(selector);
  return field != null && field.value === '';
}

// ------------------------------------------------------------------ the upload form
const upload = `<html><body>
  <header><a href="/">HotPic</a></header>
  <main class="hp-upload">
    <h1>Upload an album</h1>
    <p class="warning">Fake content is removed.</p>
    <form action="/upload" method="post" enctype="multipart/form-data" id="upload-form">
      <input type="hidden" name="csrf" value="tok">
      <input type="text" name="title" id="title" placeholder="Album title" maxlength="200" required>
      <textarea name="description" placeholder="Description"></textarea>
      <select name="category"><option>Photos</option></select>
      <input type="file" name="files" multiple>
      <button type="submit">Upload</button>
    </form>
  </main>
</body></html>`;

const onUpload = withSearch(upload, 'https://hotpic.cc/upload', 'sunset');
check('upload page is refused', onUpload.outcome === 'skip');
check('upload page: album title untouched', untouched(onUpload, 'input[name=title]'));

// The same upload form on a page that is NOT an upload page (a panel, a modal, a
// leftover template) must still never receive the query - but the header's real search
// box on that page must.
const homeWithUploadPanel = `<html><body>
  <header>
    <form action="/search" method="get" class="header-search">
      <input type="text" name="q" placeholder="Search albums">
    </form>
  </header>
  <main>
    <div class="hp-album-grid"><a href="/album/abc">One</a></div>
    <section class="upload-panel hidden">
      <form action="/upload" method="post" enctype="multipart/form-data">
        <input type="text" name="title" placeholder="Album title">
        <input type="file" name="files">
      </form>
    </section>
  </main>
</body></html>`;

const home = withSearch(homeWithUploadPanel, 'https://hotpic.cc/', 'sunset');
check('home: search box found and submitted', home.outcome === 'submit' && home.submitted);
check('home: query went into the search box', home.doc.querySelector('input[name=q]').value === 'sunset');
check('home: upload title untouched', untouched(home, 'input[name=title]'));
check('home: the box is reported for diagnostics', (() => {
  const last = home.dom.window.__hotpicSearchLast;
  return last != null && last.name === 'q' && last.action === '/search';
})());

// ------------------------------------------------------------------- search shapes
const roles = `<html><body>
  <div role="search"><input type="text" id="site-search"></div>
</body></html>`;
const roleSearch = withSearch(roles, 'https://hotpic.cc/albums', 'sky');
check('role=search box is used', roleSearch.outcome === 'navigate');
check('role=search box has the query', roleSearch.doc.querySelector('#site-search').value === 'sky');

const plainSearchInput = `<html><body>
  <form action="/find" method="get"><input type="search" name="term"></form>
</body></html>`;
const typedSearch = withSearch(plainSearchInput, 'https://hotpic.cc/', 'rain');
check('input[type=search] without a name is used', typedSearch.outcome === 'submit');
check('input[type=search] has the query', typedSearch.doc.querySelector('input[type=search]').value === 'rain');

// A box with no form at all: the site's header box answers by navigating on Enter.
const noForm = `<html><body>
  <nav><input type="search" id="top-search" placeholder="Search"></nav>
</body></html>`;
const bare = withSearch(noForm, 'https://hotpic.cc/', 'moon');
check('box without a form still navigates', bare.outcome === 'navigate');
check('box without a form has the query', bare.doc.querySelector('#top-search').value === 'moon');

// ------------------------------------------------------------- pages with no box
const nothing = `<html><body>
  <main>
    <div><input type="text" name="nickname" placeholder="Your name"></div>
    <form action="/contact"><input type="text" name="subject"><textarea name="body"></textarea></form>
  </main>
</body></html>`;
const noBox = withSearch(nothing, 'https://hotpic.cc/album/xyz', 'sunset');
check('no search box: nothing typed', noBox.outcome === 'none');
check('no search box: nickname untouched', untouched(noBox, 'input[name=nickname]'));
check('no search box: subject untouched', untouched(noBox, 'input[name=subject]'));

// A search-looking name inside a form that also uploads a file is still not a search.
const fileForm = `<html><body>
  <form action="/x" method="post" enctype="multipart/form-data">
    <input type="text" name="q" placeholder="Search">
    <input type="file" name="f">
  </form>
</body></html>`;
const uploadish = withSearch(fileForm, 'https://hotpic.cc/', 'sunset');
check('form with a file input is refused', uploadish.outcome === 'none');
check('form with a file input: query not typed', untouched(uploadish, 'input[name=q]'));

// A hidden box is not a search box.
const hiddenBox = `<html><body>
  <form action="/search" style="display:none"><input type="text" name="q"></form>
</body></html>`;
const hidden = withSearch(hiddenBox, 'https://hotpic.cc/', 'sunset');
check('hidden box is not filled', hidden.outcome === 'none');
check('hidden box value stays empty', untouched(hidden, 'input[name=q]'));

// An empty query never touches the page.
const empty = withSearch(homeWithUploadPanel, 'https://hotpic.cc/', '   ');
check('empty query does nothing', empty.outcome === 'none');
check('empty query leaves the box alone', untouched(empty, 'input[name=q]'));

// ------------------------------------------------------------------------- guard
const guardPage = `<html><head></head><body>
  <div class="download-container" id="dl"><a id="download-button" data-media="/uploads/a.jpg">Download</a></div>
  <div class="hp-album-grid"><a href="/album/one">One</a></div>
  <div class="ad-container" id="ad1">buy</div>
  <ins class="adsbygoogle" id="ad2"></ins>
  <div class="ad-banner" id="ad3">buy</div>
  <div class="popunder" id="ad4">buy</div>
  <iframe id="ad5" src="https://ads.doubleclick.net/x"></iframe>
</body></html>`;

const guardDom = page(guardPage, 'https://hotpic.cc/album/xyz');
const guardElement = guardDom.window.document.createElement('script');
guardElement.textContent = guardScript;
guardDom.window.document.body.appendChild(guardElement);
const guardDoc = guardDom.window.document;

function shown(id) {
  const node = guardDoc.getElementById(id);
  if (node == null) return false;
  const style = guardDom.window.getComputedStyle(node);
  return style.display !== 'none' && style.visibility !== 'hidden';
}

check('guard keeps the download panel visible', shown('dl'));
check('guard keeps the download button visible', shown('download-button'));
check('guard keeps album links visible', guardDoc.querySelector('.hp-album-grid a') != null);
check('guard hides ad-container', !shown('ad1'));
check('guard hides adsbygoogle', !shown('ad2'));
check('guard hides ad-banner', !shown('ad3'));
check('guard hides popunder', !shown('ad4'));
check('guard removes the ad frame', guardDoc.getElementById('ad5') == null);

// The guard installs a 2 s interval; close the window so node can exit.
guardDom.window.close();

if (failed) {
  console.error(`\n${failed} check(s) failed`);
  process.exit(1);
}
console.log('\nAll search and guard checks passed');
```

### `tools/extractor-test/fixtures/album.html`

```html
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <title>Sunset collection | HotPic</title>
  <meta property="og:image" content="/uploads/cover_1200.jpg">
  <script type="application/ld+json">
  {
    "@context": "https://schema.org",
    "@type": "Collection",
    "name": "Sunset collection",
    "hasPart": [
      {"@type": "ImageObject", "contentUrl": "https://hotpic.cc/uploads/aaa111.jpg"},
      {"@type": "VideoObject", "contentUrl": "https://hotpic.cc/uploads/bbb222.mp4", "thumbnailUrl": "https://hotpic.cc/uploads/bbb222.jpg"}
    ]
  }
  </script>
</head>
<body>
  <header><img src="/static/theme/logo.png" width="120" height="40" alt="HotPic"></header>
  <main class="hp-album-main">
    <div class="hp-album-head__title"><h1>Sunset collection</h1></div>
    <div class="grid">
      <a href="/photo/99812"><img src="https://hotpic.cc/uploads/aaa111_thumb.jpg" data-src="https://hotpic.cc/uploads/aaa111.jpg" width="320" height="240" alt="Beach one"></a>
      <a href="/photo/99813"><img src="https://cdn3.kiwi99.space/uploads/ccc333.jpg" width="320" height="240" alt="Beach two"></a>
      <a href="/photo/99814"><img src="https://hotpic.cc/static/img/icon-heart.png" width="16" height="16" alt="like"></a>
    </div>
    <video poster="https://hotpic.cc/uploads/bbb222.jpg" controls>
      <source src="https://hotpic.cc/uploads/bbb222.mp4" type="video/mp4">
    </video>
    <div data-video="https://cdn3.kiwi99.space/uploads/ddd444.mp4"></div>
    <span style="background-image:url('https://hotpic.cc/uploads/eee555.webp')">&nbsp;</span>
  </main>
  <script>
    window.__albumData = {"items":[
      {"src":"https:\/\/hotpic.cc\/uploads\/ggg777.jpg"},
      {"hls":"https:\/\/hotpic.cc\/hls\/hhh888\/index.m3u8"}
    ]};
  </script>
</body>
</html>
```

### `tools/extractor-test/fixtures/grid.html`

```html
<!doctype html>
<html>
<head><title>Album 42 - HotPic</title></head>
<body>
<main class="hp-album-main">
  <div class="hp-album-head"><h1>Grid album</h1><span>67 files</span></div>
  <div class="hp-album-grid">
    <a href="/i/4242aaa111">
      <img data-src="https://cdn3.kiwi99.space/uploads/2024/05/thumb_aaa111.webp" src="data:image/gif;base64,R0lGOD" alt="First picture">
    </a>
    <a href="/i/4242bbb222">
      <img src="https://hotpic.cc/uploads/2024/05/thumb_bbb222.webp" alt="Second picture">
    </a>
    <a href="/v/4242ccc333">
      <img data-lazy-src="https://cdn3.kiwi99.space/uploads/2024/05/thumb_ccc333.webp" alt="A clip">
    </a>
    <a href="/i/4242aaa111"><img src="https://cdn3.kiwi99.space/uploads/2024/05/thumb_aaa111.webp" alt="dup"></a>
  </div>
</main>
<aside class="hp-related">
  <a href="/album/9999"><img src="https://cdn3.kiwi99.space/uploads/2024/05/related_cover.webp" alt="Other album"></a>
</aside>
</body>
</html>
```

### `tools/extractor-test/fixtures/list.html`

```html
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <title>Albums | HotPic</title>
</head>
<body>
  <nav class="site-nav">
    <a href="/">Home</a>
    <a href="/albums">Albums</a>
    <a href="/random">Random</a>
    <a href="/search">Search</a>
  </nav>
  <main>
    <a href="/album/1111" title="Sunset collection">
      <img src="https://hotpic.cc/uploads/cover-one.jpg" alt="Sunset collection cover" width="300" height="200">
      <div class="title">Sunset collection</div>
      <span class="count">24 photos</span>
    </a>
    <a href="/album/2222">
      <img data-src="https://cdn3.kiwi99.space/uploads/cover-two.jpg" alt="Night walk" width="300" height="200">
      <h3>Night walk</h3>
      <span class="count">8 photos</span>
    </a>
    <a href="/album/1111"><img src="https://hotpic.cc/uploads/cover-one.jpg" alt="Sunset collection" width="300" height="200"></a>
    <a href="/photo/9999"><img src="https://hotpic.cc/uploads/not-an-album.jpg" width="300" height="200"></a>
    <a href="/video/8888"><img src="https://hotpic.cc/uploads/not-an-album-2.jpg" width="300" height="200"></a>
  </main>
</body>
</html>
```

---

## 10. Continuous integration

### `.github/workflows/android.yml`

````yaml
name: Build HotPic Browser APK

# Builds the Android app on every push/PR, publishes signed APKs plus a versioned
# source archive as run artifacts, and attaches everything to a GitHub Release
# when a v* tag is pushed.

on:
  push:
    branches: [main]
    tags: ['v*']
  pull_request:
    paths:
      - 'hotpic-browser-android/**'
      - 'tools/**'
      - '.github/workflows/android.yml'
  workflow_dispatch:
    inputs:
      version_name:
        description: 'Version name override (default: BUILD_VERSION.txt or tag)'
        required: false
        type: string
      version_code:
        description: 'Version code override (default: BUILD_VERSION.txt)'
        required: false
        type: string

permissions:
  contents: write

concurrency:
  group: android-${{ github.ref }}
  cancel-in-progress: true

env:
  PROJECT_DIR: hotpic-browser-android
  GRADLE_VERSION: '8.9'

jobs:
  js-tests:
    name: Extractor tests
    runs-on: ubuntu-24.04
    steps:
      - name: Check out repository
        uses: actions/checkout@v4

      - name: Set up Node 20
        uses: actions/setup-node@v4
        with:
          node-version: '20'

      - name: Install jsdom and run the page-script suites
        working-directory: tools/extractor-test
        run: |
          npm install --no-audit --no-fund
          node run.js
          node search.js
          node perf.js

  build:
    name: Assemble debug + release
    runs-on: ubuntu-24.04
    timeout-minutes: 60
    outputs:
      version_name: ${{ steps.version.outputs.version_name }}
      version_code: ${{ steps.version.outputs.version_code }}
    steps:
      - name: Check out repository
        uses: actions/checkout@v4

      - name: Check layout parameters
        shell: bash
        run: python3 tools/check-layouts.py

      - name: Check every screen and resource exists
        shell: bash
        run: python3 tools/check-resources.py

      - name: Audit main-thread work
        shell: bash
        run: python3 tools/audit-main-thread.py

      - name: Resolve version
        id: version
        shell: bash
        env:
          INPUT_NAME: ${{ github.event.inputs.version_name }}
          INPUT_CODE: ${{ github.event.inputs.version_code }}
        run: |
          set -euo pipefail
          file_version="$(sed -n '1{s/\r$//;p;}' "$PROJECT_DIR/BUILD_VERSION.txt" | xargs)"
          file_code="$(sed -n '2{s/\r$//;p;}' "$PROJECT_DIR/BUILD_VERSION.txt" | xargs)"
          version_name="${INPUT_NAME:-}"
          if [[ -z "$version_name" && "${GITHUB_REF_TYPE:-}" == "tag" ]]; then
            version_name="${GITHUB_REF_NAME#v}"
          fi
          version_name="${version_name:-$file_version}"
          version_code="${INPUT_CODE:-$file_code}"
          [[ "$version_name" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || { echo "::error::Bad version name '$version_name'"; exit 1; }
          [[ "$version_code" =~ ^[0-9]+$ ]] || { echo "::error::Bad version code '$version_code'"; exit 1; }
          {
            echo "version_name=$version_name"
            echo "version_code=$version_code"
          } >> "$GITHUB_OUTPUT"
          {
            echo "### HotPic Browser $version_name ($version_code)"
            echo ""
            echo "| Input | Value |"
            echo "|---|---|"
            echo "| BUILD_VERSION.txt | \`$file_version / $file_code\` |"
            echo "| Build version | \`$version_name / $version_code\` |"
            echo "| Commit | \`$GITHUB_SHA\` |"
          } >> "$GITHUB_STEP_SUMMARY"

      - name: Set up JDK 17
        uses: actions/setup-java@v5
        with:
          distribution: temurin
          java-version: '17'

      - name: Set up Gradle
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.9'
          cache-read-only: false

      - name: Locate the Android SDK
        shell: bash
        run: |
          set -euo pipefail
          sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
          if [[ ! -d "$sdk" ]]; then
            echo "::error::No Android SDK at $sdk"
            exit 1
          fi
          echo "ANDROID_HOME=$sdk" >> "$GITHUB_ENV"
          echo "ANDROID_SDK_ROOT=$sdk" >> "$GITHUB_ENV"
          ls "$sdk"
          if [[ -d "$sdk/cmdline-tools/latest/bin" ]]; then
            echo "$sdk/cmdline-tools/latest/bin" >> "$GITHUB_PATH"
          elif [[ -d "$sdk/cmdline-tools/bin" ]]; then
            echo "$sdk/cmdline-tools/bin" >> "$GITHUB_PATH"
          fi

      - name: Install platform and build tools
        shell: bash
        run: |
          set -euo pipefail
          sdk="${ANDROID_HOME:-/usr/local/lib/android/sdk}"
          if ! command -v sdkmanager >/dev/null 2>&1; then
            echo "sdkmanager missing; installing command-line tools"
            curl -fsSL -o /tmp/cmdline-tools.zip \
              https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
            mkdir -p "$sdk/cmdline-tools"
            unzip -q /tmp/cmdline-tools.zip -d "$sdk/cmdline-tools"
            rm -rf "$sdk/cmdline-tools/latest"
            mv "$sdk/cmdline-tools/cmdline-tools" "$sdk/cmdline-tools/latest"
            echo "$sdk/cmdline-tools/latest/bin" >> "$GITHUB_PATH"
            export PATH="$sdk/cmdline-tools/latest/bin:$PATH"
          fi
          yes | sdkmanager --licenses >/dev/null 2>&1 || true
          sdkmanager 'platforms;android-35' 'build-tools;35.0.0'
          echo "--- installed build-tools ---"
          ls "$sdk/build-tools" || true
          echo "ANDROID_HOME=$sdk"

      - name: Prepare signing key
        id: signing
        shell: bash
        env:
          KEYSTORE_BASE64: ${{ secrets.HOTPIC_KEYSTORE_BASE64 }}
        run: |
          set -euo pipefail
          if [[ -n "${KEYSTORE_BASE64:-}" ]]; then
            keystore="$RUNNER_TEMP/hotpic-release.p12"
            printf '%s' "$KEYSTORE_BASE64" | base64 -d > "$keystore"
            echo "Using repository secret keystore."
            {
              echo "file=$keystore"
              echo "password=${{ secrets.HOTPIC_KEYSTORE_PASSWORD }}"
              echo "alias=${{ secrets.HOTPIC_KEY_ALIAS }}"
              echo "key_password=${{ secrets.HOTPIC_KEY_PASSWORD }}"
            } >> "$GITHUB_OUTPUT"
          else
            # Self-signed sideload key checked into the repository so that every
            # CI build has the same signature and installs as an update.
            echo "Using the bundled sideload signing key."
            {
              echo "file=$GITHUB_WORKSPACE/$PROJECT_DIR/signing/hotpic-ci-keystore.p12"
              echo "password=hotpicci"
              echo "alias=hotpic"
              echo "key_password=hotpicci"
            } >> "$GITHUB_OUTPUT"
          fi

      - name: Build debug and release APKs
        working-directory: hotpic-browser-android
        shell: bash
        env:
          VERSION_NAME: ${{ steps.version.outputs.version_name }}
          VERSION_CODE: ${{ steps.version.outputs.version_code }}
          KEYSTORE_FILE: ${{ steps.signing.outputs.file }}
          KEYSTORE_PASSWORD: ${{ steps.signing.outputs.password }}
          KEY_ALIAS: ${{ steps.signing.outputs.alias }}
          KEY_PASSWORD: ${{ steps.signing.outputs.key_password }}
        run: |
          set -euo pipefail
          log="$RUNNER_TEMP/gradle.log"
          set +e
          gradle --no-daemon --stacktrace --console=plain \
            -PappVersionName="$VERSION_NAME" \
            -PappVersionCode="$VERSION_CODE" \
            -PhotpicKeystoreFile="$KEYSTORE_FILE" \
            -PhotpicKeystorePassword="$KEYSTORE_PASSWORD" \
            -PhotpicKeyAlias="$KEY_ALIAS" \
            -PhotpicKeyPassword="$KEY_PASSWORD" \
            assembleDebug assembleRelease 2>&1 | tee "$log"
          status=${PIPESTATUS[0]}
          set -e
          if [[ "$status" -ne 0 ]]; then
            # Logs are not always reachable from outside CI; surface the tail as an
            # annotation so the failure is visible in the PR checks UI and API.
            {
              echo "== compiler errors =="
              grep -E '^e: |error:|Error:|error\[|Execution failed for task' "$log" | head -50
              echo "== what went wrong =="
              awk '/What went wrong/{flag=1} flag{print} /^\* Try:/{flag=0}' "$log" | head -40
            } | sed 's/%/%25/g' | awk '{printf "%s%%0A", $0}' > "$RUNNER_TEMP/tail.txt"
            echo "::error::Gradle exited with $status%0A$(cat "$RUNNER_TEMP/tail.txt")"
            exit "$status"
          fi

      - name: Verify, rename and checksum
        shell: bash
        env:
          VERSION_NAME: ${{ steps.version.outputs.version_name }}
          VERSION_CODE: ${{ steps.version.outputs.version_code }}
        run: |
          set -euo pipefail
          mkdir -p dist
          aapt="$(find "$ANDROID_HOME/build-tools" -mindepth 2 -maxdepth 2 -name aapt -type f | sort -V | tail -1)"
          signer="$(find "$ANDROID_HOME/build-tools" -mindepth 2 -maxdepth 2 -name apksigner -type f | sort -V | tail -1)"
          release_apk="$PROJECT_DIR/app/build/outputs/apk/release/app-release.apk"
          debug_apk="$PROJECT_DIR/app/build/outputs/apk/debug/app-debug.apk"
          for candidate in "$release_apk" "$debug_apk"; do
            test -f "$candidate" || { echo "::error::Missing $candidate"; exit 1; }
          done
          cp "$release_apk" "dist/HotPicBrowser-${VERSION_NAME}-release.apk"
          cp "$debug_apk" "dist/HotPicBrowser-${VERSION_NAME}-debug.apk"
          for apk in dist/*.apk; do
            echo "--- $apk"
            "$aapt" dump badging "$apk" | head -1
            "$signer" verify --print-certs "$apk" | head -4
            grep -q "versionName='${VERSION_NAME}" <("$aapt" dump badging "$apk") || {
              echo "::error::Version mismatch in $apk"; exit 1; }
            grep -q "versionCode='${VERSION_CODE}'" <("$aapt" dump badging "$apk") || {
              echo "::error::Version code mismatch in $apk"; exit 1; }
          done
          (cd dist && sha256sum ./*.apk > SHA256SUMS.txt && cat SHA256SUMS.txt)
          {
            echo ""
            echo "### Artifacts"
            echo ""
            echo '```'
            cat dist/SHA256SUMS.txt
            echo '```'
          } >> "$GITHUB_STEP_SUMMARY"

      - name: Package versioned source archive
        shell: bash
        env:
          VERSION_NAME: ${{ steps.version.outputs.version_name }}
        run: |
          set -euo pipefail
          archive="dist/HotPicBrowser-v${VERSION_NAME}-Source.zip"
          zip -rq "$archive" "$PROJECT_DIR" \
            -x "$PROJECT_DIR/build/*" "$PROJECT_DIR/app/build/*" \
               "$PROJECT_DIR/.gradle/*" "*.apk" "*.p12"
          unzip -l "$archive" | tail -3

      - name: Upload APKs
        uses: actions/upload-artifact@v4
        with:
          name: hotpic-apks-${{ steps.version.outputs.version_name }}
          path: |
            dist/*.apk
            dist/SHA256SUMS.txt
          if-no-files-found: error
          retention-days: 30

      - name: Upload source archive
        uses: actions/upload-artifact@v4
        with:
          name: hotpic-source-${{ steps.version.outputs.version_name }}
          path: dist/HotPicBrowser-v*-Source.zip
          if-no-files-found: error
          retention-days: 30

  release:
    name: Publish GitHub release
    needs: build
    if: github.ref_type == 'tag'
    runs-on: ubuntu-24.04
    permissions:
      contents: write
    steps:
      - name: Check out repository
        uses: actions/checkout@v4

      - name: Download build artifacts
        uses: actions/download-artifact@v4
        with:
          path: dist
          merge-multiple: true

      - name: Create or update the release
        env:
          GH_TOKEN: ${{ secrets.GITHUB_TOKEN }}
          TAG: ${{ github.ref_name }}
          VERSION_NAME: ${{ needs.build.outputs.version_name }}
        shell: bash
        run: |
          set -euo pipefail
          ls -la dist
          notes="$RUNNER_TEMP/release-notes.md"
          {
            echo "HotPic Browser $VERSION_NAME"
            echo
            echo "- Native album gallery with photo and video filters"
            echo "- Full album, photos-only and videos-only ZIP downloads (six connections, HTTP range video downloads)"
            echo "- Built-in Media3 player for MP4, WebM, HLS and DASH"
            echo "- Document-start pop-up, ad and tracker blocking with browsing locked to HotPic domains"
            echo "- Signed with the repository sideload key so APKs update in place"
            echo
            echo "Install HotPicBrowser-$VERSION_NAME-release.apk. Android will ask you to allow installs from this source."
          } > "$notes"
          if gh release view "$TAG" >/dev/null 2>&1; then
            gh release upload "$TAG" dist/* --clobber
          else
            gh release create "$TAG" dist/* --title "HotPic Browser $VERSION_NAME" --notes-file "$notes"
          fi
````

---

## 11. Project documentation

### `AUDIT.md`

````markdown
# 1.37.0 — a deep pass: what the phone feels, made measurable

"Run each action, test UI and smoothness, then fix what you find" needs something that can
actually fail. Two of the three new tools below found defects that reading had missed, so
the order of this release is: the tests, then what they caught.

## New checks (all of them run in CI, all of them can fail the build)

* `tools/check-resources.py` — every `android:name` in the manifest has a class and every
  Activity/Service class is declared; every `R.layout/id/drawable/string/color/style/array`
  exists; every `findViewById(R.id.x)` names an id that is actually in the layout that
  screen inflates (resolved through `<include>`); every `Intent(this, X::class.java)` names
  a declared component. A crash on opening a screen is now a red build, not a phone report.
* `tools/audit-main-thread.py` — parses every Kotlin function that runs on the main thread
  by definition (`onCreate`, `onBindViewHolder`, `getView`, `onScrolled`, `onClick`, …) and
  reports network, DNS, file and bitmap work inside them, unless the body hands the work to
  a thread. Hard rules (`runBlocking`) fail the build; findings are printed with file:line.
* `tools/extractor-test/perf.js` — budgets for the shipped page scripts: a 60-card list, a
  300-item album, the ad guard over 1500 nodes with 20 ad frames, and a search box on a
  page with 500 inputs.

## What the budget test found

**The search script took 344 ms per call on a busy page.** It ran `usable()` — a
`getComputedStyle` walk over every ancestor — and two attribute-selector `closest()` calls
for *every* input before deciding anything. On the site's own pages that is a handful of
inputs and it never showed; on a page with 500 inputs it is a third of a second of the main
thread, once per search. The scoring is split in two now: attributes only (name, id,
placeholder, type, form action) for every input, and the expensive visibility/form checks
for at most six plausible candidates. **344 ms → 7.5 ms**, same results.

## What the audits found

* **A dropped callback locked paging for the whole session.** Every paging entry point
  answers nothing while `feedLoading` is set; nothing ever expired that flag. `Repository`
  now holds it as a 25-second lease (`beginPaging()`), so the next scroll recovers instead
  of the grid silently never growing again.
* **The album pager could be left showing "N / M · loading…" forever** — `loadingAlbums`
  had the same problem, in the screen rather than the repository. It has a watchdog now
  that clears the flag, restores the counter and allows a retry.
* **The album pager leaked a page per album swiped.** `onViewRecycled` removed the holder
  from its map by `bindingAdapterPosition`, which is already `NO_POSITION` at that point —
  so every holder stayed, with its GridView, its adapter and its bitmaps. Removed by
  identity instead.
* **A failed picture in the reader left a spinner over a black page, forever.** The spinner
  was only hidden when a bitmap arrived. It is hidden either way now, the stale picture is
  cleared, and the failure says so in the HUD.
* **The photo grid did five `findViewById` calls and created two listeners per bind.** A
  per-view `Cell` (thumb, play badge, label, two save views) is built once per view and the
  click handlers are installed once; `getPositionForView` resolves the position at tap time.
* **A refresh re-bound every cover.** `AlbumCardAdapter.submit` called
  `notifyDataSetChanged()` whenever the card list was replaced; identical cards are now left
  alone and only changed rows are notified.
* **The downloads screen redrew its whole list several times a second** while one file was
  downloading (progress arrives throttled, but the adapter rebound every row each time).
  Only rows whose entry changed are rebound.
* **`ImageLog` allocated a `SimpleDateFormat` per thumbnail** — a formatter and a locale
  lookup per tile while scrolling. One per thread now, same for `VideoLog`.
* **Coil is gone.** Every picture in the app goes through `Thumbs`; the only Coil use left
  was an `ImageLoaderFactory` that built an OkHttp client nobody called. Removing it drops
  a second image pipeline (and its classes) from an APK whose whole point is being light.

## Checked and found sound

Manifest/resources/ids: 13 declared components, 17 layouts, 113 ids, no misses. No
`runBlocking`, no main-thread network or DNS in any UI method (the two `Thread.sleep` calls
are retry backoffs on worker threads). `ZoomImageView` already sets `scaleType = MATRIX`, so
pinch and double-tap zoom really do move the picture; it reuses one `Matrix` and allocates
nothing per frame.

## Still not tested here

Anything that needs the phone: how a transition looks, whether the site's markup matches
what the extractor expects, real network behaviour. Those stay with the user, and the
Diagnostics screen carries the facts (search box used, CDN host that answered, last video
step) to make a one-line report enough.

# 1.36.0 — the five things that were still broken, and a test suite that can fail

The report was short and complete: bookmarks don't auto-save, the video decoder fails,
thumbs fail, search fails, scrolling stops. None of those turned out to share a cause, so
each one was followed to a specific line. The one thing they *did* share is that nothing
in the build could ever catch them - the page-script suite in CI was marked
`continue-on-error: true`, so it could fail on every run and still ship an APK. That is
fixed first, because it is the reason the same bugs kept coming back.

## Search: there were two copies of the script

1.35.0 hardened the search script inside `SiteEngine` - and the site view
(`BrowserActivity`) kept its own inline copy, which still filled "the first visible text
input on the page". That copy is what the app used whenever the query went through the
site view, and on the upload form the first text input is **Album title**. So the bug
survived the release that claimed to fix it.

Both are gone. There is one file now, `assets/hotpic-search.js`, and it scores candidates
instead of taking the first one: `input[type=search]` 50, a form whose action mentions
search 40, a search-shaped name/id/placeholder 30, `[role=search]`/header/nav 20, a
`.search` container 15. Below 25 nothing is typed at all, and every field inside an
upload/create/edit/settings/account/profile/login page, inside a form with a file input, a
textarea or a multipart body, or labelled title/description/caption/email/password is
refused outright.

Two more search defects went with it:

* `rememberSearchTemplate()` read `feedUrl`, which is empty on a fresh install - so the
  site's real search address was *never* learned, and every search had to guess twelve
  URL shapes. It reads the home page now, retries until it succeeds, takes the form's
  search input rather than its first `hidden` token, falls back to the nav's search link,
  and is written to Settings so a restart keeps it.
* the visibility test used layout metrics (`offsetWidth`, `offsetParent`). A WebView
  reports those as 0 until layout, and `position: fixed` has no `offsetParent` at all - so
  a real header search box was judged invisible. It walks computed styles now, including
  ancestors, so a field in a collapsed panel is still refused.

## Scrolling: a busy engine was reported as "no more albums"

`SiteEngine.nextPage` answered `busy` the moment another job was active, and
`Repository.pageWithEngine` turned *any* empty answer into "No more albums." -
`HomeActivity` then set `listEnded = true` and never asked again. One scroll during
another page read ended the list permanently. Now:

* `nextPage` waits for the engine (12 rounds of 400 ms) before it gives up;
* `busy`/`error` are reported as transient ("Couldn't load more right now.") and never
  end the list;
* `HomeActivity` arms a 20 s watchdog on every feed/page load that clears a `loadingMore`
  or `loadingFeed` flag whose callback never came, and says so, so the next scroll works
  instead of being locked out by a lost callback.

## Thumbs: the CDN choice did a DNS lookup on the UI thread

`Trust.liveCdnHost()` resolved up to six hostnames inline, and it is called from
`Media.playableUrl()` and `Thumbs.variants()` - both on the main thread while a grid
binds. On a network where the numbered CDN names do not resolve, every tile bind blocked
on DNS: the list stuttered, then stalled. Now the choice is read from Settings, refreshed
by a single background probe, and never blocks; a total tile failure triggers one re-probe
for the next attempt. `HostResolver.systemOnly` also caches its answers, including
failures, so a probe is not six fresh lookups.

Tiles addressed by an item *page* (`/i/<id>`) are no longer requested as if they were
pictures, and no longer latched as permanently failed.

## Video: an endless buffer was never a failure

The stall watchdog rescheduled itself every 3 s for as long as the player said
`STATE_BUFFERING`. A clip whose bytes never arrive therefore showed a spinner forever and
never reached any recovery step. Buffering is now allowed 18 s, and then the ladder runs:
other host, then no Referer, then a MIME probe, then the phone's own player - with an
explanation if all four fail.

## Bookmarks: one cancelled save disabled auto-save for the session

`OfflineService.request()` de-duplicated against a `known` set that was only cleared when
a job finished cleanly. A cancelled run, a killed service or a malformed intent left
albums marked "queued" for the life of the process, and every later star was dropped on
the floor - silently, because the toast still said "keeping this album on the phone".
`known` is now cleared when the service is destroyed, a malformed intent no longer stops
the service under the albums queued behind it, `Bookmarks.has/toggle/update/remove` compare
canonical album addresses (`www.`, `hotpic3.cc`, trailing slash), and
`Offline.resume()` runs whenever the app comes back to the front, not only on cold start.

## The guard was hiding the site's own download panel

`hotpic-guard.js` hid `[class*="ad-container"]`, which also matches
`downlo**ad-container**` - so the site's download panel was hidden by the app's own
ad filter. All the generic selectors are token-anchored now
(`[class^="ad-container"], [class*=" ad-container"]`).

## What is actually tested now

`tools/extractor-test` runs the real asset files in jsdom, and the CI job is no longer
allowed to fail quietly:

* `search.js` - 21 checks against an upload form (query refused, title untouched), the
  same upload form behind a real header search box (query goes to the header), a
  `[role=search]` box, an `input[type=search]` with no name, a box with no form, a page
  with no search box, a search-shaped field inside a form that also uploads a file, a
  hidden box, and an empty query. Plus 8 checks on the guard: the download panel and
  album links stay visible while ad containers, `.adsbygoogle`, ad frames and pop-unders
  are removed.
* `run.js` - the existing extractor suite (album page, grid, list page), unchanged.

What is still not tested: anything that needs a phone. The engine's WebView behaviour, the
actual site markup and every question about "does it look right" remain device-only.

# 1.35.0 — search stopped typing into upload forms; sync numbers that mean something

## The search box

`SiteEngine.search` reused whatever page the engine last had, then filled **the first text
input on it**. On the upload form that input is "Album title", so a search typed the query
into somebody's album title and submitted the upload. Two fixes, both needed:

* the search script now only accepts a **recognised search box** — `input[type=search]`,
  `name=q|s|query|keyword|k`, `placeholder`/`aria-label` containing "search", a form whose
  action mentions search, `[role=search]`, `.search`, `#search`, or a header/nav text input
  — and refuses any field inside a form that has a file input, a textarea, a multipart
  enctype or an upload/create/edit/save action, and any field whose own name, id, class or
  label mentions title, description, caption, comment, email, password or username;
* a page whose path is an edit form (`upload`, `create`, `edit`, `new`, `settings`,
  `account`, `profile`, `login`, `register`, `signup`, `submit`) is never reused: the
  engine goes to the front page first. The page checks the same thing in JS, so a stale
  navigation cannot slip through, and the app falls back to URL candidates instead of
  typing.

The bare "first form on the page" fallback is gone; when no proper search box exists the
script answers `none`/`skip` and nothing is typed anywhere.

## "55 changed / 1232 files missing"

Both numbers came from the same mistake: comparing things that are not the same thing.

* **55 changed**: the cached copy holds *resolved* file addresses while a fresh read holds
  *item pages*, so the two lists never matched and every album was reported as changed. The
  comparison now uses the item page (or the address when there is no page): an album that
  did not change reports no change.
* **1232 missing**: the audit looked up each item by its address — which, for an unresolved
  item, is its **thumbnail**, and the thumbnail has a saved *cover* under it. It was
  checking covers, and calling a clip healthy because its poster was on disk. For a
  provisional item the **item page** is now asked first, because the index maps the page to
  the media file. Files are counted as they are: **not on the phone**, or **on the phone but
  unusable** (the second is what gets deleted and re-fetched).
* Sync no longer resolves every item page of every album (`refreshAlbumNow(url, resolve =
  false)`): fifty albums meant a thousand page reads nobody was looking at. The album
  resolves its own pages when it is opened.

The summary says what happened: files checked, files to fetch again (split into "not on the
phone" and "unusable"), copies updating — and, if offline favourites are off, that nothing
is being downloaded and where to turn it on.

# 1.34.0 — favourites sync checks every file

## The gap

"Sync favourites" re-read the album page and compared the *list*. An album whose files were
all present, whose count had not changed, was declared healthy — while one clip inside it
was a saved poster, or truncated, or missing entirely. That is exactly the case the user
reports as "some saved videos don't play", and no album-level check can see it.

## What it does now

Per bookmarked album, after the page is re-read:

1. **Every file the album should have is checked on its own** — `Offline.audit` looks up
   the file, compares its length with the size the index recorded (a file that lost a
   fifth of its bytes is a dropped download), and sniffs its first bytes with `MediaSniff`:
   a clip must be a clip, a picture must be a picture.
2. Anything missing or damaged is **deleted** (`Offline.markBroken`) so the re-save fetches
   that file again, and the album is queued for `OfflineService`.
3. The bookmark card, the offline index and the album's own list stay in step, as before.

An album that was never saved is not audited: its files are not missing, they were never
there.

## Progress

The dialog now has a **determinate bar** — the albums are known before the run starts, so
the run has a real length — and two counters:

* `3 of 12 albums` (bar position);
* `54 files checked · 2 missing or damaged`.

The status line says which album is being read (`Reading: …`) or which is being examined
(`Checking files: …`). The summary at the end adds files checked and files being fetched
again, next to albums changed and offline copies updating.

# 1.33.0 — pagination everywhere, and search that pages

## One source of truth for "more"

`loadMoreFeed()` used to mean "the home list's next page", whoever called it. After a
search, or on a category, that appended **the front page's albums under the wrong list** —
or answered "no more albums" while the list clearly had more. The feed now records what it
is:

| Source | What "more" means |
|--------|-------------------|
| `HOME` | the front list's next page (the site's own `rel=next`, then `?page=N`, `/page/N`) |
| `SECTION` | that section's next page, merged into the section's own cache |
| `SEARCH` | the next page of the search address that answered |
| `VIEW` | a page read in the site view: the engine's scroll, nothing invented |

`install(...)` records the source, and every screen that asks for more — the home grid and
the album pager alike — gets the right answer without knowing which list is on screen.

## The addresses themselves

`pagedVariants(url, n)` builds the candidates, and does the thing the old builder got
wrong: a list address that already carries a query gets `&page=n`, not `?page=n`. The old
code turned `/search?q=x` into `/search?q=x?page=2` — a search for the literal text
`x?page=2`. `?page=`, `?p=`, `/page/n` and `/page/n/` are all offered, in that order, and
the site's own next link always comes first.

## Lists that cannot scroll

A category with eight albums on a tall screen has no scroll gesture, so its "bottom" is
already on screen and no amount of scrolling asked for page two. `maybeLoadMore()` asks for
the next page as soon as a home or section list fits entirely — paging everywhere, not only
on lists long enough to reach their own end.

## Search

* The site's own search form is read at startup (off the main thread), so the first search
  is one request instead of a sweep of twelve guessed addresses.
* The address that answered is remembered as the search's base, together with the site's
  next link: results page like any other list, and "more" continues them instead of
  appending the front page.
* A new query clears the previous search's paging state — the old next page belongs to the
  old query.
* Tag hits remember their tag page as the base too, so a search answered by a tag is
  pageable.
* `lastSearchReport` now logs each "more" page, so Diagnostics shows what the site
  answered.

# 1.32.0 — a second decoder engine, and swaps without flicker

## Video: what "some videos fail" actually was

Three things were being treated as one:

1. **The file is not what its address promised.** A `.mp4` behind `?download=1`, a `.mov`
   that is really an MP4, a clip served as `application/octet-stream`. `MediaTypes` now
   states the type on the media item (from the extension), and when the player still
   refuses, asks the server with a one-byte ranged request and retries with *that* answer.
2. **The in-app player has no demuxer for the container.** AVI, WMV, FLV and anything
   undocumented are now recognised by extension and handed straight to the phone's player
   instead of being fed to a demuxer that can only say "unsupported" after ten seconds.
3. **The phone has no decoder for the codec** (HEVC/AV1 on some devices, odd MPEG-4). A
   decoder error (codes 4001–4101) now goes: probe the real type → retry with it →
   **hand the clip to the phone's own player automatically**, fetched with the right
   referer and opened through the FileProvider. That is a genuinely different engine —
   Stagefright, or whatever the user has installed — and it plays formats the in-app
   decoder list does not contain.

The player also gets an explicit mime on every prepare, which removes the guessing step
entirely for `.ts`, `.mkv`, `.mov`, `.mp4` and playlists.

## Swaps that do not blink

* **Home sections**: the old grid stays on screen, dimmed to 45 %, while the next one is
  read; the new list fades in at 160 ms. Blanking the grid first was the flash.
* **Status panel**: fades in and out (150/130 ms) instead of appearing and vanishing.
* **Album pager**: the header title cross-fades on a swipe, and a page's grid fades in the
  first time its pictures arrive instead of snapping from a spinner to a full grid.
* **Reader chrome**: the top and bottom bars fade (150 ms) instead of `visibility = GONE`,
  which was the hard cut between "controls" and "picture" that read as flicker.
* **Running downloads**: the grid no longer rebinds on every 300 ms progress tick — only
  cells whose state changed are touched. A download used to make the album look like it was
  reloading itself.
* **Album covers**: the home grid used Coil while every other screen used `Thumbs` — a
  second bitmap cache, a second thread pool and a different cross-fade. One loader now.
* Tiles have a press ripple, so a tap is acknowledged before the screen changes.

# 1.31.0 — a grid that fills in, and a play button worth aiming at

## Blank tiles, and the three reasons a cell stayed empty

The screenshots were a video album of eleven dark squares with a play dot, and a photo
album where three cells had pictures and seven were empty.

1. **Thumbnails that were never asked for.** A tile draws `thumbUrl()`: the site's
   `/thumbs/...` preview when the album listed one, the *file* when it did not. The file
   is a multi-megabyte JPEG that the media host often refuses, so nothing appeared. `Trust.thumbVariant` now
   derives the site's own preview from any media address — `/uploads/a/b/x.jpg` →
   `/thumb/x.webp` on the same host — and `Thumbs` tries it after the addresses it was
   given. That single candidate is the difference between a blank cell and a picture.
2. **Videos with no poster.** A clip's preview may be missing entirely. `Thumbs` now takes
   a `frameFrom` address and, as a last resort, grabs one frame with
   `MediaMetadataRetriever` — with the referer header, which this host requires — scales it
   to the cell and caches it like any other picture. Video albums now have pictures.
3. **Albums marked resolved when nothing resolved.** `finishResolving` added the album to
   `resolved` even when *every* item page had failed, so the tiles were never asked for
   again: "wait, or reload the album". An album with provisional items is retried up to
   three times now (2.5 s, 5 s, 7.5 s), and only then written off.

Album reads also moved to their own four-thread pool. Item-page resolution can queue
hundreds of reads; sharing the pool with the album read itself is why opening an album
waited behind the album before it.

## Scrolling, and "repeats of previous contents"

`MediaGridAdapter` was refreshing the whole grid on every merge — and the repository merges
every four resolved pages — which cancelled every thumbnail request in flight and left the
cells showing whatever had been drawn before. Now:

* `update()` rebinds **only** the cells whose picture changed, so a merge cannot disturb the
  rest of the screen;
* every bound cell stores the address it is drawing (`R.id.thumb` tag); a recycled cell
  handed a different file shows the placeholder until that file arrives instead of the
  album that was scrolled away from;
* the extension label on each cell ("JPG", "WEBP") is gone — it is now reserved for a save
  in progress and for a tile with no address yet ("…").

## The play button

* Album tiles: 30 dp → 52 dp, so a video cell says "video" at a glance.
* Player: 34 dp → 76 dp, and it is a **button**: tapping it starts the clip. A tap on a
  paused clip now plays it (a second tap brings the chrome back), instead of the tap being
  swallowed by "show/hide controls".

# 1.30.0 — saved videos that really play, uploaders, and a shorter menu

Four reports, four causes.

## 1. A saved video played as a still picture (`0:00 / 0:00`)

Some item pages answer with the clip's **poster** instead of the clip. That poster is what
got saved, and handing a JPEG/WebP to the player produces the worst kind of failure: the
picture appears, the duration reads `0:00 / 0:00`, a play button sits there, and no error
is ever raised — so nothing recovers.

`MediaSniff` now reads the first bytes of a file and says what it is (MP4/WebM/MKV/AVI/TS/
PS/FLV/Ogg vs JPEG/PNG/WebP/GIF/HEIF). It is used in three places:

* **Reader** — a kept file that is not a video is dropped before the player sees it
  (`Offline.markBroken` deletes it and reopens the album for repair), the item page is
  re-read, and the real clip is fetched from the site. The play button now does this too.
* **`OfflineService`** — a download whose bytes are a picture is deleted instead of being
  indexed as a video, and the album stays incomplete so it is fetched again.
* **`DownloadService`** — the same check before a file is published into `Download/HotPic`,
  reported as "the site sent a picture instead of the video" rather than saved.

A saved file that *fails to play* (not just a picture) now also repairs itself: the file is
discarded and the clip is played from the site. And a new stall watchdog catches the case
the frame watchdog could not see — a player that reaches READY with no duration and no
position, which is what a picture looks like to ExoPlayer.

## 2. "Album still loading" when saving

Two refusals were in the way, both wrong:

* `AlbumPagerActivity.startDownload` answered "This album is still being read — try again
  in a moment" and did nothing when no item was resolved.
* `DownloadFlow.start` dropped every unresolved item (it was guarding against HTML and
  thumbnails being saved as `.jpg`), which left nothing to download and the same answer.

`DownloadService` already reads item pages itself and only saves what resolves, so both
filters now let unresolved items through: the tap always starts, and the count of files
still being read is mentioned in the toast instead of blocking the download.

## 3. An album that opened blank until it was reloaded

`Repository.loadAlbum` served an album entry whose item list was **empty** as if it were an
answer — an entry left behind by a read that had failed. The grid painted nothing, and
"Reload album" (which re-reads the page) appeared to be the fix.

* An empty entry is no longer a cache hit: it is discarded and the page is fetched.
* The album page retries an empty answer **by itself**, twice, through
  `Repository.refreshAlbumNow` (which ignores both the memory and disk copies), showing
  "Reading the album again (n)…". The retry button remains for the third failure.
* Album updates are matched by `Offline.canonical` address, so a trailing-slash difference
  no longer throws away the very notification that would have filled the page.

## 4. Uploader

`AlbumFetcher` reads the profile link the album page carries (`/u/<name>`, `/user/`,
`/profile/`, `rel=author`) into an `Author`, kept in the album payload and in the disk cache.
The byline is now part of the album page's subtitle — `24 files · by name` — and **tapping
it** opens the uploader with *View profile* (a list page in the home grid, like a tag) and
*Copy link*. The same dialog is one menu row away, and the reader's album title does it too.

## Shorter menus

A menu of twelve rows is a menu nobody reads.

* **Album menu** 12 → 8 rows: bookmark · download · save for offline · uploader · tags ·
  details · copy link · reload. "Remove offline copy and un-favourite", "Open album page in
  browser" and "Save the cover" were duplicates of features already present; the two
  diagnostics (album probe, media probe) moved into the details dialog, where a broken album
  is already being looked at.
* **Home menu** 11 → 7 rows: Categories · Site · Sign in · App lock · Favourites · Settings ·
  About. The three favourites rows (sync/export/import) became one **Favourites** row with a
  three-line submenu; the blocked-count chip in the top bar now opens the shield report it
  duplicated; Diagnostics is a button inside About.

# 1.29.0 — favourites that can leave the phone

## What it does

`Favourites` writes the bookmark list in three shapes, offered from **Export** in the
favourites row and **Export favourites** in the ⋯ menu:

| Shape | What it is for |
|-------|----------------|
| `links` | one address per line — pasted into a chat, another browser, anywhere |
| `text` | header plus `title<TAB>address` per line, still readable by a person |
| `json` | the app's own record (`url`, `title`, `cover`, `count`) — the only one that round-trips |

* **Copy** and **Share as text** need no permission at all (clipboard and `ACTION_SEND`).
* **Save as .json / .txt** writes into `cacheDir/exports/` and hands the file over through
  the same `Provided` FileProvider the clips use — a new `exports` path was added to
  `clip_paths.xml`. No `WRITE_EXTERNAL_STORAGE`, no MediaStore, works unchanged from
  Android 8 to 15. The newest export replaces the previous one.
* **Import** reads through `ACTION_OPEN_DOCUMENT`: the app's own JSON, a bare JSON array,
  or plain text (`title<TAB>address` or addresses alone). Anything that is not a site
  address is skipped, so a hand-edited file still imports what it can. `Bookmarks.addAll`
  adds only what is not already saved and reports the count.

Duplicate handling is deliberately on the side of not overwriting: an album that is
already a bookmark keeps its existing card, because that one may carry a better cover or
title than the imported line.

# 1.28.0 — one-tap sync for favourites

## What the user asked for

A single action in the favourites area that updates everything that has been bookmarked.

## What it does

`FavouriteSync` walks `Bookmarks.all()` on its own thread and, for every album:

1. **Re-reads the page** (`Repository.refreshAlbumNow`) — the only way to learn that an
   album gained items, lost them, or renumbered them. This bypasses the cached description,
   replaces the in-memory payload, rewrites the album cache, notifies the screen and starts
   resolving the item pages again.
2. **Rewrites the bookmark's own card** (title, cover, count) so the favourites grid shows
   what the album is now, not what it was when it was starred.
3. **Queues the offline copy for update**, when the album changed, has no copy yet, or was
   saved by an older build (`Offline.needsRepair`). `OfflineService` does the fetching — it
   already knows how to run three at a time with a notification.

## The part that had to be added for "update" to mean update

`OfflineService` used to only ever *add* files. A re-read that found fewer items would have
left the removed ones on the phone forever. `collectMedia` now reports whether it saw the
whole album, and on a complete pass the service calls `Offline.reconcile(albumUrl, names)`,
which deletes the files and index entries the album no longer has (a partial pass — capped
child albums, a cancelled run — never deletes anything).

## Where it lives

* a **Sync all** chip at the front of the row while the grid is showing bookmarks;
* a **Sync favourites** row in the ⋯ menu;
* a progress dialog that can be hidden while the work continues, and a summary at the end
  (albums checked, how many changed, how many offline copies are updating, and the titles
  that could not be read).

# 1.27.0 — playback that fails, saved albums that are older than the feature, and a cover for the lock

## `UnexpectedLoaderException` on every saved clip

`buildPlayer` passed the app's own `OkHttpDataSource.Factory` straight to
`DefaultMediaSourceFactory`, so **every** URI went through OkHttp — including the
`file://` URI a saved album produces. `Request.Builder().url("file:///…")` throws
`IllegalArgumentException`, Media3's loader wraps an unchecked exception as
`UnexpectedLoaderException`, and the user was told "the link may have expired".

Fixed twice over:

* the media source factory now wraps the HTTP source in `DefaultDataSource.Factory`, which
  reads `file://` and `content://` itself and delegates only http(s) to OkHttp;
* `OkHttpDataSource.open` refuses a non-http scheme with a proper `HttpDataSourceException`
  (an `IOException`) and turns a malformed request into the same, so this class can never
  hand the player an unchecked exception again.

## "This clip's address came back as a picture"

Some item pages answer with the clip's poster. The album page still lists the real file at
that position, so `Repository.galleryFileAt(albumUrl, index)` is now consulted before the
error is shown, and again as the last retry after any load failure.

## Saved albums that predate the feature

* `Offline.get` matches albums **canonically** (`hotpic3.cc` and a trailing slash are the
  same album), so a bookmark saved from another host is still found.
* `Offline.resume` queues albums whose files exist but which have no recorded pages or
  covers (`needsRepair`) and re-records them; bookmark albums with no offline copy at all
  are filled in, three per launch.
* A repair pass that cannot reach the site **no longer deletes the album**: the old code
  removed the entry whenever no media came back, which would have thrown away a good
  offline copy on a train.

## The lock's background

`FLAG_SECURE` keeps content out of the task switcher, but the content was still on screen
*behind* the prompt. The home window now starts covered by an opaque layer when the lock is
on, the prompt is drawn over that, and the cover lifts only when the app is unlocked (or
when no prompt is owed). A phone whose sensor disappeared now falls back to the device PIN
through `KeyguardManager` instead of locking its owner out.

# 1.26.0 — a saved album that really plays offline

The files were on the phone in 1.22.0. What was missing was every way of *finding* them
without a network, and that is what this release adds.

## What was wrong

1. **Saved files were only indexed by their file address.** An album's tiles are item
   *pages* (`/i/<id>`) until their file has been read, and the reader reaches those items by
   page. `Offline.localFor()` matched on the file path only, so a tile or a player holding
   `/i/<id>` found nothing — and went to the network, which is the one thing it cannot do.
2. **The reader resolved provisional items over HTTP before playing them.**
   `ReaderActivity.prepare` called `ItemResolver.resolve(page, …)`, an HTTP read; with no
   connection it returned null, playback was handed the `/i/<id>` address, and the screen
   said the clip "came back as a picture".
3. **Covers were never saved.** The service stored `fetched.media` only, so a saved album's
   grid asked the CDN for every tile — blank offline until each tile fell back to its full
   picture.
4. **The album's description lived in the picture cache.** `AlbumCache` writes into
   `DiskCache`, which "clear cache" empties; a favourited album then had its files and no
   list to draw them from, and the page could not be read offline.

## What changed

* `OfflineFile` now records **page**, **poster** (thumbnail address), **title** and the
  saved **cover** file name; the index answers to the file address, the item page and the
  thumbnail address (`rebuildFiles`), with covers kept in their own table so a grid tile
  decodes the small cover rather than the full picture.
* `OfflineService` pairs each file with its page and thumbnail from the album's grid record
  and saves the covers next to the media (`cover-NNN.webp`).
* `Thumbs.fetch` checks the offline copy **before** the media-host rule, because a `/i/<id>`
  page is not a media address but does have a saved picture; `MediaGridAdapter` uses the
  saved page directly instead of asking `Repository.prioritise` (which now also returns
  early when the page is on disk).
* `ReaderActivity.prepare` skips item resolution entirely when the file is local, and
  `startPlayback` looks the file up by address *and* by page.
* `Repository.loadAlbum` falls back to `Offline.albumPayload(url)` when the cached
  description is gone, so a saved album opens and lists itself with no connection at all.

# 1.25.0 — the album that had to be reloaded, and a lock that survives recents

## The reload bug

`PageHolder.load` minted a token on every `bind()` and threw away any answer whose token
had moved on. `ViewPager2` rebinds its pages whenever the adapter's data changes — and the
album list grows by a page while you swipe (`notifyItemRangeInserted`) — so a fetch that
was already in flight came back to a token that no longer matched, was discarded, and the
page stayed on "loading" until the user reloaded it.

Two changes:

1. The answer is now applied whenever **that holder still shows that album** (`card?.url`
   equality), which is the condition that actually matters. Rebinding no longer voids it.
2. A 12-second watchdog re-issues `loadAlbum` if the page is still empty, because a request
   can be lost for reasons that have nothing to do with the token (a dropped connection,
   an engine fallback that never fired). The repository de-duplicates the second ask, so it
   costs nothing when the first one is merely slow.

## The app lock

The lock only ever guarded the home screen's `onResume`. That leaves three real ways past
it, all of which are closed now:

* **Recents restore.** Android recreates the *top* activity of the task after a process
  death. If that was the album screen or the reader, it came back with no prompt, because
  those screens never asked. `AppLock.enforce` now runs on every screen as it starts and
  sends anything that is not the home screen back to home, which asks. The other screens
  are plain `Activity`s and cannot host `BiometricPrompt`, which is exactly why the
  redirect is the right shape.
* **The task switcher.** With the lock on, every window gets `FLAG_SECURE`
  (`AppLock.secure`, applied in the same lifecycle callback): the recents card is blank
  instead of showing the albums behind the prompt, and screenshots/recordings are refused.
  Turning the lock off clears the flag on that window immediately.
* **Links and tags.** A `hotpic.cc/album/...` intent or a tag passed from the album screen
  was started before the prompt was answered, so the app was already on a content screen
  when the system dialog appeared. Both are now held in `pendingLink` / `pendingSection`
  and consumed on unlock.

Also: `ACTION_SCREEN_OFF` arms the lock immediately, so a phone that slept while a system
dialog kept a screen "started" cannot be picked up unlocked.

Unchanged and deliberate: the prompt is the system's own; a dismissal still calls
`finishAffinity()` (fail-closed); below Android 11 the sensor stands alone, because that
combination is the only one the biometric library accepts there.

# 1.24.0 — the audit pass

Nothing new was added. Everything below is a defect found by reading the code, and what
was done about it. Each entry is a real behaviour change, not a tidy-up.

## Fixed

| # | Where | What it was | What it is now |
|---|-------|-------------|----------------|
| 1 | `Repository.loadAlbum` | `AlbumCache.read` parsed up to a few hundred items **on the main thread** on every album open — a stutter on the exact tap that opens it | read on the resolver thread; the cached album is delivered on the handler |
| 2 | `Repository.merge` → `AlbumCache.write` | every merge (now every 4 resolved pages) wrote the whole payload to disk **on the main thread** | single `disk` thread; ordering preserved |
| 3 | `Repository.albums` side tables | `galleryFiles`, `resolved`, `progress` were keyed by album URL and **never removed**: a slow leak of one URL plus a list of file URLs per album browsed | evicted with the album (`forget()`), and `resolved` is capped |
| 4 | `DownloadStore.notifyChanged` | one broadcast **per progress chunk**, and each broadcast made the album grid rebind its visible cells — the grid churned during every download | throttled to one per 400 ms with a trailing update |
| 5 | `DiskCache.trim` | listed and sorted the whole cache directory **on the thread that had just written a file** (a decoder), every 12 s | own single thread, at most every 30 s, never blocking a write |
| 6 | `Thumbs.prefetch` | the album screen calls it on every merge, so the same 120 pictures were queued again and again | in-flight set: one queue per picture |
| 7 | `Repository.prefetchImages` | up to 120 delayed posts per merge, repeated per merge | one queue per picture per 10 s |
| 8 | `DownloadFlow` / album download | tiles whose page had not been read were downloaded anyway: the folder got `.jpg` files that were HTML and `.webp` files that were 200-pixel previews | only real media, never provisional; the screen says how many are ready and how many are still being read |
| 9 | `Repository.detach` | a screen being destroyed removed the shared engine from **whatever** parent it had, including the screen that was still visible | scoped to the caller's own container |
| 10 | `Offline.resume` | ran from `Application.onCreate`, where starting a foreground service can throw on Android 12+, and read the index on the main thread | armed from the home screen (visibly foreground), index read on a background thread |
| 11 | `Offline.add` | rewrote the whole index JSON for **every** file (400 files = 400 growing serialisations) | batched every ten files, flushed before the album is marked finished |
| 12 | `SiteEngine.warmHosts` | warmed `cdn3`, a host that has not resolved since the site moved to `cdn5` | warms `cdn5`, `cdn6` and keeps the old name (a stale entry must never be why a live one is missing) |
| 13 | `ReaderActivity` | unused Coil imports (an image library that is not used at all) | removed |

## Looked at and deliberately left alone

* `Trust.isMediaUrl` accepts any **https** address whose path plainly ends in a media
  extension, and remembers that host. That is wider than an allowlist, and it is the
  behaviour that keeps the app working when the site moves its CDN — an allowlist is what
  blanked every tile in 1.19.0. Only media is fetched this way; pages still have to be
  `isSiteUrl`.
* `minifyEnabled` stays off. R8 on a release the user installs on their only phone is a
  crash risk with no user-visible benefit; the APK is 6.5 MB.
* `Repository.init` still builds the WebView on the main thread, because Android requires
  it there. It is created once per process and moved between screens.
* `MediaGridAdapter` rebinds its visible cells when the download map changes; that is now
  at most 2.5 times a second (finding 4), which is cheaper than a partial-update path for
  a `GridView` would be.
* `HostResolver`'s DNS cache is unbounded by design: the key space is the handful of site
  hostnames.

# 1.23.0 — an album that keeps loading while you scroll

Symptom: "after some scrolling, album files seem doesn't load". Four separate causes, all
in the album screen:

1. **Provisional tiles latched onto a failure.** A tile whose picture had not arrived kept
   `view.tag == key`, and `Thumbs.load` returns immediately when the tag matches — so a
   thumbnail lost to a stall, a drop or a 429 stayed blank *for the rest of the session*,
   however far the user scrolled back. A failure now clears the tag and retries once
   (1.4 s, then 2.8 s); only answers that cannot change (404/410, HTML, an undecodable
   file) are recorded as permanent.
2. **Nothing was merged until the album finished.** `startResolving` collected every page
   and merged once, at the end: for a long album the tail of the grid stayed blank for
   minutes. It now merges every four finished pages, so tiles light up progressively.
3. **A blank tile never asked for its own page.** With no picture, the adapter handed the
   *item page* URL to the thumbnail loader (refused: not media) and then waited for the
   album's own queue. It now calls `Repository.prioritise`, which resolves that page on two
   dedicated threads and merges it straight away.
4. **Burst preloading invited rate limits.** `prefetchImages` fired up to 120 thumbnail
   requests at once; they are now spaced 25 ms apart (capped at 4 s of spread).

Plus the flicker fix that makes the above usable: `MediaGridAdapter.setDataQuietly` and
`samePictures` let a merge replace the model **without** `notifyDataSetChanged` when the
pictures are unchanged, so resolved pages no longer rebind every visible cell.

# 1.22.0 — a favourite is kept on the phone

## What it does

Starring an album (the star on the album screen) now also saves it: every picture and clip
is downloaded into `filesDir/offline/<sha-256 of the album url>/`. That directory is app
private — not in the gallery, not in `Download/`, not readable by any other app, and not
touched by "clear cache" or by the cache limits.

* `Offline` holds one `index.json` (`OfflineAlbum` → files) so "is this media already here?"
  is a map lookup, and matching is done on the **path**, not the host: an album saved while
  `cdn3` was live is still found now that `cdn5` serves it.
* `OfflineService` is a second foreground service next to `DownloadService`, deliberately
  not sharing its code path: three files at a time, `.part` → rename, a `text/html` answer
  is refused (the site answers a missing file with a page, and a page is not a picture),
  and a file already on disk is skipped so a restart continues instead of starting over.
* Reading prefers the local copy everywhere it matters: `Thumbs.fetch` (so the grid, the
  album pages and the reader all use it), `Thumbs.prefetch` skips the network, and
  `ReaderActivity.startPlayback` hands ExoPlayer a `file://` URI.
* The album header shows `Offline · 24 files · 118 MB` (or `Saving…`), the ⋯ menu has *Save
  for offline* / *Remove the offline copy* / *Remove offline copy and un-favourite*, and
  Settings has the switch, the total, a prune for un-favourited albums and a clear-all.
* Un-starring deletes the copy — that is the deal the user asked for: favourite = keep.
* `HotPicApp.onCreate` → `Offline.resume` re-queues anything left incomplete by a kill.

# 1.21.0 — continuous preload, tags that accumulate, a pager that keeps going

## What changed

1. **Two pages of the home list are kept warm.** `pendingPages` is a two-entry queue instead
   of one slot: `loadMoreFeed` consumes the head and tops the queue up, so two presses of
   "load more" append without a request. The grid's scroll trigger stays at five rows.
2. **Wider stylistic preload**: three neighbouring albums per side (was two), eight albums
   warmed on a fresh feed (was five), 120 album tiles instead of 60, and the reader warms
   two pictures ahead plus one behind (was one each way).
3. **The album pager pages earlier and says so**: the trigger is four albums from the end,
   the header reads `n / m · loading…` while it works, a failure is retried after 30 s
   instead of never, and "No more" holds for ten minutes.
4. **Tags accumulate.** `AlbumFetcher` extracts every `/t/` link on an album page
   (`tagsOf`) into `Fetched.tags`, and `Repository.learnTags` merges them into the tag list,
   persists them and de-duplicates by address. Two entry points: a **Tags** chip on the home
   row, and **Tags** in the album ⋯ menu, which asks the home grid to open the chosen tag
   (`HomeActivity.EXTRA_SECTION`, handled on create and on a new intent).

# 1.20.0 — the CDN moved: cdn5 is live, cdn2/cdn3 are gone

## What the 1.19.0 probe found

```
== other names in that zone ==
  kiwi99.space:          104.21.56.225, 172.67.156.62
  cdn5.kiwi99.space:     172.67.156.62, 104.21.56.225     <- live
  cdn6.kiwi99.space:     172.67.156.62, 104.21.56.225     <- live
  cdn1/cdn2/cdn4/img/static/files/media/dl: no answer
== hosts on the page ==
  hotpic.cc          x171
  cdn5.kiwi99.space   x63   /uploads/2026/12/02/.../thumb/0...
```

The site is fine. It moved its storage to **cdn5** and the app was still rewriting every
`/uploads/` path onto **cdn3**, a name that no longer exists. That single hardcoded host in
`Trust.cdnVariant` is what broke thumbnails, album pictures, the reader and downloads at the
same time — not the network, not the resolver, not the referer.

## What changed

1. **`Trust.liveCdnHost()`** — asks the ordinary resolver which of the numbered names still
   answers (cdn5, cdn6, cdn4, cdn1, cdn3, cdn2) and caches the first hit for the session.
   `cdnVariant()` writes `/uploads/` paths onto *that* host.
2. **`Trust.repairCdn(url)`** — rewrites any retired `cdnN.kiwi99.space` address onto the
   live one, keeping the path. Applied where media enters the app (`canonicalMediaUrl`, so
   both fresh and cached albums), in `Thumbs.fetch`, and in `ReaderActivity.startPlayback`,
   so old cache entries and in-flight lists stop pointing at a name that cannot resolve.
3. **Thumbnail candidate order** is now live-CDN first, then the address as given, then the
   site-host copy — the site host answers `/uploads/` with an HTML page, so trying it first
   was a wasted round trip.
4. `== cdn ==` in Diagnostics and in the media probe prints `live cdn host`.

# 1.19.0 — the CDN is gone from public DNS (and what that means)

## What the 1.18.0 probe said

```
fallbacks used: 28, answered: 0
== resolvers for cdn3.kiwi99.space ==
  system: FAILED (UnknownHostException)
  udp 8.8.8.8: no answer      udp 1.1.1.1: no answer      udp 9.9.9.9: no answer
  tls 8.8.8.8: no answer      tls 1.1.1.1: no answer      tls 9.9.9.9: no answer
  https cloudflare-dns.com: no answer   https dns.google: no answer
  https 1.1.1.1: no answer              https 8.8.8.8: no answer
dns hotpic.cc: 172.67.164.31, 104.21.66.199
```

Each of those answered *requests* (a timeout reads as FAILED, not "no answer"), so Google,
Cloudflare and Quad9 all agree: `cdn2.kiwi99.space` and `cdn3.kiwi99.space` have no A record.
`hotpic.cc` resolves normally. The site's pages are up and its storage hostnames are not —
which also explains why the redirect `hotpic.cc/uploads/...` → `cdn2.kiwi99.space` cannot be
followed by any client, in this app or in any browser.

## What this build adds

1. **`HostResolver.siblings(host)`** — the apex of the zone and `cdn1`…`cdn6`, `img`,
   `static`, `files`, `media`, `dl`, each asked with the system resolver and then one UDP
   query. A moved CDN shows up here by name; a zone that no longer exists shows nothing.
2. **`MediaProbe.pageHosts()`** — every distinct host in the album page's HTML with a count
   and a sample path, so a host the app has never tried is visible instead of theoretical.
3. The probe now prints the resolver ladder, the zone walk and the page's host list in one
   report, next to the per-URL HTTP results.

## What cannot be fixed client-side

A name that no public resolver knows cannot be reached by a phone. The honest options are:
wait for the site to repoint its storage, or relay the media through a third-party service.
Relaying someone's browsing through a machine we do not control is a privacy decision, so it
is not done silently here.

# 1.18.0 — the resolver ladder, and evidence instead of one guess

The 1.17.0 media probe reported `DoH fallbacks: 30, answered: 0` for `cdn2.kiwi99.space` and
`cdn3.kiwi99.space`, while `hotpic.cc` resolved normally (172.67.164.31) and even an ad
domain resolved. Two explanations fit that, and they need opposite responses: the resolver
on that connection is lying, or the names no longer exist anywhere. One method cannot tell
them apart, so this build uses four and records each.

## What changed

1. **`HostResolver` now tries, in order:** the system resolver → plain DNS over UDP to
   `8.8.8.8`, `1.1.1.1`, `9.9.9.9` → DNS-over-TLS to the same (port 853) → DNS-over-HTTPS
   (Cloudflare, Google, then both by address). Own wire-format query and answer parser
   (question skipping, compression pointers, A records), 1.2 s UDP and 2 s TLS timeouts,
   results cached 10 minutes and failures 60 seconds. `toString()` is now "HotPic
   resolver", so failures no longer read `HostResolver@e150d35`.
2. **`HostResolver.diagnose(host)`** prints every method separately for one host — system,
   each UDP server, each TLS server, each DoH endpoint — and the media probe appends it for
   the first host the system resolver could not resolve. That is the block that says
   "blocked" or "gone" without another round of guessing.
3. **The reader explains an unreachable host in words**: when the player fails and the
   media host's last lookup came back empty from every method, the panel says so and points
   at the site view, instead of showing `HttpDataSourceException`.
4. The media probe's per-URL `dns` line now uses the system resolver only, so the report
   stays fast; the full ladder is printed once, at the end.

## What the next report distinguishes

* `udp 8.8.8.8: <address>` and the media loads → the ISP's resolver was lying; the fix
  already shipped.
* every method "no answer" for the CDN but `system: 172.67.164.31` for `hotpic.cc` → the
  names are gone from public DNS. Then no client-side resolver can help: the site is
  serving links to a host that no longer exists, and the honest options are a third-party
  relay (a privacy decision, so not done silently) or waiting for the site.

# 1.17.0 — the postmortem the probes made possible

## What the phone's probes showed

```
album: https://hotpic.cc/album/FjyZsjRlbW1Bf    code 200, 232693 bytes in 342 ms
item pages: 14 resolved, all real .jpg/.mp4 names
images:  fail UnknownHostException  (cdn3.kiwi99.space, hotpic.cc)
media probe:
  https://cdn3.kiwi99.space/uploads/.../0-kc8vmwju64nq.jpg
    with referer: FAILED after 8 ms — Unable to resolve host "cdn3.kiwi99.space"
  https://hotpic.cc/uploads/.../0-kc8vmwju64nq.jpg
    with referer: FAILED after 73 ms — Unable to resolve host "cdn2.kiwi99.space"
videos: HttpDataSourceException (code 2001), also after the no-referer retry
```

Pages load; both media hosts do not resolve; `hotpic.cc/uploads/...` redirects to
`cdn2.kiwi99.space`, which also does not resolve. This is not a header problem, a referer
problem, a host allowlist problem or a decoder problem — it is the phone's resolver.

## What changed

1. **`HostResolver` (DNS-over-HTTPS).** A `Dns` implementation for every OkHttp client:
   system resolver first, then `cloudflare-dns.com`, `dns.google`, and the same two by
   address (`1.1.1.1`, `8.8.8.8`) for networks that break their names too. Answers cached
   10 minutes, failures 60 seconds, literal addresses bypass it entirely. Every lookup is
   recorded and printed under `== dns ==` in Diagnostics and in the media probe.
2. **`OkHttpDataSource`.** Media3's `DataSource` over the app's OkHttp client, used by the
   reader in place of `DefaultHttpDataSource`: same cookies, same headers, same DoH, and
   `Range` written from `DataSpec.position/length` so seeking and `MediaCache` keep working.
3. **Thumbnail variants reordered**: the address as given is tried first, the other host
   second. `hotpic.cc/uploads/...` answers with an HTML page on this network, so asking the
   CDN first saves a round trip; where the CDN name does not resolve, the site-host copy
   redirects back to it and works once DoH is in place.
4. **A clip resolved to a picture is refused politely**: a "video" whose address ends in
   `.jpg/.webp` is a preview image; the reader now says so in the issue panel and in
   VideoLog instead of feeding it to the decoder.

## Still unverified

Whether the ISP also blocks TLS to the CDN addresses (SNI filtering) cannot be known from
here: DoH fixes names, not blocked connections. If clips still fail after this build, the
media probe's `== dns ==` block will show whether the name was resolved by DoH or not, and
the failure time (a few ms = blocked before any connection, seconds = timeout).

# 1.16.0 — media that would not load, and updates on a public repository

Reported: *thumb doesn't work, player and photos too* (with a clip failing as
`HttpDataSourceException`), and *the repository is public now, so the updater should work*.

## What changed, and why

1. **The media host allowlist was the likeliest single cause.** `Trust.isMediaUrl` refused
   any host outside `hotpic*.cc/com/net` and `kiwi99.space`. Thumbnails, album pictures,
   the reader and the item resolver all pass through it, so one moved CDN made all of them
   blank at once. An unknown host is now accepted when the address is plainly a media file
   (extension list), and it is remembered; blocked hosts are still refused.
2. **Thumbnails try three requests** — with a referer, again after a dropped connection,
   then with no referer at all — and a picture whose thumb is missing falls back to the
   full file (`MediaGridAdapter`).
3. **The player retries twice**: the other host (site ↔ CDN), then a rebuilt player that
   sends no `Referer` (a 403 on a foreign referer surfaces as `HttpDataSourceException`,
   which looks exactly like a dead link). Flags reset per page, so a broken clip cannot
   loop.
4. **Media probe** (`MediaProbe`, album ⋯ menu → *Why did media fail?*): probes the first
   picture and first clip with/without a referer on both hosts, printing code, type,
   `Server`, `cf-mitigated`, `Location`, the first bytes and any exception name, together
   with `ImageLog`/`VideoLog`.
5. **Updater on a public repository**: the check and the download drop a stored token and
   retry anonymously on 401/403, and the download falls back from the release-asset API to
   the plain `browser_download_url`. `fetchInto` is now one streaming helper used by both
   attempts, so a partial file is never installed (`looksLikeApk` still gates it).

## Still unverified

The sandbox cannot reach hotpic.cc, so the host list and the header behaviour are reasoned
from the code. If anything is still blank, the media probe report names the host, the status
and whether the app refused the address — that is the paste that ends the guessing.

# 1.15.0 — paging from the album screen, a warm next page, a pager probe

## What changed, and why

1. **The next home page is fetched in advance.** `Repository.warmNextPage()` reads the
   page after the last one in the background (the site's own addresses only: `rel=next`,
   `?page=N`, `/page/N`) and keeps it in `pendingPage`; `loadMoreFeed` consumes it without a
   request and warms the following page. The warm page is dropped whenever the list is
   replaced (`install()`) or the feed URL changes while it was in flight, so a section or a
   search can never receive the front page's cards.
2. **The album screen pages too.** Swiping to within two albums of the end of the opened
   list appends the next page (`loadMoreAlbums()`), announcing only the inserted range.
   `AlbumBus.feed` is updated, so the counter and further swipes follow.
3. **Pager probe.** `SiteEngine.pagerReport()` describes the live page's forward controls
   (tag, class, id, text, `rel`, `href`, page/document height) and `PagerProbe` prints that
   next to the plain-HTTP view of the same address, `Perf.summary()` and the remembered
   `pageNumber`/`nextPageUrl`. *Menu → Diagnostics → Pager probe → Copy* is now the way to
   settle a paging complaint without guessing at markup.
4. **Reader preload.** `preloadNeighbours()` fetches the pictures either side of the current
   one at full size when the page settles; album tiles warm up to 60 (was 24–30).

## Still unverified

Sandbox has no route to hotpic.cc and no Android runtime. The pager probe is the report to
ask for if paging still fails: it names every candidate control the page itself exposes.

# 1.14.0 — paging, preloading, animations

Written from the phone reports: *next page doesn't work*, *albums and posts flicker*,
*sometimes files, videos, photos and thumbs don't load*, *tags don't work*, *search
sometimes doesn't work*, and a request for app-wide animations and heavier preloading.

## What changed, and why

1. **Next page: the page is now asked, not guessed.** The HTTP guesses (`?page=N`,
   `/page/N`, a pager `href`) still run first, but when they all answer nothing the hidden
   engine finds the site's own forward control — a `rel=next`/pager link, then a
   load-more-style button, then a scroll for lists that append — and reads the result.
   The method used is recorded in `Perf` as `page-link` / `page-button` / `page-scroll`.
   A section that fails twice is skipped for ten minutes instead of forever, and a list
   that reported "no more" is not asked again on every scroll.
2. **Flicker.** `AlbumCardAdapter` has stable ids and appends a page instead of replacing
   the list, so covers already decoded are never rebound. `AlbumPagerActivity` no longer
   calls `notifyDataSetChanged()` in `onResume`, and a page holder only clears its grid
   when it is bound to a *different* album. Pictures fade in over 130 ms.
3. **Loading misses.** `Http.get` and `Thumbs.fetch` each retry once, 240 ms apart, on a
   dropped connection or a 5xx; a video error retries once on the other host (site vs
   CDN) before the failure panel appears.
4. **Tags and search.** A tag page is a list like any other, now with the engine pager and
   the wider set of single-file routes (`/p/`, `/pic/`, `/post/`, `/watch/`, `/view/`,
   `/photo/`, `/picture/`) so a tag of individual files becomes a grid. Tags are listed on
   the search screen when the field is empty, next to the recent queries.
5. **Preloading.** Thumbnails: 12 decoding threads, 96 MB bitmap cache, 40 covers
   prefetched, 24 pictures per album, five neighbouring albums around the visible one.
   Albums and section lists keep their existing disk caches.
6. **Animations.** One `HotPicWindowAnimations` style on the app theme drives every
   screen: 210 ms slide+fade in, 180 ms reverse out, 180 ms scale for dialogs and the
   site view. Cards ripple. View animations, so input is never blocked.

## Still unverified

All of the above is device behaviour and the sandbox cannot reach hotpic.cc. If a list
still refuses to page, *Menu → Diagnostics* now shows which method was tried
(`page-none`, `page-error`, `page-busy`) and the search probe still reports the exact
address that answered.

# Audit — HotPic Browser 1.5.1

Written after the 1.5.0 release: a pass over every file changed since 1.3.1, plus the
video path end to end, the caches, the settings screen and the release pipeline.
Items marked **fixed** are in 1.5.1.

## What was examined

| Area | Files |
| --- | --- |
| Video playback | `ReaderActivity`, `item_reader_video.xml`, `MediaCache`, `VideoLog` |
| Caches | `DiskCache`, `MediaCache`, `Thumbs`, `Settings`, `AlbumCache` |
| Settings screen | `SettingsActivity`, `activity_settings.xml`, `AndroidManifest.xml` |
| Search | `SiteEngine` (`search`, `submitSearch`, `SEARCH_SCRIPT`), `Repository.trySiteSearch` |
| Structure | `HomeActivity` (chips, feed title), `BrowseActivity`, `activity_home.xml` |
| Downloads | `DownloadService.transfer`, `DownloadFlow`, `DownloadStore` |
| Release | `.github/workflows/android.yml`, `BUILD_VERSION.txt`, README |

## Findings

### Fixed in 1.5.1

1. **Settings screen scrolled but could not reach its last rows.** The `ScrollView` was
   `match_parent` under a header, so it was laid out full-height and the bottom of the
   page fell off screen. Now `0dp` + `layout_weight="1"`. *(found in audit, shipped fix)*
2. **"Clear picture cache" left the decoded bitmaps in memory**, so the grid kept showing
   pictures that were no longer on disk. The clear now also drops the in-memory LRU.
3. **Changing the picture limit did not apply until the next write.** Trimming is
   throttled to avoid listing 40k files on every thumbnail; the settings screen now
   forces one trim when the ceiling changes.
4. **Changing the video limit closed the cache even if a video was playing** (possible
   with picture-in-picture). Playback now holds a use-count, and a close requested while
   in use is deferred to the last release.
5. **File-count ceiling (24 000) capped the cache below its byte budget.** A 1.5 GB
   picture cache needs ~50k small files, so the byte limit never applied. Raised to
   40 000; the byte ceiling is now the one that decides.
6. **A failing video cache could take playback down with it.** Player errors caused by
   the cache now disable it for the session and play straight from the network.
7. **No record of what a failed video actually did.** `VideoLog` now stores the last 14
   playback attempts — URL, every supported video track's MIME/codec/resolution, whether
   a first frame rendered, and decoder path — and the Diagnostics dialog prints it under
   `== video ==`. A screenshot of that dialog is enough to identify a codec problem
   without a debugger.

### Already correct (checked, no change)

- **No `!!` anywhere** in the app sources; the last ones went in 1.4.0.
- **Receiver registration** in `AlbumPagerActivity` uses `ContextCompat.registerReceiver`
  with `RECEIVER_NOT_EXPORTED` — required on Android 14+.
- **Engine callbacks** are wrapped in `try/catch` and `pump()` always runs, so one
  throwing page cannot stall the queue.
- **Download retries** try the original host, the original variant and the CDN variant,
  refuse stream manifests and treat a 0-byte body as a failure.
- **Every layout** has explicit `layout_width`/`layout_height` (CI check, 15 layouts).
- **Version name/code** are baked from `BUILD_VERSION.txt`, the APK badging is verified in
  CI, and every build is signed with the same sideload key so it installs as an update.

### Added in 1.5.2

The reserve item from the 1.5.1 audit: **hand the clip to another app properly.**
ExoPlayer's decoder set is the app's; the system player's is not. The reader's panel now
downloads the media with the correct `Referer` into `cacheDir/clips` and opens it through
a `FileProvider` content URI (with `FLAG_GRANT_READ_URI_PERMISSION`), instead of passing a
remote link the media host would refuse. Progress is shown on the panel itself, a failed
fetch falls back to the remote link, and the clips directory is cleared with the video
cache.

### Added in 1.6.0

**In-app updates.** `Updater` reads `releases/latest` from GitHub, compares the tag with
`BuildConfig.VERSION_NAME` numerically, downloads only the asset ending in
`-release.apk`, refuses anything that is not a ZIP (so a block page or an error document
is never installed), and launches the package installer through a `FileProvider`
content URI with a read grant. `REQUEST_INSTALL_PACKAGES` is declared, and the one-time
"install from this app" permission is detected with `canRequestPackageInstalls()` and
opened for the user when missing — the pending update then resumes when they come back.
The automatic check runs at most every 6 hours, respects **Skip this version**, and can
be turned off in Settings.

### Fixed in 1.6.1

**The update check answered 404.** Not a bug in the request path: this repository is
private, and GitHub deliberately returns 404 (not 403) for anonymous API access to a
private repository so its existence stays hidden. The sandbox's GitHub access is
authenticated, which is why the same URL answered 200 during development — a reminder
that an authenticated check proves nothing about an unauthenticated client.

The updater now sends `Authorization: Bearer …` when a token is configured, translates
404/401/403 into plain English, and points at *Settings → Updates*, where a read-only
fine-grained token can be pasted once (or the releases page opened for a manual update).
The drastic alternative is making the repository public, which removes the need for a
token entirely.

### Fixed in 1.6.2

**A private repository's release asset cannot be downloaded from its web URL.** GitHub
documentation and the upstream bug reports are consistent: for a private repository,
`/releases/download/<tag>/<file>` answers 404 even with a valid token; the asset must be
requested as `/repos/{owner}/{repo}/releases/assets/{id}` with
`Accept: application/octet-stream`, which answers 302 to a short-lived signed URL — and
that signed URL rejects a request carrying an `Authorization` header. 1.6.1 parsed the
release but would have failed at that last step. 1.6.2 keeps the asset id, downloads
through the API, and follows redirects by hand, dropping the header after the first hop.
Public repositories still use the plain download URL.

### Fixed in 1.7.0

**Search returned nothing.** Two separate extraction gaps: item links were only read
inside an album grid, so a search or tag page that lists pictures produced no items at
all; and the page cache (1.2 s) could be filled by the search *form* page before results
arrived. Now any item link on the page is harvested, the cache is reset before every
read, a search page that looks empty is re-read twice, and album titles already on the
phone are matched as a last resort.

**Categories worked "most of the time".** The chips guessed one address each. A section
now tries the printed address, its trailing-slash variant and the `/t/<name>` ↔ `/<name>`
pair, caches whatever answered (5-minute TTL, instant thereafter), and hides a chip that
answered nothing twice instead of failing every time.

**Tags** were never collected; the site's own tag links are now extracted and become
Browse rows and top-bar chips.

**Sign-in.** Android isolates cookie stores per app, so a login in the phone's browser
cannot be imported by anything. A `LoginActivity` WebView on the site's own login page
writes into the same `CookieManager` the engine uses — the session is shared immediately
and persists. Ad blocking runs there too.

Also: the search button moved into the top bar, and saving an access token now re-runs
the update check instead of leaving the old error on screen.

### Changed in 1.13.0 — one album's pictures can no longer appear under another

Two independent causes were found for the two symptoms you reported ("sometimes an album
does not load" and "one album's content goes into another"). Both were real.

**1. Cache files were named by a hash that collides.** `DiskCache` stored each entry as
`String.hashCode() + "-" + key.length`. Every album address has the same length, so any two
album URLs whose 32-bit hash matched shared one file: the first album read was served for
the second. Names are now a SHA-256 of the key. On first run the old `hp` cache directory
is cleared once (a `.schema` marker records the new scheme) — a cache is cheap to rebuild,
a wrong album is not.

**2. A redirected page was read as the album that asked for it.** When the site redirects
an expired or forbidden `/album/<id>` to the home page or to another album, the old reader
parsed whatever came back and labelled it with the requested URL. `Http.Result` now carries
the address finally served; `AlbumFetcher` refuses a page whose album id differs from the
one requested, and `Repository.deliver()` refuses any payload whose album id does not match
— it reports a failure instead of showing the wrong pictures. `AlbumCache.read()` and
`FeedStore.readPage()` also reject a stored copy that belongs to a different address.

**3. Failed albums can be retried in one tap.** The album screen's failure state now has a
**Try again** button (the message still opens the album probe for details), instead of
leaving only a tappable line of text.

Also in this build: cached album pages no longer silently poison each other's entries,
since both the storage name and the stored `pageUrl` are verified before use.

### Changed in 1.12.0 — search that answers with pictures, parallel connections

**Why search was empty, plausibly.** `FeedFetcher` only ever turned `/album/…` links into
cards. A site whose *categories* are album lists but whose *search* answers with single
pictures (`/i/<id>`, `/v/<id>`) therefore returned zero albums for every query, which is
indistinguishable from "no results". Now, when a page lists no albums, its item links
become one-file cards, and tapping one opens the file itself in the app's own viewer
(resolving the item page for the real media, falling back to the site view).

**Three more nets, in order.** Tag pages over HTTP (unchanged, these work), the site's
search addresses over HTTP, albums on the phone — then, if all are empty, the app offers
**Search on the site**: the site's own page is opened in the site view, the query is typed
into its search box, and the address it lands on is captured and stored as
`Settings.searchTemplate`, so the *next* search runs natively over HTTP. That makes the
site itself the diagnose step: what it does is what gets remembered.

**The engine's search box handling is no longer form-only.** The site's header search is an
`input` with no `form`; the old script returned "none" for it and the app read whatever
page was already loaded. It now dispatches Enter on the input, clicks the nearest button,
honours `data-action`, and only then guesses `?q=`. A script-rendered result page also gets
a second read 1.5 s later before the engine is declared empty.

**Parallel connections.** OkHttp was on the default five-requests-per-host ceiling, which
is why thumbnails arrived in queues of five. The app now uses one tuned client
(48 requests, 16 per host, pool of 24 kept for 5 minutes) for pages, images and downloads.
Album downloads save four files at a time (was three), and a file larger than 1.5 MB is
fetched as **three ranges at once** into a temporary file, then copied to the gallery —
`Range` support is probed with a one-byte request first, so servers that ignore ranges get
the ordinary single stream. ZIP downloads now fetch four entries in parallel and write
them into the archive in order.

Both are switchable: *Settings → Download with several connections*.

### Audit — 1.12.0

* `transferSegments` publishes the joined file only after the copy succeeds and discards it
  otherwise; the `finally` block no longer deletes a published file (that bug existed for
  one edit during this build).
* Range offsets are written through `FileChannel.write(buffer, position)`, which is
  thread-safe for positional writes; the range reader verifies it received the whole range
  and fails the part otherwise, so a truncated range cannot pass as a good file.
* `probeTotal` and every range call use the same Referer/User-Agent as the single-stream
  path, because the CDN rejects bare requests.
* The ZIP pool bounds itself to four workers; cancelled downloads cancel queued entries
  instead of leaving threads fetching.
* Item cards are capped at 120 per page and only created when a page has no album links,
  so the home feed cannot accidentally fill with loose pictures.
* Search results remain a view (`persist = false`): they still never overwrite the saved
  home snapshot, and a learned search address is validated with `Trust.isSiteUrl` before
  it is stored.

### Changed in 1.11.0 — real paging, a shorter menu, an app lock

**Paging was the bug behind "only the first page".** The loader read page one over HTTP,
but "load more" still went to the hidden WebView and scrolled it, which a server-rendered
list never answers. Now `FeedFetcher` reads the site's own next-page link (`rel=next`, a
pager link, or the next number in the pager) and each "load more" is a page request; the
numbered guesses (`?page=N`, `/page/N`, `/page/N/`) are the fallback. Sections page the
same way and their page is merged into the cached copy instead of replacing it, so the
grid keeps growing. Scrolling still falls back to the engine for lists that really are
loaded by script.

**The menu is short and has icons.** Search, bookmarks, downloads and refresh already have
buttons, so they left the menu. What is left is: Categories, Site, Shield & filters,
Sign in, App lock, Settings, Diagnostics, About — drawn as icon + label + one-line note
instead of a wall of plain text.

**The bookmark is now a button on the home screen**, left of search, and opens the saved
albums directly.

**App lock.** Optional fingerprint / face / PIN check, off by default, in Settings →
Privacy and in the menu. It arms when the whole app leaves the foreground — not when
moving between its own screens — and a dismissed prompt closes the app rather than showing
the grid.

**Downloads** asked "start?" and then asked files-or-ZIP, which read as if the archive
option did not exist. One question with two answers now; the album menu also carries
"Download this album…".

### Audit — 1.11.0

Fixed while auditing this build:

1. `Repository.remember()` read `sections[working]!!` right after writing it. Replaced with
   a local value: a non-null assertion in the section path is exactly how a future edit
   becomes a crash report.
2. Search had no time bound. Eight candidate addresses, each with a 12 s read timeout,
   could hold a search for over a minute on a bad network. The whole sweep now stops at
   15 s and reports the addresses it tried.
3. "Load more" had the same shape and now stops at the first page that returns albums,
   with a 12 s budget for the guesses.
4. `AppLock` asked for `BIOMETRIC_WEAK or DEVICE_CREDENTIAL`, a combination the library
   only supports from API 30; on Android 8–10 that throws. Older phones now ask for the
   sensor alone, with a Cancel button, and `authenticate()` is wrapped so an OEM that
   claims support and then refuses cannot crash the app.
5. The manifest had no `USE_BIOMETRIC` permission (nor `USE_FINGERPRINT` for API ≤ 28),
   without which the system prompt fails with a `SecurityException`. Added.
6. The album download button asked twice. One question, two answers.
7. `HomeActivity` lost its unused `android.app.Activity` import after moving to
   `FragmentActivity` (needed for the biometric prompt).

Checked and left alone:

* No `!!`, no `GlobalScope`, no network on the main thread; every new HTTP loop is
  budgeted and runs on the resolver executor.
* Receivers and album listeners are still unregistered in `onStop` / `onDestroy`; only
  `HomeActivity` is exported, the download service is not, and it declares
  `foregroundServiceType="dataSync"`.
* ZIP entry names go through `sanitizeFileName` (no `/`, no `..`), each entry is fetched to
  a temporary file first, temp files are deleted, and a failed archive discards its
  pending MediaStore row.
* Bookmarks are album addresses and titles only — no credentials, nothing personal.
  The lock uses the system prompt exclusively; the app only learns yes or no.
* `HomeActivity` declares `configChanges`, so rotating the phone does not recreate it and
  cannot re-trigger the lock prompt.

Still to be confirmed on the phone: which pager shape the site uses. The app follows the
page's own next link first, so either spelling should page.

### Changed in 1.10.0 — search that answers, bookmarks, both download styles

**Search.** The 1.9.0 order was still wrong: it asked the hidden WebView first and only
guessed URLs afterwards, so a wrong guess looked exactly like "no results". 1.10.0 uses
the order the site itself rewards:

1. **Tag pages over plain HTTP.** Categories are read this way and always work, and the
   site is tag driven — a tag whose name contains the query *is* the result set.
2. **Search addresses over HTTP** (`/search?q=`, `/?s=`, `/index.php?s=`, `/t/<slug>`, …).
   The first one that answers with albums wins, and its shape is stored
   (`Settings.searchTemplate`) so the next search is a single request.
3. Albums already on the phone.
4. The hidden engine, last.

Every attempt is recorded and printed in the status panel and `Menu → Diagnostics →
== search ==`, so an empty search says what it tried instead of failing silently.

**Bookmarks.** A star in the album header saves the album (`bookmarks.json` in the app's
own storage); the same star removes it. `Menu → Bookmarks (n)` draws them in the normal
grid, and bookmarks also appear as search suggestions.

**Downloads: both ways.** The album download button now asks once per album:
* separate files — one file per picture/video, three at a time (the old behaviour), or
* one ZIP — every file streamed to a temporary copy and then added to
  `Download/HotPic/<album>.zip`, so a dropped connection can never leave a corrupt entry.

A single-file download skips the question.

### Changed in 1.9.0 — structure on disk, a real search screen

1.8.0 made the network path fast. 1.9.0 makes the app *remember*: the parts of the site
that change slowly are now written to disk and painted before anything is requested.

* `FeedStore` keeps a copy of every list page it has read (`struct:page:<url>`), plus the
  tag list (`struct:tags`) and the section links (`struct:nav`). Opening a section that
  was read before draws from disk first, then refreshes in the background if the copy is
  older than 30 minutes (`FRESH_MS`) — so sections open without a spinner and still
  move forward on their own.
* `Repository.hydrate()` restores tags and nav from disk even when no feed snapshot
  exists, so chips are right on the first frame after a cold start.
* Search is now a screen, not a dialog: tapping the icon (or Menu → Search) opens a
  focused field with the keyboard already up and the recent queries listed beneath it.
  Typing filters tags and albums already on the phone instantly; the first row always
  offers the site search for the typed text. A query that matches one of the site's tags
  goes straight to that tag page, and the engine now types into the site's own header
  form on the page it has already loaded instead of guessing a `/search` route.
* When a search comes back empty because the site wants an account, the status panel
  offers **Sign in** instead of only a retry.

Media caching was already there and stays: pictures/album JSON 1.5 GB, video 2 GB,
thumbnails 6 threads with a 48 MB bitmap cache. Nothing in 1.9.0 reduces it.

### Changed in 1.8.0 — speed

The honest summary of why the app felt slow: every list page went through the hidden
WebView, which costs a navigation, a 650 ms settle and a script injection before the
first card exists — while the pages themselves are plain server-rendered HTML.

* `FeedFetcher` parses the home feed and section pages with Jsoup over HTTP; the engine
  is now only the fallback for script-rendered pages (albums already worked this way via
  `AlbumFetcher`).
* `FeedStore` keeps the last feed on disk, so a cold start shows the grid immediately and
  refreshes behind it — no spinner on launch.
* Settle delay 650 → 420 ms, scroll step 420 → 300 ms, thumbnail threads 4 → 6, bitmap
  cache 24 → 48 MB, section pages cached for 5 minutes.
* `Perf` records the average time of each path and prints it in Diagnostics under
  `== speed ==`, so the claim can be checked on the device instead of believed.

### Open — needs the phone

1. **Does a video from `/album/FjyZsjRlbW1Bf` now show a picture?** Three paths exist:
   surface attach (fixed in 1.5.0), automatic software-decoder retry, and the
   "can't decode / another app" panel. Which one you end up in tells us the cause:
   - picture appears → surface was the bug;
   - picture appears after a second or two with "No picture — trying software decoding"
     → the hardware decoder was the bug;
   - the panel appears → the file's video track cannot be decoded on that phone at all,
     and `== video ==` in Diagnostics names the codec.
2. **Search relevance** — the query is now typed into the site's own box, so the results
   should match what the site shows. Whether the site's search is any good is a separate
   question; a query that returns nothing on the site will return nothing here.
3. **Cache behaviour on a full-ish phone** — 1.5 GB + 2 GB is a lot on a 32 GB device;
   both limits are adjustable and the system may still reclaim `cacheDir`.

### Known limitations

- `MediaCache` stays open for the life of the process; closing it is only needed when the
  size limit changes, which is exactly the case handled above.
- Album descriptions and pictures share one disk directory, so clearing the picture cache
  also drops the cached album listings (they are re-read on the next open).
- The site's own search page is a guess if the navigation does not advertise one
  (`/search`); the older URL candidates remain as fallback.
````

### `README.md`

```markdown

```

### `hotpic-browser-android/README.md`

````markdown
# HotPic — Android client

Native Android app (Kotlin, no Compose) that reads hotpic.cc with a hidden engine and
draws everything itself: album feed, album pages, player, downloads. See the
[repository README](../README.md) for features and installation.

## Architecture in one minute

```
                 ┌───────────────────────────────────────────────┐
   hotpic.cc ───▶│ SiteEngine (hidden WebView, never rendered)    │
                 │  • document-start guard + page introspection   │
                 │  • AdBlocker / Trust request policy            │
                 │  • scroll harvesting for lazy/infinite lists   │
                 └──────────────────┬────────────────────────────┘
                                    │  __hotpicPage() -> JSON
                                    ▼
                 ┌───────────────────────────────────────────────┐
                 │ Repository (main thread)                       │
                 │  • home feed (AlbumCard list)                  │
                 │  • album LRU + neighbour prefetching           │
                 │  • thumbnail prefetch through Coil             │
                 └──────┬───────────────────────┬─────────────────┘
                        │                       │
             HomeActivity               AlbumPagerActivity
        (RecyclerView cover grid)   (ViewPager-style horizontal pager)
                        │                       │
                        │            ReaderActivity (photos + Media3)
                        │                       │
                DownloadsActivity ◀── DownloadStore ── DownloadService (per-file)
```

* **`SiteEngine`** is the only component that loads a web page, and it is never visible.
  Its WebView is moved into a hidden host view of whichever screen is in front, because
  layout-sensitive page scripts (lazy images, scroll handlers) need a real window. It
  executes `hotpic-page.js` on every page and returns JSON; navigation is limited to
  HotPic hosts and every request passes `AdBlocker`.
* **`hotpic-page.js`** collects album cards (cover, title, count), the site's own nav
  links, media (JSON-LD, DOM attributes, CSS backgrounds, inline JSON, meta/preload) and
  item-page links, and merges thumbnail variants. `__hotpicScroll()` drives lazy loading.
  `tools/extractor-test` covers it off-device.
* **`Repository`** keeps the feed, an access-ordered album cache and in-flight request
  sharing. `prefetchAround(index)` warms the neighbours so a swipe usually paints
  instantly; Coil gets the first thumbnails ahead of time.
* **`ReaderActivity`** owns a single ExoPlayer built with a
  `DefaultHttpDataSource` carrying the HotPic `Referer`/UA (the CDN rejects bare
  requests), and a `ZoomImageView` per photo page with pinch, double-tap and swipe-down.
  `GestureOverlay` handles tap/double-tap/seek/brightness/volume on video.
* **`DownloadService`** writes one file per item into `Download/HotPic/<album>/`
  (MediaStore on Android 10+, plain folder before that), three workers in parallel, with
  progress and cancellation; `DownloadStore` broadcasts its state to the Downloads screen.
* **`BrowserActivity`** is a locked-down site view for pages without a native screen.

## Security / privacy model

* Pages: only `*.hotpic.cc`, `*.hotpic3.cc`, `*.hotpic.com/.net`, `*.kiwi99.space`
  (`Trust.isSiteHost`). Everything else is cancelled at navigation time.
* Media: HTTPS only, same host family, plus CDN hosts that actually served media during
  this session and are not on the blocklist. Every media request carries an app-supplied
  referer and user agent.
* No file:// or content:// access for the WebViews, no third-party cookies, mixed content
  blocked, geolocation/camera/mic prompts denied, JS dialogs auto-dismissed.
* The engine's JS bridge is a single no-op `post(String)`; the app reads page data by
  evaluating its own script, not by trusting page callbacks.
* Nothing is stored except the app's own cache while a download is in progress, and no
  credentials or login state are persisted by the app itself.

## Building

```bash
gradle assembleDebug
gradle assembleRelease \
  -PhotpicKeystoreFile=signing/hotpic-ci-keystore.p12 \
  -PhotpicKeystorePassword=hotpicci -PhotpicKeyAlias=hotpic -PhotpicKeyPassword=hotpicci \
  -PappVersionName=1.1.0 -PappVersionCode=2
```

* JDK 17, Gradle 8.9, Android SDK 35 (`platforms;android-35`, `build-tools;35.0.0`).
* Release falls back to the debug signing key when no keystore property is supplied, so a
  local release build always installs.
* `isMinifyEnabled` is false on purpose: JavaScript evaluation and Media3/Coil are happier
  unshrunk. If you enable R8, keep the rules in `app/proguard-rules.pro`.
* Version: `BUILD_VERSION.txt` (line 1 = `versionName`, line 2 = `versionCode`), overridable
  with `-PappVersionName` / `-PappVersionCode`.
* Dependencies: AndroidX core/webkit/recyclerview/viewpager2/swiperefreshlayout, OkHttp,
  Coil, Media3 (exoplayer, exoplayer-hls, ui).

## Testing

The page engine is the only piece that can run off-device:

```bash
cd ../tools/extractor-test
npm install
node run.js
```

* `fixtures/album.html` — synthetic album page: JSON-LD, `data-*`, CSS backgrounds,
  inline JSON with escaped slashes, HLS manifest, OG image, thumbnails and junk images.
* `fixtures/list.html` — synthetic home page: album cards (dedupe by URL, cover from
  `src`/`data-src`, counts) and the site nav.

CI runs this suite before building.

## Known device notes

* **Xiaomi / MIUI, Samsung One UI**: set battery usage to *Unrestricted* and allow
  autostart, otherwise long downloads can be frozen when the app leaves the foreground.
* Android 13+ asks for notification permission; it is only needed for download progress.
* Android 9 and older ask for storage permission once, before the first download.
* The app is sideload-only (`cc.hotpic.browser`), so "Install unknown apps" must be
  allowed for whatever app opens the APK.

## Not supported on purpose

* Ripping HLS/DASH playlists into files (they play, they do not download).
* Crawling other sites, bypassing logins/DRM/anti-bot, or re-hosting content.
* Persisting cookies for third parties or injecting arbitrary user scripts.
````

---

## Binary files (not pasted)

| path | bytes | what it is |
|---|---|---|
| `hotpic-browser-android/signing/hotpic-ci-keystore.p12` | 2,688 | APK signing keystore (alias `hotpic`) |
