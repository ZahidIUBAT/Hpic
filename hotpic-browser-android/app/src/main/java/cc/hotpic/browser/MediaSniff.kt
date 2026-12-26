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
        return sniff(head, read.toLong(), file.length())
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
