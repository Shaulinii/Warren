package ro.warren.feature.child

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import ro.warren.model.DailySummary
import java.time.LocalDate

class SuggestionTest {
    private fun day(items: Int, lateNight: Int = 0, diversity: Double? = 0.8) =
        DailySummary(LocalDate.of(2026, 12, 12), items, emptyMap(), emptyMap(), lateNightItems = lateNight, diversity = diversity)

    @Test
    fun `nu incurajeaza niciodata derularea`() {
        val cases = listOf(day(5, diversity = null), day(30), day(30, diversity = 0.9), day(200), day(40, lateNight = 20), day(40, diversity = 0.3))
        cases.map(::suggestion).forEach { text ->
            listOf("ține-o", "bravo", "mai derulează", "continuă").forEach { banned ->
                assertFalse("„$text” conține „$banned”", text.lowercase().contains(banned))
            }
        }
    }

    @Test
    fun `o zi obisnuita e neutra`() {
        assertEquals("Nimic de semnalat azi.", suggestion(day(30)))
        assertEquals("Nimic de semnalat azi.", suggestion(day(3, diversity = null)))
    }

    @Test
    fun `prea mult timp cere o pauza`() {
        assertEquals("Ai derulat mult azi. Poate e un moment bun pentru o pauză.", suggestion(day(LONG_SCROLL_ITEMS)))
    }

    @Test
    fun `ora tarzie are prioritate, dar nu pentru cateva postari`() {
        assert(suggestion(day(200, lateNight = 80)).contains("seara târziu"))
        assertEquals("Nimic de semnalat azi.", suggestion(day(4, lateNight = 3)))
    }

    @Test
    fun `atentionarile de timp au prioritate fata de riscuri`() {
        assertEquals("Ai derulat mult azi. Poate e un moment bun pentru o pauză.", suggestion(day(LONG_SCROLL_ITEMS), riskHint = "risc"))
        assertEquals("risc", suggestion(day(30), riskHint = "risc"))
        assertEquals("Nimic de semnalat azi.", suggestion(null))
    }

    @Test
    fun `feed-ul ingust e semnalat`() {
        assert(suggestion(day(40, diversity = 0.4)).contains("acelorași lucruri"))
    }
}
