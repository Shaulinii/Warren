package ro.warren.analysis

import ro.warren.model.Baseline
import ro.warren.model.DailySummary
import ro.warren.model.DriftDetector
import ro.warren.model.WarrenAlert

/**
 * Alertă doar când o categorie de risc rămâne peste tiparul de referință
 * mai multe zile la rând. Un video izolat nu declanșează nimic.
 *
 * TODO: construirea tiparului și regula de derivă susținută.
 */
class SustainedDriftDetector : DriftDetector {
    override fun buildBaseline(days: List<DailySummary>): Baseline = Baseline(days.size, emptyMap())

    override fun detect(baseline: Baseline, recent: List<DailySummary>, nowMillis: Long): List<WarrenAlert.Drift> =
        emptyList()
}
