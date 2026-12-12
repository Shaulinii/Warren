package ro.warren.collector.tiktok

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Ignore
import org.junit.Test
import ro.warren.model.ScreenNode

class TikTokParserTest {
    private val parser = TikTokParser()

    @Test
    fun `un ecran gol nu produce nicio postare`() {
        assertNull(parser.parse(ScreenNode(), seenAtMillis = 0))
    }

    /**
     * Exemplu de test pentru Gabone. ID-urile de mai jos sunt INVENTATE:
     * înlocuiește arborele cu unul copiat din `adb logcat -s WarrenTree` și scoate @Ignore.
     */
    @Ignore("Se activează după ce TikTokParser e implementat pe arborele real")
    @Test
    fun `citeste creatorul, descrierea, hashtag-urile si sunetul`() {
        val screen = ScreenNode(
            className = "android.widget.FrameLayout",
            children = listOf(
                ScreenNode(viewId = "com.zhiliaoapp.musically:id/title", text = "@fit.ana"),
                ScreenNode(viewId = "com.zhiliaoapp.musically:id/desc", text = "Ziua 3 de post #slabire #fyp"),
                ScreenNode(viewId = "com.zhiliaoapp.musically:id/music", text = "sunet original - fit.ana"),
            ),
        )

        val item = parser.parse(screen, seenAtMillis = 42)!!

        assertEquals("@fit.ana", item.creator)
        assertEquals("Ziua 3 de post", item.description)
        assertEquals(listOf("slabire", "fyp"), item.hashtags)
        assertEquals("sunet original - fit.ana", item.sound)
        assertEquals(42L, item.seenAtMillis)
    }
}
