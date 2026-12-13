package ro.warren.feature.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.warren.model.DailySummary
import ro.warren.model.Topic
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood
import ro.warren.ui.label

@Composable
internal fun SectionCard(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer, contentColor = MaterialTheme.colorScheme.onSurface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
internal fun CalmCard(moodLine: String? = null) {
    SectionCard("Nimic neobișnuit") {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Kit(mood = KitMood.Calm, size = 64.dp)
            Text(
                listOfNotNull(
                    "Feed-ul arată ca de obicei. Te anunțăm doar dacă se schimbă susținut, câteva zile la rând.",
                    moodLine,
                ).joinToString(" "),
                modifier = Modifier.weight(1f).padding(bottom = 6.dp),
            )
        }
    }
}

/** Din ce e făcut feed-ul în ultimele zile, ca părintele să vadă și partea normală. */
@Composable
internal fun TopicsCard(summaries: List<DailySummary>, days: Int = 3) {
    val recent = summaries.takeLast(days)
    val total = recent.sumOf { it.totalItems }.coerceAtLeast(1)
    val top = Topic.entries.filter { it != Topic.OTHER }
        .map { topic -> topic to recent.sumOf { it.topicCounts[topic] ?: 0 }.toDouble() / total }
        .filter { it.second > 0 }
        .sortedByDescending { it.second }
        .take(5)
    if (top.isEmpty()) return
    SectionCard("Ce a mai urmărit, în ultimele $days zile") {
        val max = top.first().second
        top.forEach { (topic, share) -> ShareBar(topic.label, share, max) }
    }
}
