package ro.warren.feature.parent

import ro.warren.model.LateNight
import ro.warren.model.ParentMessage
import ro.warren.model.RiskCategory

/** O notificare din lista părintelui: ce copil, ce categorie, cât din feed, sau ce a cerut copilul. Fără postări. */
data class ParentNotification(
    val id: String,
    val childId: String,
    val childName: String,
    val severe: Boolean,
    /** Categoria alertei; null pentru cererile copilului. */
    val category: RiskCategory?,
    /** Cât din feed e acum categoria, pentru derivă; 0 pentru semnale grave. */
    val share: Double,
    val atMillis: Long,
    val unread: Boolean,
    /** Ce a cerut copilul el însuși, dacă notificarea vine de la un buton apăsat de el. */
    val request: ParentMessage.ChildRequest? = null,
    /** De câte ori a venit același lucru în aceeași zi (vezi [forDisplay]). */
    val count: Int = 1,
    /** Părintele a marcat deja rezolvat ce anunța notificarea. */
    val resolved: Boolean = false,
)

/** Profilul părintelui, așa cum îl arată ecranul de setări. */
data class ParentAccount(
    val name: String,
    val notifyDrift: Boolean,
    /** false dacă Android nu are voie să afișeze notificări (Android 13+). */
    val systemNotificationsAllowed: Boolean,
)

/** Ce poate schimba părintele din profil. `app` le leagă de stocare și de ecranele de PIN/QR. */
class ParentAccountActions(
    val onRename: (String) -> Unit,
    val onNotifyDriftChange: (Boolean) -> Unit,
    val onAllowSystemNotifications: () -> Unit,
    val onAddChild: () -> Unit,
    val onRenameChild: (childId: String, name: String) -> Unit,
    val onRemoveChild: (childId: String) -> Unit,
    val onChangePin: () -> Unit,
    val onReset: () -> Unit,
    /** Părintele a văzut lista de notificări: ce era necitit devine citit. */
    val onNotificationsSeen: () -> Unit,
    /** Părintele a mutat ora târzie a unui copil; null înseamnă înapoi la recomandarea pentru vârstă. */
    val onLateNightChange: (childId: String, rule: LateNight?) -> Unit = { _, _ -> },
    /** Părintele a rezolvat ce cerea atenția (a vorbit cu copilul, a ajuns la el): nu mai apare în card și în listă. */
    val onResolve: (childId: String, level: AttentionLevel, atMillis: Long) -> Unit = { _, _, _ -> },
    /** Părintele a corectat vârsta copilului din profil. */
    val onChildAgeChange: (childId: String, age: Int) -> Unit = { _, _ -> },
)
