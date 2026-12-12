package ro.warren.app

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import ro.warren.crypto.WarrenKeys
import ro.warren.model.DailySummary
import ro.warren.model.ParentMessage
import ro.warren.model.RiskCategory
import ro.warren.model.Topic
import ro.warren.model.WarrenAlert
import ro.warren.transport.InMemoryTransport
import java.time.LocalDate

class SecureChannelTest {
    private val drift = ParentMessage.Alert(WarrenAlert.Drift(RiskCategory.BODY_IMAGE, 0.03, 0.32, 7, 1))
    private val report = ParentMessage.DailyReport(
        listOf(DailySummary(LocalDate.of(2026, 12, 12), 40, mapOf(RiskCategory.BODY_IMAGE to 13), mapOf(Topic.HUMOR to 5))),
    )

    @Test fun `parintele primeste exact ce a trimis copilul`() = runBlocking {
        val channel = SecureChannel(InMemoryTransport())
        channel.sendFromChild(report)
        channel.sendFromChild(drift)
        assertEquals(listOf(report, drift), channel.receiveOnParent(2))
    }

    @Test fun `in transport nu apare nimic lizibil`() = runBlocking {
        val envelope = SecureChannel(InMemoryTransport()).sendFromChild(drift)
        val seenByServer = String(envelope.ciphertext, Charsets.ISO_8859_1)
        listOf("WARREN", "BODY_IMAGE", "DRIFT", "0.32").forEach { assertFalse(it, seenByServer.contains(it)) }
    }

    @Test fun `doua perechi pe acelasi transport nu se amesteca`() = runBlocking {
        val transport = InMemoryTransport()
        val first = SecureChannel(transport)
        val second = SecureChannel(transport)
        first.sendFromChild(drift)
        second.sendFromChild(report)
        assertEquals(listOf(report), second.receiveOnParent(1))
        assertEquals(listOf(drift), first.receiveOnParent(1))
    }

    @Test fun `foloseste pairId si cheile salvate cand sunt date explicit`() = runBlocking {
        val keys = WarrenKeys.generate()
        val channel = SecureChannel(InMemoryTransport(), pairId = "pair-1", parentKeys = keys)
        val envelope = channel.sendFromChild(drift)
        assertEquals("pair-1", envelope.pairId)
        assertEquals(listOf(drift), channel.receiveOnParent(1))
    }
}
