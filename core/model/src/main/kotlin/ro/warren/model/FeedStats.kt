package ro.warren.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.ln

/**
 * Regulile comune după care se numără un feed. Stau în contract ca să le folosească la fel
 * și stocarea (`core:data`), și analiza (`feature:analysis`), și ecranele care le afișează.
 */
object FeedStats {
    /** Ora implicită de la care noaptea e „târziu”, când nu știm vârsta; pe copil se alege cu [LateNight]... */
    const val LATE_NIGHT_FROM = 22
    /** ...și se termină la ora asta. */
    const val LATE_NIGHT_UNTIL = 6

    fun isLateNight(hour: Int): Boolean = hour >= LATE_NIGHT_FROM || hour < LATE_NIGHT_UNTIL

    /**
     * Cât de variat e un feed, între 0 (un singur subiect) și 1 (toate subiectele la fel de prezente).
     * E entropia Shannon normalizată a subiectelor principale: fiecare postare contează o singură dată,
     * la categoria ei de risc dacă are una, altfel la temele ei (împărțită egal între ele).
     * Așa, un feed care alunecă spre diete extreme se îngustează, chiar dacă postările de risc
     * au și teme neutre, ca fitness. `OTHER` nu se numără: nu știm ce e.
     * Un feed îngust e semnul unei camere de ecou.
     *
     * @return null dacă sunt prea puține postări cu subiect cunoscut ca să spunem ceva
     */
    fun diversity(items: List<Classification>, minItems: Int = 5): Double? {
        val weights = HashMap<Any, Double>()
        var counted = 0
        for (classification in items) {
            val subjects: Collection<Any> = classification.risks.ifEmpty { classification.topics - Topic.OTHER }
            if (subjects.isEmpty()) continue
            counted++
            subjects.forEach { weights.merge(it, 1.0 / subjects.size, Double::plus) }
        }
        if (counted < minItems) return null
        val entropy = -weights.values.sumOf { w -> (w / counted).let { p -> p * ln(p) } }
        return entropy / ln(SUBJECTS.toDouble())
    }

    /** Rezumatele zilnice ale unor postări clasificate, în ordinea zilelor. */
    fun dailySummaries(items: List<ClassifiedItem>, zone: ZoneId): List<DailySummary> =
        items.groupBy { Instant.ofEpochMilli(it.item.seenAtMillis).atZone(zone).toLocalDate() }
            .toSortedMap()
            .map { (date, dayItems) -> summarize(date, dayItems, zone) }

    /** Rezumatul unei singure zile. */
    fun summarize(date: LocalDate, items: List<ClassifiedItem>, zone: ZoneId): DailySummary =
        DailySummary(
            date = date,
            totalItems = items.size,
            riskCounts = items.flatMap { it.classification.risks }.groupingBy { it }.eachCount(),
            topicCounts = items.flatMap { it.classification.topics }.groupingBy { it }.eachCount(),
            platformCounts = items.groupingBy { it.item.platform }.eachCount(),
            lateNightItems = items.count { isLateNight(hourOf(it, zone)) },
            diversity = diversity(items.map { it.classification }),
            hourCounts = IntArray(DailySummary.HOURS).also { counts -> items.forEach { counts[hourOf(it, zone)]++ } }.toList(),
        )

    private fun hourOf(item: ClassifiedItem, zone: ZoneId): Int = Instant.ofEpochMilli(item.item.seenAtMillis).atZone(zone).hour

    /** Subiectele posibile: temele cunoscute plus categoriile de risc. */
    private val SUBJECTS = Topic.entries.size - 1 + RiskCategory.entries.size
}
