package ro.warren.app

import ro.warren.analysis.DailySummaries
import ro.warren.analysis.SustainedDriftDetector
import ro.warren.feature.parent.ParentReport
import ro.warren.model.ClassifiedItem
import java.time.LocalDate
import java.time.ZoneId

/**
 * Construiește raportul părintelui din istoricul simulat, pe același drum ca datele reale:
 * generator → clasificator → rezumate zilnice → detectarea derivei.
 *
 * TODO: pe drumul real, rezumatele și alertele vin de pe telefonul copilului ca `ParentMessage`,
 *  criptate prin `E2eCipher` și trimise prin `AlertTransport`.
 */
internal fun AppContainer.buildDemoReport(
    today: LocalDate = LocalDate.now(),
    zone: ZoneId = ZoneId.systemDefault(),
): ParentReport {
    val items = demo.generate(endDate = today).map { ClassifiedItem(it, classifier.classify(it)) }
    val summaries = DailySummaries.of(items, zone)
    val detector = driftDetector as? SustainedDriftDetector ?: SustainedDriftDetector()
    val (baseline, alerts) = detector.analyze(summaries, System.currentTimeMillis())
    return ParentReport(summaries, baseline, alerts)
}
