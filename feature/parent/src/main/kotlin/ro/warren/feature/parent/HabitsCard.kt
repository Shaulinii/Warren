package ro.warren.feature.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ro.warren.model.LateNight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ro.warren.ui.label
import kotlin.math.roundToInt

/** Unde se uită copilul, cât de târziu și cât de variat e feed-ul. Doar cifre, fără postări. */
@Composable
internal fun HabitsCard(
    habits: ViewingHabits,
    showPlatforms: Boolean = true,
    /** Ora recomandată pentru vârsta copilului, pentru fereastra „Schimbă ora”. */
    recommendedLateNightHour: Int = LateNight.OLDER_HOUR,
    /** Null: ora nu se poate schimba de aici. */
    onChangeLateNight: ((LateNight?) -> Unit)? = null,
) {
    var editing by remember { mutableStateOf(false) }
    SectionCard("Obiceiuri, în ultimele 3 zile") {
        if (showPlatforms && habits.platforms.isNotEmpty()) {
            Text("Unde se uită", style = MaterialTheme.typography.labelLarge)
            val max = habits.platforms.first().second
            habits.platforms.forEach { (platform, share) -> ShareBar(platform.label, share, max) }
            HorizontalDivider()
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                habits.lateNight.fromHour?.let { "Noaptea târziu, după ${hourText(it)}" } ?: "Noaptea târziu: fără limită",
                Modifier.weight(1f),
                style = MaterialTheme.typography.labelLarge,
            )
            if (onChangeLateNight != null) TextButton(onClick = { editing = true }) { Text("Schimbă ora") }
        }
        if (habits.lateNight.enabled) {
            Comparison(
                now = percent(habits.lateNightNow) + " din postări",
                usual = habits.lateNightUsual?.let { percent(it) },
                warning = if (habits.isUpLater) "Stă tot mai târziu pe telefon." else null,
            )
        } else {
            Text(
                "Ai ales să nu urmărești ora la care se uită.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (editing && onChangeLateNight != null) {
            LateNightDialog(
                current = habits.lateNight,
                recommendedHour = recommendedLateNightHour,
                onSave = { onChangeLateNight(it); editing = false },
                onDismiss = { editing = false },
            )
        }

        habits.diversityNow?.let { now ->
            HorizontalDivider()
            Text("Cât de variat e feed-ul", style = MaterialTheme.typography.labelLarge)
            Comparison(
                now = "${score(now)} din 100",
                usual = habits.diversityUsual?.let { "${score(it)} din 100" },
                warning = if (habits.isNarrowing) "Feed-ul se îngustează: algoritmul îi arată tot mai puține subiecte." else null,
            )
        }
    }
}

@Composable
private fun Comparison(now: String, usual: String?, warning: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Acum: $now", style = MaterialTheme.typography.bodyLarge)
        if (usual != null) {
            Text(
                "De obicei: $usual",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (warning != null) {
            Text(warning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }
    }
}

/** Un rând cu eticheta, o bară proporțională cu [share] / [max] și procentul. */
@Composable
internal fun ShareBar(label: String, share: Double, max: Double, color: Color = MaterialTheme.colorScheme.primary) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, Modifier.width(130.dp), style = MaterialTheme.typography.bodyMedium)
        Box(Modifier.weight(1f)) {
            Box(
                Modifier.fillMaxWidth((share / max.coerceAtLeast(1e-9)).toFloat().coerceIn(0f, 1f)).height(10.dp)
                    .background(color.copy(alpha = 0.7f), RoundedCornerShape(5.dp)),
            )
        }
        Text(percent(share), style = MaterialTheme.typography.labelMedium)
    }
}

private fun score(diversity: Double): Int = (diversity * 100).roundToInt()
