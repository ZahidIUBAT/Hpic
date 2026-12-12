# HotPic Browser

A fast, dark, touch-first Android reader for [hotpic.cc](https://hotpic.cc) albums — built
for browsing albums, keeping them offline, and playing their videos without the ad
and pop-up circus that usually comes with them.

| | |
|---|---|
| **App** | `cc.hotpic.browser` · min Android 8.0 (API 26) · targets API 34 |
| **Source** | [`hotpic-browser-android/`](hotpic-browser-android) |
| **Build** | GitHub Actions → signed APK + versioned source archive ([workflow](.github/workflows/android.yml)) |
| **Latest** | Actions → *Build HotPic Browser APK* → run artifacts, or the newest **Releases** entry |

## What it does

### Browse
* Clean WebView shell: address pill, back/forward history, reload, thin progress line,
  bottom bar (Home · Album · Download · Shield) and a floating blocked-counter chip.
* Dark UI (#0A0A0E / #FF3B6B) with no chrome of its own to get in the way.
* Browsing is intentionally **locked to HotPic domains** — the address dialog rejects
  anything else, and off-site redirects are counted and cancelled.
* Desktop/mobile user-agent switch in the overflow menu.

### Collect
* One tap on **Album** (or the page's own ↓ badge) scrapes the album into a native
  gallery: schema.org JSON-LD, live DOM (`img`, `video`, `source`, `data-*`, CSS
  backgrounds), inline JSON blobs, `og:`/`twitter:` meta — merged with every media
  request the WebView actually made while loading.
* Thumbnail variants (`_thumb`, `300x300`, `_small`, `preview`) collapse into one
  entry; video posters are not listed as separate photos; `/static/`, logo and icon
  images are filtered out.
* **Resolve full resolution** follows the album's item links and swaps in the original
  file when the item page advertises one.

### Keep
* **Full album**, **Photos only** and **Videos only** — all three modes are always one
  tap away in the gallery footer, plus per-file *Save* from the long-press menu.
* Six HTTP connections total, streamed to cache (never held in memory), then written to
  the document you pick in the system file picker (SAF) — no storage permission needed.
* Videos use validated 4 MiB HTTP ranges when the CDN supports `Range`, otherwise a
  single streamed GET. Automatic CDN fallback for `/uploads/` paths.
* Store-only ZIP with ordered names (`001_photo.jpg`) and a foreground notification with
  live progress and a **Cancel** action.

### Watch
* Native **Media3 (ExoPlayer)** viewer: MP4, WebM, HLS (`m3u8`) and DASH, built-in
  seek bar, playback speed, and a full-screen photo viewer with pinch/double-tap zoom.
* Tap the left/right third of a photo to page, the middle to hide the chrome.

### Block
Pop-ups are attacked from four directions at once:

1. **Document-start JS** (`addDocumentStartJavaScript`) that stubs `window.open`,
   `alert`, `confirm`, `print`, kills `beforeunload` traps and injects a CSS filter for
   ad slots — it runs *before* the page's own scripts.
2. **No new windows**: `setSupportMultipleWindows(false)`, `onCreateWindow → false`,
   `target=_blank` navigations are absorbed by the in-app history.
3. **Native request filter**: 127 curated ad/tracker/pop-under hosts plus third-party
   `text/html` frames are answered with an empty 204, using a curated offline list — no
   EasyList download, so it works offline and cannot fail open.
4. **Navigation guard**: off-site links, `intent://`, `market://` and `tg://` redirects
   are cancelled, JS dialogs are auto-dismissed, geolocation/camera/mic prompts denied,
   third-party cookies off, and any non-media download is refused.

The Shield dialog shows blocked requests, blocked pop-ups, top hosts and a live on/off
switch.

## Install

1. Grab `HotPicBrowser-1.0.0-release.apk` from
   [Releases](https://github.com/ZahidIUBAT/Hpic/releases/latest), or open
   **Actions → Build HotPic Browser APK** and download the `hotpic-apks-*` artifact.
2. Install `HotPicBrowser-<version>-release.apk` (Android will ask to allow installs from
   this source).
3. Optional: set the app's battery usage to *Unrestricted* on MIUI/One UI so long album
   downloads are not frozen in the background.

Every CI build is signed with the same sideload key, so newer builds install over older
ones. The key lives in `hotpic-browser-android/signing/hotpic-ci-keystore.p12` (password
`hotpicci`, alias `hotpic`) and is **only** meant for this kind of personal sideload
distribution — supply your own keystore through repository secrets for anything else
(see below).

## Build it yourself

```bash
cd hotpic-browser-android
gradle assembleDebug          # or ./gradlew after `gradle wrapper`
# signed release with your own key:
gradle assembleRelease \
  -PhotpicKeystoreFile=/abs/path/release.p12 \
  -PhotpicKeystorePassword=... -PhotpicKeyAlias=... -PhotpicKeyPassword=...
```

Requires JDK 17, Android SDK 35 and Gradle 8.9. `BUILD_VERSION.txt` holds
`versionName` on line 1 and `versionCode` on line 2; the version can also be overridden
per run (`-PappVersionName=… -PappVersionCode=…`) or through the workflow's dispatch
inputs.

### Automation

`.github/workflows/android.yml` runs on pushes to `main`, pull requests, `v*` tags and
manual dispatch:

* **js-tests** — jsdom suite for the album extractor (`tools/extractor-test`).
* **build** — resolves the version, sets up JDK 17 + Gradle 8.9 + Android SDK 35,
  prepares the signing key (repository secret if present, otherwise the bundled sideload
  key), assembles debug **and** release, verifies package/version with `aapt dump
  badging` and `apksigner verify`, writes `SHA256SUMS.txt`, packages
  `HotPicBrowser-v<version>-Source.zip`, and uploads both artifacts.
* **release** — on a `v*` tag, publishes the APKs, checksums and source archive to a
  GitHub Release.

Optional secrets for a private key (all four):

| Secret | Meaning |
|---|---|
| `HOTPIC_KEYSTORE_BASE64` | base64 of your `.p12`/`.jks` |
| `HOTPIC_KEYSTORE_PASSWORD` | store password |
| `HOTPIC_KEY_ALIAS` | key alias |
| `HOTPIC_KEY_PASSWORD` | key password |

Releasing is then just:

```bash
git tag v1.0.1 && git push origin v1.0.1
```

The generated source archive matches the layout expected by the standalone
"build from a versioned source ZIP" workflow, so the same project can also be built in a
separate repository by dropping `HotPicBrowser-v*-Source.zip` at its root.

## Honest limitations

* Media URLs come from what the page and its item pages expose. If an album only streams
  through an encrypted or obfuscated player, it will not appear; HLS/DASH manifests are
  played natively but are not ripped into files (the ZIP skips them and says so).
* The ad list is curated, not a full EasyList engine, and blocking is deliberately strict:
  some legitimately embedded third-party widgets will not load.
* Full-resolution resolving is heuristic; if the item page has no larger copy the
  original grid URL is kept.
* A ZIP is written after all downloads finish, so both the temporary copies and the
  final archive need free space, and ZIP32 limits apply to gigantic albums.
* Nothing here bypasses logins, paywalls, DRM or anti-bot checks, and no credentials are
  stored. Download only what you are allowed to keep.

## Layout

```
.github/workflows/android.yml         CI: build, verify, package, release
hotpic-browser-android/
  BUILD_VERSION.txt                   version name / code
  signing/hotpic-ci-keystore.p12      shared sideload key (see above)
  app/src/main/assets/
    hotpic-guard.js                   document-start pop-up/ad guard
    hotpic-extract.js                 album media extractor
  app/src/main/java/cc/hotpic/browser/
    MainActivity.kt                   WebView shell, blocking, capture, hand-off
    AlbumActivity.kt                  native album grid, filters, downloads
    ViewerActivity.kt                 photo zoom + Media3 player
    DownloadService.kt                six-connection downloader + ZIP writer
    SiteScan.kt                       item-page full-resolution resolver
    AdBlocker.kt / Trust.kt           request policy
    Media.kt / DownloadFlow.kt / Ui.kt / ZoomImageView.kt / HotPicApp.kt
  app/src/main/res/                   dark theme, layouts, icons
tools/extractor-test/                 jsdom suite for the extractor
```
