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

    /**
     * A counter bumped by a clear-all.
     *
     * A save that started before the bump is working for a library that no longer exists:
     * it must not write files, index entries or a "complete" flag into the new one. The
     * service captures the value when it starts and checks it before every commit.
     */
    private val epochValue = java.util.concurrent.atomic.AtomicInteger(0)

    fun epoch(): Int = epochValue.get()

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
     * The saved file for an address inside one album, matched leniently.
     *
     * Exact lookups are by path, which is right until an address arrives in a spelling the
     * index has never seen: a query string, a different CDN, a name that was decoded on the
     * way in. The album being saved is known here, and its files are named, so the file name
     * settles it. Restricted to that album, so two albums that both hold `01.jpg` can never
     * be confused.
     */
    fun localIn(albumUrl: String?, mediaUrl: String?): File? {
        if (albumUrl.isNullOrBlank() || mediaUrl.isNullOrBlank()) return null
        val album = get(albumUrl) ?: return null
        if (album.items.isEmpty()) return null
        val dir = dirFor(album.url) ?: return null
        val wantedPath = key(mediaUrl)
        val wantedName = Trust.parse(mediaUrl)?.lastPathSegment?.let { android.net.Uri.decode(it) }
        val item = album.items.firstOrNull { file ->
            (wantedPath.isNotBlank() && key(file.url) == wantedPath) ||
                (wantedName != null && file.name.equals(wantedName, ignoreCase = true))
        } ?: return null
        val file = File(dir, item.name)
        return if (file.isFile && file.length() > 0) file else null
    }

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
        // Order matters. The epoch goes up first, so anything already running will refuse
        // to commit; then the service is stopped, so the fetches stop being spent; only
        // then is the disk emptied.
        epochValue.incrementAndGet()
        OfflineService.stop(HotPicApp.instance)
        val count = synchronized(lock) { load().size }
        root()?.listFiles()?.forEach { file -> if (file.name != INDEX) file.deleteRecursively() }
        synchronized(lock) {
            cached = ArrayList()
            files = HashMap()
            try {
                SafeFile.write(indexFile(), "[]")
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
                OfflineService.request(app, card.url, card.title, favourite = true)
            }
        }.start()
    }

    /** Kicks off saving for a newly favourited album. */
    fun enqueue(context: Context, albumUrl: String, title: String) {
        if (!Settings.offlineFavourites) return
        val safe = Trust.secure(albumUrl) ?: albumUrl
        if (!Trust.isSiteUrl(safe)) return
        OfflineService.request(context, safe, title, favourite = true)
    }

    fun isBusy(): Boolean = OfflineService.isRunning()

    /** Albums a single launch will queue to catch up on bookmarks that have no copy. */
    private const val MAX_RESUME_ALBUMS = 8

    private fun load(): MutableList<OfflineAlbum> {
        cached?.let { return it }
        // The live index, or its last good copy when the live one is unreadable.
        //
        // "Unreadable" includes a file that is present and non-empty but is not the array
        // it should be: a half-written index from before SafeFile existed, a disk error.
        // Reading that as "no offline albums" is the data loss this whole path exists to
        // prevent, so the parse happens inside SafeFile, which can then reach for the .bak.
        val parsed = SafeFile.readValidated(indexFile()) { raw ->
            val array = JSONArray(raw)
            val out = ArrayList<OfflineAlbum>()
            for (index in 0 until array.length()) {
                OfflineAlbum.fromJson(array.optJSONObject(index))?.let { out.add(it) }
            }
            out
        }
        if (parsed == null) CrashGuard.note("offline-index-unreadable")
        val list = parsed ?: ArrayList<OfflineAlbum>()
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
        // Temp file, flush, then replace: a kill in the middle leaves the previous index
        // instead of half an array - which the reader would have taken as "no albums".
        if (!SafeFile.write(indexFile(), array.toString())) {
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
