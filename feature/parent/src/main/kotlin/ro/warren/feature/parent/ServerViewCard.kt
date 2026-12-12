package ro.warren.feature.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ro.warren.model.Topic
import ro.warren.ui.label

/**
 * Pune unul lângă altul ce știe părintele (categorii și procente decriptate)
 * și ce vede serverul pe drum (doar octeți criptați).
 */
@Composable
internal fun ServerViewCard(view: ServerView, report: ParentReport) {
    val focus = report.focusCategory
    val focusShare = report.driftAlert?.currentShare
        ?: report.summaries.lastOrNull()?.riskShare(focus)
        ?: 0.0
    val recent = report.summaries.takeLast(3)
    val recentTotal = recent.sumOf { it.totalItems }.coerceAtLeast(1)
    val topTopics = Topic.entries
        .filter { it != Topic.OTHER }
        .map { topic -> topic to recent.sumOf { it.topicCounts[topic] ?: 0 }.toDouble() / recentTotal }
        .filter { it.second > 0 }
        .sortedByDescending { it.second }
        .take(3)

    SectionCard("Ce a văzut serverul") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "👁️ Ce știi tu",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    text = "• ${focus.label.replaceFirstChar { it.uppercase() }}: ${percent(focusShare)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                topTopics.forEach { (topic, share) ->
                    Text(
                        text = "• ${topic.label}: ${percent(share)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Text(
                    text = "${report.summaries.size} zile · ${report.totalItems} postări (doar cifre)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "🔒 Ce vede serverul",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = view.sampleHex.chunked(2).joinToString(" "),
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 7,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${view.messages} mesaje · ${view.bytes} octeți",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = "Pereche ${view.pairId.take(13)}… · Cheia de decriptare există doar pe telefonul tău.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
