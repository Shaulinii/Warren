package ro.warren.app

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ro.warren.data.ParentProfileStore
import ro.warren.data.StoredNotification
import ro.warren.feature.parent.ParentAccount
import ro.warren.feature.parent.ParentAccountActions
import ro.warren.feature.parent.ParentChildProfile
import ro.warren.feature.parent.ParentHomeScreen
import ro.warren.feature.parent.ParentNotification
import ro.warren.feature.parent.ParentReport
import ro.warren.model.RiskCategory

/** Ce arată aplicația părintelui: ecranul principal sau un pas care cere alt ecran (QR, PIN). */
private enum class ParentStep { HOME, ADD_CHILD, CHECK_OLD_PIN, NEW_PIN }

private const val EXAMPLE_CHILD_ID = "example"

/**
 * Pe telefonul părintelui: leagă [ParentHub] (rapoarte și notificări pe copil) și
 * [ParentProfileStore] (nume, copii, preferințe) de ecranele din `feature:parent`.
 */
@Composable
internal fun ParentHome(container: AppContainer, onReset: () -> Unit) {
    val hub = container.parentHub
    val profile = container.parentProfile
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { hub.sync() }

    val paired by hub.children.collectAsState()
    val reports by hub.reports.collectAsState()
    val stored by hub.notifications.collectAsState()
    val seenAt by hub.seenAt.collectAsState()
    val requested by hub.requestedChild.collectAsState()

    var step by rememberSaveable { mutableStateOf(ParentStep.HOME) }
    var parentName by remember { mutableStateOf(profile.parentName) }
    var notifyDrift by remember { mutableStateOf(profile.notifyDrift) }
    // Istoricul demo de 14 zile, încărcat de părinte peste un copil real. Doar în memorie.
    var demoReports by remember { mutableStateOf(emptyMap<String, ParentReport>()) }
    var exampleReport by remember { mutableStateOf<ParentReport?>(null) }
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        exampleReport = withContext(Dispatchers.Default) { container.buildExampleChildReport() }
    }

    val notifier = remember { ParentNotifier(container.appContext) }
    var notificationsAllowed by remember { mutableStateOf(notifier.canNotify) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { notificationsAllowed = it }
    val askPermission = {
        if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    // Prima dată pe ecranul principal, cerem voie pentru notificări.
    LaunchedEffect(Unit) { if (!notificationsAllowed) askPermission() }
    LifecycleResumeEffect(Unit) {
        notificationsAllowed = notifier.canNotify
        onPauseOrDispose { }
    }

    when (step) {
        ParentStep.ADD_CHILD -> {
            ParentAddChildFlow(
                container,
                onAdded = { pairId -> hub.requestedChild.value = pairId; step = ParentStep.HOME },
                onCancel = { step = ParentStep.HOME },
            )
            return
        }
        ParentStep.CHECK_OLD_PIN -> {
            UnlockScreen(
                title = "PIN-ul actual",
                subtitle = "Ca să alegi un PIN nou, scrie-l întâi pe cel de acum.",
                attempts = container.pinAttempts,
                check = container.settings::checkParentPin,
                onUnlocked = { step = ParentStep.NEW_PIN },
                onCancel = { step = ParentStep.HOME },
            )
            return
        }
        ParentStep.NEW_PIN -> {
            CreatePinScreen(
                role = ro.warren.model.Role.PARENT,
                onCreated = { container.settings.setParentPin(it); step = ParentStep.HOME },
                onCancel = { step = ParentStep.HOME },
            )
            return
        }
        ParentStep.HOME -> Unit
    }

    val children = paired.map { child ->
        val demo = demoReports[child.pairId]
        ParentChildProfile(
            id = child.pairId,
            name = child.name,
            subtitle = listOfNotNull(
                child.age?.let { "$it ani" },
                if (demo != null) "Mod demo · 14 zile" else "Telefon conectat prin QR",
            ).joinToString(" · "),
            // Cererile copilului vin mereu live, și peste istoricul demo.
            report = demo?.copy(requests = reports[child.pairId]?.requests.orEmpty()) ?: reports[child.pairId],
            demoLoaded = demo != null,
        )
    } + ParentChildProfile(EXAMPLE_CHILD_ID, "Mara", "Profil exemplu · demo", exampleReport, isDemo = true)

    val names = paired.associate { it.pairId to it.name }
    ParentHomeScreen(
        children = children,
        loading = loading,
        onLoadDemo = { childId ->
            loading = true
            scope.launch {
                val report = withContext(Dispatchers.Default) { container.buildDemoReport() }
                demoReports = demoReports + (childId to report)
                loading = false
            }
        },
        onClearDemo = { childId -> demoReports = if (childId == null) emptyMap() else demoReports - childId },
        account = ParentAccount(parentName, notifyDrift, notificationsAllowed),
        notifications = stored.mapNotNull { it.toUi(names, seenAt) },
        actions = ParentAccountActions(
            onRename = { profile.parentName = it; parentName = profile.parentName },
            onNotifyDriftChange = { profile.notifyDrift = it; notifyDrift = it },
            onAllowSystemNotifications = askPermission,
            onAddChild = { step = ParentStep.ADD_CHILD },
            onRenameChild = hub::renameChild,
            onRemoveChild = { demoReports = demoReports - it; hub.removeChild(it) },
            onChangePin = { step = ParentStep.CHECK_OLD_PIN },
            onReset = onReset,
            onNotificationsSeen = hub::markNotificationsSeen,
        ),
        requestedChildId = requested,
        onRequestHandled = { hub.requestedChild.value = null },
    )
}

private fun StoredNotification.toUi(names: Map<String, String>, seenAt: Long): ParentNotification? {
    val request = parseStoredRequest(category, atMillis)
    val category = RiskCategory.entries.firstOrNull { it.name == category }
    if (category == null && request == null) return null
    return ParentNotification(
        id = key,
        childId = pairId,
        childName = names[pairId] ?: ParentProfileStore.DEFAULT_CHILD_NAME,
        severe = severe,
        category = category,
        share = share,
        atMillis = atMillis,
        unread = atMillis > seenAt,
        request = request,
    )
}
