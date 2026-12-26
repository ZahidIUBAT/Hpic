# HotPic

A native Android app for [hotpic.cc](https://hotpic.cc) albums: covers on the home
screen, an album grid you can flick through, your own photo/video player, and downloads
that land as plain files in a folder — without the ad and pop-up circus.

Version 1.1 is a real app, not a browser in a window. There is no address bar, no web
page on screen, and no "site chrome" to fight with: a hidden engine reads the site and
every pixel you touch is drawn by the app.

| | |
|---|---|
| **App** | `cc.hotpic.browser` · min Android 8.0 (API 26) · targets API 34 |
| **Source** | [`hotpic-browser-android/`](hotpic-browser-android) |
| **Build** | GitHub Actions → signed APK + versioned source archive ([workflow](.github/workflows/android.yml)) |
| **Latest** | [Releases](https://github.com/ZahidIUBAT/Hpic/releases/latest) |

## What it does

If an album cannot be read, its message is tappable and opens an **album probe**: the
HTTP status, page title, which selectors matched, the links that were found and the
start of the body, all copyable — so a broken album can be diagnosed without guessing.

Album pages are read as plain HTML (server-rendered, so nothing waits on the hidden
WebView), which is why albums open even while the engine is busy elsewhere. Their
grids only carry thumbnails, so the app reads every `/i/<id>` and `/v/<id>`
item page the grid links to and pulls the real file from the download button, the
main image or the video player. Media that HotPic lists on its own host under
`/uploads/` is fetched from the CDN mirror (`cdn3.kiwi99.space`) with the album page
as `Referer`, because the CDN rejects a bare referer.

### A native home screen
* A dark two-column grid of album covers — title, cover and file count, nothing else.
  Pull down to refresh, scroll to the end to load more, and the site's own section links
  (Albums / Latest / Random / …) appear as chips along the top.
* Tapping a card opens the album pager. Nothing is opened "in a browser", ever.

### Instant album switching
* Albums live side by side in a horizontal pager: swipe once per album.
* The album you are on pre-loads its neighbours (data *and* thumbnails), and the pager
  keeps the last two dozen albums in memory, so going back and forth is immediate — no
  spinner, no reload.
* Each page filters itself: **All / Photos / Videos**, with the footer offering
  **Full album**, **Photos only** and **Videos only** downloads for that page.

### Its own player
* Photos: pinch zoom, double-tap zoom, swipe between items, swipe down to close.
* Videos: Media3 with the app's own referer/user-agent, so the CDN actually serves the
  stream. Tap for controls, double-tap left/right to jump 10 s, drag sideways to seek,
  drag up/down on the left half for brightness and the right half for volume, plus speed
  cycling (0.5×–2×) and picture-in-picture.
* Images pre-fetch a couple of items ahead, so swiping through a long album stays smooth.

### Playback and repair notes

* The player's data source is wrapped in `DefaultDataSource`, so a **file on the phone**
  (`file://`, a saved album) is read by the file source and only http(s) goes to the app's
  OkHttp source. Before this, a saved clip was pushed through an HTTP client, which threw
  `IllegalArgumentException` and reached the user as `UnexpectedLoaderException`.
* When a clip's item page answers with its **poster** instead of the clip, the reader plays
  the file the album page itself listed for that position (`Repository.galleryFileAt`)
  before it reports a failure, and tries that file as a last resort after a load error.
* Saved albums from older builds are **repaired** on the next start: pages and covers are
  re-recorded and covers downloaded, without touching the files already there (a repair
  that runs with no connection keeps the album exactly as it was). Bookmarks made before
  offline saving existed are filled in, three per launch.

## Performance notes

* An open album never waits to be reloaded: the answer to "read this album" is applied
  for as long as that album is the one on screen, and if nothing has arrived after twelve
  seconds the request is simply asked again (the repository de-duplicates it).
* Album descriptions are read from and written to disk on a dedicated thread — opening an
  album no longer parses a few hundred items on the main thread, and a merge no longer
  writes `200 KB` of JSON there either.
* Thumbnail cache trimming runs on its own thread, at most every 30 s; it used to walk a
  directory of tens of thousands of files on a decoder thread.
* Download progress is broadcast at most 2.5 times a second (with a trailing update), and
  a picture is queued for preloading at most once every 10 s, however often an album is
  merged.
* The album cache is an LRU of 24 albums, and its side tables (gallery files, resolved
  pages, progress) are dropped with the album they belong to.

## Downloads and offline

Two different things, on purpose:

* **Download** (`Download/HotPic/<album>/`, or one ZIP) puts files where the gallery and
  every other app can see them. That is an export.
* **Favourite** keeps the album for the app alone, in `filesDir/offline/`. It is not a
  cache — the app never trims it — and it is skipped by "clear cache". Toggle the behaviour
  in Settings ("Keep favourited albums on the phone"), where the total size is shown along
  with *remove un-favourited copies* and *remove every copy*.

## Downloads that are just files
* Chooses a set (full album, photos only, videos only, or a single item) and saves each
  picture/video as its own file, three at a time, into
  `Download/HotPic/<album>/`.
* No ZIP is built by default: the first files are usable while the rest are still
  arriving. (A `.zip` is only produced if you explicitly ask for the archive via the
  site's own link.)
* MediaStore on Android 10+, a plain folder on older versions, with live per-file
  progress on the Downloads screen, a cancel action, and a notification when it finishes.

### Blocking that stays on
* A curated host denylist plus path rules, applied to the engine *and* the optional site
  view; pop-ups, `intent://`/`market://`/`tg://` redirects and off-site navigation are
  cancelled and counted.
* A document-start guard script runs before page scripts and strips the usual overlays.
* The counter chip on the home screen and the Shield dialog show what was stopped.

### Still there for odd pages
Some corners of the site (account pages, a random page) have no native screen. A locked
site view is one menu tap away, and it can only ever show HotPic domains.

### Album screen
* Tiles carry their own save state: a thin progress bar and `42%` / `SAVED` / `FAILED`
  badge, updated live from the download service.
* `Photos only` / `Videos only` is remembered between albums and between launches.
* Album details (author, tags, counts, the page's description) and a copiable probe
  are in the ⋯ menu.

### Home screen
* **Browse** chip and menu entry: every section and tag route the site exposes, plus
  **Most played**, and the feed header names the section you are in (the active chip
  stays lit).
* Category chips — Videos, Gallery, Pictures, Photos, Picks — switch the whole feed
  without going through the menu.
* Search types the query into the site's own search box in the hidden engine and reads
  the result page; guessed URLs are only the fallback. Individual pictures the site
  returns are shown as tiles that open themselves.
* Covers, the first three albums and their thumbnails are preloaded in the background,
  and each page of scrolled-in albums is read ahead as the feed grows.

### Updates

* The repository is public, so the app reads the newest release without any token. A token
  left over from when it was private no longer hurts: if GitHub refuses it (401/403), the
  check and the download are repeated without it.
* **The app updates itself.** It asks GitHub for the newest release (at most every few
  hours), compares it with the installed build and, when something is newer, offers the
  new APK with its release notes. One tap downloads and hands it to the installer.
* Android asks once for permission to install from HotPic; after that an update is
  "Download & install" and then the system's own confirm button. Nothing in the app is
  wiped by an update — it is the same signing key every time.
* **This repository is private**, and GitHub answers 404 to anonymous requests for a
  private repository. Updates therefore need either a **fine-grained token** for
  `ZahidIUBAT/Hpic` with read-only *Contents* (paste it once in *Settings → Updates*), or
  the repository made public. With no token, the app says so plainly and offers the
  releases page.
* A private release asset is fetched through `releases/assets/<id>` with the token; the
  plain `releases/download/...` web link answers 404 for private repositories even when
  authenticated. The redirect that follows is a signed storage URL, which is requested
  **without** the Authorization header — that is why redirects are followed by hand.
* **Later** hides the prompt, **Skip this version** stops that build from being offered
  again. Both live in *Settings → Updates*, which also has **Check now**.

### Animations

* One set of transitions for the whole app, declared once in the theme: pages fade and
  push 7% sideways in 210 ms, dialogs and the site view pop in with a 180 ms scale, and
  closing reverses it. Cards ripple on press.
* Nothing waits for an animation to finish: the transitions are view animations, not
  window transitions, so a tap during one still lands.

### When media won't load

* **The CDN moved, and the app now finds it.** The site serves its files from
  `cdn5.kiwi99.space` today; `cdn2` and `cdn3` no longer exist in DNS at all. The app used
  to rewrite every `/uploads/` path onto `cdn3`, which is why every thumbnail, picture and
  clip stopped at once. It now asks which numbered CDN still answers (cdn5, cdn6, cdn4,
  cdn1, cdn3, cdn2 — first that resolves), uses that one, and **rewrites retired CDN names
  onto it on the way in**, so albums already cached with `cdn3` addresses keep working.
  Diagnose `== cdn ==` prints `live cdn host`.
* **If a media host resolves nowhere, the app walks the zone.** The probe asks the apex and
  the usual names (`cdn1`…`cdn6`, `img`, `static`, `files`, `media`, `dl`) so a moved CDN is
  found by name rather than guessed at, and lists every host the album page itself mentions
  — if the site moved its storage, its new host is in that HTML.
* **Four resolvers, in order, before a host is called unreachable.** The system resolver
  first; then plain DNS to Google, Cloudflare and Quad9 by address (port 53 — a blocked
  *resolver* usually leaves this open); then DNS-over-TLS to the same addresses (port 853);
  then DNS-over-HTTPS. Whichever answered is recorded, and Diagnostics prints it per host.
* **DNS-over-HTTPS when the phone's own resolver has no answer.** The report from the
  phone was exact: pages on `hotpic.cc` loaded, but every picture and clip failed with
  `UnknownHostException` for `cdn3.kiwi99.space` — and for `cdn2.kiwi99.space`, the host
  `hotpic.cc/uploads/...` redirects to. That is a resolver block, so the app now asks
  Cloudflare and then Google over HTTPS (by name first, then by address) before giving up.
  The system resolver is always tried first, answers are cached for ten minutes and a
  failure for one, so a normal network never pays for it.
* **The player uses the same client.** ExoPlayer's own HTTP source resolves names with the
  system resolver, which is why clips failed while pages worked; the reader now streams
  through `OkHttpDataSource`, sharing cookies, headers and the DoH fallback with the
  thumbnails and downloads. `Range` requests still work, so seeking and the video cache
  are unchanged.
* **A CDN on an address the app has never seen is still tried** when the link is plainly a
  media file (`.jpg`, `.webp`, `.mp4`, `.m3u8`, …). The site has changed CDN hosts before;
  a strict allowlist is what turns every thumbnail, picture and clip blank at once. The new
  host is remembered after the first success, and blocked hosts are still refused.
* **Three requests before a tile is called blank**: as-is, once more in case the connection
  dropped, then without a `Referer` — some CDNs refuse a foreign one. A picture whose
  thumbnail is missing falls back to the full file.
* **The player retries twice**: once on the other host (site ↔ CDN), once with a player
  that sends no `Referer` at all, before it shows the failure panel. Both are logged in
  VideoLog and Diagnostics.
* *Album ⋯ menu → **Why did media fail? (probe)*** tests the album's first picture and
  first clip four ways (referer / no referer × site host / CDN host) and prints the status,
  content type, server header, `cf-mitigated`, the first bytes and the exception name for
  each — plus what the app itself logged for images and video.
* Cache entries are named by a SHA-256 of their address; the old hash-length naming could
  collide and show one album's pictures under another. The old cache is cleared once on
  upgrade.
* A page the site *redirects* away from its album id is refused rather than displayed, and
  a cached copy must match the address it is asked for.
* A failed album now has a **Try again** button.

### Speed: several connections

* One tuned HTTP client for pages, pictures and downloads: 48 requests, 16 per host, a
  pool of 24 connections kept for five minutes (the default of five per host was the
  queue you could feel).
* Four files save at a time; a file over 1.5 MB is fetched as three ranges at once after a
  one-byte probe confirms the server honours `Range`. ZIPs fetch four entries in parallel
  and write them in order.
* Switch off in *Settings → Download with several connections* if a network dislikes it.

### Search: what it actually does

* Tag pages over plain HTTP first (the same path categories use), then the site's search
  addresses, then albums already on the phone.
* A page with no albums but with picture links becomes a grid of those pictures — a
  search that answers with photos is an answer, and tapping one opens the file itself.
* If everything is empty, **Search on the site** opens the site's own page, types the
  query into its box, and remembers the address it lands on so the next search is native.

### Paging, menu and the app lock

* "Load more" asks the site for its next page in plain HTTP first (its pager link, then
  `?page=N`, `/page/N`). When none of those answer, the page itself is asked: the hidden
  engine finds the site's pager link and follows it, or presses its "load more" button,
  or scrolls a list that appends. Whatever worked is reported in Diagnostics
  (`page-link`, `page-button`, `page-scroll`), and the page it landed on is read once over
  HTTP so the next page costs one request.
* A list that has answered "no more" stops asking on every scroll, and a section is only
  skipped for ten minutes after failing twice — not for the rest of the session.
* **The next page is fetched before you ask for it.** The page after the last one is read
  quietly in the background (silently ignored if the list changes under it), so "load more"
  usually appends instantly instead of starting a request.
* **Swiping past the last album you opened no longer stops.** The album screen appends the
  next page of the list when you reach its end, exactly as the grid does.
* *Menu → Diagnostics → **Pager probe*** prints what the site's page offers for paging —
  the HTTP view, then the live page's own forward controls (tag, class, text, href). If
  "next page" ever misbehaves again, that report says why in one paste.
* The ⋮ menu is short and iconised: Categories, Site, Shield, Sign in, App lock, Settings,
  Diagnostics, About. Search, bookmarks, downloads and refresh have their own buttons.
* A star sits left of the search button and opens the saved albums.
* **App lock** (Settings → Privacy, or the menu): fingerprint, face or PIN when the app
  comes back to the front. Off unless you turn it on.

### Bookmarks and downloads

* The star in an album header saves the album; `Menu → Bookmarks` draws them in the same
  grid as everything else.
* The album download button asks once: **separate files** (three at a time, usable
  immediately) or **one ZIP** (`Download/HotPic/<album>.zip`). Single files are saved
  directly without the question. The album's ⋮ menu carries the same choice.

### Caching and search

* List pages, the tag list and the section links are kept on disk: a section opens from
  the last copy and refreshes quietly when that copy is more than half an hour old.
  Pictures (1.5 GB) and video (2 GB) have their own caches, both clearable in Settings.
* The search icon opens a focused field with the keyboard already up. Recent queries sit
  below it, typing filters tags, bookmarks and albums already on the phone, and the first
  row searches the site itself. A site search asks the site's tag pages over plain HTTP
  first (the same path categories use), then its search addresses; the one that answers
  is remembered, so later searches cost one request.

### Speed
* **List pages are read over plain HTTP.** The home feed and every section page are
  server-rendered, so `FeedFetcher` parses the HTML with Jsoup instead of driving the
  WebView (no navigation, no settle delay, no script injection). Measured on the device
  in Diagnostics as `feed-http` versus `feed-engine`; the engine remains the fallback for
  pages that really are script-rendered.
* **The last feed is on disk**, so a cold start paints the grid immediately and refreshes
  underneath it. Same for album screens, which already came from `AlbumCache`.
* **Sections are cached** (5 minutes) and answered in milliseconds the second time.
* Thumbnails decode on twelve threads with a 96 MB bitmap cache, and pictures fade in
  over 130 ms instead of popping; the engine's settle delay is 420 ms instead of 650 ms.
* **Every page and every picture gets one retry** (240 ms apart) before it is called a
  failure — a dropped connection on a mobile network is the commonest reason a grid
  "sometimes" does not load. Server errors (5xx) are retried; a real 404 is not.
* **An album fills in while it is being read.** Item pages are resolved four at a time and
  merged into the grid as they arrive (the whole album used to wait for its last page), and
  a tile on screen without a picture asks for *its own* page first, on two dedicated
  threads, instead of queueing behind the rest of the album.
* **A tile that fails is not latched.** A stalled or rate-limited thumbnail is retried once
  (1.4 s, then 2.8 s); a real 404 or an HTML answer is remembered as hopeless and never
  asked again. Thumbnail preloads are spaced 25 ms apart instead of fired in a burst, so
  the CDN has less reason to answer 429.
* Three neighbouring albums are read in the background on each side of the one on screen;
  the grid keeps two pages of the home list fetched ahead (so two presses of "load more"
  are instant), and eight albums plus their covers are warmed on a fresh feed.
* The reader fetches the pictures two ahead and one behind at full size, so a fast swipe
  still draws immediately; an album warms up to 120 of its tiles.
* **Menu → Diagnostics → `== speed ==`** prints the moving average for each path
  (`feed-http`, `feed-engine`, `section-cache`, `section-http`, `album-http`) with how
  many times it ran, so "faster" is a number rather than an impression.

### Search, categories and tags
* **Search button** sits next to Downloads in the top bar, not only in the menu.
* A search types into the site's own box, waits for the results to render (including
  XHR-rendered ones), and re-reads the page if it looks empty. Individual pictures in
  the results are harvested too, not only album cards.
* If the site returns nothing, the app matches album titles already on the phone before
  it gives up — and says so.
* **Sections are cached**: switching between Videos, Gallery, Pictures, Photos and Picks
  is instant after the first visit, and a section's printed address is tried in every
  form the site uses (`/videos/`, `/videos`, `/t/videos`) before it is called dead. A
  chip that answers nothing twice disappears instead of failing forever.
* **A favourite plays with no connection — completely.** The saved album keeps its
  pictures, its clips, its **covers** and the **item pages** each file belongs to, plus
  enough of the album's description to draw the grid. So a favourited album opens from the
  bookmarks screen with no signal, its grid paints immediately (covers come from disk), and
  every tile — including one whose file address was never resolved — plays the file that is
  on the phone. Even "clear cache" cannot take it away: the offline copy rebuilds the album
  when the cached description is gone.
* **A favourite is kept on the phone.** Starring an album saves its pictures and clips into
  the app's own private storage (`filesDir/offline/<album>/`) — not the gallery, not
  `Download/`, no other app can see it. Opening a saved album reads those files instead of
  the network (thumbnails, full-size pictures and video playback all do), so a favourite
  still opens with no signal. Clearing the caches never touches it; un-starring the album
  deletes it, and Settings lists what is held with one tap to remove it all.
* **Tags** the site itself exposes become Browse entries, up to three top-bar chips, and
  a list on the search screen (with the recent queries) so a tag can be opened without
  typing it.
* **Every album page's tags are learned** (`AlbumFetcher.tagsOf` → `Repository.learnTags`),
  so the list grows as you browse instead of staying at whatever the home page printed.
  Two ways in: the **Tags** chip on the home row, and *Tags* in an album's ⋯ menu (which
  opens the chosen tag in the album grid). A tag page is read like any other list: albums, or the pictures themselves
  when the tag holds individual files.
* Picture routes the site uses besides `/i/` and `/v/` — `/p/`, `/pic/`, `/post/`,
  `/watch/`, `/view/`, `/photo/`, `/picture/` — are recognised as single files, so a tag
  or search result made of those links opens in the reader instead of being ignored.

### Signing in
* *Menu → Sign in to the site* opens the site's own login page in a real WebView.
  Android keeps every app's cookies private, so a Chrome login can never be imported —
  but this one lands in the same cookie store the hidden engine uses, so the app is
  signed in immediately and stays signed in across restarts.
* Ad blocking still runs on that page, so a pop-up cannot open over the form.

### Diagnostics
* **Menu → Diagnostics** prints the cache sizes, the last image requests and, under
  `== video ==`, the last video attempts: URL, every video track's codec and resolution,
  whether a frame rendered, and which decoder path ran.

### Storage & cache
* **Menu → Storage & cache**: picture cache (default 1.5 GB) and video cache (default
  2 GB), each adjustable up to 8 GB, with live usage, and one-tap clears that never
  touch downloaded files.
* Videos play through the disk cache, so a rewatch costs no data and seeking is instant.
* **Force software video decoding** for phones whose hardware decoder shows a black
  frame while the audio plays.
* When a clip cannot be decoded at all, the reader's panel offers **Another app**: it
  fetches the clip with the HotPic referer and hands the file to the system player,
  which brings its own decoders. A plain link would be refused by the media host.
* **Preload the next albums** can be switched off to save data.

## Install

1. Grab `HotPicBrowser-1.27.0-release.apk` from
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

## If the app doesn't start

1. Install the **release** APK (`HotPicBrowser-<version>-release.apk`). The debug APKs
   that CI also produces are signed with a throwaway key, so Android refuses to install
   them over an existing build ("App not installed", or an icon that does nothing). If you
   are unsure, uninstall the old copy first.
2. If it closes during startup, **open it once more**: it shows *HotPic closed
   unexpectedly* with the stack trace and a **Copy report** button. Paste that text where
   the problem is being discussed — it contains the app version, Android version, device
   model, engine state and the full stack.
3. **Menu → Diagnostics** always has the version, Android, the WebView package, whether the
   engine started, and whether a crash report is saved (with a Copy button).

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

* **layout check** — `tools/check-layouts.py` fails the build if a layout view has no
  usable `layout_width`/`layout_height` (a missing one killed 1.1.0–1.1.3 at launch).
* **js-tests** — jsdom suite for the page engine (`tools/extractor-test`), covering an
  album page, a home/list page and the scroll helper.
* **build** — resolves the version, sets up JDK 17 + Gradle 8.9 + Android SDK 35,
  prepares the signing key (repository secret if present, otherwise the bundled sideload
  key), assembles debug **and** release, verifies package/version with `aapt dump
  badging` and `apksigner verify`, writes `SHA256SUMS.txt`, packages
  `HotPicBrowser-v<version>-Source.zip`, and uploads both artifacts. Gradle failures are
  surfaced as `::error::` annotations, which is how this project is debugged from CI.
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
git tag v1.1.0 && git push origin v1.1.0
```

## Honest limitations

* The engine reads what the page itself exposes: JSON-LD, DOM attributes, inline JSON,
  meta tags and the media requests the page makes. Albums hidden behind an encrypted,
  obfuscated player cannot be read.
* Album pages that only publish small thumbnails will show (and download) those
  thumbnails; there is no per-item "resolve full resolution" pass yet.
* Videos that are HLS/DASH playlists play in the built-in player but are skipped by the
  downloader — saving a playlist would only write a text file.
* Blocking is a curated list, not a full EasyList engine, and it is deliberately strict:
  some legitimately embedded third-party widgets will not load.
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
    hotpic-page.js                    page introspection: albums, nav, media, scroll
  app/src/main/java/cc/hotpic/browser/
    HomeActivity.kt                   native album feed
    AlbumPagerActivity.kt             swipeable album pages, filters, downloads
    ReaderActivity.kt                 photo pager + Media3 player + gestures
    CrashGuard.kt / CrashActivity.kt  last-crash capture and on-device report
    DownloadsActivity.kt              live per-file download progress
    BrowserActivity.kt                locked-down site view for odd pages
    SiteEngine.kt                     hidden WebView engine and its request policy
    Repository.kt                     feed, album LRU, neighbour prefetching
    DownloadService.kt                parallel per-file downloader (MediaStore)
    DownloadStore.kt / DownloadFlow.kt download state and entry point
    GestureOverlay.kt / ZoomImageView.kt  player and photo gestures
    AdBlocker.kt / Trust.kt           request policy
    Media.kt / MediaGridAdapter.kt / AlbumCardAdapter.kt / Ui.kt / HotPicApp.kt
  app/src/main/res/                   dark theme, layouts, icons
tools/extractor-test/                 jsdom suite for the page engine
```
