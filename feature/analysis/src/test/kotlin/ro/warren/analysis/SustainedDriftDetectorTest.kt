package ro.warren.analysis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.model.Baseline
import ro.warren.model.DailySummary
import ro.warren.model.RiskCategory
import ro.warren.model.RiskCategory.BODY_IMAGE
import ro.warren.model.RiskCategory.GAMBLING
import java.time.LocalDate

class SustainedDriftDetectorTest {
    private val detector = SustainedDriftDetector()
    private val start = LocalDate.of(2026, 12, 1)

    /** Construiește un istoric: fiecare element e procentul BODY_IMAGE din ziua respectivă. */
    private fun history(vararg bodyImageShares: Double, itemsPerDay: Int = 100): List<DailySummary> =
        bodyImageShares.mapIndexed { i, share -> day(i, share, itemsPerDay) }

    private fun day(index: Int, share: Double, items: Int = 100, category: RiskCategory = BODY_IMAGE) = DailySummary(
        date = start.plusDays(index.toLong()),
        totalItems = items,
        riskCounts = mapOf(category to (share * items).toInt()),
        topicCounts = emptyMap(),
    )

    private val normal = doubleArrayOf(0.02, 0.03, 0.02, 0.04, 0.03)

    @Test
    fun `tiparul e media primelor 5 zile`() {
        val baseline = detector.buildBaseline(history(*normal, 0.9, 0.9))
        assertEquals(5, baseline.days)
        assertEquals(0.028, baseline.riskShare.getValue(BODY_IMAGE), 1e-9)
    }

    @Test
    fun `un feed stabil nu produce alerte`() {
        val (_, alerts) = detector.analyze(history(*normal, 0.03, 0.02, 0.04, 0.03, 0.02), 0)
        assertTrue(alerts.isEmpty())
    }

    @Test
    fun `o zi izolata cu mult continut de risc nu produce alerta`() {
        val (_, alerts) = detector.analyze(history(*normal, 0.03, 0.60, 0.03, 0.02), 0)
        assertTrue(alerts.isEmpty())
    }

    @Test
    fun `doua zile la rand nu sunt inca deriva`() {
        val (_, alerts) = detector.analyze(history(*normal, 0.03, 0.25, 0.30), 0)
        assertTrue(alerts.isEmpty())
    }

    @Test
    fun `trei zile la rand peste tipar produc alerta de deriva`() {
        val (_, alerts) = detector.analyze(history(*normal, 0.05, 0.20, 0.25, 0.30), 42)
        val alert = alerts.single()
        assertEquals(BODY_IMAGE, alert.category)
        assertEquals(3, alert.sustainedDays)
        assertEquals(0.028, alert.baselineShare, 1e-9)
        assertEquals(0.25, alert.currentShare, 1e-9)
        assertEquals(42L, alert.createdAtMillis)
    }

    @Test
    fun `deriva care s-a oprit nu mai produce alerta`() {
        val (_, alerts) = detector.analyze(history(*normal, 0.20, 0.25, 0.30, 0.03), 0)
        assertTrue(alerts.isEmpty())
    }

    @Test
    fun `zilele cu prea putine postari sunt ignorate, fara sa rupa sirul`() {
        val days = history(*normal, 0.20, 0.25) + day(7, 0.0, items = 4) + day(8, 0.30)
        val (_, alerts) = detector.analyze(days, 0)
        assertEquals(3, alerts.single().sustainedDays)
    }

    @Test
    fun `zilele cu prea putine postari nu intra in tipar`() {
        val days = listOf(day(0, 0.9, items = 3)) + history(*normal).mapIndexed { i, d -> d.copy(date = start.plusDays(i + 1L)) }
        assertEquals(0.028, detector.buildBaseline(days).riskShare.getValue(BODY_IMAGE), 1e-9)
    }

    @Test
    fun `daca tiparul e deja ridicat, o crestere mica nu e deriva`() {
        // Un copil care se uită oricum la fitness: 20% referință, 32% nu e dublu.
        val (_, alerts) = detector.analyze(history(0.2, 0.2, 0.2, 0.2, 0.2, 0.32, 0.32, 0.32), 0)
        assertTrue(alerts.isEmpty())
    }

    @Test
    fun `fara tipar complet nu se detecteaza nimic`() {
        val baseline = Baseline(days = 2, riskShare = mapOf(BODY_IMAGE to 0.0))
        assertTrue(detector.detect(baseline, history(0.5, 0.5, 0.5), 0).isEmpty())
    }

    @Test
    fun `fiecare categorie e urmarita separat`() {
        val days = history(*normal) + (5..7).map { day(it, 0.30, category = GAMBLING) }
        val (_, alerts) = detector.analyze(days, 0)
        assertEquals(GAMBLING, alerts.single().category)
    }
}
