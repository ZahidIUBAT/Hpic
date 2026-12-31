package cc.hotpic.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The folder browser decides what a file *is* from its mime type alone, and that decision
 * is what a tap turns into: play it here, or offer it to another app. It is also what the
 * reader's queue filters on, so a wrong answer hides a file that is on the phone.
 *
 * Deliberately no `Uri` in here: Android's stubs throw in a plain JVM test, and a test that
 * needs Robolectric would be the first thing to be dropped from CI.
 */
class SavedKindTest {

    @Test
    fun aClipIsAVideoAndPlayable() {
        assertTrue(SavedKind.isVideo("video/mp4"))
        assertTrue(SavedKind.isPlayable("video/mp4"))
        assertEquals("Video", SavedKind.shape("video/mp4"))
    }

    @Test
    fun aPictureIsPlayableButNotAVideo() {
        assertFalse(SavedKind.isVideo("image/jpeg"))
        assertTrue(SavedKind.isPlayable("image/jpeg"))
        assertEquals("Photo", SavedKind.shape("image/jpeg"))
    }

    @Test
    fun anArchiveIsNeitherPlayedNorCalledAPhoto() {
        assertFalse(SavedKind.isPlayable("application/zip"))
        assertEquals("Archive", SavedKind.shape("application/zip"))
    }

    @Test
    fun anUnknownFileIsJustAFile() {
        assertFalse(SavedKind.isPlayable("application/octet-stream"))
        assertEquals("File", SavedKind.shape("application/octet-stream"))
    }
}
