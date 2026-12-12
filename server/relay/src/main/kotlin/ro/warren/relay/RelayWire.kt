package ro.warren.relay

import java.util.Base64

/**
 * Formatul listei de mesaje trimise telefonului părintelui: câte un mesaj pe linie,
 * `id` și octeții criptați în Base64, despărțite de un spațiu. Fără JSON, fără dependențe.
 */
object RelayWire {
    fun encode(messages: List<StoredMessage>): String =
        messages.joinToString("") { "${it.id} ${Base64.getEncoder().encodeToString(it.ciphertext)}\n" }
}
