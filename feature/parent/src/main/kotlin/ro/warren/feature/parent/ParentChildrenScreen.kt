package ro.warren.feature.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood

/**
 * Ecranul Acasă al părintelui: lista copiilor conectați, orele petrecute
 * și un mini-grafic săptămânal pentru fiecare.
 */
@Composable
internal fun ParentChildrenScreen(
    children: List<ParentChildProfile>,
    loading: Boolean,
    greeting: String,
    onSelectChild: (String) -> Unit,
    onLoadDemo: (String) -> Unit,
    onClearDemo: (() -> Unit)?,
    onAddChild: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Un singur Kit, în antet, nu pe cardul vreunui copil: toți copiii arată la fel.
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (greeting.isBlank()) "Copiii tăi" else "Bună, $greeting! Copiii tăi",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    "Apasă pe un copil pentru raportul complet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Kit(mood = KitMood.Calm, size = 84.dp)
        }

        // Cel care are nevoie mai mult de părinte e primul. La egalitate rămâne ordinea obișnuită.
        children.sortedBy { it.topAttention()?.ordinal ?: Int.MAX_VALUE }.forEach { child ->
            ChildSummaryCard(
                child = child,
                loading = loading,
                onClick = { onSelectChild(child.id) },
                onLoadDemo = { onLoadDemo(child.id) },
            )
        }

        OutlinedButton(onClick = onAddChild, modifier = Modifier.fillMaxWidth()) {
            Text("＋ Adaugă un copil")
        }

        if (onClearDemo != null) {
            TextButton(onClick = onClearDemo, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Șterge datele demo")
            }
        }

        Text(
            "Warren nu îți arată postările și nu trimite nimic din conținutul lor. Primești doar statistici agregate și alerte criptate.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ChildSummaryCard(
    child: ParentChildProfile,
    loading: Boolean,
    onClick: () -> Unit,
    onLoadDemo: () -> Unit,
) {
    val report = child.report
    val hasData = report != null && report.summaries.isNotEmpty()
    val driftDays = report?.driftAlert?.sustainedDays ?: 0
    val usage = if (hasData) ScreenTime.from(report!!.summaries, driftDays = driftDays) else null

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ChildCardHeader(child, report)

            if (usage != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text("Azi", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatDuration(usage.todayMinutes), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Săptămâna asta", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(formatDuration(usage.weekTotalMinutes), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    }
                }

                WeeklyTimeChart(
                    days = usage.last7Days,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp),
                )

                // Sub grafic: de unde vin cifrele, în stânga, și drumul spre raport, în dreapta.
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Timp estimat în feed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "Vezi raportul complet →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                Text(
                    "Telefonul copilului nu a trimis încă activitate. După câteva clipuri vizionate sau cu datele demo, raportul apare aici.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!child.isDemo) {
                    Button(onClick = onLoadDemo, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("Încarcă demo: 14 zile")
                        }
                    }
                }
            }
        }
    }
}
