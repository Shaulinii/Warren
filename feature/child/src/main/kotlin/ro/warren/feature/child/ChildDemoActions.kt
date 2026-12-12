package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * Butoanele pentru prezentare (doar în build-ul de debug), aceleași în ambele designuri.
 * Orice câmp `null` ascunde butonul lui.
 */
class ChildDemoActions(
    /** Trimite acum raportul (categorii și cifre, criptat) spre părinte. */
    val sendReport: (() -> Unit)? = null,
    /** Adaugă 14 zile de istoric simulat și trimite raportul. */
    val loadHistory: (() -> Unit)? = null,
    /** Adaugă live, peste datele reale, ~1000 de postări cu derivă spre extremism. */
    val streamExtremism: (() -> Unit)? = null,
    /** Scoate istoricul simulat; părintele vede din nou doar datele reale. */
    val removeHistory: (() -> Unit)? = null,
    /** Deschide ecranul de criză fără conținut real. */
    val simulateSevere: (() -> Unit)? = null,
    /** Ce s-a întâmplat la ultima acțiune. */
    val status: String? = null,
)

@Composable
internal fun DemoButtons(actions: ChildDemoActions?) {
    if (actions == null) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        actions.sendReport?.let { OutlinedButton(onClick = it) { Text("Trimite raportul acum") } }
        actions.status?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        actions.loadHistory?.let { OutlinedButton(onClick = it) { Text("Demo: adaugă 14 zile de istoric") } }
        actions.streamExtremism?.let { OutlinedButton(onClick = it) { Text("Demo: derivă spre extremism, live") } }
        actions.removeHistory?.let { OutlinedButton(onClick = it) { Text("Demo: șterge istoricul demo") } }
        actions.simulateSevere?.let { OutlinedButton(onClick = it) { Text("Demo: simulează un semnal grav") } }
    }
}
