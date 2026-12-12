package ro.warren.analysis

import ro.warren.model.ClassifiedItem
import ro.warren.model.DailySummary
import java.time.Instant
import java.time.ZoneId

/**
 * Transformă postările clasificate în rezumate zilnice: doar cifre, fără textul postărilor.
 * Asta e forma în care datele au voie să plece spre părinte.
 */
object DailySummaries {
    fun of(items: List<ClassifiedItem>, zone: ZoneId): List<DailySummary> =
        items.groupBy { Instant.ofEpochMilli(it.item.seenAtMillis).atZone(zone).toLocalDate() }
            .toSortedMap()
            .map { (date, dayItems) ->
                DailySummary(
                    date = date,
                    totalItems = dayItems.size,
                    riskCounts = dayItems.flatMap { it.classification.risks }.groupingBy { it }.eachCount(),
                    topicCounts = dayItems.flatMap { it.classification.topics }.groupingBy { it }.eachCount(),
                )
            }
}
