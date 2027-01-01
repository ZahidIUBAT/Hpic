# HotPic Browser — the state of the work, written for an outside reviewer

**Version described: 1.41.0 (versionCode 71), tag `v1.41.0`.**
**Date written: 2026-12-12.**

This file is not a changelog. It is the honest inventory: what the app is asked to do, what
has been proven to work, what has only been *assumed* to work, and where I think the code is
still weak. If you are reviewing this repository, sections 5 and 6 are the useful ones —
section 6 lists the specific questions I could not answer myself.

Read `AUDIT.md` for the release-by-release reasoning. Read `SOURCE.md` for every file
verbatim. This file is the bridge between them.

---

## 1. What the product is

A native Android browser for one site — `hotpic.cc` — that turns the site's album pages into
a phone-shaped app: a grid of pictures, a full-screen pager, video playback, and downloads
that survive the phone being killed.

| | |
|---|---|
| Package | `cc.hotpic.browser` |
| Language | Kotlin, no Compose (Views + XML layouts) |
| SDK | minSdk 26, targetSdk 34, compileSdk 35, JDK 17, AGP 8.7.3, Kotlin 2.0.21 |
| Libraries | okhttp 4.12.0, media3 (ExoPlayer) 1.4.1, jsoup 1.17.2, androidx.webkit 1.11.0 |
| Size | 58 Kotlin files, ~20,200 lines; 19 layouts; 3 JS files in assets; 3 JUnit suites (19 cases) |
| Distribution | GitHub Actions builds debug + release APK on tag, signed with a committed keystore, published as a GitHub Release |
| Install path | Sideload; the app can also update itself from a release APK |

There is no Play Store presence, no backend, and no account system of our own. The app reads
the public site and keeps everything on the device.

**The site contract** (all of it is scrape-based, so it can break without a code change):

- Grid page: `main.hp-album-main .hp-album-grid`, album links match `^/album/[A-Za-z0-9_-]+/?$`
- Item links match `^/(i|x|v|p|pic|picture|image|photo|post|watch|view|video|videos)/…`
- Media resolution priority: `#download-button[data-media]` → `#main-image` → JSON-LD → `og:image`
- Thumbnails live at `/thumb/<name>.webp`
- Media CDN: `cdn5.kiwi99.space`, with `cdn6`, `cdn4`, `cdn1`, `cdn3`, `cdn2` as fallbacks

---

## 2. The user's expectations, stated as criteria

These are the user's own words from the commissioning conversation, turned into testable
claims. Nothing below was invented by me; the right-hand column is where the claim is
supposed to be satisfied.

| # | Expectation | Where it is supposed to be satisfied |
|---|---|---|
| E1 | Every image and thumbnail renders | `Thumbs.kt` (fetch + decode + LRU), `MediaGridAdapter.kt`, `ZoomImageView.kt` |
| E2 | No crashes | `CrashGuard.kt` (breadcrumb log + last-resort handler), `CrashActivity.kt`, defensive `try` around every parse |
| E3 | Videos play picture, not just audio | `ReaderActivity.kt` (surface attach/re-attach, codec fallback, `surfaceView()`, retry ladder), `LocalAwareDataSource.kt` |
| E4 | An album save ends with real files on the phone, or a copyable error | `OfflineService.kt`, `DownloadService.kt`, `Offline.kt` |
| E5 | Full-size downloads, not thumbnails | `ItemResolver.kt`, `DownloadFlow.kt`, `MediaTypes.kt`, `MediaSniff.kt` |
| E6 | Speed and preloading | `AlbumCache.kt`, `DiskCache.kt`, `PagerProbe.kt`, `Perf.kt` |
| E7 | Curated categories on the home screen | `FeedFetcher.kt`, `HomeActivity.kt`, `AlbumFetcher.kt` |
| E8 | Search that works | `SearchActivity.kt` + `assets/hotpic-search.js` |
| E9 | Pagination in grids and search | `Repository.kt`, `AlbumFetcher.kt`, `PagerProbe.kt` |
| E10 | Working tags | `BrowseActivity.kt`, `Repository.kt` |
| E11 | Saved/offline albums keep playing offline | `Offline.kt` (`localIn`), `LocalAwareDataSource.kt`, `DownloadStore.kt` |
| E12 | The app does not re-download what is already on the phone | `Offline.kt` (`localIn`), `OfflineService.kt` (`known`/`queue`), `FavouriteSync.kt` |
| E13 | The full source is available and downloadable | `SOURCE.md` (generated), release source zip, `tools/build-source.py` |

Two meta-expectations the user stated about *how*:

- **One mechanism at a time**, each proven in the source before the change, never one opaque
  batch. The release history follows that; `AUDIT.md` names the mechanism per release.
- **Say what is wrong with a review, not just what it asks for.** When a third-party audit
  arrived, the user wanted the real defects fixed *and* the false findings named as false.

---

## 3. How far the work has come

| Version | The thing that was actually broken | The mechanism that fixed it |
|---|---|---|
| 1.30–1.33 | grid empty until scrolled; play button unclickable; one engine only; pagination | incremental grid fill, larger hit targets, second extractor engine, paged feeds |
| 1.34 | favourite sync trusted the index | every file on disk is checked, per album |
| 1.35 | search typed into upload forms; meaningless sync numbers | search submits only to real search forms; byte counts made comparable |
| 1.36 | five regressions from 1.35 | JS test suite added so those five can fail in CI |
| 1.37 | perceived speed unmeasurable | timing instrumentation, probes, budgets in CI |
| 1.38.0 | first outside review, 30 findings | subframe policy, download direct-to-file, several security defaults |
| 1.38.1 | re-downloading albums already offline | `Offline.localIn` consulted before any network fetch |
| 1.38.2 | album flicker in the next album; duplicate search page | single adapter identity per album; page-keyed search cache |
| 1.38.3 | video stuck with audio, audio focus, PiP | surface detach/re-attach, `LocalAwareDataSource`, focus handling, PiP flags |
| 1.38.4 | second outside review, 30 findings → 8 real | atomic writes, real publish check, by-name pairing, thumbnail caps, read-only CI token, hardened login view |
| 1.38.5 | the 1.38.4 audit re-read against the source | six fixed, three findings shown to be false, one over-correction removed |
| 1.38.6 | no reviewer to hand it to | the first Kotlin unit tests; CI runs them and uploads the report |
| 1.38.7 | album grey squares until reload; pagination, third report; no clip queue | `ensureResolving`, unconditional grid repaint, album-list adoption + `== paging ==`, autoplay, liked files |
| 1.38.8 | five requested features, then an audit of them | photo-page swipes moved into the picture, like→download, A–B repeat, folder browser over MediaStore, resume positions |
| 1.38.9 | pagination, reported broken for the third time | paging discovery moved into one tested `Pager`, the page's own load-more address fetched before any guess, tag-graph growth when a list has no page two, and a report on every path |
| 1.38.10 | the Diagnostics report from the phone showed a section stopping at the first answer: `/t/hotpic?page=2 -> 49`, one address tried | a page counts only if it carries albums not already on screen; every candidate and the page's own control are tried; the pager note is read and reported; the report is source-aware |
| 1.39.0 | the second report showed `section page: 2` with `pager: none`: the front page had been accepted as page two because the site had published two albums since the cache | `Pager.isProgress` (a third of the answer must be new), engine asked twice when a control exists, the control's own markup in the report, plus the like heart and a pinch-zoomable player |

Release APK sizes: 1.37.0 6,230,963 → 1.38.7 6,250,291 bytes (a 0.3% growth over eight
releases; the app is not accumulating bloat). 1.38.8 is published with this document; the
size is in the release's own asset list.

### What is proven, and by what

| Proof | Scope | What it can catch |
|---|---|---|
| `python3 tools/check-resources.py` | every declared activity/service/receiver/asset/toolbar id exists | a screen that cannot inflate, a missing layout, a dangling `R.id` |
| `python3 tools/check-layouts.py` | layout parameters (wrap/match, weights, ids) | a view that silently measures to zero |
| `python3 tools/audit-main-thread.py` | disk/network calls in `onCreate`/click handlers | ANR-class mistakes (14 known findings, 0 hard violations) |
| `node run.js` (35 checks) | page script against saved site fixtures | extractor regressions |
| `node search.js` (29 checks) | search + ad guard against fixtures | the upload-form bug class |
| `node perf.js` (12 checks) | search answers under budget (currently 7.8 ms) | search slowdowns |
| `python3 tools/audit-code.py --strict` | delayed callbacks, skipped `super`, empty catches, unclosed streams, `println`, WebView/player cleanup, pref editors, foreground services, notification permission, literal layout text | the classes of bug that shipped in 1.38–1.39 (0 must-fix, 93 to weigh) |
| `python3 tools/build-source.py --check` | `SOURCE.md` equals the tree | a source drop that lies |
| CI `Assemble debug + release` | **compiles** Kotlin, packages, signs, verifies APK | syntax, type errors, missing resources, manifest errors |
| `testDebugUnitTest` (21 cases) | `SafeFile` (index durability), `SavedKind` (what a downloaded file is), `Pager` (which address a list page names as its next, whether an answer is progress, and which page the list is on after one arrives) | a write that can corrupt an index; a file that is on the phone but cannot be played or found; a pager that stops recognising the markup it was written for; a page counter that drifts |

### What is *not* proven — read this before trusting anything above

1. **No automated runtime test exists.** There is no instrumentation test, no Robolectric, no
   device in the loop. CI compiles; it does not run the app. Every "it works" statement in
   this repository ultimately rests on the user installing an APK and reporting back.
2. **No live smoke test against hotpic.cc.** The JS suites replay saved fixtures. If the site
   changes its markup, every gate stays green and the app breaks on the phone.
3. **The device matrix is one phone.** Memory-pressure behaviour, decoder quirks on old
   chipsets, and OEM battery managers are unverified.
4. **I cannot compile locally.** There is no Android SDK in the build environment, so CI is
   the only compile gate — which is why a signature mistake costs a release cycle.

---

## 4. How to verify anything in this document

```bash
# structural gates (no toolchain needed)
python3 tools/check-layouts.py
python3 tools/check-resources.py
python3 tools/audit-main-thread.py            # add --all to list the 14 findings

# page-script suites (npm install once per checkout)
cd tools/extractor-test && npm install
node run.js && node search.js && node perf.js

# source drop is truthful
python3 tools/build-source.py --check

# full build (needs Android SDK 35 + JDK 17) — or just push a tag and let CI do it
cd hotpic-browser-android && ./gradlew assembleRelease
```

Every claim in section 3 can be checked with `grep` against `SOURCE.md`, which is the tree.

---

## 5. Known issues, in the three classes that matter

### 5A. Introduced or left by 1.38.4 — my own debt, flagged before you find it

1. **`SafeFile` does blocking IO, including `fsync`, on whatever thread calls it.**
   `Bookmarks.toggle` is called from `AlbumPagerActivity`'s click handler, so starring an
   album now fsyncs the bookmarks file on the main thread. It is a small file, but on cheap
   flash this is a jank risk I created while fixing a durability bug. The fix is a
   single-thread executor for index writes with the in-memory cache updated immediately.
   *Not fixed — I did not want to change threading in the same release as the write path.*
2. **`Thumbs` treats an over-8-MiB response as a per-request failure**, not a permanent one —
   deliberate — but a site that serves every thumbnail above the cap would look like "no
   images" with only a log line to show for it. There is no user-visible signal for that.
3. **`publishTarget` now reports failure when MediaStore returns 0.** If the real cause is a
   name collision rather than a refusal, the user is told "the phone refused to file the
   download" and the saved file may nevertheless exist under a mangled name. The message is
   accurate about the app's knowledge, not about the phone's state.
4. **`OfflineService.addEntries` pairs by file-name stem, falling back to index.** If an album
   contains two items whose file names differ only by extension-stripped stem, they can still
   be crossed. Unlikely, not impossible.
5. **The login WebView now shows the host when it leaves the site**, but still *permits*
   leaving. A reviewer may reasonably want a hard allowlist; I chose not to break SSO flows I
   cannot test.

### 5B. Accepted and documented, deliberately not "fixed"

1. **The signing keystore is committed** (alias `hotpic`, password in the build script). This
   is required for sideloaded updates to install over an existing app. It also means anyone
   with the repository can sign a malicious update that installs cleanly. The real fix is a
   distribution decision — new package, new key, every user reinstalls — not a code change.
2. **The player opens its cache on the main thread** (~ms at these sizes). Moving it means
   building the player off the main looper: a redesign, not a fix.
3. **The dedupe key ignores the host** — the same file is served from `cdn3`…`cdn6`, so
   host-agnostic identity is the point. A reviewer should check whether a query-string variant
   can now collide two genuinely different files.

### 5C. Still outstanding, honestly unfinished

| Area | Issue | Where |
|---|---|---|
| Security | update-check token stored in plain SharedPreferences | `Settings.kt`, `Updater.kt` |
| Security | no APK identity check before self-update (signature verified by Android, but nothing pins the expected signer) | `Updater.kt` |
| Security | redirect policy and media-host trust are permissive | `Http.kt`, `Trust.kt` |
| Services | `Offline.removeAll` can race an in-flight album save | `Offline.kt`, `OfflineService.kt` |
| Services | queued album whose album is later un-starred still runs | `OfflineService.kt` (`queue`, `known`) |
| UI | several touch targets below 48 dp | `res/layout/*.xml` |
| UI | rotation / configuration-change state for the pager is not fully restored | `AlbumPagerActivity.kt` |
| Build | no lockfile for the JS dev dependencies | `tools/extractor-test/package.json` |
| Build | Actions pinned by tag, not by commit SHA | `.github/workflows/android.yml` |
| Tests | zero Kotlin unit tests; all Kotlin confidence is CI-compile + the user's phone | everywhere |
| Data | an interrupted album save leaves its directory behind forever — nothing sweeps `filesDir/offline/` for folders with no index entry, so the bytes are invisible to the app and only "delete all" reclaims them | `Offline.kt` (`removeAll` is the only `listFiles` sweep) |
| UI | a swipe down on a picture no longer closes it — one vertical drag cannot be both brightness/volume and "close" | `ZoomImageView.kt`, `ReaderActivity.kt` (`PhotoHolder`) |
| Feature | A–B repeat is held by a 500 ms ticker, so it can overshoot B by up to half a second of playback | `ReaderActivity.kt` (`enforceLoop`) |
| Feature | the folder browser is one flat list, capped at 500 files, with no rename and no browsing into a subfolder | `SavedFiles.kt`, `DownloadsActivity.kt` |
| Feature | resume is keyed by address, so the same file reached by a *different* query string is a different clip | `Resume.kt` |
| Paging | discovery rules are tested against markup, but nothing here can confirm what hotpic.cc actually serves — the report in Diagnostics is the evidence path | `Pager.kt`, `FeedFetcher.kt` |
| Paging | when a list has no page two, the grid is grown from tag pages: real albums, but not the next page of the list on screen | `Repository.kt` (`walkTags`) |
| Paging | an offset-style pager (`?start=20`) is read as page 20: followable, wrongly labelled | `Pager.kt` |
| Paging | a section that ends is not grown from the tag graph (deliberate: "tagged hotpic" that says it has 49 albums is not a list to pad) | `Repository.kt` (`loadMoreSection`) |
| 1.39.1 | a 1.38.10 report showed `page-button` clicked seven times with no new album; nothing printed whether the click changed the live page | the engine counts album links in the live DOM around a click; a section with `pager: none` continues on the site's newest list and reports the source change; watchdog 45 s |
| Paging | addresses proven to repeat the current page are remembered per app run only | `Repository.kt` (`deadPageUrls`) |
| Paging | `/t/hotpic` publishes no pager and appends albums from a script; if that control is an infinite scroll rather than a button, the engine's scroll is the only reader | `SiteEngine.kt`, `Repository.kt` |
| Player | the pinch zooms the surface about its centre, with no pan: a zoomed clip cannot be dragged | `ReaderActivity.kt` (`setVideoZoom`) |
| 1.39.2 | 1.39.1 crashed on opening any video: the heart's background was `?attr/selectableItemBackgroundBorderless`, an attribute the app does not declare | both references are `?android:attr/…`; `check-layouts.py` now fails on any `?attr/` the app does not declare |
| **1.40.0** | six defects from a full audit: stale heart after a menu like, a main-thread scan per swipe, a watchdog outliving its window, a keyboard runnable outliving its window, `lateinit` in three `onDestroy`s, and duplicates counted as new albums | each fixed; `tools/audit-code.py` added to CI in `--strict`, plus a distinct-album test |
| 1.41.0 | switching tabs lagged, and paging drifted: a 280 ms dim on every tab tap, a section's disk copy parsed on the main thread, 40 prefetch covers queued ahead of the visible grid, a nav row rebuilt per load, a page counter that added one instead of reading the address, a warmed page dropped when the paging lock was busy, and no visible sign of which page was on screen | dim only after 90 ms, cached sections painted synchronously, disk read moved off the main thread, prefetch on its own thread and deferred by 250 ms, `Pager.advance`, the lock taken before the queue, and a paging footer under the grid |
| Paging | a tag section with no pager borrows the site's newest list; those albums are not necessarily tagged for that section | `Repository.kt` (`continueWithSiteList`) |
| 1.41.0 | the paging footer states the page the *app* believes it is on; if the site's own numbering differs (an offset pager read as a page number) the footer repeats the app's belief | `HomeActivity.pagingNote`, `Repository.pageOf` |
| 1.41.0 | the five costs removed from the tab-switch path are reasoned from the code, not measured on the phone: whether they were the lag needs one Diagnostics paste with `== speed ==` | `AUDIT.md` 1.41.0, "What this cannot prove" |

---

## 6. Questions for the reviewer — the ones I could not settle

Answer these against the code, not the prose. Each is a place where I made a judgement call
and might be wrong.

1. **`SafeFile` on the main thread** (5A.1). Is the fsync cost real enough on minSdk-26
   hardware to justify an executor now, or is `Bookmarks` small enough to leave?
2. **Atomic replace on all target filesystems.** `SafeFile` writes a temp file in the same
   directory and renames. Is `File.renameTo` on the app's internal and `filesDir` paths
   atomic on every OEM this app is likely to meet, and does the `.bak` copy leave a window
   where both files are partially written (power loss between copy and rename)?
3. **`Thumbs.cacheLimitBytes` uses `largeMemoryClass / 5`.** Is one fifth of the *large* heap
   safe when the app also holds decoded grid bitmaps and an ExoPlayer buffer, or should the
   budget be derived from `Runtime.maxMemory()` instead?
4. **`OfflineService` teardown.** `onDestroy` clears the queue and sets `cancelled`. Is there
   still a path where a cancelled album is left in `known` (so re-starring it does nothing)
   or a partial album directory is left behind without an index entry? Note that nothing
   currently sweeps `filesDir/offline/` for folders the index does not mention — is a startup
   sweep safe, or can it race a save that has created its folder but not yet written the
   index?
5. **`publishTarget` returning Boolean** (5A.3). Should a 0-row `update()` be retried with a
   uniquified name rather than reported as failure?
6. **`SiteEngine` subframe policy.** Same-site frames now load. Does any same-site frame on
   this site exist only to inject an off-site player that the `shouldInterceptRequest`
   blocker will drop anyway — i.e. is the new policy a no-op in practice?
7. **`LocalAwareDataSource`** — does it correctly fall back to the network when the local file
   exists but is truncated (interrupted save)? I rely on ExoPlayer's error path to retry.
8. **The extractor regexes** (`/i/`, `/v/`, `/p/` …). Are there item routes on the live site
   that these miss, and is there a fixture for each one?
9. **Anything in section 3's "proven" table that you consider unproven.** If a gate can pass
   while the feature is broken, say which gate and how.
10. **What would you cut?** The app is 19.8k lines for one site. Name the file you would delete
    first if you had to.
11. **The photo page trade in 5C.** Brightness/volume took the vertical drag that used to close
    a picture. Is Back + the close button enough, or should closing keep a gesture (and which)?
12. **`enforceLoop` on a ticker.** Up to 500 ms of overshoot at B, on a 500 ms tick, chosen so
    the repeat works on every decoder without a custom repeat mode. Is that acceptable for a
    section repeat, or does it need `ExoPlayer.setClipEnd`/`ClippingConfiguration` instead?
13. **The tag-graph fallback** (`Repository.walkTags`). It appends albums from tag pages to a
    list that could not be paged. Is a grid that keeps growing with real but differently
    ordered albums better than a grid that honestly stops? The alternative is a visible "no
    more pages" at the bottom of the first page.
14. **The tab-switch budget.** 1.41.0 records `tab-switch` (tap to first paint) and
    `tab-switch-net` (tap to answer installed) under `== speed ==`. What should the budget be
    — 100 ms for a cached tab, 600 ms for one that needs the network — and is a dimmed grid
    better than a small spinner in the corner while a slow tab loads?
15. **Paging discovery without the live site.** `PagerTest` proves the rules over markup. If a
    reviewer can reach hotpic.cc, the useful thing to check is `== paging ==` on a real
    device: it prints each rule and the answer it got.

---

## 7. Map of the code

| File | Responsibility |
|---|---|
| `HomeActivity`, `FeedFetcher`, `AlbumFetcher`, `Repository`, `Pager` | categories, feeds, pagination, and what a page says about its own next page |
| `GestureOverlay`, `ZoomImageView` | taps, seeks, volume/brightness swipes, pinch on the video, zoom on a picture |
| `BrowseActivity` | tag browsing |
| `SearchActivity`, `assets/hotpic-search.js` | search, form detection, ad guard |
| `AlbumPagerActivity`, `AlbumCardAdapter`, `MediaGridAdapter` | album screen, pager, grid |
| `ReaderActivity`, `LocalAwareDataSource`, `VideoLog`, `Clips`, `Resume` | full-screen reader, video, and where each clip was left |
| `MediaCache`, `DiskCache`, `Thumbs`, `SafeFile` | storage: media cache, index files, thumbnails, atomic writes |
| `Offline`, `OfflineService`, `DownloadStore`, `DownloadService`, `DownloadFlow`, `SavedFiles` | saving albums and files, and reading back what is on the phone |
| `ItemResolver`, `MediaProbe`, `MediaSniff`, `MediaTypes`, `SiteEngine`, `BrowserActivity` | extracting media from the site and its player |
| `Trust`, `AdBlocker`, `Http`, `HostResolver`, `OkHttpDataSource` | network policy and transport |
| `Bookmarks`, `Favourites`, `FavouriteSync` | saved albums and sync |
| `AppLock`, `Settings`, `SettingsActivity`, `Updater` | preferences, lock, self-update |
| `CrashGuard`, `CrashActivity`, `Perf`, `Ui`, `Provided` | safety, timing, small helpers |

---

## 8. What I would tell a reviewer to do first

1. Read `AUDIT.md`'s 1.38.4 section, then check one claim in it against `SOURCE.md`. If one
   claim is false, distrust the rest and say so — that is exactly how the two outside audits
   in this repository were handled.
2. Run the five gates in section 4. They take under a minute and need no Android SDK.
3. Take question 2 (atomic replace) and question 4 (`OfflineService` teardown) seriously.
   They are the two places where a broken invariant destroys user data rather than merely
   annoying them.
