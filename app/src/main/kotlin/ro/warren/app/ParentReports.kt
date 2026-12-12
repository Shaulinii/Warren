package ro.warren.app

import ro.warren.analysis.DailySummaries
import ro.warren.analysis.SustainedDriftDetector
import ro.warren.feature.parent.ParentReport
import ro.warren.feature.parent.ServerView
import ro.warren.model.ClassifiedItem
import ro.warren.model.DailySummary
import ro.warren.model.ParentMessage
import java.time.LocalDate
import java.time.ZoneId

/**
 * Rapoartele părintelui. Demo-ul și datele reale merg pe exact același drum, diferă doar sursa:
 *
 * telefonul copilului: rezumate zilnice → detectarea derivei → `ParentMessage`
 * → criptat (`EciesCipher`) → `AlertTransport`
 * telefonul părintelui: primește → decriptează → raport.
 *
 * Până la releu, ambele capete rulează pe același telefon, prin `InMemoryTransport`.
 */

/** Din istoricul simulat: 14 zile generate, trecute prin clasificatorul real. */
internal suspend fun AppContainer.buildDemoReport(
    today: LocalDate = LocalDate.now(),
    zone: ZoneId = ZoneId.systemDefault(),
): ParentReport {
    val items = demo.generate(endDate = today).map { ClassifiedItem(it, classifier.classify(it)) }
    return sendThroughChannel(DailySummaries.of(items, zone))
}

/** Din postările citite cu adevărat pe acest telefon, în ultimele [days] zile. */
internal suspend fun AppContainer.buildLiveReport(
    today: LocalDate = LocalDate.now(),
    days: Long = 30,
): ParentReport = sendThroughChannel(repository.dailySummaries(today.minusDays(days - 1), today))

private suspend fun AppContainer.sendThroughChannel(summaries: List<DailySummary>): ParentReport {
    val detector = driftDetector as? SustainedDriftDetector ?: SustainedDriftDetector()
    val channel = secureChannel()

    // ── Telefonul copilului ──
    val (_, alerts) = detector.analyze(summaries, System.currentTimeMillis())
    val outgoing = listOf(ParentMessage.DailyReport(summaries)) + alerts.map { ParentMessage.Alert(it) }
    val envelopes = outgoing.map { channel.sendFromChild(it) }

    // ── Telefonul părintelui ──
    val received = channel.receiveOnParent(outgoing.size)
    val receivedSummaries = received.filterIsInstance<ParentMessage.DailyReport>().flatMap { it.summaries }
    val receivedAlerts = received.filterIsInstance<ParentMessage.Alert>().map { it.alert }

    val sample = envelopes.last()
    return ParentReport(
        summaries = receivedSummaries,
        baseline = detector.buildBaseline(receivedSummaries),
        alerts = receivedAlerts,
        serverView = ServerView(
            pairId = sample.pairId,
            messages = envelopes.size,
            bytes = envelopes.sumOf { it.ciphertext.size },
            sampleHex = sample.ciphertext.joinToString("") { "%02x".format(it) },
        ),
    )
}
