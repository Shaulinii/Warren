package ro.warren.model

import java.time.LocalDate

/** Rezumatul unei zile de feed. Doar numere, fără conținutul postărilor. */
data class DailySummary(
    val date: LocalDate,
    val totalItems: Int,
    val riskCounts: Map<RiskCategory, Int>,
    val topicCounts: Map<Topic, Int>,
    /** Câte postări au venit din fiecare platformă. */
    val platformCounts: Map<Platform, Int> = emptyMap(),
    /** Câte postări au fost văzute noaptea târziu, vezi [FeedStats.isLateNight]. */
    val lateNightItems: Int = 0,
    /** Cât de variat a fost feed-ul, între 0 și 1, sau null dacă nu știm. Vezi [FeedStats.diversity]. */
    val diversity: Double? = null,
) {
    /** Ce parte din feed-ul zilei a ținut de [category], între 0 și 1. */
    fun riskShare(category: RiskCategory): Double =
        if (totalItems == 0) 0.0 else (riskCounts[category] ?: 0).toDouble() / totalItems

    /** Ce parte din postările zilei au fost văzute noaptea târziu, între 0 și 1. */
    val lateNightShare: Double
        get() = if (totalItems == 0) 0.0 else lateNightItems.toDouble() / totalItems
}

/** Tiparul normal al copilului, construit din primele zile de utilizare. */
data class Baseline(
    val days: Int,
    val riskShare: Map<RiskCategory, Double>,
)

/**
 * O alertă pentru părinte. Conține doar categoria și cifre, niciodată textul postărilor.
 */
sealed interface WarrenAlert {
    val createdAtMillis: Long

    /** Feed-ul s-a schimbat susținut față de tiparul de referință. */
    data class Drift(
        val category: RiskCategory,
        val baselineShare: Double,
        val currentShare: Double,
        val sustainedDays: Int,
        override val createdAtMillis: Long,
    ) : WarrenAlert

    /** Un semnal grav, de exemplu autovătămare. Trimis imediat. */
    data class SevereSignal(
        val category: RiskCategory,
        override val createdAtMillis: Long,
    ) : WarrenAlert
}

interface DriftDetector {
    /** Construiește tiparul de referință din primele zile. */
    fun buildBaseline(days: List<DailySummary>): Baseline

    /** Caută o schimbare susținută în zilele recente. O singură zi proastă nu declanșează nimic. */
    fun detect(baseline: Baseline, recent: List<DailySummary>, nowMillis: Long): List<WarrenAlert.Drift>
}
