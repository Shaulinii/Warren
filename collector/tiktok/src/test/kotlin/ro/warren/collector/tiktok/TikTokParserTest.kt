package ro.warren.collector.tiktok

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ro.warren.model.Platform
import ro.warren.model.ScreenNode

/**
 * Arborii de mai jos sunt copiați după ecrane TikTok reale (decembrie 2026, telefon în engleză).
 * Când TikTok își schimbă interfața, înlocuiește-i cu arbori noi din `adb logcat -s WarrenTree`.
 */
class TikTokParserTest {
    private val parser = TikTokParser()

    private fun node(id: String? = null, text: String? = null, desc: String? = null) =
        ScreenNode(
            viewId = id?.let { "com.zhiliaoapp.musically:id/$it" },
            text = text,
            contentDescription = desc,
        )

    /** Bara de jos, prezentă pe aproape orice ecran TikTok. */
    private val bottomBar = listOf(
        node(desc = "Following"),
        node(desc = "For You"),
        node(id = "osb", desc = "Friends"),
        node(id = "osd", desc = "Inbox"),
        node(id = "ose", desc = "Profile"),
    )

    @Test
    fun `un ecran gol nu produce nicio postare`() {
        assertNull(parser.parse(ScreenNode(), seenAtMillis = 0))
    }

    @Test
    fun `video normal cu descriere si muzica`() {
        val screen = ScreenNode(
            children = listOf(
                node(id = "user_avatar", desc = "ZuBBu profile"),
                node(id = "ggb", desc = "Like video. 12.4K likes"),
                node(id = "psc", desc = "Sound: Every moment - Maevella Westmore"),
                node(id = "title", text = "ZuBBu"),
                node(id = "desc", text = "When a Local Confronts Disrespectful Tourists… more"),
                node(id = "long_press_layout", desc = "Video"),
            ) + bottomBar,
        )

        val item = parser.parse(screen, seenAtMillis = 42)!!

        assertEquals(Platform.TIKTOK, item.platform)
        assertEquals("ZuBBu", item.creator)
        assertEquals("When a Local Confronts Disrespectful Tourists", item.description)
        assertEquals(emptyList<String>(), item.hashtags)
        assertEquals("Every moment - Maevella Westmore", item.sound)
        assertEquals(42L, item.seenAtMillis)
    }

    @Test
    fun `video doar cu hashtag-uri si emoji in loc de nume`() {
        val screen = ScreenNode(
            children = listOf(
                node(id = "user_avatar", desc = "🤙 profile"),
                node(id = "j40", desc = "Follow 🤙"),
                node(id = "ggb", desc = "Like video. 807 likes"),
                node(id = "exn", desc = "Read or add comments. 4 comments"),
                node(id = "psc", desc = "Sound: original sound - fish_man620 by 🤙"),
                node(id = "title", text = "🤙"),
                node(id = "desc", text = "#egmarius #tabacu See translation"),
            ) + bottomBar,
        )

        val item = parser.parse(screen, seenAtMillis = 0)!!

        assertEquals("🤙", item.creator)
        assertNull(item.description)
        assertEquals(listOf("egmarius", "tabacu"), item.hashtags)
        assertEquals("original sound - fish_man620 by 🤙", item.sound)
    }

    @Test
    fun `in timpul derularii citeste doar video-ul curent, nu si vecinul`() {
        // Structura reală (WarrenTree, 13:27:27): ViewPager cu două pagini view_rootview vizibile.
        // Din prima pagină se vede doar discul de muzică; descrierea e în a doua.
        val previousPage = node(
            id = "view_rootview",
        ).copy(children = listOf(node(id = "psc", desc = "Sound: Light of Conquest by Wesclay")))
        val currentPage = node(id = "view_rootview").copy(
            children = listOf(
                node(id = "ggb", desc = "Like video. 9,981 likes"),
                node(id = "psc", desc = "Sound: original sound - kellzaudiozz._ by 🌺Lee🍹🥭"),
                node(id = "title", text = "riri.zip_★"),
                node(
                    id = "desc",
                    text = "For ppl who don’t get it the video proves that the fragrance is good quality and holds…⁠more",
                ),
            ),
        )
        val screen = ScreenNode(
            children = listOf(node(id = "viewpager").copy(children = listOf(previousPage, currentPage))) + bottomBar,
        )

        val item = parser.parse(screen, seenAtMillis = 0)!!

        assertEquals("riri.zip_★", item.creator)
        assertEquals(
            "For ppl who don’t get it the video proves that the fragrance is good quality and holds",
            item.description,
        )
        assertEquals("original sound - kellzaudiozz._ by 🌺Lee🍹🥭", item.sound)
    }

    @Test
    fun `descrierea reala cu word joiner si See translation`() {
        val screen = ScreenNode(
            children = listOf(
                node(id = "ggb", desc = "Like video. 500 likes"),
                node(id = "psc", desc = "Sound: Viata, viata pe unde ma mai duci by Manele Cu Talent"),
                node(id = "title", text = "Ionut Petcu🍀"),
                node(
                    id = "desc",
                    text = "Asomator Profesional pentru porci\n0747904318#foryou…⁠more⁠ ⁠|⁠ ⁠See translation",
                ),
            ),
        )

        val item = parser.parse(screen, seenAtMillis = 0)!!

        assertEquals("Asomator Profesional pentru porci 0747904318", item.description)
        assertEquals(listOf("foryou"), item.hashtags)
    }

    @Test
    fun `creatorul se ia din avatar cand lipseste titlul`() {
        val screen = ScreenNode(
            children = listOf(
                node(id = "user_avatar", desc = "fit.ana profile"),
                node(id = "ggb", desc = "Like video. 3 likes"),
                node(id = "desc", text = "Ziua 3 de post #slabire"),
            ),
        )

        val item = parser.parse(screen, seenAtMillis = 0)!!

        assertEquals("fit.ana", item.creator)
        assertEquals("Ziua 3 de post", item.description)
        assertEquals(listOf("slabire"), item.hashtags)
    }

    @Test
    fun `transmisiunea LIVE nu e o postare`() {
        val screen = ScreenNode(
            children = listOf(
                node(id = "long_press_layout", desc = "LIVE"),
                node(id = "tv_live_tips", text = "Tap to watch LIVE"),
                node(id = "tv_live_nickname", text = "CALIN KORG"),
                node(id = "tv_live_title", text = "Bună Seara"),
            ) + bottomBar,
        )

        assertNull(parser.parse(screen, seenAtMillis = 0))
    }

    @Test
    fun `reclama nu e o postare`() {
        val screen = ScreenNode(
            children = listOf(
                node(id = "ggb", desc = "Like video. 1M likes"),
                node(id = "title", text = "Brand"),
                node(id = "desc", text = "Cumpără acum #promo"),
                node(text = "Sponsored"),
            ),
        )

        assertNull(parser.parse(screen, seenAtMillis = 0))
    }

    @Test
    fun `ecranul doar cu bara de jos nu e o postare`() {
        assertNull(parser.parse(ScreenNode(children = bottomBar), seenAtMillis = 0))
    }
}
