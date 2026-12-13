package ro.warren.feature.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.warren.model.RiskCategory
import ro.warren.ui.KidColors
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Un singur card, sus în raport, cu tot ce cere atenția părintelui: ajutor, semnal grav,
 * „vreau să vorbim”, derivă, o zi proastă. Rânduri la fel, cel mai urgent primul, și un singur buton.
 */
@Composable
internal fun AttentionCard(items: List<AttentionItem>, onOpenAdvice: (RiskCategory) -> Unit, onResolve: (AttentionItem) -> Unit = {}) {
    val urgent = items.first().level <= AttentionLevel.SEVERE
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Kit(mood = KitMood.Concerned, size = 64.dp)
                Column(Modifier.weight(1f)) {
                    Text(
                        if (urgent) "Are nevoie de tine acum" else "De văzut azi",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        if (items.size == 1) "Un lucru, mai jos." else "${items.size} lucruri, cel mai important primul.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items.forEachIndexed { index, item ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                AttentionRow(item, onResolve = { onResolve(item) })
            }
            items.firstNotNullOfOrNull { it.category }?.let { category ->
                FilledTonalButton(onClick = { onOpenAdvice(category) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Cum să începi discuția →")
                }
            }
        }
    }
}

@Composable
private fun AttentionRow(item: AttentionItem, onResolve: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.padding(top = 6.dp).size(12.dp).background(item.level.color(), CircleShape))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                item.atMillis?.let {
                    Text(timeText(it), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(item.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            // Ce s-a întâmplat o dată se poate închide, ca să nu rămână în card pentru totdeauna.
            if (item.canResolve) {
                OutlinedButton(
                    onClick = onResolve,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                    modifier = Modifier.padding(top = 6.dp).height(34.dp),
                ) {
                    Text(item.level.resolveLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/** Ce scrie pe butonul care închide un rând: ce a făcut părintele, la trecut. */
private val AttentionLevel.resolveLabel: String
    get() = when (this) {
        AttentionLevel.TALK, AttentionLevel.MOOD -> "Am vorbit"
        else -> "Am rezolvat"
    }

/** Culoarea bulinei: roșu pentru ce e urgent, portocaliu pentru derivă, albastru pentru ce e liniștit. */
@Composable
internal fun AttentionLevel.color(): Color = when (this) {
    AttentionLevel.HELP, AttentionLevel.SEVERE -> MaterialTheme.colorScheme.error
    AttentionLevel.DRIFT -> KidColors.ApricotDeep
    AttentionLevel.TALK, AttentionLevel.MOOD -> KidColors.SkyDeep
}

private fun timeText(millis: Long): String =
    SimpleDateFormat("d MMM, HH:mm", Locale.forLanguageTag("ro")).format(Date(millis))
