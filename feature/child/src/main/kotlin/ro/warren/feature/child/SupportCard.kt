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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
            Helpline("Telefonul Copilului", "116 111 · gratuit, oricând", onDial = { dial(context, CHILD_HELPLINE) })
            Helpline("Urgență", "112 · dacă ești în pericol acum", onDial = { dial(context, EMERGENCY) })
        }
    }
}

@Composable
private fun Helpline(title: String, detail: String, onDial: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = onDial) { Text("Sună") }
    }
}
