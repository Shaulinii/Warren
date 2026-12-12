package ro.warren.transport

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.model.EncryptedEnvelope
import java.io.IOException
import java.util.Base64

/** Un releu fals, în memorie, care răspunde ca `server/relay`. */
private class FakeRelay : RelayHttp {
    val messages = mutableMapOf<String, MutableList<ByteArray>>()
    val joined = mutableSetOf<String>()
    var down = false

    override fun get(url: String): String {
        if (down) throw IOException("releu oprit")
        val pairId = url.substringAfter("/pairs/").substringBefore('/')
        return if (url.contains("/joined")) {
            if (pairId in joined) "yes" else "no"
        } else {
            val after = url.substringAfter("after=").toLong()
            messages[pairId].orEmpty().withIndex().filter { it.index + 1 > after }
                .joinToString("") { "${it.index + 1} ${Base64.getEncoder().encodeToString(it.value)}\n" }
        }
    }

    override fun post(url: String, body: ByteArray) {
        if (down) throw IOException("releu oprit")
        val pairId = url.substringAfter("/pairs/").substringBefore('/')
        if (url.endsWith("/joined")) joined += pairId else messages.getOrPut(pairId) { mutableListOf() } += body
    }
}

class RelayTransportTest {
    private val relay = FakeRelay()
    private val transport = RelayTransport("http://releu/", relay, pollMillis = 10)

    @Test fun `plicurile trimise ajung la parinte, doar pentru perechea lui`() = runBlocking {
        transport.send(EncryptedEnvelope("p1", byteArrayOf(1, 2)))
        transport.send(EncryptedEnvelope("p2", byteArrayOf(9)))
        transport.send(EncryptedEnvelope("p1", byteArrayOf(3)))

        val received = transport.receive("p1").take(2).toList()
        assertEquals(listOf("p1", "p1"), received.map { it.pairId })
        assertArrayEquals(byteArrayOf(1, 2), received[0].ciphertext)
        assertArrayEquals(byteArrayOf(3), received[1].ciphertext)
    }

    @Test fun `mesajele sosite mai tarziu sunt primite fara dubluri`() = runBlocking {
        transport.send(EncryptedEnvelope("p", byteArrayOf(1)))
        relay.down = true
        val pending = async(Dispatchers.Default) { transport.receive("p").take(2).toList() }
        delay(50)
        relay.down = false
        transport.send(EncryptedEnvelope("p", byteArrayOf(2)))
        assertEquals(listOf(1.toByte(), 2.toByte()), pending.await().map { it.ciphertext.single() })
    }

    @Test fun `parintele afla cand copilul a scanat codul`() = runBlocking {
        assertFalse(transport.isJoined("p"))
        transport.announceJoined("p")
        assertTrue(transport.isJoined("p"))
    }

    @Test fun `releul oprit inseamna ca nu stim inca`() = runBlocking {
        relay.down = true
        assertFalse(transport.isJoined("p"))
    }
}
