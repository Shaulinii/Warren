package ro.warren.data

import android.content.Context
import ro.warren.model.AgeTier
import ro.warren.model.ChildMood
import ro.warren.model.ChildVisibility
import ro.warren.model.Role
import java.security.MessageDigest
import java.util.Base64

/** Setările telefonului: rolul, PIN-ul părintelui, vârsta copilului, vizibilitatea și datele perechii QR. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("warren_settings", Context.MODE_PRIVATE)

    var role: Role?
        get() = prefs.getString(KEY_ROLE, null)?.let(Role::valueOf)
        set(value) = prefs.edit().putString(KEY_ROLE, value?.name).apply()

    var childAge: Int?
        get() = prefs.getInt(KEY_AGE, -1).takeIf { it > 0 }
        set(value) = prefs.edit().putInt(KEY_AGE, value ?: -1).apply()

    /** Designul aplicației copilului, după vârsta primită prin QR. */
    val ageTier: AgeTier
        get() = AgeTier.fromAge(childAge)

    /** Când a ajuns ultima oară un mesaj la releu de pe acest telefon. 0 dacă niciodată. Arătat copilului. */
    var lastSentAtMillis: Long
        get() = prefs.getLong(KEY_LAST_SENT, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_SENT, value).apply()

    /** Starea aleasă de copil azi. Rămâne pe telefon; pleacă doar dacă o trimite el. */
    var mood: ChildMood?
        get() = prefs.getString(KEY_MOOD, null)?.let { runCatching { ChildMood.valueOf(it) }.getOrNull() }
            ?.takeIf { prefs.getLong(KEY_MOOD_DAY, -1) == java.time.LocalDate.now().toEpochDay() }
        set(value) = prefs.edit().putString(KEY_MOOD, value?.name)
            .putLong(KEY_MOOD_DAY, java.time.LocalDate.now().toEpochDay()).apply()

    var visibility: ChildVisibility
        get() = prefs.getString(KEY_VISIBILITY, null)?.let(ChildVisibility::valueOf)
            ?: childAge?.let(ChildVisibility::defaultForAge)
            ?: ChildVisibility.MINIMAL
        set(value) = prefs.edit().putString(KEY_VISIBILITY, value.name).apply()

    /** Analiza AI pe telefonul copilului. Pornită doar de părinte, din setările cu PIN. */
    var aiEnabled: Boolean
        get() = prefs.getBoolean(KEY_AI_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_AI_ENABLED, value).apply()

    /** Identificatorul perechii confirmate; prezența lui marchează telefonul ca asociat. */
    var pairId: String?
        get() = prefs.getString(KEY_PAIR_ID, null)
        set(value) {
            prefs.edit().apply {
                if (value == null) remove(KEY_PAIR_ID) else putString(KEY_PAIR_ID, value)
            }.apply()
        }

    val isPaired: Boolean
        get() = pairId != null

    /**
     * Identificatorul generat de părinte și afișat în QR înainte ca acesta să confirme scanarea.
     * Este separat de [pairId] ca [isPaired] să nu devină true înainte de confirmare,
     * dar redeschiderea aplicației să afișeze același cod QR.
     */
    var pendingPairId: String?
        get() = prefs.getString(KEY_PENDING_PAIR_ID, null)
        set(value) {
            prefs.edit().apply {
                if (value == null) remove(KEY_PENDING_PAIR_ID) else putString(KEY_PENDING_PAIR_ID, value)
            }.apply()
        }

    /** Cheia publică a părintelui primită prin QR; salvată doar pe telefonul copilului. */
    var peerPublicKey: ByteArray?
        get() = getBytes(KEY_PEER_PUBLIC_KEY)
        set(value) = putBytes(KEY_PEER_PUBLIC_KEY, value)

    /** Cheia publică proprie a părintelui, inclusă în codul QR generat de el. */
    var ownPublicKey: ByteArray?
        get() = getBytes(KEY_OWN_PUBLIC_KEY)
        set(value) = putBytes(KEY_OWN_PUBLIC_KEY, value)

    /**
     * Cheia privată proprie a părintelui; nu pleacă niciodată de pe telefon și nu apare în QR.
     * Pentru hackathon stă în SharedPreferences (MODE_PRIVATE); mutarea în Android Keystore e un pas ulterior.
     */
    var ownPrivateKey: ByteArray?
        get() = getBytes(KEY_OWN_PRIVATE_KEY)
        set(value) = putBytes(KEY_OWN_PRIVATE_KEY, value)

    /** Salvează doar hash-ul PIN-ului, niciodată PIN-ul în clar. */
    fun setParentPin(pin: String) = prefs.edit().putString(KEY_PIN, hash(pin)).apply()

    fun hasParentPin(): Boolean = prefs.contains(KEY_PIN)

    fun checkParentPin(pin: String): Boolean = prefs.getString(KEY_PIN, null) == hash(pin)

    /** Șterge tot: rolul, PIN-ul, vârsta, vizibilitatea și datele perechii. Telefonul se configurează din nou. */
    fun reset() = prefs.edit().clear().apply()

    private fun getBytes(key: String): ByteArray? =
        prefs.getString(key, null)?.let { runCatching { Base64.getDecoder().decode(it) }.getOrNull() }

    private fun putBytes(key: String, value: ByteArray?) {
        prefs.edit().apply {
            if (value == null) remove(key) else putString(key, Base64.getEncoder().encodeToString(value))
        }.apply()
    }

    private fun hash(pin: String): String =
        MessageDigest.getInstance("SHA-256").digest("warren:$pin".toByteArray())
            .joinToString("") { "%02x".format(it) }

    private companion object {
        const val KEY_ROLE = "role"
        const val KEY_AGE = "child_age"
        const val KEY_VISIBILITY = "visibility"
        const val KEY_LAST_SENT = "last_sent_at"
        const val KEY_MOOD = "mood"
        const val KEY_MOOD_DAY = "mood_day"
        const val KEY_AI_ENABLED = "ai_enabled"
        const val KEY_PIN = "parent_pin_hash"
        const val KEY_PAIR_ID = "pair_id"
        const val KEY_PENDING_PAIR_ID = "pending_pair_id"
        const val KEY_PEER_PUBLIC_KEY = "peer_public_key"
        const val KEY_OWN_PUBLIC_KEY = "own_public_key"
        const val KEY_OWN_PRIVATE_KEY = "own_private_key"
    }
}
