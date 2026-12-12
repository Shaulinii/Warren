package ro.warren.transport

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

/** Cele două cereri de care are nevoie releul. Separat, ca testele să poată pune un fals în loc. */
interface RelayHttp {
    /** Întoarce corpul răspunsului. Aruncă [IOException] dacă releul nu răspunde sau răspunde cu eroare. */
    fun get(url: String): String

    fun post(url: String, body: ByteArray)
}

/** Implementarea reală, cu `HttpURLConnection` din JDK (merge și pe Android). */
class UrlConnectionHttp(private val timeoutMillis: Int = 5_000) : RelayHttp {
    override fun get(url: String): String = open(url, "GET").use { it.inputStream.readBytes().decodeToString() }

    override fun post(url: String, body: ByteArray) {
        open(url, "POST") { connection ->
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/octet-stream")
            connection.outputStream.use { it.write(body) }
        }.use { }
    }

    private fun open(url: String, method: String, prepare: (HttpURLConnection) -> Unit = {}): Response {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        connection.requestMethod = method
        connection.connectTimeout = timeoutMillis
        connection.readTimeout = timeoutMillis
        prepare(connection)
        val status = connection.responseCode
        if (status !in 200..299) {
            connection.disconnect()
            throw IOException("Releul a răspuns $status la $method $url")
        }
        return Response(connection)
    }

    private class Response(private val connection: HttpURLConnection) : AutoCloseable {
        val inputStream get() = connection.inputStream
        override fun close() = connection.disconnect()
    }
}
