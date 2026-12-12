package ro.warren.collector

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Verifică și pornește serviciul de accesibilitate. */
object CollectorStatus {
    private val runningState = MutableStateFlow(false)

    /**
     * Serviciul chiar rulează în procesul nostru. După o reinstalare, Android poate lăsa Warren
     * bifat în setări, dar oprit; de aceea ne uităm la serviciu, nu doar la setare.
     */
    val running: StateFlow<Boolean> = runningState.asStateFlow()

    internal fun markRunning(value: Boolean) {
        runningState.value = value
    }

    /** Warren e bifat în setările de accesibilitate. Nu garantează că serviciul și rulează: vezi [running]. */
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
