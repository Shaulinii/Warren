package ro.warren.relay

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.Executors

/**
 * Rutele releului. `{pairId}` e identificatorul perechii, schimbat prin QR.
 *
 * | Metodă | Cale                               | Ce face                                        |
 * |--------|------------------------------------|------------------------------------------------|
 * | POST   | /pairs/{pairId}/messages           | copilul trimite un plic criptat (corpul cererii) |
 * | GET    | /pairs/{pairId}/messages?after=N   | părintele ia plicurile cu id > N                |
 * | POST   | /pairs/{pairId}/joined             | copilul anunță că a scanat codul               |
 * | GET    | /pairs/{pairId}/joined             | părintele întreabă dacă a scanat: `yes` / `no`  |
 */
class RelayServer(private val store: RelayStore, port: Int) {
    private val server = HttpServer.create(InetSocketAddress("0.0.0.0", port), 0).apply {
        createContext("/pairs/") { exchange -> exchange.use { handle(it) } }
        createContext("/") { exchange -> exchange.use { respond(it, 200, "Warren relay: ${store.stats()}\n") } }
        executor = Executors.newFixedThreadPool(4)
    }

    val port: Int get() = server.address.port

    fun start() = server.start()

    fun stop() = server.stop(0)

    private fun handle(exchange: HttpExchange) {
        val parts = exchange.requestURI.path.trim('/').split('/')
        if (parts.size != 3 || parts[1].isBlank() || parts[1].length > 64) return respond(exchange, 404, "")
        val pairId = parts[1]
        val method = exchange.requestMethod
        when (parts[2]) {
            "messages" -> when (method) {
                "POST" -> {
                    val body = exchange.requestBody.readNBytes(MAX_BODY + 1)
                    if (body.isEmpty() || body.size > MAX_BODY) return respond(exchange, 400, "")
                    val id = store.add(pairId, body)
                    log("plic $id de ${body.size} octeți pentru ${pairId.take(8)}…")
                    respond(exchange, 201, "$id")
                }
                "GET" -> {
                    val after = query(exchange)["after"]?.toLongOrNull() ?: 0L
                    respond(exchange, 200, RelayWire.encode(store.after(pairId, after)))
                }
                else -> respond(exchange, 405, "")
            }
            "joined" -> when (method) {
                "POST" -> {
                    store.markJoined(pairId)
                    log("copilul a scanat codul pentru ${pairId.take(8)}…")
                    respond(exchange, 204, "")
                }
                "GET" -> respond(exchange, 200, if (store.isJoined(pairId)) "yes" else "no")
                else -> respond(exchange, 405, "")
            }
            else -> respond(exchange, 404, "")
        }
    }

    private fun query(exchange: HttpExchange): Map<String, String> =
        exchange.requestURI.rawQuery.orEmpty().split('&').mapNotNull {
            val (key, value) = it.split('=', limit = 2).takeIf { kv -> kv.size == 2 } ?: return@mapNotNull null
            key to value
        }.toMap()

    private fun respond(exchange: HttpExchange, status: Int, body: String) {
        val bytes = body.toByteArray()
        exchange.responseHeaders.add("Content-Type", "text/plain; charset=utf-8")
        if (status == 204) {
            exchange.sendResponseHeaders(204, -1)
        } else {
            exchange.sendResponseHeaders(status, if (bytes.isEmpty()) -1 else bytes.size.toLong())
            if (bytes.isNotEmpty()) exchange.responseBody.write(bytes)
        }
    }

    private fun log(message: String) = println("[releu] $message")

    companion object {
        /** Un raport zilnic criptat are câțiva kiloocteți. Mai mult de atât nu primim. */
        const val MAX_BODY = 64 * 1024
    }
}
