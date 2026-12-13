package ro.warren.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import ro.warren.ai.AiState
import ro.warren.model.LateNight
import ro.warren.collector.CollectorStatus
import ro.warren.feature.child.ChildDemoActions
import ro.warren.feature.child.ChildHomeScreen
import ro.warren.model.DailySummary
import ro.warren.model.RiskCategory
import ro.warren.model.WarrenAlert

/** Ecranul copilului de la 11 ani în sus, legat de setări, de releu și de raportul local. */
@Composable
internal fun ChildHome(
    container: AppContainer,
    requests: ChildRequests,
    stats: List<DailySummary>,
    onParentSettings: () -> Unit,
    onOpenParentView: () -> Unit,
    onOpenStats: () -> Unit,
) {
    val context = LocalContext.current
    val aiState by container.ai.state.collectAsState()
    ChildHomeScreen(
        collectorEnabled = rememberCollectorEnabled(),
        onEnableCollector = { CollectorStatus.openSettings(context) },
        onParentSettings = onParentSettings,
        paired = container.settings.isPaired,
        onRequest = { requests.send(it) },
        requestState = requests.state,
        mood = requests.mood,
        moodShared = requests.moodShared,
        onPickMood = requests::pickMood,
        onShareMood = requests::shareMood,
        lastSentAtMillis = container.settings.lastSentAtMillis,
        onOpenParentView = onOpenParentView,
        onOpenStats = onOpenStats,
        lateNight = LateNight.forAge(container.settings.childAge),
        stats = stats,
        visibility = container.settings.visibility,
        aiEnabled = aiState == AiState.Ready,
        demo = rememberDemoActions(container),
    )
}

/** Butoanele pentru prezentare, doar în build-ul de debug. În release întoarce null și nu apare nimic. */
@Composable
internal fun rememberDemoActions(container: AppContainer): ChildDemoActions? {
    if (!BuildConfig.DEBUG) return null
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<String?>(null) }
    val relayDown = "Releul nu răspunde. Încearcă din nou."
    return ChildDemoActions(
        sendReport = {
            status = "Se trimite…"
            scope.launch {
                status = runCatching { container.sendReportToParent() }.fold(
                    onSuccess = { sent ->
                        if (sent == null) "Încă nu sunt postări de trimis."
                        else "Trimis criptat: ${sent.items} postări din ${sent.days} zile, ca procente pe categorii."
                    },
                    onFailure = { relayDown },
                )
            }
        },
        loadHistory = {
            status = "Se adaugă istoricul demo…"
            scope.launch {
                status = runCatching { container.loadDemoHistoryAndSend() }.fold(
                    onSuccess = { sent ->
                        if (sent == null) "Telefonul nu e asociat cu un părinte."
                        else "Istoric demo trimis criptat: ${sent.items} postări din ${sent.days} zile."
                    },
                    onFailure = { relayDown },
                )
            }
        },
        streamExtremism = {
            status = "Pornește demo-ul…"
            scope.launch {
                status = runCatching {
                    container.streamExtremismDemo(onProgress = { added, total -> status = "Demo extremism: $added / $total postări" })
                }.fold(
                    onSuccess = { sent ->
                        if (sent == null) "Telefonul nu e asociat cu un părinte."
                        else "Demo extremism gata: ${sent.items} postări din ${sent.days} zile, trimise criptat."
                    },
                    onFailure = { "Demo-ul s-a oprit: ${it.message}" },
                )
            }
        },
        removeHistory = {
            status = "Se șterge istoricul demo…"
            scope.launch {
                status = runCatching { container.removeDemoHistoryAndSend() }.fold(
                    onSuccess = { (removed, sent) ->
                        "Am șters $removed postări demo. " +
                            (sent?.let { "Părintele vede acum doar datele reale: ${it.items} postări din ${it.days} zile." }
                                ?: "Nu mai sunt postări reale de trimis.")
                    },
                    onFailure = { relayDown },
                )
            }
        },
        simulateSevere = {
            container.severeSignals.handle(WarrenAlert.SevereSignal(RiskCategory.SELF_HARM, System.currentTimeMillis()), force = true)
        },
        status = status,
    )
}
