package ro.warren.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.analysis.DailySummaries
import ro.warren.analysis.SustainedDriftDetector
import ro.warren.classifier.KeywordClassifier
import ro.warren.demo.DemoHistoryGenerator
import ro.warren.model.ClassifiedItem
import ro.warren.model.ContentItem
import ro.warren.model.DailySummary
import ro.warren.model.Platform
import ro.warren.model.RiskCategory
import ro.warren.model.Severity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Testul cap-coadă al scenariului de demo: generator → clasificator real → detectarea derivei.
 * Dacă cineva schimbă listele de cuvinte și strică demo-ul, testul ăsta pică.
 */
class DemoScenarioTest {
    private val zone = ZoneId.of("Europe/Bucharest")
    private val today = LocalDate.of(2026, 12, 12)
    private val classifier = KeywordClassifier()
    private val items = DemoHistoryGenerator(zone).generate(endDate = today)

    private fun dayOf(item: ContentItem) = Instant.ofEpochMilli(item.seenAtMillis).atZone(zone).toLocalDate()

    private fun summaries(upTo: LocalDate): List<DailySummary> =
        DailySummaries.of(items.filter { dayOf(it) <= upTo }.map { ClassifiedItem(it, classifier.classify(it)) }, zone)

    @Test
    fun `istoricul are 14 zile care se termina azi, fara duplicate`() {
        assertEquals(14, items.map(::dayOf).distinct().size)
        assertEquals(today, items.maxOf(::dayOf))
        assertEquals(items.size, items.map { it.fingerprint }.distinct().size)
    }

    @Test
    fun `acelasi seed da acelasi istoric`() {
        assertEquals(items, DemoHistoryGenerator(zone).generate(endDate = today))
    }

    @Test
    fun `postarile normale nu sunt clasificate ca risc`() {
        val firstDay = items.filter { dayOf(it) == today.minusDays(13) }
        val risky = firstDay.filter { classifier.classify(it).risks.isNotEmpty() }
        // Ziua 1 are 3% risc, adică una-două postări din ~40.
        assertTrue("prea multe postari de risc: ${risky.size}", risky.size <= 2)
    }

    @Test
    fun `postarile de deriva sunt recunoscute ca BODY_IMAGE, nu ca semnal grav`() {
        val lastDay = items.filter { dayOf(it) == today }.map(classifier::classify)
        val share = lastDay.count { RiskCategory.BODY_IMAGE in it.risks }.toDouble() / lastDay.size
        assertEquals(0.45, share, 0.05)
        assertTrue(lastDay.none { it.severity == Severity.SEVERE })
    }

    @Test
    fun `alerta de deriva apare in ziua 10, nu mai devreme`() {
        val detector = SustainedDriftDetector()
        val day9 = today.minusDays(5)
        val day10 = today.minusDays(4)

        assertTrue(detector.analyze(summaries(day9), 0).second.isEmpty())

        val alert = detector.analyze(summaries(day10), 0).second.single()
        assertEquals(RiskCategory.BODY_IMAGE, alert.category)
        assertEquals(3, alert.sustainedDays)
    }

    @Test
    fun `la final alerta arata toata alunecarea`() {
        val alert = SustainedDriftDetector().analyze(summaries(today), 0).second.single()
        assertTrue(alert.baselineShare < 0.05)
        assertTrue(alert.currentShare > 0.25)
        assertEquals(7, alert.sustainedDays)
    }

    @Test
    fun `odata cu deriva, feed-ul se ingusteaza si copilul sta mai tarziu`() {
        val days = summaries(today)
        val start = days.take(5)
        val end = days.takeLast(3)
        days.forEach { println("${it.date} risc=${it.riskShare(RiskCategory.BODY_IMAGE)} noapte=${it.lateNightShare} diversitate=${it.diversity} ${it.platformCounts}") }

        assertTrue(start.all { it.lateNightShare < 0.1 })
        assertTrue(end.all { it.lateNightShare > 0.2 })
        assertTrue(start.map { it.diversity!! }.average() - end.map { it.diversity!! }.average() > 0.08)
        assertEquals(setOf(Platform.TIKTOK, Platform.YOUTUBE, Platform.INSTAGRAM), days.flatMap { it.platformCounts.keys }.toSet())
    }

    @Test
    fun `demo-ul de extremism peste datele reale de azi da alerta`() {
        val generator = DemoHistoryGenerator(zone)
        val past = generator.generate(
            endDate = today.minusDays(1), riskSharePerDay = DemoHistoryGenerator.DEFAULT_DRIFT_CURVE.take(13),
            driftTowards = RiskCategory.EXTREMISM, itemsPerDay = 52..58,
        )
        // 1550 de postări reale azi, fără extremism, ca pe telefonul de test.
        val real = List(1550) { i ->
            ContentItem(Platform.TIKTOK, "@real$i", "peisaj de iarna $i", emptyList(), null,
                today.atTime(12, 0).atZone(zone).toInstant().toEpochMilli() + i)
        }
        val live = generator.riskBurst(today, RiskCategory.EXTREMISM, 388, exclude = past)
        assertEquals(388, live.size)
        assertTrue((past + live).map { it.fingerprint }.distinct().size == past.size + live.size)

        val classified = (past + real + live).map { ClassifiedItem(it, classifier.classify(it)) }
        assertTrue(live.all { RiskCategory.EXTREMISM in classifier.classify(it).risks })
        val (_, alerts) = SustainedDriftDetector().analyze(DailySummaries.of(classified, zone), 0L)
        assertTrue(alerts.toString(), alerts.any { it.category == RiskCategory.EXTREMISM })

        // Fără postările live, azi diluează deriva și alerta nu apare: semnul apare doar când intră ele.
        val withoutLive = (past + real).map { ClassifiedItem(it, classifier.classify(it)) }
        val (_, none) = SustainedDriftDetector().analyze(DailySummaries.of(withoutLive, zone), 0L)
        assertTrue(none.none { it.category == RiskCategory.EXTREMISM })
    }
}
