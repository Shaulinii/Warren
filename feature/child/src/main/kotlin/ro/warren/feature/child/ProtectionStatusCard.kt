package ro.warren.feature.child

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood

/**
 * Kit și ce face Warren acum, în câteva rânduri scurte: copilul știe oricând ce rulează pe telefon.
 * Butonul „i” deschide toate detaliile: ce se trimite părintelui și ce nu pleacă niciodată.
 */
@Composable
fun ProtectionStatusCard(
    paired: Boolean,
    collectorEnabled: Boolean,
    lastSentAtMillis: Long,
    onOpenInfo: () -> Unit,
    aiEnabled: Boolean = false,
    now: Long = System.currentTimeMillis(),
) {
    Row(
        Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.large)
            .padding(start = 6.dp, end = 12.dp, top = 12.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Kit(mood = if (collectorEnabled) KitMood.Calm else KitMood.Sleepy, size = 100.dp)
        Column(Modifier.weight(1f).padding(bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ce face Warren acum", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                InfoButton(onOpenInfo)
            }
            StatusRow(paired, if (paired) "Asociat cu părintele tău" else "Nu e asociat cu un părinte")
            StatusRow(collectorEnabled, if (collectorEnabled) "Citește doar textul postărilor" else "Nu citește nimic acum")
            StatusRow(true, "Fără capturi, fără mesaje")
            if (collectorEnabled && aiEnabled) StatusRow(true, "AI pornit, doar pe telefon")
            StatusRow(lastSentAtMillis > 0, "Ultimul raport: ${lastSentText(lastSentAtMillis, now)}")
        }
    }
}

/** Un „i” într-un cerc: detaliile despre ce vede părintele. Desenat, nu emoji. */
@Composable
private fun InfoButton(onClick: () -> Unit) {
    val color = MaterialTheme.colorScheme.primary
    Box(
        Modifier.size(36.dp).clip(CircleShape)
            .border(2.dp, color, CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Ce se trimite și ce nu" },
        contentAlignment = Alignment.Center,
    ) { Text("i", color = color, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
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
