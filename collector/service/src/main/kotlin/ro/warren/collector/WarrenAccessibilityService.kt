package ro.warren.collector

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent

/**
 * Citește textul postărilor din aplicațiile din `res/xml/warren_accessibility.xml`.
 *
 * Fluxul: eveniment de ecran → așteptăm să se oprească derularea → copie text a ecranului
 * → parserul platformei → [CollectorHost.contentSink].
 *
 * Serviciul nu știe nimic despre TikTok sau YouTube: toată logica de platformă e în parsere.
 */
class WarrenAccessibilityService : AccessibilityService() {

    private val host: CollectorHost get() = application as CollectorHost
    private val handler = Handler(Looper.getMainLooper())
    private val parseRunnable = Runnable { parseCurrentScreen() }

    private var pendingPackage: String? = null
    private var pendingSince = 0L
    private var lastFingerprint: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        CollectorStatus.markRunning(true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val pkg = event.packageName?.toString() ?: return
        if (host.parsers.none { pkg in it.packageNames }) return

        // Ecranul se schimbă de zeci de ori pe secundă cât rulează un video.
        // Citim când se liniștește (DEBOUNCE_MS), dar măcar o dată la MAX_WAIT_MS.
        val now = SystemClock.uptimeMillis()
        if (pendingPackage == null) pendingSince = now
        pendingPackage = pkg
        handler.removeCallbacks(parseRunnable)
        if (now - pendingSince >= MAX_WAIT_MS) parseCurrentScreen()
        else handler.postDelayed(parseRunnable, DEBOUNCE_MS)
    }

    private fun parseCurrentScreen() {
        val pkg = pendingPackage ?: return
        pendingPackage = null
        val parser = host.parsers.firstOrNull { pkg in it.packageNames } ?: return
        val root = rootInActiveWindow ?: return
        val screen = ScreenSnapshot.capture(root) ?: return

        if (host.dumpScreens) {
            Log.d(TAG_TREE, "──── $pkg ────")
            screen.dump().lineSequence().forEach { if (it.isNotBlank()) Log.d(TAG_TREE, it) }
        }

        val item = runCatching { parser.parse(screen, System.currentTimeMillis()) }
            .onFailure { Log.w(TAG, "Parserul ${parser.platform} a aruncat o excepție", it) }
            .getOrNull() ?: return

        // Același video rămâne pe ecran mai multe secunde: îl trimitem o singură dată.
        if (item.fingerprint == lastFingerprint) return
        lastFingerprint = item.fingerprint

        Log.i(TAG, "${item.platform} ${item.creator} | ${item.description} | #${item.hashtags.joinToString(" #")}")
        host.contentSink.submit(item)
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        CollectorStatus.markRunning(false)
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        CollectorStatus.markRunning(false)
        handler.removeCallbacks(parseRunnable)
        super.onDestroy()
    }

    companion object {
        const val TAG = "WarrenCollector"
        const val TAG_TREE = "WarrenTree"
        private const val DEBOUNCE_MS = 400L
        private const val MAX_WAIT_MS = 1_500L
    }
}
