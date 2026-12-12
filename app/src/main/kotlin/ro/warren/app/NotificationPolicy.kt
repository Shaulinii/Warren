package ro.warren.app

import ro.warren.model.WarrenAlert

enum class NotificationDecision {
    SKIP,
    NOTIFY,
    UPDATE_SILENTLY,
}

/** Stocare minimă pentru istoricul notificărilor trimise părintelui. */
interface NotificationHistory {
    fun lastNotifiedAt(key: String): Long?
    fun lastNotifiedShare(key: String): Double?
    fun recordNotified(key: String, atMillis: Long, share: Double? = null)
}

/**
 * Decide dacă o alertă primită prin releu trebuie să sune pe telefonul părintelui,
 * să actualizeze tăcut notificarea existentă sau să fie ignorată.
 *
 * - Derivǎ: cel mult o notificare pe zi (24h) per categorie; dacă procentul crește cu ≥10%
 *   în același interval, actualizează tăcut textul fără să reseteze cooldown-ul.
 * - Semnal grav: imediat, cu cooldown de 10 minute per categorie.
 * - Releu: alertele mai vechi de 2 minute (retrimise la reconectare) sunt ignorate.
 */
class NotificationPolicy(
    private val history: NotificationHistory,
    private val driftCooldownMillis: Long = DEFAULT_DRIFT_COOLDOWN_MS,
    private val severeCooldownMillis: Long = DEFAULT_SEVERE_COOLDOWN_MS,
    private val maxAlertAgeMillis: Long = DEFAULT_MAX_ALERT_AGE_MS,
    private val silentUpdateDelta: Double = 0.10,
    private val now: () -> Long = System::currentTimeMillis,
) {
    fun evaluate(alert: WarrenAlert, scopeKey: String = ""): NotificationDecision {
        val currentTime = now()
        if (currentTime - alert.createdAtMillis > maxAlertAgeMillis) {
            return NotificationDecision.SKIP
        }

        val prefix = if (scopeKey.isNotBlank()) "$scopeKey:" else ""
        val (key, cooldown) = when (alert) {
            is WarrenAlert.Drift -> "${prefix}drift:${alert.category.name}" to driftCooldownMillis
            is WarrenAlert.SevereSignal -> "${prefix}severe:${alert.category.name}" to severeCooldownMillis
        }

        val lastAt = history.lastNotifiedAt(key)
        if (lastAt == null || currentTime - lastAt >= cooldown) {
            history.recordNotified(key, currentTime, (alert as? WarrenAlert.Drift)?.currentShare)
            return NotificationDecision.NOTIFY
        }

        if (alert is WarrenAlert.Drift) {
            val lastShare = history.lastNotifiedShare(key) ?: 0.0
            if (alert.currentShare - lastShare >= silentUpdateDelta) {
                // Păstrăm `lastAt` inițial ca să nu resetăm cooldown-ul de 24h.
                history.recordNotified(key, lastAt, alert.currentShare)
                return NotificationDecision.UPDATE_SILENTLY
            }
        }

        return NotificationDecision.SKIP
    }

    companion object {
        const val DEFAULT_DRIFT_COOLDOWN_MS = 24L * 60 * 60 * 1000
        const val DEFAULT_SEVERE_COOLDOWN_MS = 10L * 60 * 1000
        const val DEFAULT_MAX_ALERT_AGE_MS = 2L * 60 * 1000

        /** ID fix pe tip de alertă, categorie și copil ([scopeKey]), ca profilurile să nu se suprascrie între ele. */
        fun notificationIdFor(alert: WarrenAlert, scopeKey: String = ""): Int {
            val base = when (alert) {
                is WarrenAlert.Drift -> 1_000 + alert.category.ordinal
                is WarrenAlert.SevereSignal -> 2_000 + alert.category.ordinal
            }
            return if (scopeKey.isBlank()) base else 31 * scopeKey.hashCode() + base
        }
    }
}
