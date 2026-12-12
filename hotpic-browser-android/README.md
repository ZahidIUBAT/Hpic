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
