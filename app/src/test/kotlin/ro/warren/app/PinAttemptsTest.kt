package ro.warren.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinAttemptsTest {
    private var clock = 0L
    private val attempts = PinAttempts(maxAttempts = 3, lockMillis = 1_000, now = { clock })

    @Test fun `PIN corect trece`() = assertTrue(attempts.attempt { true })

    @Test fun `dupa prea multe greseli se blocheaza, chiar si cu PIN corect`() {
        repeat(3) { assertFalse(attempts.attempt { false }) }
        assertEquals(1_000, attempts.remainingLockMillis())
        assertFalse(attempts.attempt { true })
    }

    @Test fun `dupa ce trece blocarea, PIN-ul corect merge iar`() {
        repeat(3) { attempts.attempt { false } }
        clock += 1_000
        assertEquals(0, attempts.remainingLockMillis())
        assertTrue(attempts.attempt { true })
    }

    @Test fun `un PIN corect reseteaza numaratoarea`() {
        repeat(2) { attempts.attempt { false } }
        attempts.attempt { true }
        repeat(2) { attempts.attempt { false } }
        assertEquals(0, attempts.remainingLockMillis())
    }

    @Test fun `cat e blocat nu verifica deloc PIN-ul`() {
        repeat(3) { attempts.attempt { false } }
        var checked = false
        attempts.attempt { checked = true; true }
        assertFalse(checked)
    }
}
