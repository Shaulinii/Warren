package ro.warren.feature.parent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.model.DailySummary
import ro.warren.model.Platform
import java.time.LocalDate

class ViewingHabitsTest {
    private val start = LocalDate.of(2026, 12, 1)

    private fun day(index: Int, night: Int, diversity: Double, tiktok: Int = 30, youtube: Int = 10) = DailySummary(
        date = start.plusDays(index.toLong()),
        totalItems = tiktok + youtube,
        riskCounts = emptyMap(),
        topicCounts = emptyMap(),
        platformCounts = mapOf(Platform.TIKTOK to tiktok, Platform.YOUTUBE to youtube),
        lateNightItems = night,
        diversity = diversity,
    )

    @Test
    fun `compara ultimele zile cu primele`() {
        val days = List(5) { day(it, night = 0, diversity = 0.8) } + List(3) { day(5 + it, night = 12, diversity = 0.65) }

        val habits = ViewingHabits.from(days)

        assertEquals(listOf(Platform.TIKTOK to 0.75, Platform.YOUTUBE to 0.25), habits.platforms)
        assertEquals(0.3, habits.lateNightNow, 1e-9)
        assertEquals(0.0, habits.lateNightUsual!!, 1e-9)
        assertTrue(habits.isUpLater)
        assertTrue(habits.isNarrowing)
    }

    @Test
    fun `cu istoric scurt nu exista un de obicei`() {
        val habits = ViewingHabits.from(List(3) { day(it, night = 2, diversity = 0.7) })

        assertNull(habits.lateNightUsual)
        assertNull(habits.diversityUsual)
        assertFalse(habits.isUpLater)
        assertFalse(habits.isNarrowing)
    }

    @Test
    fun `fara rezumate nu crapa`() {
        val habits = ViewingHabits.from(emptyList())
        assertTrue(habits.platforms.isEmpty())
        assertNull(habits.diversityNow)
    }
}
