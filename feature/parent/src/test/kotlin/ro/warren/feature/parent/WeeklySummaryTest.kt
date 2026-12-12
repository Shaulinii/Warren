package ro.warren.feature.parent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.model.DailySummary
import ro.warren.model.Topic
import java.time.LocalDate

class WeeklySummaryTest {
    private fun day(offset: Long, total: Int, topics: Map<Topic, Int>) = DailySummary(
        date = LocalDate.of(2026, 12, 1).plusDays(offset),
        totalItems = total,
        riskCounts = emptyMap(),
        topicCounts = topics,
    )

    @Test
    fun `compara cele 14 zile si detecteaza mai mult sport si mai putin jocuri`() {
        val prevWeek = (0L..6L).map {
            day(it, total = 40, topics = mapOf(Topic.GAMING to 20, Topic.SPORTS to 4, Topic.MUSIC to 10))
        }
        val currentWeek = (7L..13L).map {
            day(it, total = 40, topics = mapOf(Topic.GAMING to 6, Topic.SPORTS to 18, Topic.MUSIC to 10))
        }

        val result = WeeklySummaryBuilder.build(prevWeek + currentWeek)!!

        assertTrue(result.comparedWithPreviousWeek)
        assertEquals(Topic.SPORTS, result.risingTopic)
        assertEquals(Topic.GAMING, result.fallingTopic)
        assertTrue(result.headline.contains("mai mult sport"))
        assertTrue(result.headline.contains("mai puțin jocuri"))
        assertTrue(result.activitySuggestion.isNotBlank())
    }

    @Test
    fun `pentru o singura saptamana alege subiectul principal fara comparatie`() {
        val oneWeek = (0L..4L).map {
            day(it, total = 20, topics = mapOf(Topic.MUSIC to 10, Topic.HUMOR to 4))
        }

        val result = WeeklySummaryBuilder.build(oneWeek)!!

        assertFalse(result.comparedWithPreviousWeek)
        assertEquals(Topic.MUSIC, result.topTopic)
        assertTrue(result.headline.contains("muzică"))
        assertTrue(result.activitySuggestion.isNotBlank())
    }

    @Test
    fun `lista goala intoarce null`() {
        assertNull(WeeklySummaryBuilder.build(emptyList()))
        assertNull(WeeklySummaryBuilder.build(listOf(day(0, total = 0, topics = emptyMap()))))
    }

    @Test
    fun `toate temele au o sugestie de activitate nevida`() {
        for (topic in Topic.entries) {
            val suggestion = WeeklySummaryBuilder.activitySuggestionFor(topic)
            assertNotNull(suggestion)
            assertTrue("Sugestia pentru $topic trebuie să fie nevidă", suggestion.isNotBlank())
        }
        assertTrue(WeeklySummaryBuilder.activitySuggestionFor(null).isNotBlank())
    }
}
