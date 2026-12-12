package ro.warren.collector

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings

/** Verifică și pornește serviciul de accesibilitate. */
object CollectorStatus {
    fun isEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        val ours = ComponentName(context, WarrenAccessibilityService::class.java).flattenToString()
        return enabled.split(':').any { it.equals(ours, ignoreCase = true) }
    }

    /** Deschide setările de accesibilitate, unde utilizatorul pornește Warren. */
    fun openSettings(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
