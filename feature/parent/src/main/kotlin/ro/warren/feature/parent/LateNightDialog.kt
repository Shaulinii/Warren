package ro.warren.feature.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ro.warren.model.LateNight

/**
 * Părintele alege de la ce oră e „noaptea târziu” pentru un copil: orice oră, sau deloc.
 * Recomandarea pentru vârsta lui rămâne la un buton distanță.
 *
 * @param onSave regula nouă; null înseamnă „înapoi la recomandare”
 */
@Composable
internal fun LateNightDialog(
    current: LateNight,
    recommendedHour: Int,
    onSave: (LateNight?) -> Unit,
    onDismiss: () -> Unit,
) {
    // Comutatorul spune direct ce face: pornit = există o limită de oră (implicit), oprit = fără limită.
    var limited by remember { mutableStateOf(current.enabled) }
    var hour by remember { mutableIntStateOf(current.fromHour ?: recommendedHour) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ora târzie") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    "Postările văzute de la ora asta până dimineața la ${hourText(LateNight.UNTIL)} se socotesc „noaptea târziu”.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Limită de oră", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = limited, onCheckedChange = { limited = it })
                }
                if (limited) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalButton(onClick = { hour = (hour + 23) % 24 }) { Text("−") }
                        Text(
                            "după ${hourText(hour)}",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                        )
                        FilledTonalButton(onClick = { hour = (hour + 1) % 24 }) { Text("+") }
                    }
                }
                Text(
                    "Recomandat pentru vârsta copilului: ${hourText(recommendedHour)}. Copiii de 6–12 ani au nevoie de 9–12 ore " +
                        "de somn, adolescenții de 8–10 ore (Academia Americană de Pediatrie).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = { onSave(null) }) { Text("Folosește recomandarea") }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(if (limited) LateNight(hour) else LateNight.OFF) }) { Text("Salvează") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Renunță") } },
    )
}

/** 21 → „21:00”, 1 → „01:00”. */
internal fun hourText(hour: Int): String = "%02d:00".format(hour)
