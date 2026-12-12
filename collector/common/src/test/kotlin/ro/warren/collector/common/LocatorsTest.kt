package ro.warren.collector.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ro.warren.model.ScreenNode

class LocatorsTest {
    private val screen = ScreenNode(
        children = listOf(
            ScreenNode(viewId = "app:id/title", text = "ana.fit"),
            ScreenNode(viewId = "app:id/avatar", contentDescription = "ana.fit profile"),
            ScreenNode(viewId = "app:id/music", contentDescription = "Sound: original sound - ana.fit"),
            ScreenNode(viewId = "app:id/empty", text = "   "),
        ),
    )

    @Test
    fun `IdLocator citeste textul nodului cu ID-ul dat`() {
        assertEquals("ana.fit", IdLocator(":id/title").locate(screen))
    }

    @Test
    fun `IdLocator intoarce null cand ID-ul lipseste`() {
        assertNull(IdLocator(":id/missing").locate(screen))
    }

    @Test
    fun `PrefixLocator intoarce textul de dupa prefix si nu tine cont de litere mari`() {
        assertEquals("original sound - ana.fit", PrefixLocator("sound: ").locate(screen))
    }

    @Test
    fun `PrefixLocator incearca toate prefixele date`() {
        assertEquals("original sound - ana.fit", PrefixLocator("Sunet: ", "Sound: ").locate(screen))
    }

    @Test
    fun `PatternLocator intoarce primul grup capturat`() {
        assertEquals("ana.fit", PatternLocator(Regex("^(.+) profile$")).locate(screen))
    }

    @Test
    fun `PatternLocator cu ID cauta doar in nodul respectiv`() {
        assertNull(PatternLocator(Regex("^(.+) profile$"), idSuffix = ":id/title").locate(screen))
    }

    @Test
    fun `TextInsideLocator citeste textul din copilul fara ID`() {
        val page = ScreenNode(
            children = listOf(
                ScreenNode(viewId = "app:id/caption", children = listOf(ScreenNode(contentDescription = "descrierea"))),
            ),
        )
        assertEquals("descrierea", TextInsideLocator(":id/caption").locate(page))
        assertNull(TextInsideLocator(":id/missing").locate(page))
    }

    @Test
    fun `FollowingTextLocator ia primul text de dupa ancora`() {
        val page = ScreenNode(
            children = listOf(
                ScreenNode(text = "@canal"),
                ScreenNode(children = listOf(ScreenNode(text = "Titlul"))),
                ScreenNode(text = "Search \"ceva\""),
            ),
        )
        val locator = FollowingTextLocator(
            anchor = NodeMatchers.textMatches(Regex("^@")),
            stopAt = NodeMatchers.textStartsWith("Search"),
        )
        assertEquals("Titlul", locator.locate(page))
    }

    @Test
    fun `FollowingTextLocator se opreste la stopAt`() {
        val page = ScreenNode(children = listOf(ScreenNode(text = "@canal"), ScreenNode(text = "Search \"ceva\""), ScreenNode(text = "alt video")))
        val locator = FollowingTextLocator(
            anchor = NodeMatchers.textMatches(Regex("^@")),
            stopAt = NodeMatchers.textStartsWith("Search"),
        )
        assertNull(locator.locate(page))
    }

    @Test
    fun `FollowingTextLocator fara ancora intoarce null`() {
        assertNull(FollowingTextLocator(anchor = NodeMatchers.textMatches(Regex("^@"))).locate(screen))
    }

    @Test
    fun `or trece la varianta de rezerva cand prima nu gaseste nimic`() {
        val locator = IdLocator(":id/missing") or IdLocator(":id/title")
        assertEquals("ana.fit", locator.locate(screen))
    }

    @Test
    fun `or sare peste valorile goale`() {
        val locator = IdLocator(":id/empty") or IdLocator(":id/title")
        assertEquals("ana.fit", locator.locate(screen))
    }
}
