package ro.warren.feature.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.warren.model.RiskCategory
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood
import ro.warren.ui.label

/**
 * Raportul personal al unui copil: timpul petrecut, aplicațiile urmărite,
 * alarma de derivă, graficul, obiceiurile, subiectele și dovada criptării.
 */
@Composable
internal fun ChildReportScreen(
    child: ParentChildProfile,
    loading: Boolean,
    onBack: () -> Unit,
    onOpenAdvice: (RiskCategory) -> Unit,
    onLoadDemo: () -> Unit,
    onClearDemo: (() -> Unit)?,
) {
    val report = child.report
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 4.dp)) {
                Text("← Înapoi")
            }
            Column(Modifier.weight(1f)) {
                Text(child.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text(child.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        report?.requests?.lastOrNull()?.let { ChildRequestCard(it, child.name) }

        if (report == null || report.summaries.isEmpty()) {
            EmptyChildReport(child.isDemo, loading, onLoadDemo)
        } else {
            ChildReportBody(
                report = report,
                onOpenAdvice = onOpenAdvice,
                onClearDemo = if (!child.isDemo) onClearDemo else null,
                clearModifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun ChildReportBody(
    report: ParentReport,
    onOpenAdvice: (RiskCategory) -> Unit,
    onClearDemo: (() -> Unit)?,
    clearModifier: Modifier,
) {
    val alert = report.driftAlert
    val category = report.focusCategory
    val usage = ScreenTime.from(report.summaries, driftDays = alert?.sustainedDays ?: 0)

    Text(
        "Ultimele ${report.summaries.size} zile · ${report.totalItems} postări analizate pe telefonul copilului",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    report.severeSignals.lastOrNull()?.let { signal ->
        SevereSignalCard(signal)
        FilledTonalButton(onClick = { onOpenAdvice(signal.category) }, modifier = Modifier.fillMaxWidth()) {
            Text("Vezi sfaturi pentru acest semnal →")
        }
    }

    if (alert != null) {
        DriftAlertCard(alert, onOpenAdvice = { onOpenAdvice(alert.category) })
    } else {
        CalmCard()
    }

    ScreenTimeCard(usage)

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

    HabitsCard(ViewingHabits.from(report.summaries), showPlatforms = false)
    TopicsCard(report.summaries)
    report.serverView?.let { ServerViewCard(it) }

    if (onClearDemo != null) {
        TextButton(onClick = onClearDemo, modifier = clearModifier) {
            Text("Șterge datele demo")
        }
    }

    Text(
        "Warren nu îți arată postările și nu trimite nimic din conținutul lor. Primești doar categorii și procente, criptate.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ScreenTimeCard(usage: ScreenTimeSummary) {
    SectionCard("Timp petrecut și aplicații") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TimeMetric("Azi", formatDuration(usage.todayMinutes))
            TimeMetric("7 zile", formatDuration(usage.weekTotalMinutes))
            TimeMetric("Media/zi", formatDuration(usage.dailyAverageMinutes))
        }
        WeeklyTimeChart(
            days = usage.last7Days,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
        )
        if (usage.byPlatform.isNotEmpty()) {
            HorizontalDivider()
            Text("Aplicații urmărite (7 zile)", style = MaterialTheme.typography.labelLarge)
            val maxMinutes = usage.byPlatform.first().minutes.coerceAtLeast(1)
            usage.byPlatform.forEach { app -> AppUsageRow(app, maxMinutes) }
        }
        Text(
            "Estimat din activitatea în aplicațiile monitorizate.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TimeMetric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AppUsageRow(app: AppUsage, maxMinutes: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(app.platform.label, Modifier.width(120.dp), style = MaterialTheme.typography.bodyMedium)
        Box(Modifier.weight(1f)) {
            Box(
                Modifier
                    .fillMaxWidth((app.minutes.toFloat() / maxMinutes).coerceIn(0.05f, 1f))
                    .height(10.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), RoundedCornerShape(5.dp)),
            )
        }
        Text("${formatDuration(app.minutes)} · ${percent(app.share)}", style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun EmptyChildReport(isDemo: Boolean, loading: Boolean, onLoadDemo: () -> Unit) {
    SectionCard("Încă nu avem date") {
        Kit(mood = KitMood.Curious, size = 96.dp)
        Text("Primul raport vine după ce telefonul copilului e asociat și strânge activitate în feed.")
        if (!isDemo) {
            Button(onClick = onLoadDemo, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text("Încarcă demo: 14 zile de istoric")
                }
            }
        }
    }
}
