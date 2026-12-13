package ro.warren.feature.child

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.warren.model.ChildVisibility
import ro.warren.model.DailySummary
import ro.warren.model.LateNight
import ro.warren.model.Platform
import ro.warren.model.RiskCategory
import ro.warren.model.Topic
import ro.warren.ui.label
import kotlin.math.roundToInt

/** Peste această parte din feed, o categorie de risc primește o sugestie. */
private const val SUGGESTION_THRESHOLD = 0.10

/**
 * Ce vede copilul din propriul feed, după cât a ales părintele ([ChildVisibility]):
 * FULL arată categoriile cu procente, PARTIAL doar sugestia, MINIMAL nimic.
 * Nu arată alerte și nu compară cu „normalul”: e o oglindă, nu un avertisment.
 * Sugestia nu laudă și nu încurajează derularea, vezi [suggestion].
 */
@Composable
fun ChildStatsCard(
    summaries: List<DailySummary>,
    visibility: ChildVisibility,
    /** Pe ecranul principal: doar sugestia și „Detalii”, ca ecranul să încapă fără derulare. */
    onOpenDetails: (() -> Unit)? = null,
    /** Ora târzie după vârsta copilului, pentru sugestia despre somn. */
    lateNight: LateNight = LateNight.forAge(null),
) {
    if (visibility == ChildVisibility.MINIMAL) return
    val total = summaries.sumOf { it.totalItems }
    if (total == 0) return
    val days = summaries.count { it.totalItems > 0 }

    val risks = RiskCategory.entries
        .map { it to summaries.sumOf { s -> s.riskCounts[it] ?: 0 }.toDouble() / total }
    val topRisk = risks.maxByOrNull { it.second }?.takeIf { it.second >= SUGGESTION_THRESHOLD }?.first

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Săptămâna ta", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                if (onOpenDetails != null && visibility == ChildVisibility.FULL) {
                    TextButton(onClick = onOpenDetails) { Text("Detalii →") }
                }
            }
            if (visibility == ChildVisibility.FULL && onOpenDetails == null) {
                Text(
                    if (days <= 1) "$total postări azi" else "$total postări în ultimele $days zile",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val platforms = Platform.entries
                    .map { p -> p to summaries.sumOf { it.platformCounts[p] ?: 0 } }
                    .filter { it.second > 0 }
                    .sortedByDescending { it.second }
                if (platforms.isNotEmpty()) {
                    Text(
                        platforms.joinToString(" · ") { (p, n) -> "${p.label} $n" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val rows = (risks.map { it.first.childLabel to it.second } +
                    summaries.flatMap { it.topicCounts.keys }.distinct().filter { it != Topic.OTHER }
                        .map { t -> t.childLabel to summaries.sumOf { it.topicCounts[t] ?: 0 }.toDouble() / total })
                    .filter { it.second > 0 }
                    .sortedByDescending { it.second }
                    .take(6)
                val max = rows.firstOrNull()?.second ?: 1.0
                rows.forEach { (label, share) -> ShareRow(label, share, max) }
            }
            Text(
                suggestion(today = summaries.maxByOrNull { it.date }, riskHint = topRisk?.suggestion(), lateNight = lateNight),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = if (onOpenDetails != null) 2 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** „Săptămâna ta” pe tot ecranul: platformele și temele, cu procente. Aici se poate derula. */
@Composable
fun ChildStatsScreen(
    summaries: List<DailySummary>,
    visibility: ChildVisibility,
    onBack: () -> Unit,
    lateNight: LateNight = LateNight.forAge(null),
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onBack) { Text("← Înapoi") }
        ChildStatsCard(summaries, visibility, lateNight = lateNight)
    }
}

@Composable
private fun ShareRow(label: String, share: Double, max: Double) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, Modifier.width(130.dp), style = MaterialTheme.typography.bodyMedium)
        Box(Modifier.weight(1f)) {
            Box(
                Modifier.fillMaxWidth((share / max).toFloat().coerceIn(0.02f, 1f)).height(10.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), RoundedCornerShape(5.dp)),
            )
        }
        Text("${(share * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
    }
}
