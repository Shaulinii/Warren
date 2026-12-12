package ro.warren.collector.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ro.warren.model.Platform
import ro.warren.model.ScreenNode

class LayoutParserTest {
    private val parser = LayoutParser(
        platform = Platform.TIKTOK,
        packageNames = setOf("app"),
        layout = ParserLayout(
            isFeedPost = ScreenRules.hasId(":id/desc"),
            creator = IdLocator(":id/title"),
            description = IdLocator(":id/desc"),
            sound = PrefixLocator("Sound: "),
        ),
    )

    @Test
    fun `separa descrierea de hashtag-uri`() {
        val screen = ScreenNode(
            children = listOf(
                ScreenNode(viewId = "app:id/title", text = "ana.fit"),
                ScreenNode(viewId = "app:id/desc", text = "Ziua 3 de post #Slabire #fyp See translation"),
                ScreenNode(contentDescription = "Sound: original sound - ana.fit"),
            ),
        )

        val item = parser.parse(screen, seenAtMillis = 42)!!

        assertEquals(Platform.TIKTOK, item.platform)
        assertEquals("ana.fit", item.creator)
        assertEquals("Ziua 3 de post", item.description)
        assertEquals(listOf("slabire", "fyp"), item.hashtags)
        assertEquals("original sound - ana.fit", item.sound)
        assertEquals(42L, item.seenAtMillis)
    }

    @Test
    fun `descrierea doar din hashtag-uri devine null`() {
        val screen = ScreenNode(
            children = listOf(
                ScreenNode(viewId = "app:id/title", text = "ana.fit"),
                ScreenNode(viewId = "app:id/desc", text = "#egmarius #tabacu"),
            ),
        )

        val item = parser.parse(screen, seenAtMillis = 0)!!

        assertNull(item.description)
        assertEquals(listOf("egmarius", "tabacu"), item.hashtags)
        assertNull(item.sound)
    }

    @Test
    fun `ecranul care nu e o postare intoarce null`() {
        assertNull(parser.parse(ScreenNode(children = listOf(ScreenNode(text = "Search"))), seenAtMillis = 0))
    }

    @Test
    fun `postarea fara creator si fara descriere intoarce null`() {
        val screen = ScreenNode(children = listOf(ScreenNode(viewId = "app:id/desc", text = "See translation")))
        assertNull(parser.parse(screen, seenAtMillis = 0))
    }

    @Test
    fun `skipPost se verifica doar in zona postarii curente`() {
        val parser = LayoutParser(
            platform = Platform.INSTAGRAM,
            packageNames = setOf("app"),
            layout = ParserLayout(
                isFeedPost = ScreenRules.hasId(":id/desc"),
                postScope = AnchoredScope(
                    anchors = listOf(NodeMatchers.idEndsWith(":id/desc")),
                    companion = NodeMatchers.idEndsWith(":id/page"),
                ),
                skipPost = ScreenRules.hasText(Regex("^Ad$")),
                creator = FieldLocator.NONE,
                description = IdLocator(":id/desc"),
            ),
        )
        val adPage = ScreenNode(viewId = "app:id/page", children = listOf(ScreenNode(text = "Ad")))
        val postPage = ScreenNode(viewId = "app:id/page", children = listOf(ScreenNode(viewId = "app:id/desc", text = "salut")))

        assertEquals("salut", parser.parse(ScreenNode(children = listOf(adPage, postPage)), 0)?.description)

        val adWithDesc = ScreenNode(viewId = "app:id/page", children = listOf(ScreenNode(viewId = "app:id/desc", text = "cumpără"), ScreenNode(text = "Ad")))
        assertNull(parser.parse(ScreenNode(children = listOf(adWithDesc)), 0))
    }

    @Test
    fun `o regula care arunca exceptie nu iese din parser`() {
        val broken = LayoutParser(
            platform = Platform.TIKTOK,
            packageNames = setOf("app"),
            layout = ParserLayout(
                isFeedPost = ScreenRule { error("boom") },
                creator = FieldLocator.NONE,
                description = FieldLocator.NONE,
            ),
        )
        assertNull(broken.parse(ScreenNode(), seenAtMillis = 0))
    }
}
