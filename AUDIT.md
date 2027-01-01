# 1.41.0 — switching tabs, and the page counter that drifted

The report was two sentences: switching contents feels laggy, and pagination. Neither came
with a Diagnostics paste, so this release starts from the code and from the timings the app
already records. Five causes were found on the switching path and four on the paging path.
All nine are in this release; what cannot be claimed is that they were *the* cause on the
phone — see "What this cannot prove" at the end.

## Switching: what was actually slow

| # | Where | What was wrong | Fix |
|---|---|---|---|
| 1 | `HomeActivity.openNav` | the grid was dimmed to 45% **immediately** on every chip tap, then faded back over 160 ms — 280 ms of animation on *every* switch, including the ones the memory cache answered in the same frame | the grid is dimmed only if the answer takes longer than 90 ms (`dimSection`), and a cached section is painted before the tap animation would even start |
| 2 | `Repository.loadSection` | `FeedStore.readPage(url)` — a file read, a JSON parse and a list build — ran **on the main thread** for every section not yet in memory, between the tap and the first frame | moved to the disk executor, with the answer posted back |
| 3 | `Thumbs.prefetch` | prefetching shared the decoder pool with the visible grid, and `Repository.install` prefetched **40 covers** on every list it installed, so ~10 visible covers queued behind 40 network round trips on a 4-core phone | prefetch has its own single thread and a 48-job cap (`prefetcher`, `prefetchQueued`); the visible grid keeps the whole pool |
| 4 | `Repository.install` | the 40-cover + 8-album burst was queued **during** install, before the new grid had drawn a single tile | `schedulePrefetch()` runs it 250 ms later, for 12 covers and 4 albums, and is cancelled by the next install (`prefetchToken`) |
| 5 | `Thumbs.show` | a cache hit ran the same 130 ms alpha ramp as a decode, so art the app already held still looked like it was loading | cache hits are drawn without the ramp |
| 6 | `HomeActivity.buildNav` | every load removed and re-added every chip — a dozen `TextView`s and a layout pass per tab tap, and the row's scroll position was reset | rebuilt only when the nav generation, the tag list or the bookmarks view changed (`Repository.navVersion`) |
| 7 | `Repository.sections` | the section cache held 12 entries, so the chips at either end of the nav row evicted each other — exactly the back-and-forth a thumb does | 24 entries, plus `cachedSection()` so the screen can paint it synchronously |

While there, the switch is now **measured**: `Perf.record("tab-switch")` (tap → first paint)
and `tab-switch-net` (tap → answer installed) are printed under `== speed ==` in Diagnostics.
The next report can say whether a tap cost 30 ms or 900 ms instead of describing it.

## Paging: the counter, the dropped page, and the silence

| # | Where | What was wrong | Fix |
|---|---|---|---|
| 8 | `Repository.applyFeedPage` | `pageNumber += 1` after any page arrived, whatever page it was. A prefetched page three applied while the counter said one left the pager asking for "page two" — and being handed two again, marking it dead, and stalling the list | `Pager.advance(previous, answeredUrl)`: the address decides the number when it carries one, otherwise one more. Unit-tested |
| 9 | `Repository.loadMoreHome` | the warmed page was popped off the queue **before** the "a page is loading" lock was taken; when the lock refused the call the page was gone — a network round trip already paid for — and the next "load more" started from nothing | the lock is taken first, then the queued page is used |
| 10 | `Repository.remember` / `loadMoreSection` | a section's own `more` (load-more endpoint) and its pager note were dropped when the section was cached, so later "load more" attempts guessed page numbers and never used the control the page had named | both are carried into the cached `Section` |
| 11 | `HomeActivity` | a list that had ended was silent: the only feedback was a toast on **every** attempt to page, which is what "pagination is broken" reads like from a phone | one persistent footer line under the grid: `Page N · M albums`, `Page N · reading the next page…`, or `End of list · M albums`. The repeating toast is gone |
| 12 | `Repository.install` / `pageOf` | one shared page counter served the home feed and every section, so the number in the footer would have been the wrong list's once sections were paged | installing a list resets its own counter; `pageOf(section)` reads the section's, not the home list's |

The footer is deliberately not a claim that the site *has* another page. It states what the
app believes and what it just did — the difference between "nothing happened" and "page
three came back empty", which the report has never been able to tell apart from the phone.

## Proven here

* `python3 tools/check-layouts.py` — 19 layouts, passed (the new footer has both layout
  attributes, no `?attr/` the theme cannot resolve).
* `python3 tools/check-resources.py` — 58 sources, 121 ids, passed.
* `python3 tools/audit-code.py --strict` — 0 must-fix (93 to weigh, unchanged).
* `python3 tools/audit-main-thread.py --all` — 14 known findings, 0 new ones: the section
  disk read that used to be inline is now off the main thread, so this number can only fall.
* `node run.js`, `node search.js`, `node perf.js` — all checks passed; search answers in
  8.6 ms against a 40 ms budget.
* `PagerTest.thePageCounterFollowsTheAddressNotItsOwnArithmetic` — the new rule, six cases.
* `python3 tools/build-source.py --check` — `SOURCE.md` equals the tree after regeneration.
* CI compile + `testDebugUnitTest` — the only Kotlin compile gate there is.

## What this cannot prove

1. **That the phone's lag was these five things.** They are five real costs on the tap path;
   a sixth could exist in code I did not touch (`AlbumPagerActivity` was reviewed and left
   alone: it already paints from cache before it asks for anything).
2. **That pagination now finds a page two.** `?page=2` may genuinely not exist on the lists
   the user reads. What is fixed is that the app no longer loses a page it had already
   fetched, no longer drifts its own counter, and now *says* on screen which page it is on.
3. **The footer's wording on a section.** `Page 2 · 24 albums` means the second page this app
   read for that section. If the site's own numbering differs (an offset pager, `?start=20`
   read as page 20), the footer repeats the app's belief, not the site's.

# 1.40.0 — a full pass over the app, with the six defects it found

This release is an audit rather than a feature: every Kotlin file (58 files, ~20,500 lines),
every layout, the manifest, the two services, the CI workflow, and the four existing source
gates were read or run, looking for the kinds of mistake that have actually shipped here
before rather than for style. Six real defects were found and fixed; the rest of the findings
are recorded with a verdict so the next pass starts where this one ended.

## Found and fixed

| # | Where | What was wrong | Fix |
|---|---|---|---|
| 1 | `ReaderActivity` project menu | "Like this file" in the ⋮ menu changed the mark but never repainted the heart in the chrome, so one tap left the two controls disagreeing about the same file | the menu action repaints the heart after the toggle |
| 2 | `Liked.has` | called on every page settle; scanned up to 500 entries and re-derived each address on the main thread during a swipe | a key index, dropped whenever the list is written |
| 3 | `HomeActivity.onDestroy` | the paging watchdog was never disarmed, so a callback could fire after the window was gone and toast from a dead activity | `disarmPagingWatchdog()` in `onDestroy` |
| 4 | `SearchActivity` | the "raise the keyboard" runnable was posted to a view and could run after the activity finished | a Handler field, removed in `onDestroy` |
| 5 | `BrowserActivity`, `LoginActivity`, `ReaderActivity` | `onDestroy` touched `lateinit` views with no `isInitialized` check: if inflation had failed, the tidy-up threw `UninitializedPropertyAccessException` over the top of the original failure and the crash report lost its cause | each guarded with `::x.isInitialized` |
| 6 | `Pager.fresh` / `Pager.isProgress` | fresh albums were counted with duplicates: a page listing the same album three times read as three new albums and could pass the progress threshold | distinct on both sides, with a new unit test |

Defect 3 is the one that could have produced a "doesn't work" report with nothing in the
Diagnostics block to explain it; defect 5 is the reason a crash report sometimes names the
wrong line.

## Checked, no defect — with the evidence

- **PendingIntents**: all five use `FLAG_IMMUTABLE` (mandatory on 31+; a missing flag is an
  immediate `IllegalArgumentException` when the notification posts).
- **Foreground services**: both declare `dataSync` and hold `FOREGROUND_SERVICE_DATA_SYNC`;
  `DownloadService` calls `startForeground` before any work, `OfflineService` on every
  `onStartCommand` path that keeps running.
- **`POST_NOTIFICATIONS`**: declared, and `DownloadFlow` requests it on 33+ together with the
  storage grants, so a download's progress and result are visible.
- **MediaStore**: insert as `IS_PENDING`, publish by `update() > 0`, discard on failure and on
  a content mismatch — a refused publish is reported as failure, not as "saved".
- **Storage paths**: legacy `Download/HotPic/<album>` on 8/9 with the two permissions, scoped
  `RELATIVE_PATH` on 10+; ZIP path closes its stream in a `finally` and shuts its pool down.
- **Receivers**: `AlbumPagerActivity`, `DownloadsActivity` and `HotPicApp` all unregister what
  they register; the download watcher is registered with `RECEIVER_NOT_EXPORTED`.
- **WebView lifetime**: `BrowserActivity` and `LoginActivity` destroy theirs, the hidden
  engine is owned by `Repository` and detached by the activity, `ReaderActivity` releases the
  player and clears its handler.
- **Threads**: no `toast`/adapter work inside an executor lambda without a `handler.post`;
  the only two `Thread.sleep` calls are network pacing on worker threads.
- **`!!`**: one occurrence, behind `usable(candidate)`. No `println`, no `TODO`/`FIXME`.
- **Resource references**: every `R.id` used in Kotlin exists in a layout (120 ids); every
  `?attr/` resolves (the 1.39.2 gate); every layout has a usable width and height.
- **Shared preferences**: no key is written with one type and read with another.
- **Thumbnails**: bounds are decoded first and `inSampleSize` is computed from the longest
  axis, so a 400 × 6000 strip cannot be decoded whole.
- **Resume**: keyed by path, capped at 400 entries, forgets a position that is within ten
  seconds of the end.
- **Pager**: `deadPageUrls` capped at 400, `isProgress` requires a third of an answer to be
  new, and the engine retries once before saying "no more".
- **`Trust`**: media hosts must be https and either a HotPic/Kiwi host or an observed host
  with a media extension; the WebView never navigates off the site.

## Accepted, with the reason

- **90-odd "catch with only a comment"** blocks: each is a cache write, a best-effort cleanup
  or a diagnostic note. Turning them into crashes would be worse than losing a cached byte;
  each carries a comment saying which. The tool lists them so a future audit does not have to
  re-derive that judgement.
- **`onBackPressed` in `HomeActivity`**: deprecated, but the app sets
  `enableOnBackInvokedCallback="false"` and targets 34; migrating is a separate change with
  its own regression surface.
- **Literal text in the settings layout**: the app ships in one language and its strings live
  in `strings.xml` everywhere that matters (messages, toasts, dialogs); the settings screen's
  labels are static and correct. Not changed in a bug-fix release.

## The gates this release adds

- `tools/audit-code.py` — nine rules derived from bugs that shipped here: delayed callbacks in
  activities without cleanup, overrides that skip `super`, empty catches, unclosed streams,
  leftover markers, `println`, WebViews without `destroy`, players without `release`, pref
  editors without `apply`, services without `startForeground`, notifications without the
  runtime permission, deprecated back handling, literal layout text. Run with `--strict` in
  CI, so a must-fix rule now fails the build.
- CI also runs `tools/build-source.py --check`: `SOURCE.md` can no longer describe a version
  of the code that is not the one being built.

All four gates pass on this tree: `layout check passed (19 layouts)`, `resources ok (58
sources, 13 components, 19 layouts, 120 ids)`, `no hard violations`, `0 must-fix, 93 to
weigh`. Unit tests: 22 cases across `PagerTest` (10), `SafeFileTest` (8), `SavedKindTest` (4).
# 1.39.2 — the heart's background, and the gate that should have stopped it

1.39.1 crashed every time a video was opened:

```
InflateException: Binary XML file line #140 in layout/activity_reader
Caused by: UnsupportedOperationException: Failed to resolve attribute at index 13
```

## Cause

The new heart was declared with

```xml
android:background="?attr/selectableItemBackgroundBorderless"
```

`?attr/…` without a namespace asks **this app's** attribute table. The theme is
`Theme.Material.NoActionBar` and the app declares no attributes of its own, so there is
nothing named `selectableItemBackgroundBorderless` for the theme to resolve — the framework
has that attribute, the app does not. `Theme.Material` is a framework theme; the framework
attribute is reached with the `android:` prefix:

```xml
android:background="?android:attr/selectableItemBackgroundBorderless"
```

The build accepted the first form, aapt linked it, and the phone threw while inflating
`activity_reader`. That is why the crash names line 140 and "class <unknown>": the class is
an `ImageView`, and the attribute — not the view — is what failed.

## The same bug was already in the app

`item_saved_file.xml:59` had the identical reference, on the thumbnail of every liked file.
It had not been reported yet because that screen is reached less often; it would have
crashed the same way on the first tap. Both are fixed.

## The gate

`tools/check-layouts.py` now also checks that every `?attr/name` in a layout or in
`values/*.xml` is an attribute **this app declares**. Against the 1.39.1 sources it prints
exactly the two lines above and exits non-zero — the check that would have failed the build
before the release, instead of a crash after it:

```
Theme attributes the app does not declare (use ?android:attr/... instead):
  activity_reader.xml:137: ?attr/selectableItemBackgroundBorderless
  item_saved_file.xml:59: ?attr/selectableItemBackgroundBorderless
```

## Nothing else moved

The heart, the pinch-zoom, the double paging round, the live-page album count and the
site-list fallback are all as shipped in 1.39.0/1.39.1. 1.39.2 is the fix plus the gate: the
features the crash hid are now reachable, which is the first release since 1.39.0 where they
can actually be tried.
# 1.39.1 — the report was from 1.38.10, and its button count changes the answer

The block pasted with this release request says `HotPic 1.38.10 (66)` in its first line. So
it is a measurement of the build *before* 1.39.0: nothing in it can confirm or deny the new
acceptance rule, the heart, or the zoom. That line is worth saying plainly, because two of
its numbers still tell us something new.

## What the old build measured

```
section page: 2, next: none, control: none
albums on screen: 51, ignored addresses: 25
last page: pager: none | rel=next -> none | pager next -> none | numbered -> none | more -> none
page-button: 8257 ms (x7)
```

- **`page-button` was clicked seven times** at ~8.2 s each. The engine does find something
  to click on `/t/hotpic`, and clicking it costs eight seconds — the earlier report's ×4 was
  not a fluke.
- **The list did not grow.** Seven clicks, 51 albums, section still page 2. Either the button
  is not a pager (its text merely contains "more"/"show"), or it appends albums that the app
  then fails to read.
- **`pager: none` stands.** The static page still publishes no next link.

So "does the button add anything?" is the question that decides the next fix, and no
Diagnostics line has ever answered it — the count of albums in the *live page* was never
printed, only the count in the app's list.

## This release answers it, and stops waiting

- **`SiteEngine` measures the live page around the click.** Before the control is clicked and
  after it settles, the engine counts the album links in the WebView's DOM, and the report
  line becomes e.g. `control: button div.hp-load-more "Load more" … | albums in live page:
  51 -> 75`. If that number rises while the app's list does not, the reading is at fault; if
  it stays, the control is not a pager. That single line replaces another round of guessing.
- **A section with no pager continues on the site's list.** `/t/hotpic` publishes no next
  page; the site nevertheless keeps publishing albums (the thumbnails in the report are
  dated this week). When a section's numbered addresses and its own page have both run dry,
  `continueWithSiteList` pages the site's newest list and keeps the albums the section does
  not already have, then says so: `fallback: site list -> N new`. The albums are real and
  new; the report does not pretend they came from this tag's page two.
- **The watchdog fits the work.** Two engine rounds at eight seconds each is more than the
  20 s the old limiter allowed, so it is 45 s now — the limiter's job is to unstick a dead
  callback, not to cut off a slow click that is still running.

## Limits, stated

- If the site's live control turns out to add nothing *and* its newest list is empty, a
  section still ends — the app will now say `source: this list publishes no next page` and
  `fallback: site list -> nothing new`, which is the honest end rather than a silent stall.
- The fallback mixes the site's newest albums into a tag section. They are labelled in the
  report as coming from the site list, not from the tag's own pages.
- The heart and the pinch-zoom shipped in 1.39.0 and are untouched here; neither appears in
  a 1.38.10 report, which is why this block shows `Liked files: 0`.
# 1.39.0 — what the second report proved, plus the heart and the pinch

Two things arrived together: another Diagnostics block from the same list, and two requests
for the player. The block is the more important of the two, because it showed the paging bug
precisely — and that it is not the bug I had been fixing.

## The line that settles it

```
section page: 2, next: none, control: none
section pager: pager: none | rel=next -> none | pager next -> none | numbered -> none | more -> none
albums on screen: 51, ignored addresses: 11
/t/hotpic?page=3 -> skipped, it answered with this page before
… all five addresses skipped
```

Three facts in four lines:

1. **The list had 51 albums, not 49.** Two had appeared since the cached section was written.
2. **`?page=2` "worked" once.** My rule was "a page with any new album is progress", so the
   front page plus two recently published albums was accepted as page two and the pager
   advanced to page three.
3. **Page three skipped everything.** Every address answered with the same page again, was
   marked useless, and from then on each scroll had nothing left to try.

So the app was not failing to find a page two. It was **mis-taking the first page for page
two**, because the site keeps publishing albums — and a list that grows by two albums a day
looks exactly like a pager to any test that only asks "is anything here new?" The static page
also says `pager: none`: `/t/hotpic` publishes no pager at all. The site's own forward control
is a *button* whose handler appends a batch — visible in the speed section of the same report
as `page-button`, 9 s per click.

## Fixed

- **`Pager.isProgress`** replaces "any new album". A real next page shares almost nothing with
  the page on screen; a front page that gained two albums shares nearly all of it. The answer
  must be at least a third new (floor of three, never more than the page holds), which rejects
  the front-page-again case by a wide margin and still pages a two-album list.
- **The home feed, the section and the tag walk all use that rule now**, so no list can be
  advanced by the site publishing a couple of albums.
- **The engine is asked twice.** A button whose handler appends is clicked, the page settles,
  and if nothing new arrived the pager asks again before saying "no more". Two rounds, and
  only when a control was actually found.
- **The control is described in the report**, via `SiteEngine.lastPagerDetail`: tag, id,
  classes, text, and any `data-*`/`onclick`/`href` it carries. `pager: none` in the static
  HTML plus `engine: button -> …` with the control's own markup is the fact that identifies
  what this site does at the bottom of a list — and it now appears in Diagnostics without
  anyone having to run the pager probe.

## What is still honest to say

`/t/hotpic` publishes no pager, and its albums are appended by a script when something is
clicked. If that control turns out to be an infinite scroll with no button (the engine's
`none`), then the only reader left is scrolling the live page — which `pagerReport` and the
new detail line will now state as a fact rather than a guess. The next report will contain
the control's markup, which is the missing half of this problem.

## The two player requests

- **Like, as a heart, immediately left of the speed.** A filled heart when the file on screen
  is liked, an outline when it is not; one tap marks it, and marking it also files it into
  `Download/HotPic/Liked/` — the auto-download from 1.38.8, now reachable from the chrome
  instead of only from the menu. The heart follows the page when you swipe.
- **A zoomable player.** Pinch on the video and the surface scales (1x–4x, clamped, with a
  HUD that says the factor). It is the PlayerView being scaled, not a re-decode, so it works
  on every clip the decoder already plays. One finger changing brightness or volume while
  zoomed still works; a pinch never turns into a volume jump when one finger lifts; leaving
  for picture-in-picture resets the zoom, because a cropped little window is a bug.

## Every feature asked for so far, and where it lives

| Asked in | Feature | Entry point now |
|---|---|---|
| 1.38.7 | liked clips play one after another | reader menu, "Autoplay next clip" |
| 1.38.7 | liked files list | home menu, "Liked files" |
| 1.38.8 | swipe for brightness/volume | drag over a clip or a picture |
| 1.38.8 | liked → auto-download | reader menu *and* the new heart |
| 1.38.8 | repeat / A–B over a section | reader menu, markers A/B, badge on the clip |
| 1.38.8 | Downloads as a folder browser | home, download icon |
| 1.38.8 | resume where you stopped | automatic, "Resuming at 1:23", clearable in Settings |
| 1.38.9–10 | pagination | Diagnostics `== paging ==`, every attempt |
| **1.39.0** | **like heart left of speed** | video chrome |
| **1.39.0** | **zoomable player** | pinch on the video |
# 1.38.10 — the report from the phone, and the line in it that was the bug

1.38.9 shipped the pager with a Diagnostics block that names every address it tried. The
user installed it, scrolled, and sent the block. It is the first paging report in this
repository that is evidence rather than a symptom, and the bug is visible in four lines:

```
== paging ==
page number: 1, next page url: not known, control: none, feed url: https://hotpic.cc/t/hotpic
last page: pager: not read yet
section Hotpic (/t/hotpic)
/t/hotpic?page=2 -> 49
```

## What those lines say

- The list being paged is a **tag section**, `/t/hotpic`, 49 albums on screen.
- Exactly **one** address was tried. It answered **49 cards** — the same 49 albums that
  were already there — and the app stopped.
- The remaining candidates (`?paged=2`, `/t/hotpic/page/2/`, `/t/hotpic/?page=2`) were
  **never tried**, because `loadMoreSection` broke out of the loop on the first answer
  that had *any* cards, without asking whether they were new.
- The page's own pager was **never read**, so the one fact that would settle this — whether
  `/t/hotpic` publishes a page two at all, and where — was not in the report.
- The report printed the **home feed's** state (`page number: 1`, `next: not known`) while
  the user was looking at a section, which is why the numbers looked empty.

That is the whole story of three releases of "still pagination": a section list that
ignores `?page=2` made the app believe it had reached the end of the list, on the first
candidate, without ever asking the page where its next page was.

## Fixed

1. **A page only counts as progress when it carries albums that are not already on
   screen.** `Pager.fresh` is that test, and it is now the acceptance rule for a section —
   the home feed has had it since 1.38.7, and this is the same rule finally applied to the
   other list.
2. **Every candidate is tried**, in order, and each one is written to the report with its
   card count and how many were new — so `/t/hotpic/page/2/` gets its turn.
3. **The page's own pager is read and reported** (`pager: rel=next -> …`, `pager: none`),
   whether or not the candidates worked. `pager: none` is now an answer, not a silence.
4. **A load-more control's address is fetched** for a section too, before the WebView.
5. **Addresses that answered with this page are remembered** and skipped next time, so one
   scroll no longer spends its budget re-learning that `?page=2` is ignored.
6. **The report is source-aware**: a section prints the section's page number, its next
   link, its control and what its last page said; the home feed prints its own.

## What happens now, on that same list

The next scroll on `/t/hotpic` tries `?page=2` (49 cards, 0 new, remembered as ignored),
then `?paged=2`, then `/t/hotpic/page/2/`, then `/t/hotpic/page/2`, then the address the
page itself named, and finally the engine clicks or scrolls the real page. If none of them
carries a new album, the report will say so with the page's own pager line next to it —
and that is the honest end of that list rather than a failure of the app.

## Limits

- **This is still not proof from here.** The environment can reach GitHub only; the fix is
  derived from the user's own report, which is the strongest evidence in the repository and
  the first such evidence for paging. If `/t/hotpic` has no page two, this release will
  correctly report that instead of pretending.
- **The tag-graph fallback does not run for sections.** It appends albums from other tags,
  which is right for a home list with nothing after it and wrong for a list that says
  "everything tagged hotpic" — a section that ends now ends.
- **Dead addresses are remembered per app run**, not on disk; a restart retries them once.
# 1.38.9 — pagination, treated as a thing that cannot be guessed

This is the fourth release to touch paging and the third in which the user has said, after
installing it, "still pagination". The pattern is the finding: **every previous fix was a
better guess about markup nobody in this repository could see.** 1.38.7 in particular
added the right idea — adopt the album list the site's navigation points at — but left it
as one branch inside a chain of guesses that could not be tested and, when it failed,
reported nothing.

So this release does not add another guess. It changes what paging is allowed to rely on.

## What was actually insufficient before

Reading the 1.38.7 code against the complaint:

1. **Discovery lived inside the fetcher.** `FeedFetcher.nextOf` read `rel=next`, pager
   anchors and numbered links, and it was private and untested. A mistake in it — a
   selector that no longer matches, a site that puts its numbers in `data-page` — was
   invisible to every gate in this repository.
2. **After adoption, the next page was a guess again.** The adopted `/albums` list set
   `nextPageUrl` from the list's own next link; nothing else moved forward. If that link
   was absent, every later "more" re-tried `?page=2` against a list that does not page that
   way.
3. **A "load more" control's own address was never fetched.** The app could ask a WebView
   to click such a control, but it never read the address the control carries
   (`data-url`, `href`) — which is the address the page names, in the page's own words.
4. **Section paging wrote nothing to diagnostics**, so a category that would not page
   produced no evidence at all.
5. **There was no path that always produces new albums.** Every branch could end in "no
   more albums" on a list that visibly has more, because all of them needed a *page two*
   to exist.

## What changed

**One decision point, tested.** `Pager.kt` is a pure function of HTML and a base address:
`rel=next` → a pager control that says next → a numbered pager (including numbers kept in
`data-page`/`data-paged`, which no earlier version could follow) → a load-more control's own
address → nothing. It is free of Android and of `Trust`, so CI runs seven cases over markup
(`PagerTest`), including the shape that used to be invisible and the case where a page has
no pager at all and must say so rather than invent one.

**The address the page names is fetched before any number is guessed.** A discovered
load-more address is tried with and without the page number; `?page=2&page=4` is no longer
sent anywhere, because an existing page parameter is now rewritten rather than appended.

**When a list has no page two, the grid grows from the site's own graph.** A tag page
(`/t/<tag>`) is a list of albums like any other. When neither the page's link nor a guessed
number yields anything new, the pager walks one unread tag the page itself linked, and adds
those albums. Every tag is walked once per app run. This is not paging in the site's sense —
it is the app refusing to stop at page one when more albums are one link away — and it is
the one branch that cannot fail for want of a page number.

**Everything is reported.** `== paging ==` now prints the paging state (page number, next
address, control, feed address, what the last page said about its pager) above a trace of
every address tried with its answer and how many albums were new. Sections write the same
trace. If it still fails, the Diagnostics copy names the rule that failed instead of being
one more report of the symptom.

## Limits, stated plainly

- **I still cannot see the live site.** This environment reaches GitHub only. The discovery
  rules are written against the conventions list pages use and are now tested against
  markup, but whether hotpic.cc uses one of them is a fact only the phone can settle. What
  is new is that the failure will now say which rule it was.
- **The engine remains the last reader** for a list drawn entirely by script with no
  address anywhere. It clicks the pager, then a load-more button, then scrolls.
- **The tag walk mixes sources.** Albums from tag pages are appended to the home grid, in
  the order the walk found them. They are real albums from the site; they are not the next
  page of the list that was on screen. It only runs when nothing else answered.
- **`?start=` is read as a page number.** An offset-style pager (`?start=20`) is treated as
  page 20; good enough to follow, wrong as a label.
- **No instrumentation test.** As everywhere in this repository, a green CI does not mean
  the phone showed a second page.
# 1.38.8 — five features, and the audit that found the first one was wrong

The request was five features and then "a thorough audit and fix". This section is written
in that order, and the audit part is not a formality: **one of the five features was
implemented twice, and the first implementation would have broken the photo viewer.** CI
compiled it. Nothing in this repository can catch a touch-stream mistake, which is the
single most important thing on this page.

## What was asked, and what "done" means

| Asked | How it can be shown to work |
|---|---|
| Swipe for brightness/volume in the reader | a vertical drag over a clip or a picture raises/lowers the phone's music volume (right half) or the window's brightness (left half), with a HUD saying which |
| Mark liked → auto-download | liking a file in the reader leaves it in `Download/HotPic/Liked/`, visible in Downloads, without a second tap |
| Repeat / A–B over a section of video | two markers, playback holds between them, a standing badge says so, autoplay does not leave the section, clearing is one menu entry |
| Downloads screen as a folder browser | every file in `Download/HotPic/` is listed after the live list, newest first, and can be played, handed to another app, or deleted |
| Resume where you stopped | reopening a clip continues where it was left, says how far in it is, and starts from the beginning once it was watched to the end |

## Progress, feature by feature

**Volume and brightness over pictures.** Clips already had both (the `GestureOverlay` on the
video page). Pictures did not, and the reason is architectural: the overlay is a sibling laid
over the surface, so on the video page it owns the whole touch stream. On the photo page the
picture has to own that stream — pinch-zoom, pan and double-tap zoom all live in it — and a
sibling layer cannot hand a drag back once it has given the stream away. The first attempt put
the same overlay on the photo page and disabled its seek mode; **it would have eaten every
touch, killing pinch, double-tap and tap-to-toggle-chrome**, and it could never have received
the vertical drag either. The shipped version moves the drag detection into `ZoomImageView`
(`onVerticalSwipe`) and leaves the touch stream where it already was.

**Like → download.** `Liked.toggle` still records the file; on a successful like the reader
also calls `DownloadFlow.start` for that one item, with the folder name `Liked`. That is the
same path the save button uses, so: an already-saved file is not fetched twice, a stream
manifest is refused by name, a running download is refused by name, and the file appears in
the folder browser like anything else.

**A–B repeat.** Two positions (`loopStart`, `loopEnd`) and `enforceLoop` in the existing
500 ms ticker: when playback passes B it seeks back to A. Not the player's own repeat mode,
because that repeats whole files. Set from the reader's menu (the labels track what is already
set), shown as a standing badge on the clip rather than a message that disappears, dropped when
the page changes, and honoured by autoplay — a section repeat and "next clip" are contradictory
instructions, so the section wins. A position is not written to `Resume` while a section is set.

**Downloads as a folder browser.** `SavedFiles` reads `Download/HotPic/` back from MediaStore
(`Downloads` on Q+, `Files` by `DATA` path on 8/9), newest first, capped at 500 rows. The
screen keeps its live progress list on top and puts the shelf below it with section headers;
tapping a file plays it in the reader as a queue (so the next saved file follows), holding it
offers play here / open in another app / delete. Two supporting changes were needed: the reader
now plays `content://` addresses directly (no page read, no referer, no copy) and `Thumbs` can
decode a picture from a content uri, which is what makes a saved *photo* openable at all.

**Resume.** `Resume` keeps one position per clip, keyed the way the offline index keys files
(path, not host) so a file found on another CDN name keeps its place; local files are keyed by
their whole uri so `/1234` from the site cannot collide with `content://…/1234`. Written every
two seconds while playing and forced on pause, sought *before* `prepare`, announced with
"Resuming at 1:23", dropped within ten seconds of the end, skipped inside an A–B repeat, capped
at 400 entries, and clearable from Settings ("Forget where I stopped").

## Issues found by the audit, and what happened to them

Fixed in the same release:

1. **The photo gesture layer (above).** The headline finding, because it was mine, in this
   release, and it passed CI.
2. **Android 8/9 could not read its own shelf.** The folder browser queries MediaStore, which
   needs `READ_EXTERNAL_STORAGE` there; the app only ever declared and requested `WRITE`.
   Declared with `maxSdkVersion="28"` and requested alongside write in `DownloadFlow`.
3. **Deleting a file the install does not own always failed.** Android 11+ refuses a direct
   delete of media the current install did not create, and the app reported "the phone refused
   to delete it" for a file the user had just confirmed deleting. It now falls through to
   `MediaStore.createDeleteRequest`, the system's own confirmation.
4. **`LIKE 'Download/HotPic%'` matched a sibling folder** (`Download/HotPicOld`) and would have
   listed another app's files as this app's downloads. Now `Download/HotPic/%` or exactly
   `Download/HotPic`.
5. **The offline branch ignored the remembered position.** A starred album's own clip started
   from zero even though the network path resumed. Both branches seek now.
6. **A kept clip with no saved position still wrote nothing** — unchanged behaviour, checked
   deliberately: `Resume.remember` drops anything under five seconds.
7. **The resume store was unbounded** and could collide (`/1234`). Capped and keys are
   scheme-aware.
8. **An archive in the folder was a row that did nothing when tapped.** Now a tap hands it to
   another app, and the meta line says "Archive" rather than "Photo".
9. **Section labels were repainted twice a second** while a download ran, because rows were
   compared by identity and a header is rebuilt with a fresh lambda every tick. Compared by
   text now.
10. **Dead code:** `SavedFiles.exists` was written and never called. Removed.

Left alone, deliberately:

- **A swipe down no longer closes a picture.** On the photo page one vertical drag cannot mean
  both "brightness/volume" and "close", and the user asked for brightness/volume. Closing stays
  on Back and the chrome's close button. This is a real trade, not an oversight; if it is the
  wrong way round, it is a two-line change in `PhotoHolder.bind`.
- **A–B markers do not survive leaving the reader.** They belong to a clip being watched, not
  to a file, and persisting them would surprise the next open.
- **The folder browser is a list of one folder, not a tree.** `Download/HotPic/` and its album
  subfolders are flattened, newest first; there is no browsing *into* a folder and no rename.
- **Like → download only exists in the reader**, because that is the only screen with a like
  action. A grid-level like would need a long-press menu nobody has asked for.

## What the audit says about the gates

Ten releases of gates (layout, resources, main-thread, extractor suites, source-drop check,
CI compile, one Kotlin test suite) would all have stayed green with a photo page that could
not be pinched, tapped or zoomed. That is worth stating plainly: the gates test *structure and
extraction*, and the touch-stream class of bug is only visible by reading the view tree or by
holding the phone. The one thing I could add cheaply was a test for the new decision procedure
that has no Android dependency — `SavedKind` (video / photo / archive / file) — which is now a
JUnit suite of four cases in CI.
# 1.38.7 — the album that needed a reload, paging on a page with no pages, and a queue

Three things came from a phone this time, with screenshots: an album that showed grey
squares and no play buttons until it was reloaded, pagination that still did not work, and
a request for clips to keep playing one after another the way a player does.

## The album that needed a reload

Two faults, both in the path between "the pictures are already here" and "the file behind
each picture is known":

**A page that painted from the cache never asked anything.** `PageHolder.bind` had a fast
path: if the repository already had the album's items, draw them and skip `load()`. That is
the right thing for the pictures — and it was also the only place that called
`Repository.loadAlbum`, which is what starts reading the item pages. So an album whose
cached copy still held placeholders sat there as grey squares with no play buttons: the
work that would have filled them in was never started on that screen. `PageHolder` now
calls `Repository.ensureResolving`, which reads the pages behind any item that has no file
yet, does nothing when there is nothing to do, and re-opens an album that an earlier pass
had marked finished while leaving placeholders behind.

**A resolved tile did not always repaint.** The album screen applied an update only when
the new item list compared unequal to the old one. A tile that changed from "placeholder
picture" to "video with a poster" is a real change, but the comparison was one reference
away from lying, and the grid's own rebind rule — repaint only the cells whose picture or
kind changed — is already precise, and already cheap. The screen now applies every update
it is handed and lets the grid decide what to redraw.

Both fixes are of the same shape: an optimisation that was correct for pictures became
wrong once the tiles also had to learn what they *are*.

## Pagination

Paging guessed `?page=2`, `/page/2`, `?p=2` from the current list's address, then fell back
to the engine scrolling the real page. If the front page is a hero page rather than a list —
which this app already special-cases when it decides what to load — then every guess was a
page that does not exist, and the engine was asked to scroll a page with nothing after it.

Two changes:

* An answer that carries only albums already on screen is no longer taken as the next page
  (the rule search got in 1.38.2, and the home feed did not). The site's own `next` link is
  kept when a guess is rejected.
* When nothing answers, the app now **adopts the album list the front page links to** —
  the same `nav` entry it already used to find the list at startup — fetches that, merges
  it, and pages *that* from its own address. Paging happens where the site keeps its pages.

And because this is the third report of the same symptom, the Diagnostics screen now has a
`== paging ==` section: every address tried, what it answered, and how many of its albums
were new. If it still fails, that section says why instead of asking for another guess.

## The queue

* **Clips play one after another.** When a video reaches the end, the reader moves to the
  next clip in the list and plays it. On by default, switchable in the reader's menu, and
  remembered. Pictures are skipped: this is a clip queue, not a slideshow. A saved album is
  a list like any other, so its clips now play straight through, offline.
* **Liked files.** The reader's menu can mark the file on screen — one clip out of an album
  that is not worth saving whole. The list is stored the way the other lists are (atomic
  write, backup recovery) and lives in the home menu as "Liked files", which opens the
  reader on the whole list so the queue plays it. This is the "individual favourite" that
  albums already had and single clips did not.

# 1.38.6 — a pass with no reviewer, and the first test that runs

With no report to answer, the job was to look for what the last audit could not see: defects
introduced by my own fixes, and the one thing this project has never had — a test that
executes code instead of compiling it.

## The over-correction 1.38.5 introduced

`Trust.isSiteUrl` became https-only in 1.38.5, answering the audit's SEC-02. It also quietly
changed what "is this a HotPic address" *means*: a page that hands the app an absolute
`http://hotpic.cc/album/…` link now looked like a foreign link, and a link the app refuses is
an album missing from a grid the site draws perfectly well. That is the class of change that
takes a week to notice and looks like "some albums don't open".

The question and the transfer were being confused. "Is this ours" is about the host; "may I
fetch it" is about the scheme. Only the second may refuse an address:

* `isSiteUrl` answers for http and https again, on a HotPic host. A scraped link is never
  dropped for its scheme.
* The scheme is enforced where bytes move, and only there: cleartext is forbidden app-wide by
  `network_security_config.xml`, `Http.get` rewrites http to https before it builds a request,
  and the WebView reloads an http page over https before it loads it. `SiteEngine`'s check now
  runs the upgrade *first*, because with `isSiteUrl` answering yes for http the old order would
  have handed the page to a WebView that cannot load cleartext at all.

Nothing fetches over http after this. The difference is that an http link now works instead of
vanishing.

## Fixed

**A bookmark's file could be one write behind.** (PERF-01, the debt of 1.38.5) Moving the write
off the click path was right; making *every* write deferred was not. A background caller — the
favourite sync, an import, a repair — now writes synchronously, because it is not the thread
that draws. Only a main-thread caller queues.

**The home feed could say "no more albums" on a page it had already seen.** (pagination) A pager
that ignores `?page=N` answers with page one; `loadMoreHome` took the first non-empty answer as
the next page, merged nothing, and reported the end of the list. Search has handled exactly this
since 1.38.2 — it accepts an answer only when it carries an album the feed does not already
have — and the home feed now does the same, keeping the site's own `next` link when a candidate
was rejected so the following attempt follows it instead of guessing.

## New: tests that run

`app/src/test/java/cc/hotpic/browser/SafeFileTest.kt` — eight cases, plain JUnit, no emulator
and no Robolectric, because `SafeFile` is `java.io` and a diagnostic that no-ops without a
context. They cover what the class exists for: the round trip, the backup keeping the previous
contents, a missing directory, a corrupt primary recovered from `.bak`, two unusable copies
answering `null` rather than "no albums", a decoder that throws, and an empty index staying
empty. CI now runs `testDebugUnitTest` beside `assembleDebug assembleRelease`, so a regression
in the write path fails a check instead of costing someone their library.

That is TEST-01 begun, not closed: `Trust`, `Offline` and the download paths need Android
classes and therefore Robolectric or a device.

## Looked at and left alone

The album pager, the grid adapters, the reader and both services were read end to end in this
pass. What is there is defensive in ways that are not obvious — a bind token that is *not*
required for a late album answer (requiring it was the "page sits on loading" bug), a fade that
only runs when the page being filled is the page being looked at, a paging lease instead of a
lock so one dropped callback cannot stop the grid growing forever. Nothing in them was changed
on a hunch; a guessed edit in this code is how the previous two regressions happened.

# 1.38.5 — the 1.38.4 audit: almost every finding was true

A second outside review, this time of 1.38.4 rather than 1.38.0, arrived with 40 findings.
Unlike the previous report it had the real tree, and it was right about nearly everything it
said. Nineteen findings are fixed here. The rest are listed at the end with the reason each is
not a change made today — several are real work, not disagreements.

The one thing it could not do is grade its own severity: it rates eleven findings P1, which on
a phone app that scrapes one site is not a useful order of work. What follows is ordered by
what breaks a user's day, not by the label in the report.

## Fixed

**An offline album could say "Offline" with a file missing.** (FUNC-01) The completion test
was `done >= total`, and `done` counted *attempts*: a refused fetch still counted down the
latch, so an album with a 404 in it finished as complete and never queued itself for repair.
A second counter now only goes up when a file is actually on disk and in the index, and
`complete` requires all of them.

**Clearing the library could be undone by a save that was already running.** (FUNC-02) The
offline index now carries an epoch. A clear-all bumps it *first*, then stops the service, then
empties the disk; a worker that started before the bump compares the epoch before it writes a
file, before it writes an index entry and before it marks the album finished — and drops the
work instead, deleting the file it had just fetched. A save can no longer resurrect a cleared
album.

**A damaged index was still read as "no albums".** (FUNC-03) 1.38.4 made writes atomic but the
reader still took any non-empty file as gospel: a half-written array from an older build, or a
disk error, parsed to zero albums and the `.bak` was never consulted. `SafeFile.readValidated`
now parses inside the fallback, so an unreadable primary is retried from the backup and only
"both unreadable" means empty. Both the offline index and the bookmarks use it.

**The atomic write still had a destructive path.** (FUNC-04) When `renameTo` failed, 1.38.4
fell back to `writeText` — the exact truncate-then-write the class exists to avoid — and
returned success without syncing. Now the backup is written and synced through the same
helper, a failed rename first tries delete-then-rename, and if that fails too the write
returns `false` and leaves the previous file alone.

**A ZIP archive ignored the publish result.** (FUNC-10) The single-file, parallel and
copy-from-phone paths all check `publishTarget`; the archive path called it and threw the
answer away, so an archive that stayed `IS_PENDING` was announced as saved while no gallery
would ever show it. It is checked now, and a refusal turns the job into a failure.

**The archive's worker pool leaked on failure.** (FUNC-11) `shutdownNow()` sat inside the try
block, so an exception while writing an entry left its workers holding temp files until the
process died. It is in the `finally`, next to `zip.close()`.

**Cancelling a download could not interrupt the request that was connecting.** (FUNC-13) The
single-stream path added its `Call` to `activeCalls` *after* `execute()` returned headers, so
a cancel during connect or while waiting for headers had nothing to cancel. Both that path and
the one-byte range probe now register before executing.

**A range download accepted a range it did not ask for.** (FUNC-12) Only the code and a
minimum length were checked. A proxy answering `bytes 0-1023/900000` when asked for
`bytes 524288-1048575/900000` produced a file of the right length with the wrong bytes in it —
corruption that passes every later check. `Content-Range` is now parsed and the start, end and
total have to match the request (the end may be clamped only on the last range).

**An http link opened a cleartext page.** (SEC-02) `Trust.isSiteUrl` accepted `http`, and the
network configuration permitted cleartext to hotpic.cc, hotpic3.cc and kiwi99.space — every
domain the app reads anything from. Site URLs are https only now, the cleartext exception is
gone, and an http address is *upgraded* by `Trust.secure` rather than refused, so an old link
still opens. The WebView reloads an http page over https and blocks the plain load.

**A redirect could leave the trusted hosts.** (SEC-03, partly) OkHttp still follows the hops,
but the *final* address is now checked before a single byte of the body is parsed: https only,
and the host has to be one the app already trusts for pages or media. A trusted page that
bounces to `example.com` is refused by name in the log. Full hop-by-hop validation is not
here — see the end.

**Pages had no size ceiling.** (FUNC-14, partly) `body.bytes()` read whatever arrived.
`Http.get` now refuses a declared length over 8 MiB and stops at the cap while reading, and
refuses a non-HTML body where HTML was asked for only by content type — the sniffing stays.

**A page fetch could be UDP-spoofed on the fallback resolver.** (SEC-08, partly) The UDP path
sent a random transaction id and never looked at it again, so any reply that arrived first was
believed. Replies are now accepted only from the resolver that was asked, with our id, the
response bit set, no truncation, `NOERROR`, exactly one question, and that question naming the
host we asked about. DNS-over-TLS gets the same id check.

**Starring an album fsynced on the UI thread.** (PERF-01) This was the debt 1.38.4 created.
The list is still updated in memory inside the click, so the star flips immediately; the write
now goes to a single writer thread, in order, last snapshot wins.

**The thumbnail cache was sized against a heap the app does not have.** (PERF-02) 1.38.4 asked
`ActivityManager` for `largeMemoryClass` — the size the heap would have if the manifest asked
for `largeHeap`, which it does not — and could therefore budget 96 MB of a much smaller heap,
which is how the process gets killed while the grid is still filling. It is now a fifth of
`Runtime.maxMemory()`, clamped to 24–48 MB.

**Downsampling looked at width only.** (PERF-03) A 400 × 6000 strip has a small width and an
enormous decoded size; `inSampleSize` is now chosen from the longer edge.

**An APK was validated by two bytes.** (SEC-07) The manifest is now read before the installer
is offered: the package has to be this app and the version code has to be higher than the one
installed. Android's signature check remains the authority — this is a preflight with a
readable message, not a replacement.

**An unfavourited album still downloaded.** (FUNC-07) Queue entries now carry why they exist.
A job that exists because the album is bookmarked is dropped before it starts if the bookmark
is gone, so un-starring stops the data spend instead of merely preventing new requests.

**Two build-reproducibility findings.** (BUILD-02, BUILD-03) `package-lock.json` is committed
and CI uses `npm ci`; every action is pinned to a commit SHA with its tag beside it.

## Not changed, with the reason

* **SEC-01, the signing key.** Unchanged, and the audit agrees it cannot be fixed by deleting
  a file: existing installs only accept an update signed by the same key. The honest fix is a
  new package name and a reinstall for everyone — a distribution decision, not a commit.
* **SEC-04, media hosts trusted by file extension.** Kept, deliberately. The site has moved
  its CDN from `cdn3` to `cdn5` mid-session; refusing an unknown host whose path is plainly a
  picture is exactly how every thumbnail went blank in 1.37. The mitigation is the redirect
  and downgrade checks above plus ad-block host refusal, not a strict host list that would
  break the app the next time the CDN moves.
* **SEC-03 hop-by-hop redirects.** The final address is checked, not every hop. Doing it
  properly means one shared transport that follows redirects by hand with a policy per hop —
  that is a redesign of `Http`, `DownloadService` and `OfflineService` together, and it will
  be done as one piece of work rather than three slightly different ones.
* **SEC-05, third-party subresources in the hidden WebView.** The guard script and the ad
  blocker cover known hosts; a categorically allow-listed resource policy risks the site's own
  player frames, which is the failure this app has already had once.
* **SEC-06, the update token.** Still in app-private preferences. Encrypting it with an
  Android Keystore key needs a migration for existing values, and the token is optional and
  read-only.
* **SEC-08, DNS-over-TLS endpoint identity.** The id check is in; connecting by IP without
  setting the resolver's name still does not prove the peer beyond the certificate chain.
  Fixing it needs hostname-based DoT endpoints, which changes the fallback list.
* **FUNC-05/FUNC-06, the offline state machine and orphan sweep.** Both are real. Neither is
  a line change: a state machine touches every write in `Offline`, and a sweep can delete a
  folder a just-started save had created. The epoch above closes the worst of the race; the
  rest is its own pass.
* **FUNC-08, duplicate stems.** Pairing is by file name, and two different files can share
  one. Fixing it needs a fixture that proves the site actually does that.
* **FUNC-09, media validation of offline fetches.** Videos are still sniffed, images are not
  checked for being images. `MediaSniff` can do it; the reason it was not switched on today is
  that a refusal has to retry through the next CDN host, which is a change to the save loop.
* **PERF-04 to PERF-09, UI-01 to UI-05, LIFE-01 to LIFE-03.** Real, none of them urgent:
  stale thumbnail requests, the pool count, adapter diffs, startup hydration, throttle state,
  touch targets, column counts, font scaling, labels, saved state, and the device matrix.
* **BUILD-01, the Gradle wrapper.** The build environment here has no Gradle, so a wrapper
  JAR cannot be generated and committed from it. CI installs Gradle 8.9 by version; adding
  the wrapper is a one-command job on a machine that has Gradle.
* **TEST-01, Kotlin tests.** Still none, and the honest statement stands: CI compiles, it does
  not run the app. The two pure-JVM candidates (`Trust`, `SafeFile`) both touch `android.net`
  and `Context`, so they need Robolectric — worth doing, not worth guessing at in a release
  whose only compile gate is the CI that would run them.

# 1.38.4 — a second outside audit: what survived, and what did not

A 1,187-line audit of 1.38.0 arrived with 30 findings. Every one was opened against the
current tree (which already contains 1.38.1–1.38.3) before anything changed. Eight were real
and are fixed here; the rest were either already answered, already fixed in the last three
releases, or judgement calls this file has made on purpose. Both lists are below, because a
report that only lists what was fixed is a report nobody can check.

## Fixed

**The CI token could write.** (SEC-02) `permissions: contents: write` sat at the top of the
workflow, so the jobs that run a pull request's Gradle and npm code held a write-capable
token. It is `contents: read` now; only the release job asks for write, on itself.

**The hidden engine cancelled every subframe.** (FUNC-01) `BrowserActivity` was fixed to let
same-site frames load in 1.38.0 — `SiteEngine` was not, so the engine still threw away the
site's own player and preview frames along with the ads. Same policy in both now: a same-site
frame loads, anything off-site is blocked and counted.

**The offline index could be lost by a kill.** (FUNC-05) `indexFile().writeText(...)` truncates
the live file and then writes it; a process death in that window leaves half a JSON array, and
the reader of a half-written index concluded "no offline albums" — every saved album gone from
the app while its bytes sat on disk. `SafeFile` writes a temp file, flushes it to the platter
(`fd.sync()`), keeps the previous contents as `.bak`, and only then replaces the file. Reads
fall back to the backup instead of reporting emptiness. Bookmarks get the same treatment.

**A failed publish was reported as a saved file.** (FUNC-06) `publishTarget` swallowed the
MediaStore `update()` result, so an entry that stayed `IS_PENDING` — invisible in every
gallery and file manager — was counted as done. It returns a Boolean now, and all three save
paths (single stream, parallel ranges, copy from the offline library) report "the phone
refused to file the download" and discard the pending entry instead of calling it saved.

**Offline files were paired with pages by array position.** (FUNC-02) The grid's item links
and the page's structured data come from two different extractors; pairing them by index
attached one album's file to another tile's page whenever the orders disagreed. They are
paired by the one identifier both carry — the file name the thumbnail is derived from — and
position is only used when both lists are the same length, which is the old behaviour kept as
a last resort.

**A thumbnail could be any size.** (PERF-01) `body.bytes()` allocated whatever arrived, twelve
at a time, before any dimension check. The read is capped at 8 MB (null → logged as
"over 8 MB", not latched as permanent), the decoder pool follows the device's cores (3–8
instead of a fixed 12), and the bitmap cache is a fifth of the app's memory class (24–96 MB)
instead of a flat 96 MB that a 1 GB phone could never honour.

**The sign-in view was a general-purpose WebView.** (SEC-06) It had file and content access
on, third-party cookies on, and no scheme filtering. File/content/geolocation access are off,
third-party cookies are off, and `file:`, `content:`, `javascript:` and `intent:` are refused
outright. It still follows the site's own redirects — a sign-in that cannot hand over to an
authenticator is a sign-in that fails — but when it leaves HotPic the bar shows the host, so
the user can see where they are in a view with no address field.

## Not changed, and why

* **SEC-01, the signing key in the repository.** Deliberate and unchanged: the app is
  sideloaded, and every release must carry the same certificate or it will not install as an
  update. The password is in the build file, which means anyone with the repository can sign
  an APK that installs over this app. The fix is a distribution decision — a new package with
  a new key and a reinstall for every user — not a code change, and it is written down here
  rather than quietly ignored.
* **FUNC-10, the page script's host-agnostic dedupe key.** That is the design, and
  `Offline.key` does the same thing on purpose: the same file is served from `cdn3`, `cdn4`,
  `cdn5`, and treating those as different files would download one picture four times.
* **PERF-05, the player's cache opening on the main thread.** Real, and measured in
  milliseconds on this app's cache sizes; the alternative is building the player off the main
  looper, which is a much larger change than the problem.
* **SEC-04/SEC-05/SEC-07/SEC-08, UI-01/02, BUILD-01/02/03, TEST-01** — noted and on the list,
  not silently dropped: redirect policy, media-host trust, the update token in plain
  preferences, APK identity on update, touch targets, configuration changes, the JS lockfile,
  pinned action SHAs, and the absence of Kotlin unit tests. Each is a piece of work, not a
  line.

# 1.38.3 — the video player, looked at properly

The player had the obvious things (decoder fallback, a no-picture watchdog, a handoff to the
phone's own player, PiP, offline playback). What it did not have was the boring half: audio
focus, a surface that survives, and a picture-in-picture window that keeps playing. Those
are the five below.

## Two soundtracks at once

`ExoPlayer.Builder` was built without `setAudioAttributes(..., handleAudioFocus = true)` and
without `setHandleAudioBecomingNoisy(true)`. So a clip played *over* whatever music was
already running — the music app was never told to stop, and never resumed when the clip
ended — and unplugging headphones played the clip's audio out of the phone's speaker in a
quiet room. Both are one line each, and they are the difference between a video player and a
VideoView.

## Picture-in-picture opened on a frozen frame

`onPause()` paused the player unless `isInPictureInPictureMode` was already true. While
*entering* PiP, `onPause` runs **before** the mode flag flips on several Android versions,
so the flag was false, the player paused, and the little window opened on one still frame
with the sound stopped: PiP looked broken. The request is now remembered across that gap
(`pipRequested`), cleared when the transition is refused, and the mode callback re-points the
surface at the player — a PiP window gets a new surface, and without that it keeps showing
its opening frame.

It also *opens by itself* now, the way a video app should: `onUserLeaveHint` on Android 8–11,
`setAutoEnterEnabled(true)` on 12+, both only while a clip is actually playing — leaving from
a photo, a paused clip or a broken one opens nothing. The flag follows the screen
(`updatePipParams` on every play/pause and page change) so a photo never inherits it.

## Playing a saved clip copied it a second time

Every address went through the video cache, including `file://` from a saved album. Playing
an album offline therefore wrote a second copy of every clip into `MediaCache` — a 400 MB
album cost 800 MB after one viewing — and put the cache between the player and a file that
cannot fail to arrive. `LocalAwareDataSource` sends `file://` and `content://` straight to
the platform source and keeps http(s) on the cache, where it earns its keep.

## A surface that arrives late, and a pause that does not survive

The surface attach retried for half a second (4 × 120 ms) and then gave up — enough for a
warm layout, not after a rotation or a slow first frame, and the failure looks exactly like
"sound, no picture". It retries for ~1.5 s now, and if the player is already attached but no
frame has ever been drawn, the surface is re-pointed once (setting the same player again is a
no-op; detaching and attaching is what makes the decoder draw into the new surface).

`onResume` set `playWhenReady = true` unconditionally, so pausing a clip and switching apps
for a second started it again on return. A pause the user made is remembered
(`pausedByUser`) and survives the trip.

## Smaller, same pass

* The screen no longer times out in the middle of a clip (`keepScreenOn` follows playback).
* The handoff to another player states the mime of the file it is actually handing over (from
  the saved file's name), not the mime guessed from an item page that has no extension — a
  player that refuses `application/octet-stream` now opens the clip.
* "Save this file" from the reader no longer produces a file called ` – file.mp4` when the
  album title is blank.

# 1.38.2 — the three that were still there

Three reports, three different mechanisms. Each was reproduced in the code before anything
was changed, and each fix is one mechanism, not a workaround.

## Video: the sound runs, the picture never arrives

`ReaderActivity.checkPicture()` is the only thing that can see "playing, but the frame is
black". It ran at 3.2 s and gave up — literally `return` — if the clip was not `isPlaying`
yet, or not `STATE_READY`. A slow start is *exactly* that: on a phone link the player is
still buffering at three seconds. So the check disarmed itself, the audio began a moment
later, and nothing ever looked again. That is the report: stuck frame, sound continuing.

The check now waits through buffering (`waitForFrame()`, bounded at 40 rounds so a dead
clip is not checked forever), and decides on the clip that is *actually running* — ready,
and either playing or with the position advancing past 900 ms. A clip paused by the user
is left alone without counting against it. The retry ladder (platform decoders, then the
message) is unchanged; it just gets to run now.

## The blink when swiping into the next album

`PageHolder.bind()` used to empty the grid **first** and look for the album afterwards:

```kotlin
if (!sameAlbum) gridAdapter.data = emptyList()   // blank, now
val cached = Repository.cached(entry.url)        // ...and only then look
```

so every incoming page went blank for a frame, and if the album was bookmarked it went
blank even though every one of its covers was already on disk. On top of that `apply()`
faded the grid in from `alpha = 0f` on every bind, and a rebind could catch a page
halfway through that fade. Swiping therefore produced: blank → spinner → fade, per album.

Now the cached copy is read **before** anything is cleared, a bookmarked album is drawn
from its saved files immediately (`seedFromOffline`, which `Thumbs` already answers from
disk), `showLoading` never clears a grid that has pictures, and the fade happens once per
page, only for the page the user is looking at. The seeded list also feeds filtering and
"Download this album", so a saved album can be re-saved without waiting for its page.

## Search with exactly one page

`loadMoreSearch` guessed continuation addresses (`?page=2`, `/page/2`, …). When the site
ignored the guess it served page one again; the merge added nothing and the grid concluded
"no more results" — a search that works, but never grows. The first tag page is also now
pinned as the base instead of being overwritten by a later tag.

It now compares what a candidate page actually brings: the albums already on screen are
collected first, and a page that contains no new album is *not* the next page — the next
candidate is tried, up to the page budget, and only then does the grid say there is
nothing more. A next link the site did publish is kept even when the guess failed, so the
following attempt uses the site's own address.

## Saving an album that is on the phone — the by-name case

1.38.1 copies saved files instead of fetching them, looked up by path. That misses the
address spellings the index has never seen (a query string, an encoded name, a file
reached through another CDN). `Offline.localIn(album, mediaUrl)` now settles it inside the
*one* album being saved: by path first, then by the saved file's own name — so two albums
that both hold `01.jpg` can never be confused. A copy also takes its name and its mime
from the saved file (an item that only knew its page address used to be written out with
no extension), and a ZIP entry taken off the phone is named after the file rather than the
page.

# 1.38.1 — saving an album that is already on the phone

A bookmarked album is kept for offline use, and it plays with no signal — so every one of
its files is already on the phone. Saving it again ("Download this album", "Save as one
ZIP") fetched every byte a second time. That is the report, and it was true for both paths:
`DownloadService` never asked the offline library anything.

## What changed

Both jobs look the file up in `Offline` before they look at the network:

* `Offline.localFor(url)` answers with the saved file, keyed by path rather than host, and
  the offline index already answers to both the media address and the item page an
  unresolved tile carries. So a tile that only knows its page still finds its file.
* The plain album save copies it straight into `Download/HotPic/<album>/`, with the same
  MediaStore entry, the same name-uniqueness rule and the same "is this really a video"
  check the network path uses. A copy that fails (a damaged file) falls back to the
  network, so the save still ends with a real file.
* The ZIP save copies it into the temporary entry it would have downloaded into, so the
  archive is byte-identical and the loop that writes entries does not change.
* Both finish with what actually happened: "N files saved to … · M already on this phone".
  A zip that is entirely local now finishes at disk speed, with no data used.

## The other half of the report

"Still some issues, like previous issues" — the shapes that survived 1.38.0 are being
worked through one at a time; the fixes land as they are proven, not in a batch that is
hard to attribute. The next two on the list are the reader's video handoff and the grid's
flicker while a page is being replaced.

# 1.38.0 — an outside review, checked finding by finding

A static review of this source arrived as a report: 5 critical, 5 high, 10 medium, 10 low.
The reviewer had a truncated copy — `CrashGuard.kt` cut off, and `Repository.kt`,
`HomeActivity.kt`, `ReaderActivity.kt`, `HotPicApp.kt` and the rest of the big files absent —
and said so. So every finding was opened against the tree before a line changed. Nine were
real, one was the app's deliberate design, and the rest were already handled or depended on
code the reviewer never saw. What follows is what the code actually did.

## The one that was a crash (C4)

`AlbumPagerActivity.onCreate` calls `finish(); return` when the feed is empty. `finish()`
does not end the lifecycle — `onStart` still runs, and `onStart` registers the download
receiver and calls `onReceive` directly, which touches `adapter`. `onResume` had the
`::adapter.isInitialized` guard; `onStart` did not. A cold start with nothing to show (or a
deep link that outran the feed) therefore died with
`UninitializedPropertyAccessException`. Both the receiver and `onStart` are guarded now.

## The menu that acted on the wrong album (C5)

`PageAdapter.holders` is keyed by bind position. `onViewRecycled` removed entries by
identity (a 1.37.0 fix), but a holder can be **rebound at a new position without being
recycled** — the old position kept pointing at it. `holderAt(current)` then answered with a
page showing a different album, and "Download this album…" saved whatever that page had.
A bind now clears every other entry for that holder, `holderFor(url)` matches by the album
the page is actually bound to, and the menu asks for a holder that shows *this* card.

## The album cache that never hit (C3)

`AlbumCache.read` keyed on the address asked for; `write` keyed on the address served. The
site answers `hotpic.cc/album/x` with `www.hotpic.cc/album/x/`, so exactly the albums that
went through a redirect were stored under one key and looked up under another. Keys are the
album's path now (scheme, host, query, fragment and trailing slash removed), and the
"is this really this album" guard compares paths too — it compared full strings, which
rejected `www.` before the key ever mattered. The instant first paint now happens for
redirected albums as well.

## The version that could be "1" (C2)

`versionCode` fell back to `1` and `versionName` to `1.0.0` when the `-P` flags were absent.
Releases passed them, so no shipped APK was wrong — but a fork, a local build, or a CI step
that forgot a flag produced an APK that cannot install over any earlier release ("App not
installed", with no explanation) and that reported the wrong version in every crash report.
`app/build.gradle.kts` now reads `BUILD_VERSION.txt` (name on line 1, code on line 2) as the
default, and a missing or malformed file fails configuration instead of quietly inventing a
version.

## The small ones that were real

* **Uploader lost to a query string (H3).** `PROFILE_PATH` is anchored at the end of the
  address, so `/u/alice?tab=albums` and `/u/alice#uploads` never matched, and the byline —
  and the uploader row — disappeared on those albums. Query and fragment are stripped
  before matching and storing.
* **"Removed from bookmarks" for an album never saved (H4).** `Bookmarks.toggle` returned
  `false` for "removed" *and* for "not a HotPic address", so the caller reported a removal
  that never happened and also deleted the offline copy. It returns `null` for refused now.
* **"Album 0" while swiping (M2).** `bindingAdapterPosition` is `NO_POSITION` during a
  recycle, and `-1 + 1` was printed. It reads "Album" in that window.
* **Retry timers on recycled pages (M3).** A page swiped away mid-load still had its 12 s
  watchdog armed, which re-fetched an album nobody was looking at. Recycle disarms it.
* **The pager's 25 s watchdog outlived the screen (M8).** `onDestroy` drops every callback.
* **An empty filter while the album was still loading (H5).** The chip handler could reach
  `applyFilter` before any payload existed, which hid the spinner and said "nothing matches".
  Waiting is drawn as waiting now. The chips also reflect what the album actually holds:
  "Videos" is disabled on a photo album instead of offering a filter that can only be empty,
  and a remembered filter with nothing to show falls back to All rather than a dead screen.
* **Logos collected as album pictures (M9).** The JSON-LD regex accepted a bare `"url"`,
  which is any address in the block. Only `contentUrl`/`contentURL` are the file; a bare
  `url` on a branding path (`og-image`, `logo`, `avatar`, `banner`, `icon`, `sprite`) is
  skipped. Truncation at the 1,500-link / 400-media caps is now noted in the crash report
  instead of silently cutting an album short.
* **`titleOf` cut names in half (L10).** It split on every `" - "` and `" | "`, so
  "Tokyo - Night" became "Tokyo". Only the site's own suffix is removed now.
* **A blank item title (L7).** `?:` does not catch `""`; a blank title now falls back to
  "Video"/"Photo".
* **Menu items that did nothing (L6).** With no holder bound, "Download this album…" and
  "Reload album" were listed and silently no-ops. They say "This page is still loading".
* **Ad-host matching was O(list) per request (M1).** `shouldInterceptRequest` scans every
  subresource of every page; the block list is now walked by domain label (a.b.c → b.c → c)
  with a hash lookup at each step, instead of ~200 string comparisons each time.
* **Every iframe was cancelled (M6).** `shouldOverrideUrlLoading` returned `true` for all
  sub-frames, which also killed the site's own player and embeds. Same-site frames load;
  off-site ones are still blocked and counted.
* **A 32-bit item id (M4).** `setHasStableIds(true)` was fed `String.hashCode()`; a
  collision animates two albums as one row. 64-bit hash now.
* **A racy stage file (L2).** `CrashGuard.note` compared and wrote outside a lock, so the
  report could name a stage the app had already left. One lock, compare-and-write.
* **Assets read on the main thread per page (M5).** `hotpic-guard.js` was opened and parsed
  on every `onPageStarted`; both scripts are read once, warmed off the main thread.
* **A retry that outlived its bind (M10).** `retryQuietly` captures the bind token and drops
  its answer if the page has moved on since.

## What the review got right about the design

* **The committed signing key (C1).** Deliberate, and unchanged: builds are sideloaded, and
  every release must have the same certificate or it will not install as an update. The
  password being in the repository is the price of that, and it is a real one — anyone with
  the keystore can sign an APK that installs over this app. Rotating the key would break
  updates for every existing install, so the fix is a distribution decision (a new package
  with a new key), not a code change. It is written down here rather than quietly ignored.

## Findings that did not survive the check

* **H1 — "the lock is only enforced on the home screen."** `HotPicApp` registers
  `ActivityLifecycleCallbacks` that call `AppLock.noteVisible/secure/enforce` for *every*
  activity; `HotPicApp.kt` was not in the text the reviewer had. The recents-restore hole
  the finding describes was closed in 1.24.0.
* **H2 — "the visible counter can drift".** Partly fair: it was an `int`. It is a set of
  activity instances now, so a doubled start or a missing stop cannot move it out of step.
* **M7 — "the blocker's counters are not persisted".** There is no toggle to persist;
  the counters are per-run by design, because the shield dialog is about *this* session.
* **L1, L4, L5, L8, L9** — noted, not changed: `overridePendingTransition` still works on
  target 34; the clip downloader is the fallback path behind the player; the API 29- lock
  question needs a PIN pad the app deliberately does not own; and `AlbumBus.feed` has one
  writer. They are on the list, not on the floor.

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
