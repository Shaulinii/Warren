package ro.warren.feature.child

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ro.warren.model.ChildMood

/**
 * „Cum te simți azi?”: cinci fețe. Starea rămâne pe telefon; pleacă spre părinte doar dacă
 * copilul apasă „Trimite-i”. Nu e un test și nu are răspuns greșit.
 */
@Composable
fun MoodCheckIn(
    mood: ChildMood?,
    /** Starea de azi a fost deja trimisă părintelui. */
    shared: Boolean,
    onPick: (ChildMood) -> Unit,
    onShare: () -> Unit,
    young: Boolean,
    modifier: Modifier = Modifier,
) {
    var declined by remember(mood) { mutableStateOf(false) }
    val content = @Composable {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Cum te simți azi?",
                style = if (young) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
            )
            MoodRow(mood, onPick, big = young)
            if (mood != null) {
                Text(
                    when {
                        shared -> if (young) "I-am spus părintelui tău. ${mood.emoji}" else "Ai trimis starea părintelui tău."
                        declined -> if (young) "Bine, rămâne între noi doi. ${mood.emoji}" else "Rămâne doar pe telefonul tău."
                        young -> "Mulțumesc că mi-ai spus! Vrei să afle și părintele tău?"
                        else -> "Rămâne doar pe telefonul tău. Vrei să-i spui și părintelui?"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (!shared && !declined) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalButton(onClick = onShare) { Text(if (young) "Da, spune-i" else "Trimite-i") }
                        TextButton(onClick = { declined = true }) {
                            Text(if (young) "Nu, e secretul nostru" else "Nu acum", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
    if (young) {
        Box(modifier.fillMaxWidth().background(MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.shapes.large)) { content() }
    } else {
        Card(modifier.fillMaxWidth()) { content() }
    }
}

@Composable
private fun MoodRow(selected: ChildMood?, onPick: (ChildMood) -> Unit, big: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        ChildMood.entries.forEach { mood ->
            val chosen = mood == selected
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    Modifier.size(if (big) 58.dp else 48.dp)
                        .background(
                            if (chosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                            CircleShape,
                        )
                        .clickable { onPick(mood) },
                    contentAlignment = Alignment.Center,
                ) { Text(mood.emoji, fontSize = if (big) 32.sp else 26.sp) }
                Text(mood.childLabel, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
