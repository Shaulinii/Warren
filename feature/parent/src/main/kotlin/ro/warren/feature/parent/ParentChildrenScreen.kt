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
        Text(
            if (greeting.isBlank()) "Copiii tăi" else "Bună, $greeting! Copiii tăi",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            "Apasă pe un copil pentru raportul complet.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        children.forEach { child ->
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
                    Text(
                        "timp estimat\nîn feed",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                WeeklyTimeChart(
                    days = usage.last7Days,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp),
                )

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        "Vezi raportul complet →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Kit(mood = KitMood.Curious, size = 72.dp)
                    Text(
                        "Telefonul copilului nu a trimis încă activitate. După câteva clipuri vizionate sau cu datele demo, raportul apare aici.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }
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

@Composable
private fun ChildCardHeader(child: ParentChildProfile, report: ParentReport?) {
    val (statusLabel, isAlert) = when {
        report?.severeSignals?.isNotEmpty() == true -> "Semnal grav" to true
        report?.driftAlert != null -> "Derivă detectată" to true
        report != null && report.summaries.isNotEmpty() -> "Ca de obicei" to false
        else -> "Aștept date" to false
    }
    val badgeBg = when {
        isAlert -> MaterialTheme.colorScheme.errorContainer
        report != null && report.summaries.isNotEmpty() -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val badgeText = when {
        isAlert -> MaterialTheme.colorScheme.onErrorContainer
        report != null && report.summaries.isNotEmpty() -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = child.name.firstOrNull()?.uppercaseChar()?.toString() ?: "C",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(child.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(child.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Surface(color = badgeBg, shape = RoundedCornerShape(999.dp)) {
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelMedium,
                color = badgeText,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}
