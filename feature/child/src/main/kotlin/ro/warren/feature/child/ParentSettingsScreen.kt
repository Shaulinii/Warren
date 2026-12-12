package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Setările de pe telefonul copilului, deschise doar după PIN-ul părintelui.
 *
 * TODO: alegerea vizibilității (ChildVisibility) și a vârstei.
 */
@Composable
fun ParentSettingsScreen(onReset: () -> Unit, onBack: () -> Unit) {
    var confirming by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Setări pentru părinte", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Ai deschis setările cu PIN-ul tău. Copilul nu poate opri sau reseta Warren fără el.",
            style = MaterialTheme.typography.bodyLarge,
        )
        if (!confirming) {
            Button(onClick = { confirming = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Resetează Warren pe acest telefon")
            }
        } else {
            Text(
                "Se șterg rolul, PIN-ul și asocierea. Va trebui să configurezi telefonul din nou.",
                color = MaterialTheme.colorScheme.error,
            )
            Button(
                onClick = onReset,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Da, resetează") }
            TextButton(onClick = { confirming = false }) { Text("Anulează") }
        }
        TextButton(onClick = onBack) { Text("Înapoi") }
    }
}
