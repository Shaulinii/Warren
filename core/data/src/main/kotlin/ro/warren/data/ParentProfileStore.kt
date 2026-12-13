package ro.warren.data

import android.content.Context
import ro.warren.model.LateNight
import org.json.JSONArray
import org.json.JSONObject

/** Un copil asociat prin QR: perechea lui din releu, numele și vârsta date de părinte. */
data class PairedChild(val pairId: String, val name: String, val age: Int? = null)

/** O notificare primită de părinte, păstrată în istoricul din aplicație. */
data class StoredNotification(
    /** Cheia unică (copil + tip + categorie + zi), ca aceeași alertă să nu apară de două ori. */
    val key: String,
    val pairId: String,
    val severe: Boolean,
    val category: String,
    /** Cât din feed e acum categoria, pentru derivă; 0 pentru semnale grave. */
    val share: Double,
    val atMillis: Long,
)

/**
 * Profilul părintelui: numele lui, copiii asociați, preferințele de notificare
 * și istoricul notificărilor. Stă doar pe telefonul părintelui.
 */
class ParentProfileStore(context: Context, private val settings: SettingsStore) {
    private val prefs = context.getSharedPreferences("warren_parent_profile", Context.MODE_PRIVATE)

    var parentName: String
        get() = prefs.getString(KEY_PARENT_NAME, null).orEmpty()
        set(value) = prefs.edit().putString(KEY_PARENT_NAME, value.trim()).apply()

    /** Copiii asociați, în ordinea adăugării. Prima pereche de dinainte de profiluri e preluată automat. */
    val children: List<PairedChild>
        get() {
            val stored = readChildren()
            val legacy = settings.pairId
            if (stored.isEmpty() && legacy != null) {
                val migrated = listOf(PairedChild(legacy, DEFAULT_CHILD_NAME))
                writeChildren(migrated)
                return migrated
            }
            return stored
        }

    fun addChild(pairId: String, name: String, age: Int? = null) {
        val current = children.filterNot { it.pairId == pairId }
        writeChildren(current + PairedChild(pairId, name.trim().ifEmpty { DEFAULT_CHILD_NAME }, age))
        if (settings.pairId == null) settings.pairId = pairId
    }

    fun renameChild(pairId: String, name: String) {
        val clean = name.trim().ifEmpty { return }
        writeChildren(children.map { if (it.pairId == pairId) it.copy(name = clean) else it })
    }

    /** Părintele corectează vârsta. Schimbă recomandările de pe telefonul lui; designul copilului rămâne cel din QR. */
    fun setChildAge(pairId: String, age: Int) {
        writeChildren(children.map { if (it.pairId == pairId) it.copy(age = age) else it })
    }

    fun removeChild(pairId: String) {
        val left = children.filterNot { it.pairId == pairId }
        writeChildren(left)
        if (settings.pairId == pairId) settings.pairId = left.firstOrNull()?.pairId
        writeNotifications(notifications.filterNot { it.pairId == pairId })
        setLateNight(pairId, null)
        prefs.edit().apply { prefs.all.keys.filter { it.startsWith(KEY_HANDLED) && it.endsWith("_$pairId") }.forEach { remove(it) } }.apply()
    }

    /** Numele copilului pentru care e afișat acum codul QR. */
    var pendingChildName: String?
        get() = prefs.getString(KEY_PENDING_NAME, null)
        set(value) = prefs.edit().apply {
            if (value == null) remove(KEY_PENDING_NAME) else putString(KEY_PENDING_NAME, value)
        }.apply()

    /** Vârsta copilului pentru care e afișat acum codul QR. Intră în QR, ca telefonul copilului să-și aleagă designul. */
    var pendingChildAge: Int?
        get() = prefs.getInt(KEY_PENDING_AGE, -1).takeIf { it > 0 }
        set(value) = prefs.edit().putInt(KEY_PENDING_AGE, value ?: -1).apply()

    /**
     * De la ce oră e „noaptea târziu” pentru copilul [pairId]. Fără alegerea părintelui, vine din vârstă
     * ([LateNight.forAge]); părintele o poate muta la orice oră sau o poate opri ([LateNight.OFF]).
     */
    fun lateNight(pairId: String, age: Int?): LateNight =
        when (val hour = prefs.getInt(KEY_LATE_NIGHT + pairId, LATE_NIGHT_DEFAULT)) {
            LATE_NIGHT_DEFAULT -> LateNight.forAge(age)
            LATE_NIGHT_OFF -> LateNight.OFF
            else -> LateNight(hour.coerceIn(0, 23))
        }

    /** Salvează ora târzie pentru [pairId]; null înseamnă înapoi la recomandarea pentru vârstă. */
    fun setLateNight(pairId: String, rule: LateNight?) = prefs.edit().apply {
        when {
            rule == null -> remove(KEY_LATE_NIGHT + pairId)
            else -> putInt(KEY_LATE_NIGHT + pairId, rule.fromHour ?: LATE_NIGHT_OFF)
        }
    }.apply()

    /**
     * Până la ce moment a rezolvat părintele un fel de lucru ([kind], de exemplu cererea de ajutor) la copilul [pairId].
     * Ce a venit până atunci nu mai apare în cardul de atenție; ce vine după, apare din nou. 0 = nimic rezolvat.
     */
    fun handledAt(pairId: String, kind: String): Long = prefs.getLong("$KEY_HANDLED${kind}_$pairId", 0L)

    fun markHandled(pairId: String, kind: String, atMillis: Long) =
        prefs.edit().putLong("$KEY_HANDLED${kind}_$pairId", atMillis).apply()

    /** Notificările de derivă se pot opri. Semnalele grave vin mereu. */
    var notifyDrift: Boolean
        get() = prefs.getBoolean(KEY_NOTIFY_DRIFT, true)
        set(value) = prefs.edit().putBoolean(KEY_NOTIFY_DRIFT, value).apply()

    /** Istoricul notificărilor, cea mai nouă prima. */
    val notifications: List<StoredNotification>
        get() = readNotifications()

    /** Adaugă notificarea dacă nu există deja. Întoarce true dacă e nouă. */
    @Synchronized
    fun record(notification: StoredNotification): Boolean {
        val current = readNotifications()
        if (current.any { it.key == notification.key }) return false
        writeNotifications((listOf(notification) + current).sortedByDescending { it.atMillis }.take(MAX_NOTIFICATIONS))
        return true
    }

    /** Momentul în care părintele a deschis ultima oară lista; ce e mai nou e necitit. */
    var notificationsSeenAt: Long
        get() = prefs.getLong(KEY_SEEN_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_SEEN_AT, value).apply()

    fun clear() = prefs.edit().clear().apply()

    private fun readChildren(): List<PairedChild> = parseArray(prefs.getString(KEY_CHILDREN, null)) {
        PairedChild(it.getString("pairId"), it.getString("name"), it.optInt("age", -1).takeIf { age -> age > 0 })
    }

    private fun writeChildren(children: List<PairedChild>) {
        val array = JSONArray()
        children.forEach { child ->
            array.put(JSONObject().put("pairId", child.pairId).put("name", child.name).apply { child.age?.let { put("age", it) } })
        }
        prefs.edit().putString(KEY_CHILDREN, array.toString()).apply()
    }

    private fun readNotifications(): List<StoredNotification> = parseArray(prefs.getString(KEY_NOTIFICATIONS, null)) {
        StoredNotification(
            key = it.getString("key"),
            pairId = it.getString("pairId"),
            severe = it.getBoolean("severe"),
            category = it.getString("category"),
            share = it.optDouble("share", 0.0),
            atMillis = it.getLong("at"),
        )
    }

    private fun writeNotifications(list: List<StoredNotification>) {
        val array = JSONArray()
        list.forEach {
            array.put(
                JSONObject().put("key", it.key).put("pairId", it.pairId).put("severe", it.severe)
                    .put("category", it.category).put("share", it.share).put("at", it.atMillis),
            )
        }
        prefs.edit().putString(KEY_NOTIFICATIONS, array.toString()).apply()
    }

    private fun <T> parseArray(raw: String?, read: (JSONObject) -> T): List<T> {
        if (raw == null) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { read(array.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }

    companion object {
        const val DEFAULT_CHILD_NAME = "Copilul meu"
        private const val MAX_NOTIFICATIONS = 50
        private const val KEY_PARENT_NAME = "parent_name"
        private const val KEY_CHILDREN = "children"
        private const val KEY_PENDING_NAME = "pending_child_name"
        private const val KEY_PENDING_AGE = "pending_child_age"
        private const val KEY_NOTIFY_DRIFT = "notify_drift"
        private const val KEY_NOTIFICATIONS = "notifications"
        private const val KEY_SEEN_AT = "notifications_seen_at"
        private const val KEY_LATE_NIGHT = "late_night_"
        private const val KEY_HANDLED = "handled_"
        private const val LATE_NIGHT_DEFAULT = -2
        private const val LATE_NIGHT_OFF = -1
    }
}
