package ro.warren.feature.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.warren.model.ParentMessage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Ultimul lucru cerut de copil, sus în raport. Ajutorul e colorat, restul e liniștit. */
@Composable
internal fun ChildRequestCard(request: ParentMessage.ChildRequest, childName: String) {
    val time = SimpleDateFormat("d MMM, HH:mm", Locale.forLanguageTag("ro")).format(Date(request.createdAtMillis))
    val colors = if (request.urgent) {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)
    } else {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    }
    Card(Modifier.fillMaxWidth(), colors = colors) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(request.parentTitle(childName), style = MaterialTheme.typography.titleLarge)
            Text(time, style = MaterialTheme.typography.labelMedium)
            Text(request.parentBody(), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
