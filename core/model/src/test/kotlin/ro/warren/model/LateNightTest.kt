package ro.warren.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LateNightTest {
    /** O zi cu câte o postare în fiecare oră. */
    private val day = DailySummary(
        LocalDate.of(2026, 12, 12), 24, emptyMap(), emptyMap(),
        lateNightItems = 8, hourCounts = List(DailySummary.HOURS) { 1 },
    )

    @Test fun `ora recomandata depinde de varsta`() {
        assertEquals(21, LateNight.recommendedHour(8))
        assertEquals(21, LateNight.recommendedHour(12))
        assertEquals(22, LateNight.recommendedHour(13))
        assertEquals(22, LateNight.recommendedHour(null))
    }

    @Test fun `fereastra de seara tine pana dimineata`() {
        val rule = LateNight(21)
        assertTrue(rule.contains(21))
        assertTrue(rule.contains(0))
        assertTrue(rule.contains(5))
        assertFalse(rule.contains(6))
        assertFalse(rule.contains(20))
    }

    @Test fun `parintele poate muta ora dupa miezul noptii`() {
        val rule = LateNight(1)
        assertFalse(rule.contains(23))
        assertFalse(rule.contains(0))
        assertTrue(rule.contains(1))
        assertEquals(5, day.lateNightItems(rule))
    }

    @Test fun `fara limita nimic nu e tarziu`() {
        assertFalse(LateNight.OFF.contains(2))
        assertEquals(0, day.lateNightItems(LateNight.OFF))
    }

    @Test fun `ora aleasa se aplica pe numaratoarea pe ore`() {
        assertEquals(9, day.lateNightItems(LateNight(21)))
        assertEquals(8, day.lateNightItems(LateNight(22)))
    }

    @Test fun `rapoartele vechi fara ore raman la ora implicita`() {
        val old = day.copy(hourCounts = emptyList())
        assertEquals(8, old.lateNightItems(LateNight(1)))
    }
}
