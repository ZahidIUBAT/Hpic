package cc.hotpic.browser

import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The pager, tested against markup rather than against hope.
 *
 * Every paging release before this one guessed an address and was wrong on the phone three
 * times. What can be proven from here is *discovery*: given a page, does the app find the
 * address that page actually names? These cases are the conventions a list page uses,
 * written out so a regression in `Pager` fails in CI instead of on a phone.
 */
class PagerTest {

    private fun page(body: String, base: String = "https://hotpic.cc/albums"): Pager.Discovery {
        val document = Jsoup.parse(
            "<html><head>$body</head><body>$body</body></html>",
            base
        )
        return Pager.discover(document, base)
    }

    @Test
    fun aRelNextLinkIsTheAnswer() {
        val found = page("""<link rel="next" href="/albums/page/2/">""")
        assertEquals("https://hotpic.cc/albums/page/2/", found.next)
        assertEquals("rel=next", found.rule)
    }

    @Test
    fun aNumberedPagerGivesTheNextNumberUp() {
        val found = page(
            """<div class="pagination">
                 <a href="/albums/page/1/">1</a>
                 <a href="/albums/page/3/">3</a>
               </div>""",
            "https://hotpic.cc/albums?page=2"
        )
        assertEquals("https://hotpic.cc/albums/page/3/", found.next)
        assertEquals("numbered", found.rule)
    }

    @Test
    fun aPagerThatKeepsItsNumberInAnAttributeIsFollowed() {
        // Drawn by script: the address is "#" and the number is in data-page. Every
        // version before this one was blind to exactly this shape.
        val found = page(
            """<div class="pagination"><a href="#" data-page="4">4</a></div>""",
            "https://hotpic.cc/albums?page=2"
        )
        assertEquals("https://hotpic.cc/albums?page=4", found.next)
        assertEquals("numbered", found.rule)
    }

    @Test
    fun aLoadMoreControlCarriesItsOwnAddress() {
        val found = page(
            """<a class="load-more" data-url="/albums/load?page=2">Load more</a>"""
        )
        assertEquals("https://hotpic.cc/albums/load?page=2", found.more)
        assertEquals("more", found.rule)
    }

    @Test
    fun aPageWithoutAPagerSaysSoInsteadOfInventingOne() {
        val found = page("""<main><a href="/album/abc">Album</a></main>""")
        assertNull(found.next)
        assertNull(found.more)
        assertEquals("none", found.rule)
        assertTrue(found.trace.contains("none"))
    }

    @Test
    fun pageAddressesCoverBothShapes() {
        assertTrue(Pager.withPage("https://hotpic.cc/albums", 2).contains("https://hotpic.cc/albums?page=2"))
        assertTrue(Pager.withPage("https://hotpic.cc/albums", 2).contains("https://hotpic.cc/albums/page/2/"))
        assertTrue(Pager.withPage("https://hotpic.cc/albums?tag=x", 2).contains("https://hotpic.cc/albums?tag=x&page=2"))
    }

    @Test
    fun aPageThatRepeatsWhatIsOnScreenIsNotProgress() {
        // This is the failure the report from the phone showed: /t/hotpic?page=2 answered
        // with the 49 albums already on screen, and the section loop took a non-empty
        // answer as the next page.
        val known = setOf("a", "b", "c")
        assertEquals(0, Pager.fresh(listOf("a", "b", "c"), known))
        assertEquals(2, Pager.fresh(listOf("b", "c", "d", "e"), known))
        assertEquals(3, Pager.fresh(listOf("x", "y", "z"), emptySet()))
    }

    @Test
    fun onlyADifferentPageCountsAsProgress() {
        val known = (1..49).map { "album$it" }.toSet()
        // The phone's report: the front page again, plus two albums published since.
        val frontPageAgain = known.toList() + listOf("new1", "new2")
        assertTrue(!Pager.isProgress(frontPageAgain, known))
        // A real second page: nothing on it is on screen.
        val secondPage = (50..73).map { "album$it" }
        assertTrue(Pager.isProgress(secondPage, known))
        // A short list can still page.
        assertTrue(Pager.isProgress(listOf("x", "y"), setOf("z")))
        assertTrue(!Pager.isProgress(emptyList(), known))
    }

    @Test
    fun aRepeatInsideOneAnswerIsNotARepeatOfTheList() {
        // Three copies of one album is one new album, not three: the numerator counts each
        // address once, while the bar stays the number of slots the page has.
        val known = setOf("a", "b")
        assertEquals(1, Pager.fresh(listOf("c", "c", "c"), known))
        assertTrue(!Pager.isProgress(listOf("c", "c", "c"), known))
    }

    @Test
    fun thePageCounterFollowsTheAddressNotItsOwnArithmetic() {
        // 1.41.0: the counter was `pageNumber += 1` after any page arrived, so applying a
        // prefetched page three while the counter still said one left the pager asking for
        // "page two" against a grid that already held three pages.
        assertEquals(2, Pager.advance(1, "https://hotpic.cc/albums?page=2"))
        assertEquals(3, Pager.advance(1, "https://hotpic.cc/albums/page/3/"))
        assertEquals(7, Pager.advance(4, "https://hotpic.cc/t/hotpic?paged=7"))
        // A page whose address carries no number is simply the next one read.
        assertEquals(5, Pager.advance(4, "https://hotpic.cc/t/hotpic"))
        assertEquals(2, Pager.advance(1, null))
        // A first page never becomes page zero: its own "1" is not the next page.
        assertEquals(1, Pager.advance(0, "https://hotpic.cc/albums?page=1"))
    }

    @Test
    fun aTrailingSlashIsTheSamePage() {
        assertTrue(Pager.samePage("https://hotpic.cc/albums/", "https://hotpic.cc/albums"))
        assertTrue(!Pager.samePage("https://hotpic.cc/albums?page=2", "https://hotpic.cc/albums"))
    }
}
