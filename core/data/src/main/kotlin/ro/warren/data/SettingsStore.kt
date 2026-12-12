package ro.warren.data

import android.content.Context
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

    /** Momentul ultimei notificări trimise pentru cheia [key], în milisecunde de la epoch. */
    fun lastNotifiedAt(key: String): Long? =
        prefs.getLong("$PREFIX_NOTIF_AT$key", -1L).takeIf { it >= 0L }

    /** Ultimul procent de derivă notificat pentru cheia [key], dacă există. */
    fun lastNotifiedShare(key: String): Double? =
        prefs.getString("$PREFIX_NOTIF_SHARE$key", null)?.toDoubleOrNull()

    /** Salvează momentul și, opțional, procentul ultimei notificări pentru [key]. */
    fun recordNotified(key: String, atMillis: Long, share: Double? = null) {
        prefs.edit().apply {
            putLong("$PREFIX_NOTIF_AT$key", atMillis)
            if (share != null) putString("$PREFIX_NOTIF_SHARE$key", share.toString())
        }.apply()
    }

    /** Semnalele grave cu timestamp <= această valoare au fost confirmate/închise de părinte. */
    var dismissedSevereBeforeMillis: Long
        get() = prefs.getLong(KEY_DISMISSED_SEVERE_BEFORE, 0L)
        set(value) = prefs.edit().putLong(KEY_DISMISSED_SEVERE_BEFORE, value).apply()

    /** Lista copiilor asociați pe telefonul părintelui (cu migrare automată din modul cu un singur copil). */
    val pairedChildren: List<PairedChild>
        get() {
            val raw = prefs.getString(KEY_PAIRED_CHILDREN, null)
            if (raw != null) return PairedChildCodec.decode(raw)
            val legacyId = pairId
            return if (role == Role.PARENT && legacyId != null) {
                listOf(PairedChild(legacyId, "Copil 1"))
            } else {
                emptyList()
            }
        }

    /** Copilul selectat activ pe tabloul părintelui. */
    var activeChildPairId: String?
        get() {
            val stored = prefs.getString(KEY_ACTIVE_CHILD_PAIR_ID, null)
            val list = pairedChildren
            return stored?.takeIf { id -> list.any { it.pairId == id } }
                ?: list.firstOrNull()?.pairId
                ?: pairId
        }
        set(value) {
            prefs.edit().apply {
                if (value == null) remove(KEY_ACTIVE_CHILD_PAIR_ID) else putString(KEY_ACTIVE_CHILD_PAIR_ID, value)
            }.apply()
        }

    /** Adaugă sau actualizează un copil asociat și îl selectează ca profil activ. */
    fun addPairedChild(pairId: String, name: String) {
        val current = pairedChildren
        val cleanName = name.trim().ifBlank { "Copil ${current.size + 1}" }
        val updated = current.filterNot { it.pairId == pairId } + PairedChild(pairId, cleanName)
        prefs.edit().putString(KEY_PAIRED_CHILDREN, PairedChildCodec.encode(updated)).apply()
        activeChildPairId = pairId
        this.pairId = pairId
    }

    /** Schimbă numele afișat pentru un copil asociat. */
    fun renamePairedChild(pairId: String, newName: String) {
        val clean = newName.trim().takeIf { it.isNotEmpty() } ?: return
        val updated = pairedChildren.map { if (it.pairId == pairId) it.copy(name = clean) else it }
        prefs.edit().putString(KEY_PAIRED_CHILDREN, PairedChildCodec.encode(updated)).apply()
    }

    /** Elimină profilul și codul QR al unui copil asociat. */
    fun removePairedChild(pairId: String) {
        val updated = pairedChildren.filterNot { it.pairId == pairId }
        prefs.edit().putString(KEY_PAIRED_CHILDREN, PairedChildCodec.encode(updated)).apply()
        val nextId = updated.firstOrNull()?.pairId
        if (activeChildPairId == pairId || nextId == null) {
            activeChildPairId = nextId
        }
        this.pairId = nextId
    }

    fun dismissedSevereBefore(pairId: String): Long =
        prefs.getLong("$PREFIX_DISMISSED_SEVERE$pairId", dismissedSevereBeforeMillis)

    fun setDismissedSevereBefore(pairId: String, millis: Long) {
        prefs.edit().putLong("$PREFIX_DISMISSED_SEVERE$pairId", millis).apply()
    }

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
        const val KEY_AI_ENABLED = "ai_enabled"
        const val KEY_PIN = "parent_pin_hash"
        const val KEY_PAIR_ID = "pair_id"
        const val KEY_PENDING_PAIR_ID = "pending_pair_id"
        const val KEY_PEER_PUBLIC_KEY = "peer_public_key"
        const val KEY_OWN_PUBLIC_KEY = "own_public_key"
        const val KEY_OWN_PRIVATE_KEY = "own_private_key"
        const val PREFIX_NOTIF_AT = "notif_at_"
        const val PREFIX_NOTIF_SHARE = "notif_share_"
        const val KEY_DISMISSED_SEVERE_BEFORE = "dismissed_severe_before_millis"
        const val KEY_PAIRED_CHILDREN = "paired_children"
        const val KEY_ACTIVE_CHILD_PAIR_ID = "active_child_pair_id"
        const val PREFIX_DISMISSED_SEVERE = "dismissed_severe_"
    }
}
