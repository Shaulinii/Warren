package ro.warren.app

import androidx.compose.runtime.LaunchedEffect

import kotlinx.coroutines.delay

import java.time.LocalDate

import ro.warren.model.DailySummary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import ro.warren.collector.CollectorStatus
import ro.warren.feature.child.ChildHomeScreen
import ro.warren.feature.child.ParentSettingsScreen
import ro.warren.feature.parent.ParentChildProfile
import ro.warren.feature.parent.ParentHomeScreen
import androidx.compose.runtime.saveable.rememberSaveable
import ro.warren.feature.parent.ParentReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ro.warren.model.RiskCategory
import ro.warren.ai.AiState
import ro.warren.model.Role
import ro.warren.model.WarrenAlert
import ro.warren.ui.WarrenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as WarrenApplication).container
        setContent {
            WarrenTheme {
                Scaffold { padding ->
                    Column(Modifier.padding(padding)) { WarrenNavigation(container) }
                }
            }
        }
    }
}

/**
 * Rol → PIN (o singură dată, la configurare) → asociere prin QR → ecranul principal.
 * Pe telefonul părintelui, PIN-ul se cere la fiecare deschidere: și după repornire,
 * și când aplicația revine din fundal după mai mult de [RELOCK_AFTER_MILLIS].
 */
/** Cât poate sta aplicația părintelui în fundal fără să ceară din nou PIN-ul. */
private const val RELOCK_AFTER_MILLIS = 30_000L

@Composable
private fun WarrenNavigation(container: AppContainer) {
    val settings = container.settings
    var role by remember { mutableStateOf(settings.role) }
    var pendingRole by remember { mutableStateOf<Role?>(null) }
    var parentUnlocked by rememberSaveable { mutableStateOf(false) }
    var paired by remember { mutableStateOf(settings.isPaired) }
    var leftAt by rememberSaveable { mutableStateOf(0L) }

    LifecycleResumeEffect(Unit) {
        if (leftAt > 0 && System.currentTimeMillis() - leftAt > RELOCK_AFTER_MILLIS) parentUnlocked = false
        leftAt = 0L
        onPauseOrDispose { leftAt = System.currentTimeMillis() }
    }

    val setupRole = pendingRole ?: role?.takeIf { !settings.hasParentPin() }
    when {
        setupRole != null -> CreatePinScreen(
            role = setupRole,
            onCreated = { pin ->
                settings.setParentPin(pin)
                settings.role = setupRole
                role = setupRole
                pendingRole = null
                parentUnlocked = true
            },
            onCancel = { pendingRole = null; settings.role = null; role = null },
        )
        role == null -> RoleSelection { pendingRole = it }
        role == Role.PARENT && !parentUnlocked -> UnlockScreen(
            title = "Introdu PIN-ul",
            subtitle = "Raportul despre copilul tău e protejat cu PIN-ul tău.",
            attempts = container.pinAttempts,
            check = settings::checkParentPin,
            onUnlocked = { parentUnlocked = true },
        )
        !paired -> PairingFlow(role!!, container) { paired = true }
        role == Role.PARENT -> ParentHome(container)
        else -> ChildFlow(
            container,
            onReset = { container.ai.setEnabled(false); settings.reset(); role = null; parentUnlocked = false; paired = false },
        )
    }
}

@Composable
private fun ChildFlow(container: AppContainer, onReset: () -> Unit) {
    var screen by rememberSaveable { mutableStateOf(ChildScreen.HOME) }
    when (screen) {
        ChildScreen.HOME -> ChildHome(container, onParentSettings = { screen = ChildScreen.UNLOCK })
        ChildScreen.UNLOCK -> UnlockScreen(
            title = "PIN-ul părintelui",
            subtitle = "Setările Warren de pe acest telefon se schimbă doar cu PIN-ul părintelui.",
            attempts = container.pinAttempts,
            check = container.settings::checkParentPin,
            onUnlocked = { screen = ChildScreen.SETTINGS },
            onCancel = { screen = ChildScreen.HOME },
        )
        ChildScreen.SETTINGS -> {
            val context = LocalContext.current
            var visibility by remember { mutableStateOf(container.settings.visibility) }
            ParentSettingsScreen(
                collectorEnabled = rememberCollectorEnabled(),
                onEnableCollector = { CollectorStatus.openSettings(context) },
                onReset = onReset,
                onBack = { screen = ChildScreen.HOME },
                visibility = visibility,
                onVisibilityChange = { container.settings.visibility = it; visibility = it },
                aiSetting = { AiSetting(container) },
            )
        }
    }
}

private enum class ChildScreen { HOME, UNLOCK, SETTINGS }

@Composable
private fun ParentHome(container: AppContainer) {
    val scope = rememberCoroutineScope()
    // Raportul real, venit prin releu de la telefonul copilului.
    val live by remember { container.liveParentReports() }.collectAsState(initial = null)
    var report by remember { mutableStateOf<ParentReport?>(null) }
    var exampleReport by remember { mutableStateOf<ParentReport?>(null) }
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        exampleReport = withContext(Dispatchers.Default) { container.buildExampleChildReport() }
    }
    val connectedSubtitle = if (report != null) "Mod demo · 14 zile" else "Telefon conectat prin QR"
    val children = listOf(
        ParentChildProfile("connected", "Copilul conectat", connectedSubtitle, report ?: live, isDemo = false),
        ParentChildProfile("example", "Mara", "Profil exemplu · demo", exampleReport, isDemo = true),
    )
    ParentHomeScreen(
        children = children,
        loading = loading,
        onLoadDemo = {
            loading = true
            scope.launch {
                report = withContext(Dispatchers.Default) { container.buildDemoReport() }
                loading = false
            }
        },
        onClearDemo = if (report != null) { { report = null } } else null,
    )
}

@Composable
private fun ChildHome(container: AppContainer, onParentSettings: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val enabled = rememberCollectorEnabled()
    val recentPosts = remember { container.repository.recent(5) }
    val recent by recentPosts.collectAsState(initial = emptyList())
    val aiState by container.ai.state.collectAsState()
    var reportStatus by remember { mutableStateOf<String?>(null) }
    // Raportul propriu al copilului: citit din baza locală, reîmprospătat cât timp ecranul e deschis.
    var stats by remember { mutableStateOf(emptyList<DailySummary>()) }
    LaunchedEffect(Unit) {
        while (true) {
            val today = LocalDate.now()
            stats = runCatching { container.repository.dailySummaries(today.minusDays(6), today) }.getOrDefault(stats)
            delay(3_000)
        }
    }
    ChildHomeScreen(
        collectorEnabled = enabled,
        onEnableCollector = { CollectorStatus.openSettings(context) },
        onSimulateSevereSignal = if (BuildConfig.DEBUG) {
            { container.severeSignals.handle(WarrenAlert.SevereSignal(RiskCategory.SELF_HARM, System.currentTimeMillis()), force = true) }
        } else null,
        onParentSettings = onParentSettings,
        onSendReport = {
            reportStatus = "Se trimite…"
            scope.launch {
                reportStatus = runCatching { container.sendReportToParent() }.fold(
                    onSuccess = { sent ->
                        if (sent == null) "Încă nu sunt postări de trimis."
                        else "Trimis criptat: ${sent.items} postări din ${sent.days} zile, ca procente pe categorii."
                    },
                    onFailure = { "Releul nu răspunde. Încearcă din nou." },
                )
            }
        },
        reportStatus = reportStatus,
        onLoadDemoHistory = if (BuildConfig.DEBUG) {
            {
                reportStatus = "Se adaugă istoricul demo…"
                scope.launch {
                    reportStatus = runCatching { container.loadDemoHistoryAndSend() }.fold(
                        onSuccess = { sent ->
                            if (sent == null) "Telefonul nu e asociat cu un părinte."
                            else "Istoric demo trimis criptat: ${sent.items} postări din ${sent.days} zile."
                        },
                        onFailure = { "Releul nu răspunde. Încearcă din nou." },
                    )
                }
            }
        } else null,
        onStreamExtremismDemo = if (BuildConfig.DEBUG) {
            {
                reportStatus = "Pornește demo-ul…"
                scope.launch {
                    reportStatus = runCatching {
                        container.streamExtremismDemo(onProgress = { added, total -> reportStatus = "Demo extremism: $added / $total postări" })
                    }.fold(
                        onSuccess = { sent ->
                            if (sent == null) "Telefonul nu e asociat cu un părinte."
                            else "Demo extremism gata: ${sent.items} postări din ${sent.days} zile, trimise criptat."
                        },
                        onFailure = { "Demo-ul s-a oprit: ${it.message}" },
                    )
                }
            }
        } else null,
        onRemoveDemoHistory = if (BuildConfig.DEBUG) {
            {
                reportStatus = "Se șterge istoricul demo…"
                scope.launch {
                    reportStatus = runCatching { container.removeDemoHistoryAndSend() }.fold(
                        onSuccess = { (removed, sent) ->
                            "Am șters $removed postări demo. " +
                                (sent?.let { "Părintele vede acum doar datele reale: ${it.items} postări din ${it.days} zile." }
                                    ?: "Nu mai sunt postări reale de trimis.")
                        },
                        onFailure = { "Releul nu răspunde. Încearcă din nou." },
                    )
                }
            }
        } else null,
        stats = stats,
        visibility = container.settings.visibility,
        recentPosts = if (BuildConfig.DEBUG) recent else null,
        aiEnabled = aiState == AiState.Ready,
    )
}

/**
 * Colectarea merge doar dacă Warren e bifat în setările de accesibilitate ȘI serviciul rulează.
 * Setarea se verifică din nou la întoarcerea din setări; starea serviciului vine live.
 */
@Composable
private fun rememberCollectorEnabled(): Boolean {
    val context = LocalContext.current
    var listed by remember { mutableStateOf(CollectorStatus.isEnabled(context)) }
    LifecycleResumeEffect(Unit) {
        listed = CollectorStatus.isEnabled(context)
        onPauseOrDispose { }
    }
    val running by CollectorStatus.running.collectAsState()
    return listed && running
}

/** Alegerea rolului, o singură dată, la prima pornire. */
@Composable
private fun RoleSelection(onChosen: (Role) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, alignment = androidx.compose.ui.Alignment.CenterVertically),
    ) {
        Text("Bun venit în Warren", style = MaterialTheme.typography.headlineMedium)
        Text("Al cui este acest telefon?", style = MaterialTheme.typography.bodyLarge)
        Button(onClick = { onChosen(Role.PARENT) }, modifier = Modifier.fillMaxWidth()) { Text("Sunt părintele") }
        OutlinedButton(onClick = { onChosen(Role.CHILD) }, modifier = Modifier.fillMaxWidth()) { Text("E telefonul copilului") }
    }
}
