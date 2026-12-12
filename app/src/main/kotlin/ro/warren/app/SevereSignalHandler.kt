package ro.warren.app

import android.content.Context
import android.util.Log
import ro.warren.model.WarrenAlert

/**
 * Ce se întâmplă la un semnal grav pe telefonul copilului:
 * se deschide ecranul de criză (peste TikTok) și alerta pleacă spre părinte.
 *
 * Serviciul de accesibilitate activ permite aplicației să deschidă ecranul din fundal.
 * Ca să nu-l bombardăm pe copil, ecranul apare cel mult o dată la [cooldownMillis].
 */
class SevereSignalHandler(
    private val context: Context,
    private val cooldownMillis: Long = 10 * 60 * 1000L,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private var lastShownAt = Long.MIN_VALUE / 2

    @Synchronized
    fun handle(alert: WarrenAlert.SevereSignal, force: Boolean = false) {
        Log.w("Warren", "Semnal grav: ${alert.category}")
        // TODO: trimite alerta criptată părintelui (ParentMessage.Alert → E2eCipher → AlertTransport).
        if (!force && now() - lastShownAt < cooldownMillis) return
        lastShownAt = now()
        context.startActivity(CrisisActivity.intent(context))
    }
}
