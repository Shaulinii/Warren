package ro.warren.collector.youtube

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Ignore
import org.junit.Test
import ro.warren.model.ScreenNode

class YouTubeShortsParserTest {
    private val parser = YouTubeShortsParser()

    @Test
    fun `un ecran gol nu produce nicio postare`() {
        assertNull(parser.parse(ScreenNode(), seenAtMillis = 0))
    }

    /**
     * Exemplu de test pentru Gabone. ID-urile de mai jos sunt INVENTATE:
     * înlocuiește arborele cu unul copiat din `adb logcat -s WarrenTree` și scoate @Ignore.
     */
    @Ignore("Se activează după ce YouTubeShortsParser e implementat pe arborele real")
    @Test
    fun `citeste un Short`() {
        val screen = ScreenNode(
            children = listOf(
                ScreenNode(viewId = "com.google.android.youtube:id/reel_channel_name", text = "@gamerro"),
                ScreenNode(viewId = "com.google.android.youtube:id/reel_title", text = "Cel mai greu boss #gaming #shorts"),
            ),
        )

        val item = parser.parse(screen, seenAtMillis = 7)!!

        assertEquals("@gamerro", item.creator)
        assertEquals("Cel mai greu boss", item.description)
        assertEquals(listOf("gaming", "shorts"), item.hashtags)
    }

    @Ignore("Se activează după implementare")
    @Test
    fun `pagina principala YouTube nu e un Short`() {
        val home = ScreenNode(children = listOf(ScreenNode(text = "Acasă"), ScreenNode(text = "Abonamente")))
        assertNull(parser.parse(home, seenAtMillis = 0))
    }
}
