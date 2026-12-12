package ro.warren.feature.parent

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.warren.model.DailySummary
import ro.warren.model.RiskCategory
import ro.warren.model.Topic
import ro.warren.model.WarrenAlert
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

/** Alerta de derivă, cu ghidul de conversație care se deschide la cerere. */
@Composable
internal fun DriftAlertCard(alert: WarrenAlert.Drift) {
    var showGuide by rememberSaveable { mutableStateOf(false) }
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Kit(mood = KitMood.Concerned, size = 72.dp)
                Text(
                    "Feed-ul alunecă spre ${alert.category.label}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f).padding(bottom = 8.dp),
                )
            }
            Text(
                "În ultimele ${alert.sustainedDays} zile, ${percent(alert.currentShare)} din ce a văzut pe TikTok " +
                    "a fost despre ${alert.category.label}. De obicei era ${percent(alert.baselineShare)}.",
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                "Nu înseamnă că s-a întâmplat ceva rău. Algoritmul împinge tot mai mult acest tip de conținut " +
                    "și e un moment bun pentru o discuție.",
                style = MaterialTheme.typography.bodyMedium,
            )
            FilledTonalButton(onClick = { showGuide = !showGuide }) {
                Text(if (showGuide) "Ascunde ghidul" else "Cum încep discuția")
            }
            AnimatedVisibility(showGuide) { GuideSteps(alert.category) }
        }
    }
}

@Composable
private fun GuideSteps(category: RiskCategory) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ConversationGuide.stepsFor(category).forEachIndexed { i, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${i + 1}.", fontWeight = FontWeight.Bold)
                Text(step, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
internal fun CalmCard() {
    SectionCard("Nimic neobișnuit") {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Kit(mood = KitMood.Calm, size = 64.dp)
            Text(
                "Feed-ul arată ca de obicei. Te anunțăm doar dacă se schimbă susținut, câteva zile la rând.",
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
