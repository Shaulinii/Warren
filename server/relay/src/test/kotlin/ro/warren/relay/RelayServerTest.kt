package ro.warren.relay

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertArrayEquals
import org.junit.Test
import java.net.HttpURLConnection
import java.net.URI
import java.util.Base64

class RelayServerTest {
    private val server = RelayServer(RelayStore(), 0).also { it.start() }
    private val base = "http://127.0.0.1:${server.port}"

    @After fun stop() = server.stop()

    private fun call(method: String, path: String, body: ByteArray? = null): Pair<Int, String> {
        val connection = URI("$base$path").toURL().openConnection() as HttpURLConnection
        connection.requestMethod = method
        if (body != null) {
            connection.doOutput = true
            connection.outputStream.use { it.write(body) }
        }
        val status = connection.responseCode
        val text = (if (status < 400) connection.inputStream else connection.errorStream)?.use { it.readBytes().decodeToString() }.orEmpty()
        return status to text
    }

    @Test fun `mesajele trimise se primesc in ordine, doar cele noi`() {
        assertEquals(201, call("POST", "/pairs/p1/messages", byteArrayOf(1, 2, 3)).first)
        assertEquals(201, call("POST", "/pairs/p1/messages", byteArrayOf(4, 5)).first)

        val all = call("GET", "/pairs/p1/messages?after=0").second.lines().filter { it.isNotBlank() }
        assertEquals(2, all.size)
        val (id, data) = all[1].split(' ')
        assertEquals("2", id)
        assertArrayEquals(byteArrayOf(4, 5), Base64.getDecoder().decode(data))

        val newer = call("GET", "/pairs/p1/messages?after=1").second.lines().filter { it.isNotBlank() }
        assertEquals(1, newer.size)
    }

    @Test fun `perechile nu se amesteca`() {
        call("POST", "/pairs/a/messages", byteArrayOf(1))
        assertEquals("", call("GET", "/pairs/b/messages?after=0").second)
    }

    @Test fun `parintele afla cand copilul a scanat codul`() {
        assertEquals("no", call("GET", "/pairs/p/joined").second)
        assertEquals(204, call("POST", "/pairs/p/joined").first)
        assertEquals("yes", call("GET", "/pairs/p/joined").second)
    }

    @Test fun `corp gol sau cale gresita sunt refuzate`() {
        assertEquals(400, call("POST", "/pairs/p/messages", ByteArray(0)).first)
        assertEquals(404, call("GET", "/pairs/p/altceva").first)
    }

    @Test fun `releul pastreaza cel mult maxPerPair mesaje`() {
        val store = RelayStore(maxPerPair = 2)
        repeat(5) { store.add("p", byteArrayOf(it.toByte())) }
        assertEquals(listOf(4L, 5L), store.after("p", 0).map { it.id })
    }
}
