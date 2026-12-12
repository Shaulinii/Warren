package ro.warren.collector.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TextCleanerTest {
    private val cleaner = TextCleaner.DEFAULT

    @Test
    fun `scoate See translation si spatiile in plus`() {
        assertEquals("#egmarius #tabacu", cleaner.clean("#egmarius #tabacu See translation"))
    }

    @Test
    fun `scoate textul de trunchiere de la final`() {
        assertEquals("Ziua 3 de post", cleaner.clean("Ziua 3 de post… more"))
        assertEquals("Ziua 3 de post", cleaner.clean("Ziua 3 de post... more"))
    }

    @Test
    fun `textul real TikTok cu word joiner si separator`() {
        // Copiat din WarrenTree: TikTok pune U+2060 în jurul lui „more” și al separatorului.
        val raw = "Asomator Profesional pentru porci\n0747904318#foryou…⁠more⁠ ⁠|⁠ ⁠See translation"
        assertEquals("Asomator Profesional pentru porci 0747904318#foryou", cleaner.clean(raw))
    }

    @Test
    fun `nu atinge cuvantul more din mijlocul textului`() {
        assertEquals("one more rep", cleaner.clean("one more rep"))
    }

    @Test
    fun `scoate caracterele invizibile`() {
        assertEquals("salut", cleaner.clean("sa​lut"))
    }

    @Test
    fun `textul gol devine null`() {
        assertNull(cleaner.clean("  See translation "))
        assertNull(cleaner.clean(null))
    }

    @Test
    fun `plus adauga tipare specifice platformei`() {
        val custom = cleaner.plus(Regex("(?i)\\bfyp\\b"))
        assertEquals("salut", custom.clean("salut fyp"))
    }
}
