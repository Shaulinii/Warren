package ro.warren.feature.parent

import ro.warren.model.DailySummary
import ro.warren.model.LateNight
import ro.warren.model.Platform

/**
 * Obiceiurile de vizionare din rezumatele zilnice: unde se uită, cât de târziu și cât de variat
 * e feed-ul. „Acum” sunt ultimele [recentDays] zile, „de obicei” primele [usualDays] zile.
 */
data class ViewingHabits(
    /** Partea fiecărei platforme în ultimele zile, de la cea mai folosită. */
    val platforms: List<Pair<Platform, Double>>,
    val lateNightNow: Double,
    /** Null când istoricul e prea scurt ca să avem un „de obicei”. */
    val lateNightUsual: Double?,
    /** Între 0 și 1, null dacă nu știm. */
    val diversityNow: Double?,
    val diversityUsual: Double?,
    /** Regula după care s-a numărat noaptea târzie; poate fi oprită de părinte. */
    val lateNight: LateNight = LateNight.forAge(null),
) {
    /** Feed-ul s-a îngustat vizibil față de început. */
    val isNarrowing: Boolean
        get() = diversityNow != null && diversityUsual != null && diversityUsual - diversityNow >= NARROWING

    /** Copilul se uită vizibil mai mult noaptea decât de obicei. */
    val isUpLater: Boolean
        get() = lateNightUsual != null && lateNightNow - lateNightUsual >= LATER

    companion object {
        private const val NARROWING = 0.08
        private const val LATER = 0.10

        fun from(
            summaries: List<DailySummary>,
            lateNight: LateNight = LateNight.forAge(null),
            recentDays: Int = 3,
            usualDays: Int = 5,
        ): ViewingHabits {
            val days = summaries.sortedBy { it.date }
            val recent = days.takeLast(recentDays)
            // „De obicei” are sens doar dacă primele zile nu se suprapun cu ultimele.
            val usual = days.take(usualDays).takeIf { days.size >= usualDays + recentDays }
            val recentTotal = recent.sumOf { it.totalItems }
            return ViewingHabits(
                platforms = Platform.entries
                    .map { p -> p to recent.sumOf { it.platformCounts[p] ?: 0 }.toDouble() / recentTotal.coerceAtLeast(1) }
                    .filter { it.second > 0 }
                    .sortedByDescending { it.second },
                lateNightNow = lateNightShare(recent, lateNight),
                lateNightUsual = usual?.let { lateNightShare(it, lateNight) },
                diversityNow = averageDiversity(recent),
                diversityUsual = usual?.let(::averageDiversity),
                lateNight = lateNight,
            )
        }

        private fun lateNightShare(days: List<DailySummary>, rule: LateNight): Double =
            days.sumOf { it.lateNightItems(rule) }.toDouble() / days.sumOf { it.totalItems }.coerceAtLeast(1)

        private fun averageDiversity(days: List<DailySummary>): Double? =
            days.mapNotNull { it.diversity }.takeIf { it.isNotEmpty() }?.average()
    }
}
