package ro.warren.feature.pairing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import ro.warren.model.AgeTier
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

/**
 * Primul pas la adăugarea unui copil, pe telefonul părintelui: numele și vârsta lui.
 * Numele rămâne doar pe telefonul părintelui. Vârsta intră în QR, ca telefonul copilului
 * să-și aleagă designul: sub 11 ani „Lumea lui Kit”, de la 11 ani designul calm.
 */
@Composable
fun ChildNameScreen(
    onContinue: (name: String, age: Int) -> Unit,
    onCancel: (() -> Unit)? = null,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var age by rememberSaveable { mutableIntStateOf(DEFAULT_AGE) }
    val submit = { if (name.isNotBlank()) onContinue(name.trim(), age) }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, alignment = androidx.compose.ui.Alignment.CenterVertically),
    ) {
        Text("Adaugă un copil", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Cum îl cheamă? Numele rămâne doar pe telefonul tău, ca să-i deosebești pe copii în rapoarte.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(30) },
            label = { Text("Numele copilului") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier.fillMaxWidth(),
        )
        AgePicker(age, onChange = { age = it })
        Button(onClick = submit, enabled = name.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            Text("Continuă la codul QR")
        }
        if (onCancel != null) {
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Anulează") }
        }
    }
}

private const val DEFAULT_AGE = 10

/** Vârsta, cu − și +. Dedesubt, ce design va vedea copilul. */
@Composable
private fun AgePicker(age: Int, onChange: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Câți ani are?", style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FilledTonalButton(onClick = { onChange(age - 1) }, enabled = age > PairingPayload.AGES.first) { Text("−") }
            Text("$age ani", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            FilledTonalButton(onClick = { onChange(age + 1) }, enabled = age < PairingPayload.AGES.last) { Text("+") }
        }
        Text(
            when (AgeTier.fromAge(age)) {
                AgeTier.YOUNG -> "Pe telefonul lui: Lumea lui Kit. Jucăușă, cu butoane mari și Kit care îi explică totul."
                AgeTier.TEEN -> "Pe telefonul lui: designul calm, cu propriul raport și numerele de ajutor."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
