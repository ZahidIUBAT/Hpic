package cc.hotpic.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * The first unit tests in this project.
 *
 * [SafeFile] is the class that decides whether a killed process costs the user their
 * offline library, and until now the only thing that had ever exercised it was a phone.
 * These cases are the failures it exists for: a truncated write, a file that survives but
 * cannot be parsed, and a directory that is not there yet.
 *
 * Plain JUnit on purpose. Nothing here touches Android: SafeFile is java.io plus a
 * diagnostic that no-ops without a context.
 */
class SafeFileTest {

    @get:Rule
    val folder = TemporaryFolder()

    /**
     * A decoder shaped like the ones the index and the bookmarks pass in.
     *
     * It has to reject damage, not merely notice a prefix: the first version of this
     * helper accepted anything starting with `[`, which is how a truncated array was
     * reported as good and sent the "corrupt primary" test looking in the wrong place.
     * The real decoders parse with `JSONArray`, which throws; this is the same rule
     * without an Android dependency.
     */
    private fun arrayOf(text: String): String? {
        val trimmed = text.trim()
        return if (trimmed.startsWith("[") && trimmed.endsWith("]")) trimmed else null
    }

    @Test
    fun whatWasWrittenIsWhatIsRead() {
        val file = File(folder.root, "index.json")
        assertTrue(SafeFile.write(file, "[\"a\",\"b\"]"))
        assertEquals("[\"a\",\"b\"]", SafeFile.read(file))
    }

    @Test
    fun aSecondWriteKeepsTheFirstAsTheBackup() {
        val file = File(folder.root, "index.json")
        assertTrue(SafeFile.write(file, "[\"first\"]"))
        assertTrue(SafeFile.write(file, "[\"second\"]"))
        assertEquals("[\"second\"]", SafeFile.read(file))
        assertEquals("[\"first\"]", File(folder.root, "index.json.bak").readText())
    }

    @Test
    fun aMissingDirectoryIsCreated() {
        val file = File(File(folder.root, "offline"), "index.json")
        assertTrue(SafeFile.write(file, "[]"))
        assertTrue(file.isFile)
    }

    @Test
    fun aNullFileIsARefusedWriteNotACrash() {
        assertFalse(SafeFile.write(null, "[]"))
        assertNull(SafeFile.read(null))
    }

    @Test
    fun aCorruptPrimaryIsRecoveredFromTheBackup() {
        val file = File(folder.root, "index.json")
        assertTrue(SafeFile.write(file, "[\"good\",\"entries\"]"))
        assertTrue(SafeFile.write(file, "[\"newer\",\"entries\"]"))
        // The live file is damaged after the fact, the way a half-finished write from an
        // older build leaves it: present, non-empty, and not the array it claims to be.
        file.writeText("[{\"url\":")
        assertEquals("[\"good\",\"entries\"]", SafeFile.readValidated(file, ::arrayOf))
    }

    @Test
    fun twoUnusableCopiesAreNullNeverAnEmptyList() {
        val file = File(folder.root, "index.json")
        file.writeText("{not an array")
        File(folder.root, "index.json.bak").writeText("also not")
        // Null is the caller's signal to say "unreadable"; an empty result would be the
        // app quietly deciding the user has no saved albums.
        assertNull(SafeFile.readValidated(file, ::arrayOf))
    }

    @Test
    fun aDecoderThatThrowsIsAnUnusableFile() {
        val file = File(folder.root, "index.json")
        assertTrue(SafeFile.write(file, "[\"live\"]"))
        assertTrue(SafeFile.write(file, "[\"backup\"]"))
        var calls = 0
        val value = SafeFile.readValidated(file) { text ->
            calls++
            if (calls == 1) throw IllegalStateException("primary") else arrayOf(text)
        }
        assertEquals("[\"live\"]", value)
    }

    @Test
    fun anEmptyIndexReadsAsEmptyNotAsDamage() {
        val file = File(folder.root, "index.json")
        assertTrue(SafeFile.write(file, "[]"))
        assertEquals("[]", SafeFile.readValidated(file, ::arrayOf))
    }
}
