package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Avertismentul care apare cât timp serviciul de accesibilitate e oprit. Fără el, aplicația pare
 * că merge (setări, asociere, PIN), dar nu citește nicio postare.
 */
@Composable
fun CollectorOffCard(onEnableCollector: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Colectarea este oprită", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "Warren nu are acces la accesibilitate, deci nu vede nicio postare și nu poate trimite rapoarte. " +
                    "Setările de mai jos se salvează, dar nu au efect până nu îl pornești.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "Setări › Accesibilitate › Aplicații descărcate › Warren › Pornit. " +
                    "Dacă e deja pornit, oprește-l și pornește-l din nou.",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(
                onClick = onEnableCollector,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Deschide setările de accesibilitate") }
        }
    }
}
