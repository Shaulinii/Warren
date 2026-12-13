package ro.warren.feature.child

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ro.warren.model.ChildMood
import ro.warren.ui.MoodFace

/**
 * „Cum te simți azi?” (de la 11 ani): cinci fețe. Starea rămâne pe telefon; pleacă spre părinte doar
 * dacă copilul apasă „Trimite-i”. Cardul are mereu aceeași înălțime, ca ecranul fix să nu se miște.
 */
@Composable
fun MoodCheckIn(
    mood: ChildMood?,
    /** Starea de azi a fost deja trimisă părintelui. */
    shared: Boolean,
    onPick: (ChildMood) -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var declined by remember(mood) { mutableStateOf(false) }
    val asking = mood != null && !shared && !declined
    Card(modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Cum te simți azi?", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                if (asking) {
                    TextButton(onClick = { declined = true }) { Text("Nu acum", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    FilledTonalButton(onClick = onShare) { Text("Trimite-i") }
                }
            }
            MoodRow(mood, onPick)
            Text(
                when {
                    mood == null -> "Rămâne pe telefonul tău, dacă nu alegi tu să-l trimiți."
                    shared -> "Ai trimis starea părintelui tău."
                    declined -> "Rămâne doar pe telefonul tău."
                    else -> "Rămâne pe telefon. Vrei să-i spui și părintelui?"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MoodRow(selected: ChildMood?, onPick: (ChildMood) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        ChildMood.entries.forEach { mood ->
            val chosen = mood == selected
            Box(
                Modifier.size(52.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    // Fața aleasă primește un inel verde; fundalul singur s-ar confunda cu culorile fețelor.
                    .border(if (chosen) 3.dp else 0.dp, if (chosen) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape)
                    .clickable { onPick(mood) }
                    .semantics { contentDescription = mood.childLabel },
                contentAlignment = Alignment.Center,
            ) { MoodFace(mood, size = 42.dp) }
        }
    }
}
