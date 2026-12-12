package ro.warren.feature.child

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Apare la semnale grave, indiferent de setarea de vizibilitate.
 *
 * Tonul contează: nu acuză, nu spune „am văzut ce te uiți” și nu amenință cu părintele.
 * Oferă trei lucruri: un exercițiu de respirație, un om cu care să vorbească și urgența.
 */
@Composable
fun CrisisScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Hei. Ești în regulă?", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Text(
            "Pe TikTok apar uneori clipuri despre lucruri grele. Dacă te-au atins sau treci printr-o perioadă " +
                "grea, nu trebuie să duci asta singur.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        BreathingCircle(Modifier.padding(vertical = 8.dp))
        Text(
            "Poți vorbi gratuit, oricând, cu cineva care te ascultă și nu te judecă:",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Button(onClick = { dial(context, CHILD_HELPLINE) }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Sună la Telefonul Copilului: 116 111")
        }
        OutlinedButton(onClick = { dial(context, EMERGENCY) }, modifier = Modifier.fillMaxWidth()) {
            Text("În pericol acum? Sună la 112")
        }
        Text(
            "Poți vorbi și cu un părinte, un profesor sau un prieten în care ai încredere.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        TextButton(onClick = onClose) { Text("Sunt bine, închide") }
    }
}

const val CHILD_HELPLINE = "116111"
const val EMERGENCY = "112"

/** Deschide aplicația de telefon cu numărul completat. Nu sună singur și nu cere permisiuni. */
internal fun dial(context: Context, number: String) {
    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
