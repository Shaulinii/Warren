package ro.warren.feature.pairing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Ecranul de asociere pe telefonul părintelui: afișează codul QR și așteaptă telefonul copilului.
 * Opțional permite introducerea numelui copilului asociat cu acest cod QR și revenirea la tablou.
 *
 * Confirmarea e automată: `app` întreabă releul dacă s-a scanat codul și trece mai departe singur.
 * [onManualConfirm] e o ieșire de rezervă (de exemplu, fără releu). `null` o ascunde.
 */
@Composable
fun ParentPairingScreen(
    payload: PairingPayload,
    onManualConfirm: (() -> Unit)? = null,
    childName: String = "",
    onChildNameChange: ((String) -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, alignment = Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Asociază telefonul copilului",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        if (onChildNameChange != null) {
            OutlinedTextField(
                value = childName,
                onValueChange = onChildNameChange,
                label = { Text("Numele copilului") },
                placeholder = { Text("ex. Ana, Matei") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        QrCode(text = payload.encode())
        Text(
            text = "Scanează codul cu telefonul copilului",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            Text(
                text = "Aștept telefonul copilului…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (onManualConfirm != null) {
            TextButton(onClick = onManualConfirm) { Text("Confirmă manual") }
        }
        if (onCancel != null) {
            TextButton(onClick = onCancel) { Text("Înapoi") }
        }
    }
}
