package ro.warren.app

import ro.warren.analysis.DailySummaries
import ro.warren.analysis.SustainedDriftDetector
import ro.warren.demo.DemoHistoryGenerator
import ro.warren.feature.parent.ParentReport
import ro.warren.feature.parent.ServerView
import ro.warren.model.ClassifiedItem
import ro.warren.model.ContentItem
import ro.warren.model.ParentMessage
import java.time.LocalDate
import java.time.ZoneId

/**
 * Construiește raportul părintelui din istoricul simulat, pe același drum ca datele reale:
 *
 * telefonul copilului: generator → clasificator → rezumate zilnice → detectarea derivei → `ParentMessage`
 * → criptat (`EciesCipher`) → `AlertTransport`
 * telefonul părintelui: primește → decriptează → raport.
 *
 * În demo, ambele capete rulează pe același telefon, prin `InMemoryTransport`.
 */
internal suspend fun AppContainer.buildDemoReport(
    today: LocalDate = LocalDate.now(),
    zone: ZoneId = ZoneId.systemDefault(),
): ParentReport = buildSimulatedReport(demo.generate(endDate = today), zone, SecureChannel(transport))

/** Profil exemplu calm pentru ecranul Acasă, ca juriul să vadă cum arată cu mai mulți copii. */
internal suspend fun AppContainer.buildExampleChildReport(
    today: LocalDate = LocalDate.now(),
    zone: ZoneId = ZoneId.systemDefault(),
): ParentReport {
    val items = DemoHistoryGenerator(zone, seed = 19).generate(
        endDate = today,
        riskSharePerDay = List(14) { 0.02 },
        itemsPerDay = 25..38,
    )
    // Canal temporar, separat de perechea reală: altfel mesajul Marei rămâne în memoria
    // transportului și raportul demo al copilului conectat îl ia în locul alertei lui.
    return buildSimulatedReport(items, zone, SecureChannel(transport))
}

private suspend fun AppContainer.buildSimulatedReport(
    rawItems: List<ContentItem>,
    zone: ZoneId,
    channel: SecureChannel = secureChannel(),
): ParentReport {
    val detector = driftDetector as? SustainedDriftDetector ?: SustainedDriftDetector()

    // ── Telefonul copilului ──
    val items = rawItems.map { ClassifiedItem(it, keywordClassifier.classify(it)) }
    val summaries = DailySummaries.of(items, zone)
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
