package ro.warren.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.analysis.SustainedDriftDetector
import ro.warren.classifier.KeywordClassifier
import ro.warren.demo.DemoHistoryGenerator
import ro.warren.model.ContentItem
import ro.warren.model.DailySummary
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
        items.filter { dayOf(it) <= upTo }.groupBy(::dayOf).toSortedMap().map { (date, dayItems) ->
            val classifications = dayItems.map(classifier::classify)
            DailySummary(
                date = date,
                totalItems = dayItems.size,
                riskCounts = classifications.flatMap { it.risks }.groupingBy { it }.eachCount(),
                topicCounts = classifications.flatMap { it.topics }.groupingBy { it }.eachCount(),
            )
        }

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
}
