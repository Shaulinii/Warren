package ro.warren.analysis

import ro.warren.model.ClassifiedItem
import ro.warren.model.DailySummary
import ro.warren.model.FeedStats
import java.time.ZoneId

/**
 * Transformă postările clasificate în rezumate zilnice: doar cifre, fără textul postărilor.
 * Asta e forma în care datele au voie să plece spre părinte. Regulile de numărare sunt în [FeedStats].
 */
object DailySummaries {
    fun of(items: List<ClassifiedItem>, zone: ZoneId): List<DailySummary> = FeedStats.dailySummaries(items, zone)
}
