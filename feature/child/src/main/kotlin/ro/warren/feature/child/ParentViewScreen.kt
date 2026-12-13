package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.warren.model.DailySummary
import ro.warren.model.RiskCategory
import kotlin.math.roundToInt

/**
 * „Ce vede părintele meu”: exact ce pleacă de pe telefon și ce nu pleacă niciodată.
 * Jos, cifrele din ultimul raport, așa cum le vede părintele. Transparența e regula, nu excepția.
 */
@Composable
fun ParentViewScreen(
    stats: List<DailySummary>,
    lastSentAtMillis: Long,
    onBack: () -> Unit,
    /** Părintele a pornit analiza AI; o spunem și aici. */
    aiEnabled: Boolean = false,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onBack) { Text("← Înapoi") }
        Text("Ce vede părintele meu", style = MaterialTheme.typography.headlineMedium)
        ListCard(
            title = "Ce face Warren pe telefonul tău",
            mark = "•",
            items = listOfNotNull(
                "Citește doar textul postărilor din TikTok, YouTube Shorts și Instagram Reels",
                "Nu face capturi de ecran și nu citește mesaje",
                "Postările nu pleacă de pe telefonul tău: le sortează aici, pe teme",
                "Părintele primește doar categorii și procente, criptate",
                if (aiEnabled) "Analiza AI e pornită. Modelul rulează doar pe acest telefon" else null,
            ),
            highlight = false,
        )
        ListCard(
            title = "Părintele tău vede",
            mark = "✓",
            items = listOf(
                "Cât la sută din feed e despre fiecare temă (de exemplu „corpul și aspectul: 12%”)",
                "Câte postări pe zi și pe ce platformă",
                "Cât te uiți noaptea târziu",
                "O alertă când o temă grea crește mai multe zile la rând",
                "Când apare ceva grav, ca să te poată ajuta",
                "Ce trimiți tu: „Am nevoie de ajutor”, „Vreau să vorbim”, starea ta",
            ),
            highlight = false,
        )
        ListCard(
            title = "Nu vede niciodată",
            mark = "✕",
            items = listOf(
                "Ce clipuri anume te-ai uitat",
                "Numele conturilor pe care le urmărești",
                "Mesajele tale",
                "Capturi de ecran: Warren nu face niciuna",
                "Starea ta, dacă nu alegi tu să o trimiți",
            ),
            highlight = true,
        )
        LastReportCard(stats, lastSentAtMillis)
        Text(
            "Totul pleacă criptat. Serverul prin care trece nu poate citi nimic, nici măcar cifrele.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ListCard(title: String, mark: String, items: List<String>, highlight: Boolean) {
    val colors = if (highlight) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer) else CardDefaults.cardColors()
    Card(Modifier.fillMaxWidth(), colors = colors) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            items.forEach { item ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(mark, color = MaterialTheme.colorScheme.primary)
                    Text(item, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

/** Cifrele din ultimele 7 zile, exact cum ajung la părinte: categorii și procente. */
@Composable
private fun LastReportCard(stats: List<DailySummary>, lastSentAtMillis: Long) {
    val total = stats.sumOf { it.totalItems }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Ultimul raport trimis: ${lastSentText(lastSentAtMillis, System.currentTimeMillis())}", style = MaterialTheme.typography.titleMedium)
            if (total == 0) {
                Text("Încă nu sunt postări în raport.", style = MaterialTheme.typography.bodyMedium)
                return@Column
            }
            Text("$total postări în ultimele 7 zile. Părintele vede doar asta:", style = MaterialTheme.typography.bodyMedium)
            RiskCategory.entries
                .map { it to stats.sumOf { s -> s.riskCounts[it] ?: 0 } }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
                .forEach { (category, count) ->
                    Text("• ${category.childLabel}: ${(count * 100.0 / total).roundToInt()}%", style = MaterialTheme.typography.bodyMedium)
                }
        }
    }
}
