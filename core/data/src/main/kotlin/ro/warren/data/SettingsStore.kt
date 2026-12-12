package ro.warren.data

import android.content.Context
import ro.warren.model.ChildVisibility
import ro.warren.model.Role
import java.security.MessageDigest

/** Setările telefonului: rolul, PIN-ul părintelui, vârsta copilului, vizibilitatea. */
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

    /** Salvează doar hash-ul PIN-ului, niciodată PIN-ul în clar. */
    fun setParentPin(pin: String) = prefs.edit().putString(KEY_PIN, hash(pin)).apply()

    fun hasParentPin(): Boolean = prefs.contains(KEY_PIN)

    fun checkParentPin(pin: String): Boolean = prefs.getString(KEY_PIN, null) == hash(pin)

    /** Șterge tot: rolul, PIN-ul, vârsta, vizibilitatea. Telefonul se configurează din nou. */
    fun reset() = prefs.edit().clear().apply()

    private fun hash(pin: String): String =
        MessageDigest.getInstance("SHA-256").digest("warren:$pin".toByteArray())
            .joinToString("") { "%02x".format(it) }

    private companion object {
        const val KEY_ROLE = "role"
        const val KEY_AGE = "child_age"
        const val KEY_VISIBILITY = "visibility"
        const val KEY_PIN = "parent_pin_hash"
    }
}
