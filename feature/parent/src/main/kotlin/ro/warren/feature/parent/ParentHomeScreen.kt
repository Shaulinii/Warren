package ro.warren.feature.parent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import ro.warren.model.RiskCategory
import ro.warren.ui.PlayfulScreens
import ro.warren.ui.kit.LocalKitGaze
import ro.warren.ui.kit.kitGazeSource
import ro.warren.ui.kit.rememberKitGaze

private enum class ParentTab { HOME, ADVICE }

/** Ecranele care acoperă tot, peste tab-uri: lista de notificări și profilul părintelui. */
private enum class ParentOverlay { NONE, NOTIFICATIONS, PROFILE }

/**
 * Containerul principal al părintelui:
 * - sus, [ParentTopBar]: copilul curent (alegi altul sau adaugi unul), notificările și profilul;
 * - **Acasă**: toți copiii sau raportul copilului ales;
 * - **Sfaturi**: ghidul de conversație, pentru copilul ales sau pentru toți.
 *
 * [requestedChildId] deschide direct raportul unui copil (de exemplu din notificare).
 */
@Composable
fun ParentHomeScreen(
    children: List<ParentChildProfile>,
    loading: Boolean,
    onLoadDemo: (childId: String) -> Unit,
    onClearDemo: (childId: String?) -> Unit,
    account: ParentAccount,
    notifications: List<ParentNotification>,
    actions: ParentAccountActions,
    requestedChildId: String? = null,
    onRequestHandled: () -> Unit = {},
) {
    var tab by rememberSaveable { mutableStateOf(ParentTab.HOME) }
    var overlay by rememberSaveable { mutableStateOf(ParentOverlay.NONE) }
    var selectedChildId by rememberSaveable { mutableStateOf<String?>(null) }
    var adviceCategoryName by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(requestedChildId) {
        if (requestedChildId != null) {
            selectedChildId = requestedChildId
            tab = ParentTab.HOME
            overlay = ParentOverlay.NONE
            onRequestHandled()
        }
    }

    // Apăsările repetate devin o singură notificare, iar ce e rezolvat apare ca rezolvat.
    val shownNotifications = remember(notifications, children) {
        notifications.forDisplay(handledOf = { id -> children.firstOrNull { it.id == id }?.handled.orEmpty() })
    }
    val selectedChild = selectedChildId?.let { id -> children.firstOrNull { it.id == id } }
    val adviceChildren = selectedChild?.let(::listOf) ?: children
    val defaultAlertCategory = adviceChildren.firstNotNullOfOrNull { child ->
        child.report?.severeSignals?.lastOrNull()?.category ?: child.report?.driftAlert?.category
    }
    val selectedCategory = adviceCategoryName
        ?.let { name -> RiskCategory.entries.firstOrNull { it.name == name } }
        ?: defaultAlertCategory
        ?: RiskCategory.BODY_IMAGE

    val openAdvice: (RiskCategory) -> Unit = { category ->
        adviceCategoryName = category.name
        tab = ParentTab.ADVICE
    }
    val closeNotifications = {
        actions.onNotificationsSeen()
        overlay = ParentOverlay.NONE
    }

    BackHandler(enabled = overlay != ParentOverlay.NONE) {
        if (overlay == ParentOverlay.NOTIFICATIONS) closeNotifications() else overlay = ParentOverlay.NONE
    }
    BackHandler(enabled = overlay == ParentOverlay.NONE && (tab != ParentTab.HOME || selectedChildId != null)) {
        if (tab != ParentTab.HOME) tab = ParentTab.HOME else selectedChildId = null
    }

    // Kit se uită după degetul părintelui pe orice ecran.
    val gaze = rememberKitGaze()
    CompositionLocalProvider(LocalKitGaze provides gaze) {
        // Notificările și profilul intră peste tot cu o trecere jucăușă (pop + fade).
        PlayfulScreens(overlay, Modifier.fillMaxSize().kitGazeSource(gaze), depth = { if (it == ParentOverlay.NONE) 0 else 1 }) { shown ->
            when (shown) {
                ParentOverlay.NOTIFICATIONS -> ParentNotificationsScreen(
                    notifications = shownNotifications,
                    onBack = closeNotifications,
                    onOpen = { notification ->
                        closeNotifications()
                        selectedChildId = notification.childId
                        tab = ParentTab.HOME
                    },
                )
                ParentOverlay.PROFILE -> ParentProfileScreen(
                    account = account,
                    children = children,
                    actions = actions,
                    onOpenNotifications = { overlay = ParentOverlay.NOTIFICATIONS },
                    onBack = { overlay = ParentOverlay.NONE },
                )
                ParentOverlay.NONE -> Column(Modifier.fillMaxSize()) {
                    ParentTopBar(
                        children = children,
                        selectedChild = selectedChild,
                        parentName = account.name,
                        unread = shownNotifications.count { it.unread && !it.resolved },
                        onSelectChild = { selectedChildId = it },
                        onAddChild = actions.onAddChild,
                        onOpenNotifications = { overlay = ParentOverlay.NOTIFICATIONS },
                        onOpenProfile = { overlay = ParentOverlay.PROFILE },
                    )

                    // Acasă → raportul unui copil → Sfaturi: fiecare ecran „sare” în față.
                    PlayfulScreens(
                        tab to selectedChild?.id,
                        Modifier.weight(1f),
                        depth = { (shownTab, childId) -> shownTab.ordinal * 2 + if (childId != null) 1 else 0 },
                    ) { (shownTab, childId) ->
                        val shownChild = childId?.let { id -> children.firstOrNull { it.id == id } }
                        when (shownTab) {
                            ParentTab.HOME -> if (shownChild != null) {
                                ChildReportScreen(
                                    child = shownChild,
                                    loading = loading,
                                    onBack = { selectedChildId = null },
                                    onOpenAdvice = openAdvice,
                                    onLoadDemo = { onLoadDemo(shownChild.id) },
                                    onClearDemo = if (shownChild.demoLoaded) ({ onClearDemo(shownChild.id) }) else null,
                                    onLateNightChange = { actions.onLateNightChange(shownChild.id, it) },
                                    onResolve = { item -> item.atMillis?.let { actions.onResolve(shownChild.id, item.level, it) } },
                                )
                            } else {
                                ParentChildrenScreen(
                                    children = children,
                                    loading = loading,
                                    greeting = account.name,
                                    onSelectChild = { selectedChildId = it },
                                    onLoadDemo = onLoadDemo,
                                    onClearDemo = if (children.any { it.demoLoaded }) ({ onClearDemo(null) }) else null,
                                    onAddChild = actions.onAddChild,
                                )
                            }

                            ParentTab.ADVICE -> ParentAdviceScreen(
                                children = adviceChildren,
                                selectedCategory = selectedCategory,
                                onSelectCategory = { adviceCategoryName = it.name },
                            )
                        }
                    }

                    NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                        NavigationBarItem(
                            selected = tab == ParentTab.HOME,
                            onClick = {
                                if (tab == ParentTab.HOME) selectedChildId = null
                                tab = ParentTab.HOME
                            },
                            icon = { HomeIcon() },
                            label = { Text("Acasă") },
                        )
                        NavigationBarItem(
                            selected = tab == ParentTab.ADVICE,
                            onClick = { tab = ParentTab.ADVICE },
                            icon = { AdviceIcon(hasAlert = defaultAlertCategory != null) },
                            label = { Text("Sfaturi") },
                        )
                    }
                }
            }
        }
    }
}
