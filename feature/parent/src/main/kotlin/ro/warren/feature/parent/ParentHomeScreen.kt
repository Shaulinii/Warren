package ro.warren.feature.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Ecranul principal al părintelui: alerta de derivă, graficul, ghidul de conversație.
 *
 * @param report raportul primit de la telefonul copilului, sau `null` dacă nu a venit încă nimic
 * @param onLoadDemo generează 14 zile de istoric simulat (doar pentru prezentare)
 * @param onLoadLive construiește raportul din postările citite pe acest telefon; `null` ascunde butonul
 */
@Composable
fun ParentHomeScreen(
    report: ParentReport?,
    loading: Boolean,
    onLoadDemo: () -> Unit,
    onClear: () -> Unit,
    onLoadLive: (() -> Unit)? = null,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Feed-ul copilului tău", style = MaterialTheme.typography.headlineMedium)
        if (report == null || report.summaries.isEmpty()) {
            EmptyState(loading, onLoadDemo, onLoadLive)
        } else {
            Report(report)
            TextButton(onClick = onClear, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Închide raportul")
            }
        }
    }
}

@Composable
private fun Report(report: ParentReport) {
    val alert = report.driftAlert
    val category = report.focusCategory
    Text(
        "Ultimele ${report.summaries.size} zile · ${report.totalItems} postări analizate pe telefonul copilului",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (alert != null) DriftAlertCard(alert) else CalmCard()

    SectionCard("Cât din feed e despre ${category.label}") {
        DriftChart(
            summaries = report.summaries,
            category = category,
            baselineShare = report.baseline?.riskShare?.get(category),
            driftDays = alert?.sustainedDays ?: 0,
        )
        Text(
            "Linia punctată e tiparul lui normal" + (if (alert != null) ". Zona roșie sunt zilele de derivă." else "."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    HabitsCard(ViewingHabits.from(report.summaries))
    TopicsCard(report.summaries)
    report.serverView?.let { ServerViewCard(it) }
    Text(
        "Warren nu îți arată postările și nu trimite nimic din conținutul lor. Primești doar categorii și procente, criptate.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun EmptyState(loading: Boolean, onLoadDemo: () -> Unit, onLoadLive: (() -> Unit)?) {
    SectionCard("Încă nu avem date") {
        Text("Primul raport vine după ce telefonul copilului e asociat și strânge câteva zile de feed.")
        Button(onClick = onLoadDemo, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Text("Încarcă demo: 14 zile de istoric")
            }
        }
        if (onLoadLive != null) {
            OutlinedButton(onClick = onLoadLive, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
                Text("Raport din postările citite pe acest telefon")
            }
        }
    }
}
