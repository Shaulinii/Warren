package ro.warren.feature.parent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.model.DailySummary
import ro.warren.model.Platform
import java.time.LocalDate

class ScreenTimeTest {
    private val today = LocalDate.of(2026, 12, 12) // sâmbătă

    private fun day(offsetFromToday: Long, tiktok: Int, youtube: Int = 0) = DailySummary(
        date = today.plusDays(offsetFromToday),
        totalItems = tiktok + youtube,
        riskCounts = emptyMap(),
        topicCounts = emptyMap(),
        platformCounts = buildMap {
            if (tiktok > 0) put(Platform.TIKTOK, tiktok)
            if (youtube > 0) put(Platform.YOUTUBE, youtube)
        },
    )

    @Test
    fun `construieste fereastra de 7 zile cu zerouri pentru zilele lipsa`() {
        val summaries = listOf(
            day(-2, tiktok = 40), // 60 min
            day(0, tiktok = 20),  // 30 min
        )

        val result = ScreenTime.from(summaries, today = today)

        assertEquals(7, result.last7Days.size)
        assertEquals(today.minusDays(6), result.last7Days.first().date)
        assertEquals(today, result.last7Days.last().date)
        assertEquals(listOf(0, 0, 0, 0, 60, 0, 30), result.last7Days.map { it.minutes })
        assertEquals(30, result.todayMinutes)
        assertEquals(90, result.weekTotalMinutes)
        assertEquals(45, result.dailyAverageMinutes)
    }

    @Test
    fun `agrega aplicatiile descrescator in fereastra curenta`() {
        val summaries = listOf(
            day(-10, tiktok = 100), // în afara ferestrei de 7 zile
            day(-1, tiktok = 30, youtube = 10),
            day(0, tiktok = 30, youtube = 10),
        )

        val result = ScreenTime.from(summaries, today = today)

        assertEquals(2, result.byPlatform.size)
        assertEquals(Platform.TIKTOK, result.byPlatform[0].platform)
        assertEquals(90, result.byPlatform[0].minutes)
        assertEquals(0.75, result.byPlatform[0].share, 1e-9)
        assertEquals(Platform.YOUTUBE, result.byPlatform[1].platform)
        assertEquals(30, result.byPlatform[1].minutes)
        assertEquals(0.25, result.byPlatform[1].share, 1e-9)
    }

    @Test
    fun `marcheaza corect zilele de deriva`() {
        val summaries = (-4L..0L).map { day(it, tiktok = 20) }

        val result = ScreenTime.from(summaries, today = today, driftDays = 2)

        assertFalse(result.last7Days[4].inDrift)
        assertTrue(result.last7Days[5].inDrift)
        assertTrue(result.last7Days[6].inDrift)
    }

    @Test
    fun `fara rezumate intoarce zero peste tot`() {
        val result = ScreenTime.from(emptyList(), today = today)

        assertEquals(0, result.todayMinutes)
        assertEquals(0, result.weekTotalMinutes)
        assertEquals(0, result.dailyAverageMinutes)
        assertEquals(7, result.last7Days.size)
        assertTrue(result.byPlatform.isEmpty())
    }

    @Test
    fun `formateaza durata si zilele saptamanii in romana`() {
        assertEquals("0 min", formatDuration(0))
        assertEquals("45 min", formatDuration(45))
        assertEquals("1h", formatDuration(60))
        assertEquals("1h 35m", formatDuration(95))

        assertEquals("L", shortDayLabel(LocalDate.of(2026, 12, 7)))
        assertEquals("Ma", shortDayLabel(LocalDate.of(2026, 12, 8)))
        assertEquals("Mi", shortDayLabel(LocalDate.of(2026, 12, 9)))
        assertEquals("J", shortDayLabel(LocalDate.of(2026, 12, 10)))
        assertEquals("V", shortDayLabel(LocalDate.of(2026, 12, 11)))
        assertEquals("S", shortDayLabel(LocalDate.of(2026, 12, 12)))
        assertEquals("D", shortDayLabel(LocalDate.of(2026, 12, 13)))
    }
}
