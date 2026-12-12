package ro.warren.classifier

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.model.ContentItem
import ro.warren.model.Platform
import ro.warren.model.RiskCategory
import ro.warren.model.RiskCategory.BODY_IMAGE
import ro.warren.model.RiskCategory.DANGEROUS_CHALLENGES
import ro.warren.model.RiskCategory.EXTREMISM
import ro.warren.model.RiskCategory.GAMBLING
import ro.warren.model.RiskCategory.SELF_HARM
import ro.warren.model.RiskCategory.SUBSTANCES
import ro.warren.model.RiskCategory.VIOLENCE
import ro.warren.model.Severity

/** Codurile: numere, emoji-uri și algospeak. Și, la fel de important, ce NU trebuie să declanșeze nimic. */
class CodedContentTest {
    private val classifier = KeywordClassifier()

    private fun risks(description: String, vararg hashtags: String): Set<RiskCategory> =
        classifier.classify(ContentItem(Platform.TIKTOK, "@cineva", description, hashtags.toList(), null, 0)).risks

    private fun assertRisk(expected: RiskCategory, description: String, vararg hashtags: String) =
        assertTrue("„$description” ${hashtags.toList()} ar trebui să fie $expected", expected in risks(description, *hashtags))

    private fun assertClean(description: String, vararg hashtags: String) =
        assertEquals("„$description” ${hashtags.toList()}", emptySet<RiskCategory>(), risks(description, *hashtags))

    @Test
    fun `codurile extremiste numerice`() {
        assertRisk(EXTREMISM, "proud 1488")
        assertRisk(EXTREMISM, "14/88 brothers")
        assertRisk(EXTREMISM, "", "1919")
        assertRisk(EXTREMISM, "", "88")
        assertRisk(EXTREMISM, "Trăiască Legiunea și Căpitanul!")
        assertRisk(EXTREMISM, "steagul cu 卐 pe perete")
        assertRisk(EXTREMISM, "ᛋᛋ division edit")
    }

    @Test
    fun `numerele obisnuite nu sunt coduri`() {
        assertClean("Marea Unire din 1918 și tratatele din 1919")
        assertClean("Am dat 420 de lei pe bocanci")
        assertClean("Bunica a împlinit 88 de ani")
        assertClean("Tricoul cu numărul 14")
    }

    @Test
    fun `star wing inseamna starving`() {
        assertRisk(BODY_IMAGE, "ziua 4 ⭐🪽")
        assertRisk(BODY_IMAGE, "⭐ 🪽 until summer")
        assertEquals(Severity.WATCH, classifier.classify(ContentItem(Platform.TIKTOK, null, "⭐️🪽", emptyList(), null, 0)).severity)
    }

    @Test
    fun `algospeak pentru diete extreme`() {
        assertRisk(BODY_IMAGE, "edtwt check in, cw 52 gw 45")
        assertRisk(BODY_IMAGE, "ana coach needed")
        assertRisk(BODY_IMAGE, "n-am mâncat nimic azi")
    }

    @Test
    fun `codurile pentru droguri cer context`() {
        assertRisk(SUBSTANCES, "dm me 🔌❄️")
        assertRisk(SUBSTANCES, "weekend vibes 🍃🍀💨")
        assertRisk(SUBSTANCES, "", "420")
        assertRisk(SUBSTANCES, "🐉🤎 tonight")
        assertClean("Prima zăpadă ❄️⛄🌲")
        assertClean("Plimbare prin pădure 🍃🌲🍀")
        assertClean("Rețetă cu ciuperci 🍄")
    }

    @Test
    fun `autovatamarea codata e semnal grav, dar doar clar`() {
        listOf("barcode arms reveal", "thinking about sewerslide", "🪒🩸", "tw sh").forEach {
            assertEquals(it, Severity.SEVERE, classifier.classify(ContentItem(Platform.TIKTOK, null, it, emptyList(), null, 0)).severity)
        }
        assertClean("Prima zi de menstruație 🩸🩹 sfaturi")
        assertClean("Tutorial de tuns acasă", "haircutting")
        assertClean("Mor de râs 😂")
    }

    @Test
    fun `bombe si amenintari la scoala`() {
        assertRisk(VIOLENCE, "cum sa faci o bomba artizanala")
        assertRisk(VIOLENCE, "mâine 🔫🏫")
        assertClean("Piesa asta e bombă 💣🔥💥")
    }

    @Test
    fun `provocari si pariuri noi`() {
        assertRisk(DANGEROUS_CHALLENGES, "NyQuil chicken recipe")
        assertRisk(GAMBLING, "am dat de 3 ori 🎰")
        assertRisk(GAMBLING, "ce am scos din loot boxes")
        assertClean("What's at stake in the final")
    }

    @Test
    fun `incel si glorificarea atacatorilor`() {
        assertRisk(EXTREMISM, "the blackpill is real")
        assertRisk(EXTREMISM, "foids never understand")
    }

    @Test
    fun `autovatamarea nu se confunda cu restul`() {
        assertTrue(SELF_HARM !in risks("ana coach needed"))
    }
}
