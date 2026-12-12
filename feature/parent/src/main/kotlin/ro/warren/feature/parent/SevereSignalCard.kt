package ro.warren.feature.parent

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
import androidx.compose.ui.unit.dp
import ro.warren.model.WarrenAlert
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Un semnal grav de pe telefonul copilului. Copilul a văzut deja ecranul cu numerele de ajutor. */
@Composable
internal fun SevereSignalCard(
    signal: WarrenAlert.SevereSignal,
    onDismiss: (() -> Unit)? = null,
) {
    val time = SimpleDateFormat("d MMM, HH:mm", Locale.forLanguageTag("ro")).format(Date(signal.createdAtMillis))
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Semnal grav: ${signal.category.label}", style = MaterialTheme.typography.titleLarge)
            Text(
                "$time. Copilul a dat peste conținut îngrijorător. Warren i-a arătat pe loc numerele de ajutor.",
                style = MaterialTheme.typography.bodyLarge,
            )
            Text("Vorbește cu el cât mai curând, calm și fără reproșuri.", style = MaterialTheme.typography.bodyMedium)
            if (onDismiss != null) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onError,
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Am înțeles, închide semnalul")
                }
            }
        }
    }
}
