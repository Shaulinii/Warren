package ro.warren.app

import androidx.compose.runtime.LaunchedEffect

import kotlinx.coroutines.delay

import java.time.LocalDate

import ro.warren.model.DailySummary

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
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
import androidx.compose.runtime.mutableStateMapOf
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
import ro.warren.feature.parent.ChildProfileItem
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
        role == Role.PARENT -> ParentHome(container, onAllChildrenRemoved = { paired = false })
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
private fun ParentHome(
    container: AppContainer,
    onAllChildrenRemoved: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var children by remember { mutableStateOf(container.settings.pairedChildren) }
    var selectedPairId by remember {
        mutableStateOf(container.settings.activeChildPairId ?: children.firstOrNull()?.pairId)
    }
    var addingChild by rememberSaveable { mutableStateOf(false) }
    val liveReports = remember { mutableStateMapOf<String, ParentReport>() }
    val demoReports = remember { mutableStateMapOf<String, ParentReport>() }
    val dismissedCutoffs = remember { mutableStateMapOf<String, Long>() }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(children) {
        val activeIds = children.map { it.pairId }.toSet()
        liveReports.keys.retainAll(activeIds)
        children.forEach { child ->
            launch {
                container.liveParentReports(child.pairId, child.name).collect { incoming ->
                    liveReports[child.pairId] = incoming
                }
            }
        }
    }

    if (addingChild) {
        ParentQrPairing(
            container = container,
            reusePending = false,
            onPaired = { newId ->
                children = container.settings.pairedChildren
                selectedPairId = newId
                addingChild = false
            },
            onCancel = { addingChild = false },
        )
        return
    }

    fun visibleFor(pairId: String): ParentReport? {
        val raw = demoReports[pairId] ?: liveReports[pairId] ?: return null
        val cutoff = dismissedCutoffs[pairId] ?: container.settings.dismissedSevereBefore(pairId)
        return raw.copy(
            alerts = raw.alerts.filterNot { it is WarrenAlert.SevereSignal && it.createdAtMillis <= cutoff },
        )
    }

    val activeId = selectedPairId?.takeIf { id -> children.any { it.pairId == id } }
        ?: children.firstOrNull()?.pairId
    val profileItems = children.map { child ->
        val childReport = visibleFor(child.pairId)
        ChildProfileItem(
            pairId = child.pairId,
            name = child.name,
            hasAlert = childReport != null && (childReport.driftAlert != null || childReport.severeSignals.isNotEmpty()),
        )
    }

    ParentHomeScreen(
        report = activeId?.let(::visibleFor),
        loading = loading,
        onLoadDemo = {
            loading = true
            scope.launch {
                val built = withContext(Dispatchers.Default) { container.buildDemoReport() }
                if (activeId != null) demoReports[activeId] = built
                loading = false
            }
        },
        onClear = if (activeId != null && demoReports.containsKey(activeId)) {
            { demoReports.remove(activeId) }
        } else null,
        onDismissSevereSignal = { signal ->
            if (activeId != null) {
                val currentCutoff = dismissedCutoffs[activeId] ?: container.settings.dismissedSevereBefore(activeId)
                val cutoff = maxOf(currentCutoff, signal.createdAtMillis)
                container.settings.setDismissedSevereBefore(activeId, cutoff)
                dismissedCutoffs[activeId] = cutoff
                container.parentNotifier.cancel(signal, activeId)
            }
        },
        children = profileItems,
        selectedChildId = activeId,
        onSelectChild = { id ->
            selectedPairId = id
            container.settings.activeChildPairId = id
        },
        onAddChild = { addingChild = true },
        onRenameChild = { id, newName ->
            container.settings.renamePairedChild(id, newName)
            children = container.settings.pairedChildren
        },
        onRemoveChild = { id ->
            container.settings.removePairedChild(id)
            liveReports.remove(id)
            demoReports.remove(id)
            dismissedCutoffs.remove(id)
            children = container.settings.pairedChildren
            selectedPairId = container.settings.activeChildPairId
            if (children.isEmpty()) onAllChildrenRemoved()
        },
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
