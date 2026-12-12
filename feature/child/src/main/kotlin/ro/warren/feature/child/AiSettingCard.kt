package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Ce arată cardul despre model. `app` traduce starea reală în asta. */
data class AiSettingStatus(
    val text: String,
    /** Progresul descărcării (0–1), sau `null` când nu se descarcă nimic. */
    val progress: Float? = null,
    val isError: Boolean = false,
    /** Afișează butonul „Încearcă din nou”. */
    val canRetry: Boolean = false,
)

/**
 * Comutatorul pentru analiza AI, din setările părintelui de pe telefonul copilului.
 * Opțională: unele familii nu vor 165 MB în plus pe telefon. Detectarea cu cuvinte cheie rămâne oricum.
 */
@Composable
fun AiSettingCard(
    enabled: Boolean,
    status: AiSettingStatus,
    onToggle: (Boolean) -> Unit,
    onRetry: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Analiză AI pe telefon", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Switch(checked = enabled, onCheckedChange = onToggle)
            }
            Text(
                "Un model AI mic citește postările pe care lista de cuvinte nu le-a prins și caută aluzii " +
                    "la riscuri. Rulează doar pe acest telefon: textele nu pleacă nicăieri.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "Ocupă 165 MB și se descarcă o singură dată, doar pe Wi-Fi. Dacă oprești analiza, modelul se șterge.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            status.progress?.let { LinearProgressIndicator(progress = { it }, modifier = Modifier.fillMaxWidth()) }
            Text(
                status.text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (status.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            )
            if (status.canRetry) TextButton(onClick = onRetry) { Text("Încearcă din nou") }
        }
    }
}
