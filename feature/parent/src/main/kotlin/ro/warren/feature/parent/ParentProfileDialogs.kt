package ro.warren.feature.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilledTonalButton
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardCapitalization

/** Dialogurile din profilul părintelui. */
@Composable
internal fun RenameChildDialog(
    current: String,
    currentAge: Int?,
    onDismiss: () -> Unit,
    onSave: (name: String, age: Int) -> Unit,
    onRemove: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(current) }
    var age by rememberSaveable { mutableIntStateOf(currentAge ?: DEFAULT_AGE) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editează profilul") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(30) },
                    label = { Text("Numele copilului") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(onClick = { age-- }, enabled = age > AGES.first) { Text("−") }
                    Text("$age ani", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                    FilledTonalButton(onClick = { age++ }, enabled = age < AGES.last) { Text("+") }
                }
                Text(
                    "Vârsta schimbă ora de somn recomandată aici. Pe telefonul copilului, aspectul rămâne cel ales la asociere.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name.trim(), age) }, enabled = name.isNotBlank()) { Text("Salvează") } },
        dismissButton = {
            TextButton(onClick = onRemove) { Text("Scoate copilul", color = MaterialTheme.colorScheme.error) }
        },
    )
}

@Composable
internal fun ConfirmDialog(title: String, text: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anulează") } },
    )
}

/** Vârstele pe care le poate alege părintele, aceleași ca la asociere. */
private val AGES = 3..18
private const val DEFAULT_AGE = 10
