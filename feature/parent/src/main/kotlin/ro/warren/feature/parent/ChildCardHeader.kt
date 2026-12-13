package ro.warren.feature.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ro.warren.ui.KidColors

/**
 * Antetul cardului unui copil. Lângă nume: ce a cerut copilul el însuși (ajutor, o discuție),
 * ca părintele să vadă fără să deschidă notificările. În dreapta: ce a observat Warren în feed.
 */
@Composable
internal fun ChildCardHeader(child: ParentChildProfile, report: ParentReport?) {
    val items = child.attention()
    val asked = items.firstOrNull { it.level.fromChild }?.level
    val feed = items.firstOrNull { !it.level.fromChild }?.level
    val hasData = report != null && report.summaries.isNotEmpty()

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier.size(44.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = child.name.firstOrNull()?.uppercaseChar()?.toString() ?: "C",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        // Numele și cele două insigne stau unul lângă altul, pe același rând; dedesubt, vârsta.
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    child.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    // Numele își ia cât îi trebuie; doar unul foarte lung se taie, ca insignele să rămână pe rând.
                    modifier = Modifier.widthIn(max = 150.dp),
                )
                if (asked != null) {
                    val urgent = asked == AttentionLevel.HELP
                    Pill(
                        asked.shortLabel,
                        background = if (urgent) MaterialTheme.colorScheme.error else KidColors.Sky,
                        content = if (urgent) MaterialTheme.colorScheme.onError else KidColors.Plum,
                    )
                }
                when {
                    feed != null -> Pill(feed.shortLabel, MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                    hasData -> Pill("Ca de obicei", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    else -> Pill("Aștept date", MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(child.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Pill(text: String, background: Color, content: Color) {
    Surface(color = background, shape = RoundedCornerShape(999.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = content,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
