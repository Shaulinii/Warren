package ro.warren.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ContentItemTest {
    private fun item(desc: String, seenAt: Long = 0) =
        ContentItem(Platform.TIKTOK, "@ana", desc, emptyList(), null, seenAt)

    @Test
    fun `aceeasi postare vazuta de doua ori are aceeasi amprenta`() {
        assertEquals(item("salut", 1).fingerprint, item("salut", 999).fingerprint)
    }

    @Test
    fun `postari diferite au amprente diferite`() {
        assertNotEquals(item("salut").fingerprint, item("pa").fingerprint)
    }

    @Test
    fun `hashtag-urile sunt extrase cu litere mici, inclusiv diacritice`() {
        assertEquals(listOf("fyp", "slăbire"), Hashtags.extract("Ziua 3 #FYP #slăbire #fyp"))
        assertEquals("Ziua 3", Hashtags.strip("Ziua 3 #FYP #slăbire"))
    }
}
