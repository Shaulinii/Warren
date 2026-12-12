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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.model.ChildVisibility
import ro.warren.model.DailySummary

/**
 * Ecranul copilului de la 11 ani în sus. Aplicația e mereu vizibilă: copilul știe că Warren rulează,
 * ce face acum și ce vede părintele. Are mereu la îndemână ajutorul și numerele de urgență.
 *
 * Copilul își vede propriul feed cât a ales părintele ([ChildVisibility]), prin [ChildStatsCard].
 */
@Composable
fun ChildHomeScreen(
    collectorEnabled: Boolean,
    onEnableCollector: () -> Unit,
    /** Deschide setările, după PIN-ul părintelui. */
    onParentSettings: (() -> Unit)? = null,
    /** Telefonul e asociat cu un părinte: butoanele spre el au unde trimite. */
    paired: Boolean = true,
    /** Copilul a apăsat „Am nevoie de ajutor” sau „Vreau să vorbim”. */
    onRequest: (ChildRequestKind) -> Unit = {},
    requestState: ChildRequestState? = null,
    mood: ChildMood? = null,
    moodShared: Boolean = false,
    onPickMood: (ChildMood) -> Unit = {},
    onShareMood: () -> Unit = {},
    lastSentAtMillis: Long = 0L,
    onOpenParentView: () -> Unit = {},
    /** Rezumatele zilnice de pe acest telefon, pentru raportul propriu al copilului. */
    stats: List<DailySummary> = emptyList(),
    /** Cât vede copilul din propriul raport. Alege părintele. */
    visibility: ChildVisibility = ChildVisibility.MINIMAL,
    /** Părintele a pornit analiza AI. Copilul află asta: Warren nu ascunde ce face. */
    aiEnabled: Boolean = false,
    /** Butoanele pentru prezentare, doar în debug. */
    demo: ChildDemoActions? = null,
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
            if (collectorEnabled && aiEnabled) {
                Text(
                    "Analiza AI e pornită. Modelul rulează doar pe acest telefon.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ProtectionStatusCard(paired, collectorEnabled, lastSentAtMillis, onOpenParentView)
            SupportCard(onRequest, requestState, paired)
            MoodCheckIn(mood, moodShared, onPickMood, onShareMood, young = false)
            ChildStatsCard(stats, visibility)
            DemoButtons(demo)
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
