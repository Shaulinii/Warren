package ro.warren.feature.parent

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ro.warren.model.WarrenAlert
import ro.warren.ui.WarrenColors

/**
 * Un singur „card-erou” sus pe ecranul părintelui, care arată în 3 secunde starea feed-ului:
 * verde pal când totul e liniștit, chihlimbar cald (fără roșu de panică) când apare o derivă.
 */
@Composable
internal fun FeedStatusHeroCard(alert: WarrenAlert.Drift?) {
    val dark = isSystemInDarkTheme()
    val isDrift = alert != null
    val container = when {
        isDrift && dark -> WarrenColors.AmberDarkSurface
        isDrift -> WarrenColors.AmberPale
        dark -> WarrenColors.GreenDarkSurface
        else -> WarrenColors.GreenPale
    }
    val content = when {
        isDrift && dark -> WarrenColors.AmberPale
        isDrift -> WarrenColors.AmberInk
        dark -> WarrenColors.GreenPale
        else -> WarrenColors.Ink
    }
    val accent = when {
        isDrift && dark -> WarrenColors.AmberLight
        isDrift -> WarrenColors.Amber
        dark -> WarrenColors.GreenLight
        else -> WarrenColors.Green
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(if (isDrift) "🍂" else "🌿", fontSize = 28.sp)
                Text(
                    text = if (isDrift) "Ceva s-a schimbat în ultimele zile" else "Totul arată ca de obicei",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = accent,
                )
            }
            if (alert != null) {
                Text(
                    text = "În ultimele ${alert.sustainedDays} zile, ${percent(alert.currentShare)} din feed a fost " +
                        "despre ${alert.category.label}. De obicei era ${percent(alert.baselineShare)}.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "Nu înseamnă că s-a întâmplat ceva rău. Algoritmul împinge tot mai mult acest tip " +
                        "de conținut și e un moment bun pentru o discuție calmă.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Text(
                    text = "Feed-ul nu arată schimbări îngrijorătoare. Te anunțăm doar dacă apare o schimbare " +
                        "susținută, câteva zile la rând.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}
