package ro.warren.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ro.warren.collector.CollectorStatus
import ro.warren.feature.child.ChildRequestState
import ro.warren.feature.child.ChildStatsScreen
import ro.warren.feature.child.KitCalmScreen
import ro.warren.feature.child.KitStoryScreen
import ro.warren.feature.child.ParentSettingsScreen
import ro.warren.feature.child.ParentViewScreen
import ro.warren.feature.child.RequestStatus
import ro.warren.feature.child.YoungHomeScreen
import ro.warren.ai.AiState
import ro.warren.model.AgeTier
import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.model.DailySummary
import ro.warren.ui.KidBackdrop
import ro.warren.ui.KidTheme
import ro.warren.ui.PlayfulScreens
import java.time.LocalDate

/**
 * Aplicația copilului. Designul vine din vârsta primită prin QR ([AgeTier]):
 * sub 11 ani „Lumea lui Kit” (în `KidTheme`), de la 11 ani designul calm.
 * Setările rămân aceleași pentru amândouă, după PIN-ul părintelui.
 */
@Composable
internal fun ChildFlow(container: AppContainer, onReset: () -> Unit) {
    var screen by rememberSaveable { mutableStateOf(ChildScreen.HOME) }
    val tier = container.settings.ageTier
    val requests = rememberChildRequests(container)
    val stats = rememberChildStats(container)
    BackHandler(enabled = screen != ChildScreen.HOME) { screen = ChildScreen.HOME }
    val home = { screen = ChildScreen.HOME }

    // Trecerea jucăușă între ecrane: PIN-ul și setările sunt „mai adânc” decât acasă.
    PlayfulScreens(screen, depth = { if (it == ChildScreen.HOME) 0 else if (it == ChildScreen.SETTINGS) 2 else 1 }) { current ->
        when (current) {
            ChildScreen.HOME -> when (tier) {
                AgeTier.YOUNG -> KidWorld {
                    val context = LocalContext.current
                    YoungHomeScreen(
                        collectorEnabled = rememberCollectorEnabled(),
                        onEnableCollector = { CollectorStatus.openSettings(context) },
                        paired = container.settings.isPaired,
                        onRequest = { kind ->
                            requests.send(kind)
                            if (kind == ChildRequestKind.HELP) screen = ChildScreen.HELP
                        },
                        requestState = requests.state,
                        mood = requests.mood,
                        moodShared = requests.moodShared,
                        onPickMood = requests::pickMood,
                        onShareMood = requests::shareMood,
                        onOpenStory = { screen = ChildScreen.STORY },
                        onParentSettings = { screen = ChildScreen.UNLOCK },
                        demo = rememberDemoActions(container),
                    )
                }
                AgeTier.TEEN -> ChildHome(
                    container,
                    requests = requests,
                    stats = stats,
                    onParentSettings = { screen = ChildScreen.UNLOCK },
                    onOpenParentView = { screen = ChildScreen.PARENT_VIEW },
                    onOpenStats = { screen = ChildScreen.STATS },
                )
            }
            ChildScreen.STORY -> KidWorld { KitStoryScreen(onDone = home) }
            ChildScreen.HELP -> KidWorld { KitCalmScreen(onClose = home, requestState = requests.state) }
            ChildScreen.PARENT_VIEW -> {
                val aiState by container.ai.state.collectAsState()
                ParentViewScreen(stats, container.settings.lastSentAtMillis, onBack = home, aiEnabled = aiState == AiState.Ready)
            }
            ChildScreen.STATS -> ChildStatsScreen(
                stats, container.settings.visibility, onBack = home,
                lateNight = ro.warren.model.LateNight.forAge(container.settings.childAge),
            )
            ChildScreen.UNLOCK -> UnlockScreen(
                title = "PIN-ul părintelui",
                subtitle = "Setările Warren de pe acest telefon se schimbă doar cu PIN-ul părintelui.",
                attempts = container.pinAttempts,
                check = container.settings::checkParentPin,
                onUnlocked = { screen = ChildScreen.SETTINGS },
                onCancel = home,
            )
            ChildScreen.SETTINGS -> {
                val context = LocalContext.current
                var visibility by remember { mutableStateOf(container.settings.visibility) }
                ParentSettingsScreen(
                    collectorEnabled = rememberCollectorEnabled(),
                    onEnableCollector = { CollectorStatus.openSettings(context) },
                    onReset = onReset,
                    onBack = home,
                    visibility = visibility,
                    onVisibilityChange = { container.settings.visibility = it; visibility = it },
                    aiSetting = { AiSetting(container) },
                )
            }
        }
    }
}

/** Tema și fundalul cald din „Lumea lui Kit”, pe tot ecranul. */
@Composable
private fun KidWorld(content: @Composable () -> Unit) = KidTheme {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        KidBackdrop()
        content()
    }
}

private enum class ChildScreen { HOME, UNLOCK, SETTINGS, STORY, PARENT_VIEW, STATS, HELP }

/** Butoanele copilului spre părinte și starea zilei. Trimiterea trece prin releu, criptată. */
@Stable
internal class ChildRequests(private val container: AppContainer, private val scope: CoroutineScope) {
    var state by mutableStateOf<ChildRequestState?>(null)
        private set
    var mood by mutableStateOf(container.settings.mood)
        private set
    var moodShared by mutableStateOf(false)
        private set

    fun send(kind: ChildRequestKind, mood: ChildMood? = null) {
        state = ChildRequestState(kind, RequestStatus.SENDING)
        scope.launch {
            val ok = container.sendChildRequest(kind, mood)
            state = ChildRequestState(kind, if (ok) RequestStatus.SENT else RequestStatus.FAILED)
            if (ok && kind == ChildRequestKind.MOOD) moodShared = true
        }
    }

    fun pickMood(value: ChildMood) {
        container.settings.mood = value
        mood = value
        moodShared = false
    }

    fun shareMood() {
        mood?.let { send(ChildRequestKind.MOOD, it) }
    }
}

@Composable
private fun rememberChildRequests(container: AppContainer): ChildRequests {
    val scope = rememberCoroutineScope()
    return remember { ChildRequests(container, scope) }
}

/** Raportul propriu al copilului din ultimele 7 zile, citit din baza locală cât timp ecranul e deschis. */
@Composable
private fun rememberChildStats(container: AppContainer): List<DailySummary> {
    var stats by remember { mutableStateOf(emptyList<DailySummary>()) }
    LaunchedEffect(Unit) {
        while (true) {
            val today = LocalDate.now()
            stats = runCatching { container.repository.dailySummaries(today.minusDays(6), today) }.getOrDefault(stats)
            delay(3_000)
        }
    }
    return stats
}

/**
 * Colectarea merge doar dacă Warren e bifat în setările de accesibilitate ȘI serviciul rulează.
 * Setarea se verifică din nou la întoarcerea din setări; starea serviciului vine live.
 */
@Composable
internal fun rememberCollectorEnabled(): Boolean {
    val context = LocalContext.current
    var listed by remember { mutableStateOf(CollectorStatus.isEnabled(context)) }
    LifecycleResumeEffect(Unit) {
        listed = CollectorStatus.isEnabled(context)
        onPauseOrDispose { }
    }
    val running by CollectorStatus.running.collectAsState()
    return listed && running
}
