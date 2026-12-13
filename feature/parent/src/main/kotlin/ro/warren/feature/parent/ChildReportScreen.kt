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
import ro.warren.model.LateNight
import ro.warren.model.RiskCategory
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood
import ro.warren.ui.label

/**
 * Raportul personal al unui copil: timpul petrecut, aplicațiile urmărite,
 * cardul cu tot ce cere atenția, graficul, obiceiurile și subiectele.
 */
@Composable
internal fun ChildReportScreen(
    child: ParentChildProfile,
    loading: Boolean,
    onBack: () -> Unit,
    onOpenAdvice: (RiskCategory) -> Unit,
    onLoadDemo: () -> Unit,
    onClearDemo: (() -> Unit)?,
    /** Părintele a mutat ora târzie a copilului; null = înapoi la recomandarea pentru vârstă. */
    onLateNightChange: (LateNight?) -> Unit = {},
    /** Părintele a marcat rezolvat un rând din cardul de atenție. */
    onResolve: (AttentionItem) -> Unit = {},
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

        // Tot ce cere atenția stă într-un singur card, sus; dacă nu e nimic, cardul liniștit.
        val attention = child.attention()
        if (attention.isNotEmpty()) {
            AttentionCard(attention, onOpenAdvice, onResolve)
        } else if (report != null && report.summaries.isNotEmpty()) {
            CalmCard(report.goodMoodLine())
        }

        if (report == null || report.summaries.isEmpty()) {
            EmptyChildReport(child.isDemo, loading, onLoadDemo)
        } else {
            ChildReportBody(
                report = report,
                child = child,
                onLateNightChange = onLateNightChange,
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
    child: ParentChildProfile,
    onLateNightChange: (LateNight?) -> Unit,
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

    ScreenTimeCard(usage)

    SectionCard("Cât din feed e despre ${category.label}") {
        DriftChart(
            summaries = report.summaries,
            category = category,
            baselineShare = report.baseline?.riskShare?.get(category),
            driftDays = alert?.sustainedDays ?: 0,
        )
        Text(
            "Linia punctată e tiparul obișnuit" + (if (alert != null) ". Zona colorată sunt zilele de derivă." else "."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    HabitsCard(
        ViewingHabits.from(report.summaries, child.lateNight),
        showPlatforms = false,
        recommendedLateNightHour = child.recommendedLateNightHour,
        onChangeLateNight = onLateNightChange,
    )
    TopicsCard(report.summaries)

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
