package ro.warren.collector.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ro.warren.model.Platform
import ro.warren.model.ScreenNode

/**
 * Arborii de mai jos sunt copiați după ecrane YouTube reale (ReVanced, decembrie 2026, telefon în engleză).
 * Când YouTube își schimbă interfața, înlocuiește-i cu arbori noi din `adb logcat -s WarrenTree`.
 */
class YouTubeShortsParserTest {
    private val parser = YouTubeShortsParser()

    private fun id(name: String) = "app.revanced.android.youtube:id/$name"

    private fun text(value: String) = ScreenNode(className = "android.view.ViewGroup", text = value, contentDescription = value)

    /** Butoanele din dreapta unui Short. */
    private fun actions(likes: String) = listOf(
        ScreenNode(className = "android.widget.RadioButton", contentDescription = "like this video along with $likes other people"),
        ScreenNode(contentDescription = "View 32 comments"),
        ScreenNode(contentDescription = "Share this video"),
        ScreenNode(contentDescription = "See more videos using this sound"),
    )

    /** Pagina de Shorts: containerul reel_ cu titlul și butoanele unui Short. */
    private fun shortsScreen(page: List<ScreenNode>) = ScreenNode(
        children = listOf(
            ScreenNode(
                viewId = id("reel_watch_fragment_root"),
                children = listOf(ScreenNode(viewId = id("reel_recycler"), children = listOf(ScreenNode(children = page)))),
            ),
            ScreenNode(contentDescription = "Home"),
            ScreenNode(contentDescription = "You"),
        ),
    )

    @Test
    fun `un ecran gol nu produce nicio postare`() {
        assertNull(parser.parse(ScreenNode(), seenAtMillis = 0))
    }

    @Test
    fun `Short cu titlu si hashtag`() {
        val screen = shortsScreen(
            listOf(
                ScreenNode(children = listOf(ScreenNode(className = "android.widget.Button", children = listOf(text("@DylanAyres"))))),
                ScreenNode(
                    className = "android.view.ViewGroup",
                    text = "How much for this un-opened rare Coca Cola? #shorts​",
                    children = listOf(
                        ScreenNode(className = "android.widget.Button", text = "How much for this un-opened rare Coca Cola? "),
                        ScreenNode(className = "android.widget.Button", text = "#shorts"),
                    ),
                ),
                ScreenNode(contentDescription = "Search \"opening vintage soda\"", children = listOf(text("Search \"opening vintage soda\""))),
            ) + actions("598 thousand"),
        )

        val item = parser.parse(screen, seenAtMillis = 7)!!

        assertEquals(Platform.YOUTUBE, item.platform)
        assertEquals("@DylanAyres", item.creator)
        assertEquals("How much for this un-opened rare Coca Cola?", item.description)
        assertEquals(listOf("shorts"), item.hashtags)
        assertNull(item.sound)
        assertEquals(7L, item.seenAtMillis)
    }

    @Test
    fun `Short fara hashtag-uri, cu produs si video recomandat`() {
        val screen = shortsScreen(
            listOf(
                ScreenNode(contentDescription = "Show more"),
                ScreenNode(contentDescription = "VOLANTEXRC RC Plane, 4CH Remote Control Plane Spitfire", children = listOf(text("Shop"))),
                text("@OddFrameFilms67"),
                text("How Did a Bomb Skip Across Water Like a Stone?"),
                ScreenNode(contentDescription = "Search \"operation chastise footage\""),
                ScreenNode(contentDescription = "1 Hour of Engineering: 49 Machines Taken Apart in 3D"),
            ) + actions("38 thousand"),
        )

        val item = parser.parse(screen, seenAtMillis = 0)!!

        assertEquals("@OddFrameFilms67", item.creator)
        assertEquals("How Did a Bomb Skip Across Water Like a Stone?", item.description)
        assertEquals(emptyList<String>(), item.hashtags)
    }

    @Test
    fun `Short fara titlu nu ia sugestia de cautare ca titlu`() {
        val screen = shortsScreen(
            listOf(
                text("@WaitTheyMadeThat"),
                ScreenNode(contentDescription = "Search \"fix locked sd card\""),
                ScreenNode(contentDescription = "1 Hour of Engineering: 49 Machines Taken Apart in 3D"),
            ) + actions("5.4 thousand"),
        )

        val item = parser.parse(screen, seenAtMillis = 0)!!

        assertEquals("@WaitTheyMadeThat", item.creator)
        assertNull(item.description)
    }

    @Test
    fun `pagina de Shorts inca neincarcata nu produce postare`() {
        assertNull(parser.parse(shortsScreen(emptyList()), seenAtMillis = 0))
    }

    @Test
    fun `pagina principala YouTube nu e un Short`() {
        val home = ScreenNode(
            children = listOf(
                ScreenNode(viewId = id("results")),
                ScreenNode(viewId = id("chip_cloud_chip_modern_text"), text = "All"),
                ScreenNode(contentDescription = "Album - Șmecherescu - NANE - 15 videos"),
                text("Șmecherescu"),
                text("NANE · Album"),
            ),
        )
        assertNull(parser.parse(home, seenAtMillis = 0))
    }

    @Test
    fun `video lung nu e un Short`() {
        val watch = ScreenNode(
            children = listOf(
                ScreenNode(viewId = id("watch_player"), contentDescription = "Video player"),
                text("Janice STFU"),
                text("@DrakeOfficial Official Artist Channel"),
                text("67 thousand likes. 5.9 million views. 6 months ago more"),
                ScreenNode(contentDescription = "like this video along with 67,498 other people"),
            ),
        )
        assertNull(parser.parse(watch, seenAtMillis = 0))
    }

    @Test
    fun `reclama nu e o postare`() {
        val screen = shortsScreen(
            listOf(text("@brand"), text("Cumpără acum"), text("Sponsored")) + actions("1 thousand"),
        )
        assertNull(parser.parse(screen, seenAtMillis = 0))
    }
}
