package ro.warren.feature.parent

import ro.warren.model.DailySummary
import ro.warren.model.Topic
import ro.warren.ui.label

internal data class WeeklySummary(
    val headline: String,
    val risingTopic: Topic?,
    val fallingTopic: Topic?,
    val topTopic: Topic?,
    val activitySuggestion: String,
    val currentWeekItems: Int,
    val comparedWithPreviousWeek: Boolean,
)

/**
 * Construiește rezumatul săptămânal de duminică seara: compară ultimele 7 zile
 * cu săptămâna anterioară și propune o activitate simplă împreună.
 */
internal object WeeklySummaryBuilder {
    private const val MIN_DELTA = 0.02

    fun build(summaries: List<DailySummary>): WeeklySummary? {
        val sorted = summaries.sortedBy { it.date }
        val currentWeek = sorted.takeLast(7)
        val currentTotal = currentWeek.sumOf { it.totalItems }
        if (currentWeek.isEmpty() || currentTotal == 0) return null

        val previousWeek = sorted.dropLast(currentWeek.size).takeLast(7)
        val topics = Topic.entries.filter { it != Topic.OTHER }
        val topTopic = topics
            .map { it to topicShare(currentWeek, it) }
            .filter { it.second > 0.0 }
            .maxByOrNull { it.second }
            ?.first

        var risingTopic: Topic? = null
        var fallingTopic: Topic? = null
        val hasPrevious = previousWeek.isNotEmpty() && previousWeek.sumOf { it.totalItems } > 0

        if (hasPrevious) {
            val deltas = topics.associateWith { topic ->
                topicShare(currentWeek, topic) - topicShare(previousWeek, topic)
            }
            risingTopic = deltas.entries
                .filter { it.value >= MIN_DELTA }
                .maxByOrNull { it.value }
                ?.key
            fallingTopic = deltas.entries
                .filter { it.key != risingTopic && it.value <= -MIN_DELTA }
                .minByOrNull { it.value }
                ?.key
        }

        val headline = buildHeadline(
            hasPrevious = hasPrevious,
            risingTopic = risingTopic,
            fallingTopic = fallingTopic,
            topTopic = topTopic,
        )

        return WeeklySummary(
            headline = headline,
            risingTopic = risingTopic,
            fallingTopic = fallingTopic,
            topTopic = topTopic,
            activitySuggestion = activitySuggestionFor(risingTopic ?: topTopic),
            currentWeekItems = currentTotal,
            comparedWithPreviousWeek = hasPrevious,
        )
    }

    fun activitySuggestionFor(topic: Topic?): String = when (topic) {
        Topic.SPORTS -> "Ieșiți împreună la o tură de alergat, bicicletă sau la un meci în weekend."
        Topic.GAMING -> "Încercați o seară de board game în familie sau întreabă-l ce joc îi place și joacă o rundă cu el."
        Topic.MUSIC -> "Puneți un playlist cu piesele lui preferate în mașină sau mergeți la un concert / eveniment local."
        Topic.FOOD -> "Gătiți împreună o rețetă nouă pe care a văzut-o recent — pizza de casă sau un desert simplu."
        Topic.FITNESS -> "Faceți împreună o drumeție ușoară sau o plimbare lungă în parc, fără telefoane."
        Topic.TRAVEL_NATURE -> "Planificați o ieșire scurtă în natură sau o drumeție de o zi în weekend."
        Topic.ANIMALS -> "Faceți o plimbare la un parc cu animale, adăpost sau o tură cu un animal de companie."
        Topic.EDUCATION -> "Mergeți la un muzeu, o expoziție interactivă sau urmăriți împreună un documentar scurt."
        Topic.FASHION_BEAUTY -> "Mergeți împreună la o plimbare prin oraș și lasă-l să aleagă o piesă sau un accesoriu pentru stilul lui."
        Topic.HUMOR -> "Uitați-vă împreună la o comedie sau la un spectacol de stand-up potrivit vârstei lui."
        Topic.LIFESTYLE -> "Planificați o ieșire scurtă de weekend: o cafenea, o plimbare sau un proiect mic acasă."
        Topic.OTHER, null -> "Petreceți o oră împreună fără ecrane: o plimbare, un joc de societate sau o masă gătită împreună."
    }

    private fun topicShare(days: List<DailySummary>, topic: Topic): Double {
        val total = days.sumOf { it.totalItems }
        if (total == 0) return 0.0
        return days.sumOf { it.topicCounts[topic] ?: 0 }.toDouble() / total
    }

    private fun buildHeadline(
        hasPrevious: Boolean,
        risingTopic: Topic?,
        fallingTopic: Topic?,
        topTopic: Topic?,
    ): String {
        if (!hasPrevious) {
            return if (topTopic != null) {
                "Săptămâna asta: cel mai mult ${topTopic.label.lowercase()}"
            } else {
                "Săptămâna asta: feed variat"
            }
        }
        return when {
            risingTopic != null && fallingTopic != null ->
                "Săptămâna asta: mai mult ${risingTopic.label.lowercase()}, mai puțin ${fallingTopic.label.lowercase()}"
            risingTopic != null ->
                "Săptămâna asta: mai mult ${risingTopic.label.lowercase()}"
            fallingTopic != null ->
                if (topTopic != null) {
                    "Săptămâna asta: mai puțin ${fallingTopic.label.lowercase()}, cu mult ${topTopic.label.lowercase()}"
                } else {
                    "Săptămâna asta: mai puțin ${fallingTopic.label.lowercase()}"
                }
            topTopic != null ->
                "Săptămâna asta: cel mai mult ${topTopic.label.lowercase()}, fără schimbări mari"
            else ->
                "Săptămâna asta: feed echilibrat, fără schimbări mari"
        }
    }
}
