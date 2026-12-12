package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Ecranul copilului. Aplicația e mereu vizibilă: copilul știe că Warren rulează.
 *
 * TODO: raportul propriu (după ChildVisibility), sugestiile de reechilibrare,
 *  setările de vizibilitate.
 */
@Composable
fun ChildHomeScreen(
    collectorEnabled: Boolean,
    onEnableCollector: () -> Unit,
    /** Doar pentru prezentare: deschide ecranul de criză fără să cauți conținut real. `null` îl ascunde. */
    onSimulateSevereSignal: (() -> Unit)? = null,
    /** Deschide setările, după PIN-ul părintelui. */
    onParentSettings: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Warren rulează pe acest telefon", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Warren citește doar textul postărilor din TikTok și YouTube. Nu face capturi de ecran, " +
                "nu citește mesaje, iar datele nu pleacă de pe telefonul tău.",
            style = MaterialTheme.typography.bodyLarge,
        )
        if (collectorEnabled) {
            Text("Colectarea este pornită.", color = MaterialTheme.colorScheme.primary)
        } else {
            Button(onClick = onEnableCollector) { Text("Pornește Warren în setările de accesibilitate") }
        }
        if (onSimulateSevereSignal != null) {
            OutlinedButton(onClick = onSimulateSevereSignal) { Text("Demo: simulează un semnal grav") }
        }
        if (onParentSettings != null) {
            TextButton(onClick = onParentSettings) { Text("Setări pentru părinte (cer PIN)") }
        }
    }
}
