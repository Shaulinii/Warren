package ro.warren.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import ro.warren.model.RiskCategory
import ro.warren.model.WarrenAlert

class NotificationPolicyTest {
    private class InMemoryHistory : NotificationHistory {
        private val times = mutableMapOf<String, Long>()
        private val shares = mutableMapOf<String, Double>()

        override fun lastNotifiedAt(key: String): Long? = times[key]
        override fun lastNotifiedShare(key: String): Double? = shares[key]
        override fun recordNotified(key: String, atMillis: Long, share: Double?) {
            times[key] = atMillis
            if (share != null) shares[key] = share
        }
    }

    private var clock = 10_000_000L
    private val policy = NotificationPolicy(
        history = InMemoryHistory(),
        now = { clock },
    )

    private fun drift(category: RiskCategory, share: Double) = WarrenAlert.Drift(
        category = category,
        baselineShare = 0.05,
        currentShare = share,
        sustainedDays = 3,
        createdAtMillis = clock,
    )

    @Test
    fun `prima alerta de deriva notifica, iar urmatoarele in 24h sunt ignorate`() {
        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(drift(RiskCategory.BODY_IMAGE, 0.30)))

        clock += 60_000L
        assertEquals(NotificationDecision.SKIP, policy.evaluate(drift(RiskCategory.BODY_IMAGE, 0.32)))

        clock += 12L * 60 * 60 * 1000
        assertEquals(NotificationDecision.SKIP, policy.evaluate(drift(RiskCategory.BODY_IMAGE, 0.35)))
    }

    @Test
    fun `deriva pe alta categorie notifica separat`() {
        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(drift(RiskCategory.BODY_IMAGE, 0.30)))
        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(drift(RiskCategory.GAMBLING, 0.25)))
    }

    @Test
    fun `dupa 24 de ore aceeasi categorie de deriva notifica din nou`() {
        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(drift(RiskCategory.BODY_IMAGE, 0.30)))

        clock += NotificationPolicy.DEFAULT_DRIFT_COOLDOWN_MS
        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(drift(RiskCategory.BODY_IMAGE, 0.31)))
    }

    @Test
    fun `cresterea semnificativa in 24h actualizeaza notificarea silentios fara a reseta cooldown-ul`() {
        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(drift(RiskCategory.BODY_IMAGE, 0.30)))

        clock += 2L * 60 * 60 * 1000
        assertEquals(NotificationDecision.UPDATE_SILENTLY, policy.evaluate(drift(RiskCategory.BODY_IMAGE, 0.42)))

        clock += 60_000L
        assertEquals(NotificationDecision.SKIP, policy.evaluate(drift(RiskCategory.BODY_IMAGE, 0.45)))

        // La 24h de la prima notificare (nu de la actualizarea silențioasă), notifică din nou.
        clock += 22L * 60 * 60 * 1000
        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(drift(RiskCategory.BODY_IMAGE, 0.45)))
    }

    @Test
    fun `semnalul grav notifica imediat si respecta cooldown de 10 minute pe categorie`() {
        val first = WarrenAlert.SevereSignal(RiskCategory.SELF_HARM, clock)
        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(first))

        clock += 5L * 60 * 1000
        assertEquals(NotificationDecision.SKIP, policy.evaluate(WarrenAlert.SevereSignal(RiskCategory.SELF_HARM, clock)))

        // Altă categorie de semnal grav nu e blocată.
        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(WarrenAlert.SevereSignal(RiskCategory.VIOLENCE, clock)))

        clock += 5L * 60 * 1000
        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(WarrenAlert.SevereSignal(RiskCategory.SELF_HARM, clock)))
    }

    @Test
    fun `alertele vechi retrimise de releu sunt ignorate`() {
        val staleDrift = WarrenAlert.Drift(
            category = RiskCategory.BODY_IMAGE,
            baselineShare = 0.05,
            currentShare = 0.30,
            sustainedDays = 3,
            createdAtMillis = clock - NotificationPolicy.DEFAULT_MAX_ALERT_AGE_MS - 1_000L,
        )
        assertEquals(NotificationDecision.SKIP, policy.evaluate(staleDrift))
    }

    @Test
    fun `id-ul notificarii e stabil pe categorie si diferit intre deriva si semnal grav`() {
        val d1 = drift(RiskCategory.BODY_IMAGE, 0.30)
        val d2 = drift(RiskCategory.BODY_IMAGE, 0.45)
        val s1 = WarrenAlert.SevereSignal(RiskCategory.BODY_IMAGE, clock)

        assertEquals(NotificationPolicy.notificationIdFor(d1), NotificationPolicy.notificationIdFor(d2))
        assertNotEquals(NotificationPolicy.notificationIdFor(d1), NotificationPolicy.notificationIdFor(s1))
    }

    @Test
    fun `doi copii diferiti au cooldown si id-uri de notificare independente`() {
        val alert = drift(RiskCategory.BODY_IMAGE, 0.30)

        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(alert, scopeKey = "pair-ana"))
        assertEquals(NotificationDecision.NOTIFY, policy.evaluate(alert, scopeKey = "pair-matei"))
        assertEquals(NotificationDecision.SKIP, policy.evaluate(alert, scopeKey = "pair-ana"))
        assertNotEquals(
            NotificationPolicy.notificationIdFor(alert, scopeKey = "pair-ana"),
            NotificationPolicy.notificationIdFor(alert, scopeKey = "pair-matei"),
        )
    }
}
