package ro.warren.analysis

import org.junit.Assert.assertEquals
import org.junit.Test
import ro.warren.model.Classification
import ro.warren.model.ClassifiedItem
import ro.warren.model.ContentItem
import ro.warren.model.Platform
import ro.warren.model.RiskCategory
import ro.warren.model.Severity
import ro.warren.model.Topic
import java.time.LocalDate
import java.time.ZoneId

class DailySummariesTest {
    private val zone = ZoneId.of("Europe/Bucharest")

    private fun item(date: LocalDate, hour: Int, topics: Set<Topic>, risks: Set<RiskCategory> = emptySet()) = ClassifiedItem(
        item = ContentItem(Platform.TIKTOK, "@x", "post $date $hour", emptyList(), null,
            date.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()),
        classification = Classification(topics, risks, if (risks.isEmpty()) Severity.NONE else Severity.WATCH),
    )

    @Test
    fun `numara postarile pe zile, in ordine`() {
        val d1 = LocalDate.of(2026, 12, 10)
        val d2 = d1.plusDays(1)
        val summaries = DailySummaries.of(
            listOf(
                item(d2, 18, setOf(Topic.FITNESS), setOf(RiskCategory.BODY_IMAGE)),
                item(d1, 16, setOf(Topic.GAMING)),
                item(d2, 23, setOf(Topic.FITNESS, Topic.FOOD), setOf(RiskCategory.BODY_IMAGE)),
            ),
            zone,
        )
        assertEquals(listOf(d1, d2), summaries.map { it.date })
        assertEquals(2, summaries[1].totalItems)
        assertEquals(mapOf(RiskCategory.BODY_IMAGE to 2), summaries[1].riskCounts)
        assertEquals(mapOf(Topic.FITNESS to 2, Topic.FOOD to 1), summaries[1].topicCounts)
    }
}
