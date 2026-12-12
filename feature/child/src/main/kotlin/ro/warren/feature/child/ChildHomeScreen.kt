package ro.warren.feature.child

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood
import ro.warren.ui.kit.LocalKitGaze
import ro.warren.ui.kit.kitGazeSource
import ro.warren.ui.kit.rememberKitGaze
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.warren.model.ChildVisibility
import ro.warren.model.ClassifiedItem
import ro.warren.model.DailySummary

/**
 * Ecranul copilului. Aplicația e mereu vizibilă: copilul știe că Warren rulează.
 *
 * Copilul își vede propriul feed cât a ales părintele ([ChildVisibility]), prin [ChildStatsCard].
 */
@Composable
fun ChildHomeScreen(
    collectorEnabled: Boolean,
    onEnableCollector: () -> Unit,
    /** Doar pentru prezentare: deschide ecranul de criză fără să cauți conținut real. `null` îl ascunde. */
    onSimulateSevereSignal: (() -> Unit)? = null,
    /** Deschide setările, după PIN-ul părintelui. */
    onParentSettings: (() -> Unit)? = null,
    /** Trimite acum raportul (categorii și cifre, criptat) spre părinte. `null` ascunde butonul. */
    onSendReport: (() -> Unit)? = null,
    /** Ce s-a întâmplat la ultima trimitere, afișat sub buton. */
    reportStatus: String? = null,
    /** Doar pentru prezentare: adaugă 14 zile de istoric simulat și trimite raportul. `null` îl ascunde. */
    onLoadDemoHistory: (() -> Unit)? = null,
    /** Doar pentru prezentare: adaugă live, peste datele reale, ~1000 de postări cu derivă spre extremism. */
    onStreamExtremismDemo: (() -> Unit)? = null,
    /** Doar pentru prezentare: scoate istoricul simulat; părintele vede din nou doar datele reale. */
    onRemoveDemoHistory: (() -> Unit)? = null,
    /** Rezumatele zilnice de pe acest telefon, pentru raportul propriu al copilului. */
    stats: List<DailySummary> = emptyList(),
    /** Cât vede copilul din propriul raport. Alege părintele. */
    visibility: ChildVisibility = ChildVisibility.MINIMAL,
    /** Doar pentru prezentare: ultimele postări citite. `null` ascunde lista. */
    recentPosts: List<ClassifiedItem>? = null,
    /** Părintele a pornit analiza AI. Copilul află asta: Warren nu ascunde ce face. */
    aiEnabled: Boolean = false,
) {
    val gaze = rememberKitGaze()
    CompositionLocalProvider(LocalKitGaze provides gaze) {
        Column(
            modifier = Modifier.fillMaxSize().kitGazeSource(gaze).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!collectorEnabled) CollectorOffCard(onEnableCollector)
            KitHero(collectorEnabled)
            Text(
                "Warren citește doar textul postărilor din TikTok, YouTube și Instagram. Nu face capturi de ecran " +
                    "și nu citește mesaje. Postările nu pleacă de pe telefonul tău: părintele primește doar categorii și procente, criptate.",
                style = MaterialTheme.typography.bodyLarge,
            )
            if (collectorEnabled) Text("Colectarea este pornită.", color = MaterialTheme.colorScheme.primary)
            if (collectorEnabled && aiEnabled) {
                Text(
                    "Analiza AI e pornită. Modelul rulează doar pe acest telefon.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ChildStatsCard(stats, visibility)
            recentPosts?.let { RecentPostsCard(it) }
            if (onSendReport != null) {
                OutlinedButton(onClick = onSendReport) { Text("Trimite raportul acum") }
                if (reportStatus != null) {
                    Text(reportStatus, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (onLoadDemoHistory != null) {
                OutlinedButton(onClick = onLoadDemoHistory) { Text("Demo: adaugă 14 zile de istoric") }
            }
            if (onStreamExtremismDemo != null) {
                OutlinedButton(onClick = onStreamExtremismDemo) { Text("Demo: derivă spre extremism, live") }
            }
            if (onRemoveDemoHistory != null) {
                OutlinedButton(onClick = onRemoveDemoHistory) { Text("Demo: șterge istoricul demo") }
            }
            if (onSimulateSevereSignal != null) {
                OutlinedButton(onClick = onSimulateSevereSignal) { Text("Demo: simulează un semnal grav") }
            }
            if (onParentSettings != null) {
                TextButton(onClick = onParentSettings) { Text("Setări pentru părinte (cer PIN)") }
            }
        }
    }
}

/** Kit și starea lui Warren: treaz când citește, somnoros când e oprit. */
@Composable
private fun KitHero(collectorEnabled: Boolean) {
    Row(
        Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.large)
            .padding(start = 8.dp, end = 18.dp, top = 12.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Kit(mood = if (collectorEnabled) KitMood.Calm else KitMood.Sleepy, size = 120.dp)
        Column(Modifier.weight(1f).padding(bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                if (collectorEnabled) "Salut! Eu sunt Kit." else "Kit doarme acum.",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                if (collectorEnabled) "Warren rulează pe acest telefon. Stau aici ca să știi mereu asta."
                else "Warren e instalat, dar nu citește nimic.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
