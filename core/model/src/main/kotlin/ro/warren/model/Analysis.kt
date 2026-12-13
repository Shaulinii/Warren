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
    /** Câte postări au fost văzute noaptea târziu, după ora implicită [FeedStats.LATE_NIGHT_FROM]. */
    val lateNightItems: Int = 0,
    /** Cât de variat a fost feed-ul, între 0 și 1, sau null dacă nu știm. Vezi [FeedStats.diversity]. */
    val diversity: Double? = null,
    /**
     * Câte postări au fost văzute în fiecare oră a zilei, de la 0 la 23. Tot doar numere: din ele,
     * părintele își alege singur de la ce oră e „prea târziu” ([LateNight]). Gol în rapoartele vechi.
     */
    val hourCounts: List<Int> = emptyList(),
) {
    /** Câte postări au fost văzute noaptea târziu după regula [rule]. Rapoartele vechi, fără ore, rămân la ora implicită. */
    fun lateNightItems(rule: LateNight): Int = when {
        !rule.enabled -> 0
        hourCounts.size == HOURS -> hourCounts.indices.filter(rule::contains).sumOf { hourCounts[it] }
        else -> lateNightItems
    }

    /** Ce parte din feed-ul zilei a ținut de [category], între 0 și 1. */
    fun riskShare(category: RiskCategory): Double =
        if (totalItems == 0) 0.0 else (riskCounts[category] ?: 0).toDouble() / totalItems

    /** Ce parte din postările zilei au fost văzute noaptea târziu, între 0 și 1. */
    val lateNightShare: Double
        get() = if (totalItems == 0) 0.0 else lateNightItems.toDouble() / totalItems

    companion object {
        /** Câte ore are [hourCounts]. */
        const val HOURS = 24
    }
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
