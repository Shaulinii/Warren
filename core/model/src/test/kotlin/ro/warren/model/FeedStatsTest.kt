package ro.warren.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class FeedStatsTest {
    private val zone = ZoneId.of("Europe/Bucharest")
    private val day = LocalDate.of(2026, 12, 12)

    private fun item(hour: Int, platform: Platform = Platform.TIKTOK, topics: Set<Topic> = setOf(Topic.HUMOR)) = ClassifiedItem(
        item = ContentItem(platform, "@x", "post $hour $platform", emptyList(), null,
            day.atTime(hour, 30).atZone(zone).toInstant().toEpochMilli()),
        classification = Classification(topics, emptySet(), Severity.NONE),
    )

    @Test
    fun `noaptea tarziu e intre 22 si 6`() {
        assertEquals(listOf(0, 1, 2, 3, 4, 5, 22, 23), (0..23).filter(FeedStats::isLateNight))
    }

    @Test
    fun `rezumatul numara platformele si postarile de noapte`() {
        val summary = FeedStats.summarize(
            day,
            listOf(item(16), item(17, Platform.YOUTUBE), item(22, Platform.INSTAGRAM), item(23), item(2)),
            zone,
        )
        assertEquals(5, summary.totalItems)
        assertEquals(mapOf(Platform.TIKTOK to 3, Platform.YOUTUBE to 1, Platform.INSTAGRAM to 1), summary.platformCounts)
        assertEquals(3, summary.lateNightItems)
        assertEquals(0.6, summary.lateNightShare, 1e-9)
        assertEquals(summary.totalItems, summary.hourCounts.sum())
    }

    private fun c(vararg topics: Topic, risk: RiskCategory? = null) =
        Classification(topics.toSet(), setOfNotNull(risk), if (risk == null) Severity.NONE else Severity.WATCH)

    @Test
    fun `un singur subiect inseamna diversitate zero`() {
        assertEquals(0.0, FeedStats.diversity(List(40) { c(Topic.FITNESS) })!!, 1e-9)
    }

    @Test
    fun `toate subiectele la fel inseamna diversitate maxima`() {
        val items = Topic.entries.filter { it != Topic.OTHER }.map { c(it) } + RiskCategory.entries.map { c(Topic.OTHER, risk = it) }
        assertEquals(1.0, FeedStats.diversity(items)!!, 1e-9)
    }

    @Test
    fun `alunecarea spre o categorie de risc ingusteaza feed-ul, chiar daca are si teme neutre`() {
        val varied = listOf(Topic.GAMING, Topic.HUMOR, Topic.MUSIC, Topic.SPORTS, Topic.FOOD, Topic.EDUCATION).flatMap { t -> List(10) { c(t) } }
        val drifted = varied.take(30) + List(30) { c(Topic.FITNESS, Topic.FOOD, risk = RiskCategory.BODY_IMAGE) }
        assertTrue(FeedStats.diversity(drifted)!! < FeedStats.diversity(varied)!! - 0.1)
    }

    @Test
    fun `fara destule postari cu subiect cunoscut nu spunem nimic`() {
        assertNull(FeedStats.diversity(List(50) { c(Topic.OTHER) } + c(Topic.HUMOR)))
        assertNull(FeedStats.diversity(emptyList()))
    }
}
