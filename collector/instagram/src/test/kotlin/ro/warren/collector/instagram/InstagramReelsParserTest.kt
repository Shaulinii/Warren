package ro.warren.collector.instagram

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ro.warren.model.Platform
import ro.warren.model.ScreenNode

/**
 * Arborii de mai jos sunt copiați după ecrane Instagram reale (decembrie 2026, telefon în engleză).
 * Când Instagram își schimbă interfața, înlocuiește-i cu arbori noi din `adb logcat -s WarrenTree`.
 */
class InstagramReelsParserTest {
    private val parser = InstagramReelsParser()

    private fun node(id: String? = null, text: String? = null, desc: String? = null, children: List<ScreenNode> = emptyList()) =
        ScreenNode(
            viewId = id?.let { "com.instagram.android:id/$it" },
            text = text,
            contentDescription = desc,
            children = children,
        )

    /** Stratul unui Reel: autorul, descrierea și butoanele. */
    private fun overlay(author: String, caption: String?, extra: List<ScreenNode> = emptyList()) = node(
        id = "clips_item_overlay_component",
        children = listOf(
            node(
                id = "clips_media_info_component",
                children = listOfNotNull(
                    node(
                        id = "clips_author_info_component",
                        children = listOf(
                            node(id = "clips_author_profile_pic", desc = "Profile picture of $author"),
                            node(id = "clips_author_username", text = author, desc = author),
                            node(id = "inline_follow_button", text = "Follow", desc = "Follow $author"),
                        ),
                    ),
                    caption?.let { node(id = "clips_caption_component", children = listOf(node(desc = it))) },
                ),
            ),
            node(id = "like_button", desc = "Like"),
            node(id = "like_count", text = "Like number is 57. View likes"),
            node(id = "media_album_art_button", desc = "Audio"),
        ) + extra,
    )

    private fun reelsScreen(vararg pages: ScreenNode) = node(
        id = "root_clips_layout",
        children = listOf(
            node(id = "clips_viewer_view_pager", children = pages.toList()),
            node(id = "clips_tab", desc = "Reels"),
            node(id = "feed_tab", desc = "Home"),
        ),
    )

    @Test
    fun `un ecran gol nu produce nicio postare`() {
        assertNull(parser.parse(ScreenNode(), seenAtMillis = 0))
    }

    @Test
    fun `Reel normal cu descriere trunchiata`() {
        val screen = reelsScreen(
            node(id = "clips_media_component", desc = "Reel by gamelaunchco. Double tap to play or pause."),
            overlay("gamelaunchco", "I thought I ruined it BUT.... that one bad crack turne …"),
        )

        val item = parser.parse(screen, seenAtMillis = 5)!!

        assertEquals(Platform.INSTAGRAM, item.platform)
        assertEquals("gamelaunchco", item.creator)
        assertEquals("I thought I ruined it BUT.... that one bad crack turne", item.description)
        assertNull(item.sound)
        assertEquals(5L, item.seenAtMillis)
    }

    @Test
    fun `contul verificat pierde sufixul Verified`() {
        val screen = reelsScreen(
            overlay("capitalbuzz, Verified", "You KNOW you’re serving when the dress requires …"),
        )

        val item = parser.parse(screen, seenAtMillis = 0)!!

        assertEquals("capitalbuzz", item.creator)
        assertEquals("You KNOW you’re serving when the dress requires", item.description)
    }

    @Test
    fun `la colaborari pastram autorul principal`() {
        // Real (WarrenTree, 15:1x): Reels făcute de mai mulți creatori.
        assertEquals("jmarcoz", parser.parse(reelsScreen(overlay("jmarcoz and adorabullfamily", "Paws up")), 0)!!.creator)
        assertEquals("moodyteenpost", parser.parse(reelsScreen(overlay("moodyteenpost and 2 others", "BRO")), 0)!!.creator)
    }

    @Test
    fun `hashtag-urile din descriere sunt extrase`() {
        val screen = reelsScreen(overlay("ana.fit", "Ziua 3 de post #slabire #fyp"))

        val item = parser.parse(screen, seenAtMillis = 0)!!

        assertEquals("Ziua 3 de post", item.description)
        assertEquals(listOf("slabire", "fyp"), item.hashtags)
    }

    @Test
    fun `Reel fara descriere`() {
        val item = parser.parse(reelsScreen(overlay("lord_lucky1558", caption = null)), seenAtMillis = 0)!!

        assertEquals("lord_lucky1558", item.creator)
        assertNull(item.description)
    }

    @Test
    fun `butonul See more nu e descriere`() {
        // Real (WarrenTree, 14:05:40): clips_caption_component conține doar butonul „See more”.
        val item = parser.parse(reelsScreen(overlay("lncept", "See more")), seenAtMillis = 0)!!

        assertEquals("lncept", item.creator)
        assertNull(item.description)
    }

    @Test
    fun `reclama nu e o postare`() {
        val screen = reelsScreen(
            overlay("Rio Mare, Verified", "De cateva saptamani am feedul plin de acest sus …", extra = listOf(node(text = "Ad", desc = "Ad"))),
        )
        assertNull(parser.parse(screen, seenAtMillis = 0))
    }

    @Test
    fun `o reclama vecina nu ascunde Reel-ul curent`() {
        // Structura reală (WarrenTree, 13:59:28): reclama de deasupra încă se vede pe jumătate.
        val adPage = node(
            id = "clips_item_overlay_component",
            children = listOf(
                node(id = "clips_caption_component", children = listOf(node(desc = "Experimentează noua generație de periuțe electri …"))),
                node(text = "Ad", desc = "Ad"),
            ),
        )
        val screen = reelsScreen(adPage, overlay("lord_lucky1558", "I’m here again!🤩🙌 …"))

        val item = parser.parse(screen, seenAtMillis = 0)!!

        assertEquals("lord_lucky1558", item.creator)
        assertEquals("I’m here again!🤩🙌", item.description)
    }

    @Test
    fun `feed-ul principal nu e un Reel`() {
        val feed = node(
            children = listOf(
                node(id = "row_feed_profile_header"),
                node(id = "row_feed_photo_profile_name", text = "havanaclub"),
                node(id = "row_feed_photo_imageview", desc = "Sponsored Video by Havana Club, 2,643 likes, 5 comments, December 2"),
                node(id = "feed_tab", desc = "Home"),
            ),
        )
        assertNull(parser.parse(feed, seenAtMillis = 0))
    }

    @Test
    fun `Reel-ul inca neincarcat nu produce postare`() {
        assertNull(parser.parse(reelsScreen(node(id = "clips_media_component")), seenAtMillis = 0))
    }
}
