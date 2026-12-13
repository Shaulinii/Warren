package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.FilledTonalButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ro.warren.model.ChildRequestKind

/**
 * „Ai nevoie de cineva?”: cele două butoane spre părinte și numerele de ajutor, mereu la vedere.
 * Copilul decide; Warren nu trimite nimic din cardul ăsta fără o apăsare.
 */
@Composable
fun SupportCard(
    onRequest: (ChildRequestKind) -> Unit,
    state: ChildRequestState?,
    /** false dacă telefonul nu e asociat: butoanele spre părinte nu au unde trimite. */
    paired: Boolean,
) {
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Ai nevoie de cineva?", style = MaterialTheme.typography.titleMedium)
            if (paired) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onRequest(ChildRequestKind.HELP) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        ),
                        modifier = Modifier.weight(1f),
                    ) { Text("Am nevoie de ajutor") }
                    OutlinedButton(onClick = { onRequest(ChildRequestKind.TALK) }, modifier = Modifier.weight(1f)) {
                        Text("Vreau să vorbim")
                    }
                }
                Text(
                    state?.takeIf { it.kind != ChildRequestKind.MOOD }?.message(young = false)
                        ?: "Părintele tău primește doar ce apeși aici. Nimic altceva.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider()
            }
            // Numerele de ajutor, pe un singur rând, ca ecranul să încapă fără derulare.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { dial(context, CHILD_HELPLINE) }, modifier = Modifier.weight(1f)) { Text("Sună 116 111") }
                FilledTonalButton(onClick = { dial(context, EMERGENCY) }, modifier = Modifier.weight(1f)) { Text("Sună 112") }
            }
            Text(
                "116 111: Telefonul Copilului, gratuit, oricând. 112: dacă ești în pericol acum.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
