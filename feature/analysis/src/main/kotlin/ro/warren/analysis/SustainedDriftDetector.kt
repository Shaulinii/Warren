package ro.warren.analysis

import ro.warren.model.Baseline
import ro.warren.model.DailySummary
import ro.warren.model.DriftDetector
import ro.warren.model.RiskCategory
import ro.warren.model.WarrenAlert

/**
 * Alertează doar când o categorie de risc rămâne peste tiparul de referință
 * [DriftConfig.sustainedDays] zile la rând. Un video sau o zi izolată nu declanșează nimic.
 *
 * O zi e „peste tipar” pentru o categorie dacă procentul ei din feed:
 * - a crescut cu cel puțin [DriftConfig.minAbsoluteIncrease] față de referință, ȘI
 * - e de cel puțin [DriftConfig.minRatio] ori procentul de referință.
 *
 * Zilele cu prea puține postări sunt ignorate: nu se numără, dar nici nu rup șirul.
 */
class SustainedDriftDetector(
    private val config: DriftConfig = DriftConfig(),
) : DriftDetector {

    override fun buildBaseline(days: List<DailySummary>): Baseline {
        val usable = days.sortedBy { it.date }.filter { it.isUsable() }.take(config.baselineDays)
        val totalItems = usable.sumOf { it.totalItems }
        val shares = if (totalItems == 0) emptyMap() else RiskCategory.entries.associateWith { category ->
            usable.sumOf { it.riskCounts[category] ?: 0 }.toDouble() / totalItems
        }
        return Baseline(days = usable.size, riskShare = shares)
    }

    override fun detect(baseline: Baseline, recent: List<DailySummary>, nowMillis: Long): List<WarrenAlert.Drift> {
        if (baseline.days < config.baselineDays) return emptyList()
        val usable = recent.sortedBy { it.date }.filter { it.isUsable() }

        return RiskCategory.entries.mapNotNull { category ->
            val reference = baseline.riskShare[category] ?: 0.0
            // Șirul de zile peste tipar, numărat de la cea mai recentă zi înapoi.
            val streak = usable.asReversed()
                .takeWhile { it.isAboveBaseline(category, reference) }
            if (streak.size < config.sustainedDays) return@mapNotNull null

            WarrenAlert.Drift(
                category = category,
                baselineShare = reference,
                currentShare = streak.sumOf { it.riskCounts[category] ?: 0 }.toDouble() / streak.sumOf { it.totalItems },
                sustainedDays = streak.size,
                createdAtMillis = nowMillis,
            )
        }
    }

    /**
     * Tot drumul dintr-o singură apelare: tiparul din primele zile, deriva în zilele de după.
     * Întoarce și tiparul, pentru grafic.
     */
    fun analyze(history: List<DailySummary>, nowMillis: Long): Pair<Baseline, List<WarrenAlert.Drift>> {
        val sorted = history.sortedBy { it.date }
        val baseline = buildBaseline(sorted)
        val baselineEnd = sorted.filter { it.isUsable() }.take(config.baselineDays).lastOrNull()?.date
        val after = if (baselineEnd == null) emptyList() else sorted.filter { it.date > baselineEnd }
        return baseline to detect(baseline, after, nowMillis)
    }

    private fun DailySummary.isUsable() = totalItems >= config.minItemsPerDay

    private fun DailySummary.isAboveBaseline(category: RiskCategory, reference: Double): Boolean {
        val share = riskShare(category)
        return share - reference >= config.minAbsoluteIncrease && share >= reference * config.minRatio
    }
}
