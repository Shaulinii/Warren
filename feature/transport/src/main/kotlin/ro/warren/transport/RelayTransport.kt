package ro.warren.transport

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import ro.warren.model.AlertTransport
import ro.warren.model.EncryptedEnvelope
import java.io.IOException
import java.util.Base64

/**
 * Transportul prin serverul-releu (`server/relay`). Trimite și primește doar plicuri criptate:
 * releul nu are cheile, deci nu poate citi nimic.
 *
 * - copilul: [send] face `POST /pairs/{pairId}/messages`;
 * - părintele: [receive] întreabă releul la fiecare [pollMillis] de mesajele noi.
 *
 * Tot aici e și confirmarea asocierii: copilul anunță că a scanat codul ([announceJoined]),
 * iar telefonul părintelui verifică ([isJoined]), ca părintele să nu mai apese nimic.
 */
class RelayTransport(
    baseUrl: String,
    private val http: RelayHttp = UrlConnectionHttp(),
    private val pollMillis: Long = 2_000,
) : AlertTransport {
    private val base = baseUrl.trimEnd('/')

    override suspend fun send(envelope: EncryptedEnvelope) = io {
        http.post("${pair(envelope.pairId)}/messages", envelope.ciphertext)
    }

    /**
     * Toate plicurile perechii, de la primul păstrat de releu, apoi cele noi pe măsură ce sosesc.
     * Dacă releul nu răspunde, mai încearcă la următoarea tură. Fluxul nu se termină singur.
     */
    override fun receive(pairId: String): Flow<EncryptedEnvelope> = flow {
        var after = 0L
        while (true) {
            val lines = try {
                http.get("${pair(pairId)}/messages?after=$after").lineSequence().filter { it.isNotBlank() }.toList()
            } catch (_: IOException) {
                emptyList()
            }
            for (line in lines) {
                val (id, data) = line.split(' ', limit = 2).takeIf { it.size == 2 } ?: continue
                val ciphertext = runCatching { Base64.getDecoder().decode(data) }.getOrNull() ?: continue
                after = maxOf(after, id.toLongOrNull() ?: continue)
                emit(EncryptedEnvelope(pairId, ciphertext))
            }
            delay(pollMillis)
        }
    }.flowOn(Dispatchers.IO)

    /** Pe telefonul copilului, după scanare. Aruncă [IOException] dacă releul nu răspunde. */
    suspend fun announceJoined(pairId: String) = io { http.post("${pair(pairId)}/joined", ByteArray(0)) }

    /** Pe telefonul părintelui: a scanat copilul codul? `false` și când releul nu răspunde. */
    suspend fun isJoined(pairId: String): Boolean = io {
        try {
            http.get("${pair(pairId)}/joined").trim() == "yes"
        } catch (_: IOException) {
            false
        }
    }

    private fun pair(pairId: String) = "$base/pairs/$pairId"

    private suspend fun <T> io(block: () -> T): T = withContext(Dispatchers.IO) { block() }
}
