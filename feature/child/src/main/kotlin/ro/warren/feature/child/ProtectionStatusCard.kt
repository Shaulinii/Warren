package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Ce face Warren acum pe telefon, în trei rânduri. Copilul știe oricând ce rulează. */
@Composable
fun ProtectionStatusCard(
    paired: Boolean,
    collectorEnabled: Boolean,
    lastSentAtMillis: Long,
    onOpenParentView: () -> Unit,
    now: Long = System.currentTimeMillis(),
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Ce face Warren acum", style = MaterialTheme.typography.titleMedium)
            StatusRow(paired, if (paired) "Asociat cu telefonul părintelui tău" else "Nu e asociat cu niciun părinte")
            StatusRow(collectorEnabled, if (collectorEnabled) "Citește titlurile din TikTok, YouTube și Instagram" else "Nu citește nimic acum")
            StatusRow(lastSentAtMillis > 0, "Ultimul raport criptat: ${lastSentText(lastSentAtMillis, now)}")
            TextButton(onClick = onOpenParentView, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                Text("Ce vede părintele meu →")
            }
        }
    }
}

@Composable
private fun StatusRow(ok: Boolean, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(if (ok) "✓" else "–", color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

internal fun lastSentText(atMillis: Long, now: Long): String {
    if (atMillis <= 0) return "încă nimic"
    val minutes = ((now - atMillis) / 60_000).coerceAtLeast(0)
    return when {
        minutes < 1 -> "acum"
        minutes < 60 -> "acum $minutes min"
        minutes < 24 * 60 -> "acum ${minutes / 60} h"
        else -> "acum ${minutes / (24 * 60)} zile"
    }
}
