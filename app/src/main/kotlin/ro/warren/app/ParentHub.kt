package ro.warren.app

import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ro.warren.data.PairedChild
import ro.warren.data.ParentProfileStore
import ro.warren.data.StoredNotification
import ro.warren.feature.parent.ParentReport
import ro.warren.feature.parent.label
import ro.warren.feature.parent.parentBody
import ro.warren.feature.parent.parentTitle
import ro.warren.feature.parent.percent
import ro.warren.feature.parent.urgent
import ro.warren.model.ParentMessage
import ro.warren.model.WarrenAlert
import java.time.Instant
import java.time.ZoneId

/**
 * Pe telefonul părintelui: ascultă releul pentru fiecare copil asociat, ține ultimul raport al fiecăruia
 * și transformă alertele noi în notificări (în istoricul din aplicație și, dacă sunt proaspete, în sistem).
 *
 * Trăiește cât procesul aplicației, ca notificările să vină și când părintele e pe alt ecran.
 */
class ParentHub internal constructor(
    private val container: AppContainer,
    private val profile: ParentProfileStore,
    private val notifier: ParentNotifier,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private val _reports = MutableStateFlow<Map<String, ParentReport>>(emptyMap())
    /** Ultimul raport primit, pe pereche. */
    val reports: StateFlow<Map<String, ParentReport>> = _reports.asStateFlow()

    private val _notifications = MutableStateFlow(profile.notifications)
    val notifications: StateFlow<List<StoredNotification>> = _notifications.asStateFlow()

    private val _children = MutableStateFlow(profile.children)
    /** Copiii asociați, cu numele date de părinte. */
    val children: StateFlow<List<PairedChild>> = _children.asStateFlow()

    private val _seenAt = MutableStateFlow(profile.notificationsSeenAt)
    /** Ce e mai nou decât momentul ăsta apare ca necitit. */
    val seenAt: StateFlow<Long> = _seenAt.asStateFlow()

    /** Copilul cerut din afară (de exemplu din notificare), consumat de ecran. */
    val requestedChild = MutableStateFlow<String?>(null)

    private val listening = mutableMapOf<String, Job>()

    /** Pornește ascultarea pentru copiii noi și o oprește pentru cei scoși. Se poate chema oricând. */
    @OptIn(FlowPreview::class)
    @Synchronized
    fun sync() {
        val pairIds = profile.children.map { it.pairId }.toSet()
        (listening.keys - pairIds).forEach { pairId ->
            listening.remove(pairId)?.cancel()
            _reports.update { it - pairId }
        }
        (pairIds - listening.keys).forEach { pairId ->
            listening[pairId] = container.appScope.launch {
                // La pornire, releul trimite tot istoricul deodată; așteptăm să se liniștească,
                // ca părintele să nu vadă o clipă un raport vechi.
                container.liveParentReports(pairId).debounce(CATCH_UP_MILLIS).collect { report ->
                    _reports.update { it + (pairId to report) }
                    report.alerts.forEach { onAlert(pairId, it) }
                    report.requests.forEach { onRequest(pairId, it) }
                }
            }
        }
        _children.value = profile.children
        _notifications.value = profile.notifications
    }

    fun renameChild(pairId: String, name: String) {
        profile.renameChild(pairId, name)
        sync()
    }

    fun setChildAge(pairId: String, age: Int) {
        profile.setChildAge(pairId, age)
        sync()
    }

    fun removeChild(pairId: String) {
        profile.removeChild(pairId)
        sync()
    }

    fun markNotificationsSeen() {
        profile.notificationsSeenAt = now()
        _seenAt.value = profile.notificationsSeenAt
    }

    /** După resetarea aplicației: nu mai ascultă niciun copil. */
    fun clear() {
        profile.clear()
        sync()
        _seenAt.value = 0L
    }

    /** Copilul a apăsat un buton: ajutor, o discuție sau starea lui. Vine mereu, nu se poate opri din setări. */
    private fun onRequest(pairId: String, request: ParentMessage.ChildRequest) {
        val stored = StoredNotification(
            key = "request:$pairId:${request.kind}:${request.createdAtMillis}",
            pairId = pairId, severe = request.urgent, category = request.storedCategory,
            share = 0.0, atMillis = request.createdAtMillis,
        )
        if (!profile.record(stored)) return
        _notifications.value = profile.notifications
        if (now() - request.createdAtMillis >= FRESH_MILLIS) return
        val name = profile.children.firstOrNull { it.pairId == pairId }?.name ?: ParentProfileStore.DEFAULT_CHILD_NAME
        notifier.show(
            id = stored.key.hashCode(), pairId = pairId, severe = request.urgent,
            title = request.parentTitle(name), text = request.parentBody(),
        )
    }

    private fun onAlert(pairId: String, alert: WarrenAlert) {
        val day = Instant.ofEpochMilli(alert.createdAtMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        val stored = when (alert) {
            is WarrenAlert.Drift -> StoredNotification(
                key = "drift:$pairId:${alert.category}:$day",
                pairId = pairId, severe = false, category = alert.category.name,
                share = alert.currentShare, atMillis = alert.createdAtMillis,
            )
            is WarrenAlert.SevereSignal -> StoredNotification(
                key = "severe:$pairId:${alert.createdAtMillis}",
                pairId = pairId, severe = true, category = alert.category.name,
                share = 0.0, atMillis = alert.createdAtMillis,
            )
        }
        if (!profile.record(stored)) return
        _notifications.value = profile.notifications

        // Alertele vechi, venite din istoricul releului, intră doar în listă, fără să sune telefonul.
        val fresh = now() - alert.createdAtMillis < FRESH_MILLIS
        if (!fresh || (alert is WarrenAlert.Drift && !profile.notifyDrift)) return
        val name = profile.children.firstOrNull { it.pairId == pairId }?.name ?: ParentProfileStore.DEFAULT_CHILD_NAME
        when (alert) {
            is WarrenAlert.Drift -> notifier.show(
                id = stored.key.hashCode(), pairId = pairId, severe = false,
                title = "$name: feed-ul alunecă spre ${alert.category.label}",
                text = "În ultimele ${alert.sustainedDays} zile, ${percent(alert.currentShare)} din feed. " +
                    "De obicei era ${percent(alert.baselineShare)}. Deschide Warren pentru sfaturi de conversație.",
            )
            is WarrenAlert.SevereSignal -> notifier.show(
                id = stored.key.hashCode(), pairId = pairId, severe = true,
                title = "$name: semnal grav (${alert.category.label})",
                text = "Pe telefonul copilului s-a deschis ecranul de sprijin. Vorbește cu el cât mai curând.",
            )
        }
    }

    private companion object {
        const val CATCH_UP_MILLIS = 400L
        /** O alertă mai veche de atât nu mai sună telefonul. */
        const val FRESH_MILLIS = 60 * 60 * 1000L
    }
}
