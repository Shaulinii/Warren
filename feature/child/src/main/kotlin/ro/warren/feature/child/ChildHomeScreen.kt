package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
 * Sub mesajul de stare, feed-ul de azi (cât permite părintele) și, doar în demo, ultimele postări citite.
 */
@Composable
fun ChildHomeScreen(
    collectorEnabled: Boolean,
    onEnableCollector: () -> Unit,
    /** Doar pentru prezentare: deschide ecranul de criză fără să cauți conținut real. `null` îl ascunde. */
    onSimulateSevereSignal: (() -> Unit)? = null,
    /** Deschide setările, după PIN-ul părintelui. */
    onParentSettings: (() -> Unit)? = null,
    today: DailySummary? = null,
    visibility: ChildVisibility = ChildVisibility.MINIMAL,
    /** Doar pentru prezentare: ultimele postări citite. `null` ascunde lista. */
    recentPosts: List<ClassifiedItem>? = null,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (!collectorEnabled) CollectorOffCard(onEnableCollector)
        Text(
            if (collectorEnabled) "Warren rulează pe acest telefon" else "Warren e instalat, dar nu citește nimic",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            "Warren citește doar textul postărilor din TikTok, YouTube Shorts și Instagram Reels. Nu face capturi de ecran, " +
                "nu citește mesaje, iar datele nu pleacă de pe telefonul tău.",
            style = MaterialTheme.typography.bodyLarge,
        )
        if (collectorEnabled) Text("Colectarea este pornită.", color = MaterialTheme.colorScheme.primary)
        if (collectorEnabled) TodayCard(today, visibility)
        recentPosts?.let { RecentPostsCard(it) }
        if (onSimulateSevereSignal != null) {
            OutlinedButton(onClick = onSimulateSevereSignal) { Text("Demo: simulează un semnal grav") }
        }
        if (onParentSettings != null) {
            TextButton(onClick = onParentSettings) { Text("Setări pentru părinte (cer PIN)") }
        }
    }
}
