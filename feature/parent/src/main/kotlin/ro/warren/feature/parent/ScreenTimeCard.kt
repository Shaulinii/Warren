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

/** Timpul petrecut în feed, pe zile și pe aplicații. Mutat din ChildReportScreen, ca fișierele să rămână mici. */
@Composable
internal fun ScreenTimeCard(usage: ScreenTimeSummary) {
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
