package ro.warren.app

/**
 * Numără încercările greșite de PIN. După [maxAttempts] greșeli la rând,
 * blochează tastatura [lockMillis], ca un copil să nu poată încerca toate cele 10.000 de combinații.
 */
class PinAttempts(
    private val maxAttempts: Int = 5,
    private val lockMillis: Long = 30_000,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private var failures = 0
    private var lockedUntil = 0L

    /** Câte milisecunde mai e blocat, 0 dacă nu e blocat. */
    fun remainingLockMillis(): Long = (lockedUntil - now()).coerceAtLeast(0)

    /** Întoarce true dacă PIN-ul e corect. Cât e blocat, refuză fără să verifice. */
    fun attempt(check: () -> Boolean): Boolean {
        if (remainingLockMillis() > 0) return false
        if (check()) {
            failures = 0
            return true
        }
        failures++
        if (failures >= maxAttempts) {
            failures = 0
            lockedUntil = now() + lockMillis
        }
        return false
    }
}
