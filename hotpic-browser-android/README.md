# HotPic Browser — Android client

Native Android app (Kotlin, no Compose) that turns HotPic album pages into a clean
gallery, a downloader and a video player. See the [repository README](../README.md) for
features and installation.

## Architecture in one minute

```
                 ┌──────────────────────────────────────────┐
 Album page ───▶ │ MainActivity (WebView)                    │
                 │  • document-start guard + extractor JS    │
                 │  • AdBlocker / Trust request policy       │
                 │  • records every media request            │
                 └───────────────┬──────────────────────────┘
                                 │  HotPicNative.post(json)
                    (DOM + JSON-LD + captured requests)
                                 ▼
                 ┌──────────────────────────────────────────┐
                 │ AlbumBus → AlbumActivity                  │
                 │  • grid, All / Photos / Videos filters    │
                 │  • Full / Photos / Videos ZIP             │
                 │  • long-press: save, copy, resolve HD     │
                 └──────┬─────────────────────┬──────────────┘
                        │                     │
              ViewerActivity          DownloadFlow → SAF
       (ZoomImageView / Media3)              │
                                    DownloadService (foreground)
```

* **`MainActivity`** is the only place that touches the network through a WebView. It
  hands `AlbumPayload` objects to the gallery through the in-process `AlbumBus` so no
  activity transaction ever carries megabytes of JSON.
* **`hotpic-extract.js`** runs inside the page (top frame only, HotPic hosts only) and
  posts a validated-by-construction payload to the `HotPicNative` bridge. Kotlin
  re-validates every host with `Trust` before anything is shown or downloaded.
* **`hotpic-guard.js`** is registered with `WebViewCompat.addDocumentStartJavaScript`, so
  the pop-up stubs and CSS ad filter exist before the page's first script. When the
  WebView does not support document-start scripts, both assets are injected on
  `onPageStarted` instead.
* **`DownloadService`** is a `dataSync` foreground service: six connections, HTTP Range
  for videos, streamed to cache, store-only ZIP, cancel action.
* **`ViewerActivity`** uses Media3/ExoPlayer for video (MP4/WebM/HLS/DASH) and a
  hand-written `ZoomImageView` for photos.

## Security / privacy model

* Pages: only `*.hotpic.cc`, `*.hotpic3.cc`, `*.hotpic.com/.net`, `*.kiwi99.space`
  (`Trust.isSiteHost`). Everything else is cancelled at navigation time.
* Media: HTTPS only, same host family, plus CDN hosts that actually served media during
  this session and are not on the blocklist.
* No file:// or content:// access for the WebView, no third-party cookies, mixed content
  blocked, geolocation/camera/mic prompts denied.
* The JS bridge exposes exactly one method (`post(String)`); it can only open the gallery
  and never reads or writes files.
* Nothing is stored except the app's own cache while a download is in progress, and no
  credentials or login state are persisted by the app itself.

## Building

```bash
gradle assembleDebug
gradle assembleRelease \
  -PhotpicKeystoreFile=signing/hotpic-ci-keystore.p12 \
  -PhotpicKeystorePassword=hotpicci -PhotpicKeyAlias=hotpic -PhotpicKeyPassword=hotpicci \
  -PappVersionName=1.0.0 -PappVersionCode=1
```

* JDK 17, Gradle 8.9, Android SDK 35 (`platforms;android-35`, `build-tools;35.0.0`).
* Release falls back to the debug signing key when no keystore property is supplied, so a
  local release build always installs.
* `isMinifyEnabled` is false on purpose: the JavaScript bridge is reflection-based and
  Media3/Coil are happier unshrunk. If you enable R8, keep the rules in
  `app/proguard-rules.pro`.
* Version: `BUILD_VERSION.txt` (line 1 = `versionName`, line 2 = `versionCode`), overridable
  with `-PappVersionName` / `-PappVersionCode`.

## Testing

The extractor is the only piece that can run off-device:

```bash
cd ../tools/extractor-test
npm install
node run.js
```

`fixtures/album.html` is a synthetic album page covering JSON-LD, `data-*`, CSS
backgrounds, inline JSON with escaped slashes, HLS manifests, thumbnails and junk images.
CI runs this suite before building.

## Known device notes

* **Xiaomi / MIUI, Samsung One UI**: set battery usage to *Unrestricted* and allow
  autostart, otherwise long downloads can be frozen when the app leaves the foreground.
* Android 13+ asks for notification permission; it is only needed for download progress.
* The app is sideload-only (`cc.hotpic.browser`), so "Install unknown apps" must be
  allowed for whatever app opens the APK.

## Not supported on purpose

* Ripping HLS/DASH playlists into files (they play, they do not download).
* Crawling other sites, bypassing logins/DRM/anti-bot, or re-hosting content.
* Persisting cookies for third parties or injecting arbitrary user scripts.
