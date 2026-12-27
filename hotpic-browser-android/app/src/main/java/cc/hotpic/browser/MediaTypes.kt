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
