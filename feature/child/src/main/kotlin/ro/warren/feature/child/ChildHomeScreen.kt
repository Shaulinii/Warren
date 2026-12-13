package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.model.ChildVisibility
import ro.warren.model.DailySummary
import ro.warren.model.LateNight
import ro.warren.ui.kit.LocalKitGaze
import ro.warren.ui.kit.kitGazeSource
import ro.warren.ui.kit.rememberKitGaze

/**
 * Ecranul copilului de la 11 ani în sus, fix, fără derulare. Aplicația e mereu vizibilă: copilul știe
 * că Warren rulează și ce face acum; butonul „i” deschide tot ce se trimite și ce nu ([onOpenParentView]).
 * Are mereu la îndemână ajutorul și numerele de urgență.
 *
 * Copilul își vede propriul feed cât a ales părintele ([ChildVisibility]): aici doar sugestia,
 * iar platformele și temele în [ChildStatsScreen], prin [onOpenStats].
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
    /** Butonul „i”: ce vede părintele și ce nu pleacă niciodată de pe telefon. */
    onOpenParentView: () -> Unit = {},
    /** „Săptămâna ta” pe tot ecranul. */
    onOpenStats: () -> Unit = {},
    /** Rezumatele zilnice de pe acest telefon, pentru raportul propriu al copilului. */
    stats: List<DailySummary> = emptyList(),
    /** Cât vede copilul din propriul raport. Alege părintele. */
    visibility: ChildVisibility = ChildVisibility.MINIMAL,
    /** Părintele a pornit analiza AI. Copilul află asta: Warren nu ascunde ce face. */
    aiEnabled: Boolean = false,
    /** Ora târzie după vârsta copilului, pentru sugestia despre somn. */
    lateNight: LateNight = LateNight.forAge(null),
    /** Butoanele pentru prezentare, doar în debug, într-un meniu separat. */
    demo: ChildDemoActions? = null,
) {
    val gaze = rememberKitGaze()
    var demoOpen by rememberSaveable { mutableStateOf(false) }
    CompositionLocalProvider(LocalKitGaze provides gaze) {
        Column(
            modifier = Modifier.fillMaxSize().kitGazeSource(gaze).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProtectionStatusCard(paired, collectorEnabled, lastSentAtMillis, onOpenParentView, aiEnabled)
            SupportCard(onRequest, requestState, paired)
            if (collectorEnabled) {
                MoodCheckIn(mood, moodShared, onPickMood, onShareMood)
                ChildStatsCard(stats, visibility, onOpenDetails = onOpenStats, lateNight = lateNight)
            } else {
                // Fără colectare, fețele și statisticile n-au sens: îi arătăm cum îl pornește.
                CollectorOffCard(onEnableCollector)
            }
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (demo != null) OutlinedButton(onClick = { demoOpen = true }) { Text("Demo") }
                Spacer(Modifier.weight(1f))
                if (onParentSettings != null) TextButton(onClick = onParentSettings) { Text("Setări pentru părinte") }
            }
        }
    }
    if (demoOpen && demo != null) DemoMenu(demo, onClose = { demoOpen = false })
}
