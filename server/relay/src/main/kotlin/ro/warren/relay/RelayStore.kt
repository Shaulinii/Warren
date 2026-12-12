package ro.warren.relay

/**
 * Ce ține releul în memorie, pe pereche: plicurile criptate și dacă telefonul copilului
 * a scanat codul. Nu vede niciodată conținutul: primește și dă înapoi octeți.
 *
 * Mesajele mai vechi de [maxPerPair] se șterg, ca releul să nu crească la nesfârșit.
 */
class RelayStore(private val maxPerPair: Int = 500) {
    private class Pair {
        var nextId = 1L
        val messages = ArrayDeque<StoredMessage>()
        var childJoined = false
    }

    private val pairs = HashMap<String, Pair>()

    @Synchronized
    fun add(pairId: String, ciphertext: ByteArray): Long {
        val pair = pairs.getOrPut(pairId) { Pair() }
        val message = StoredMessage(pair.nextId++, ciphertext)
        pair.messages.addLast(message)
        while (pair.messages.size > maxPerPair) pair.messages.removeFirst()
        return message.id
    }

    @Synchronized
    fun after(pairId: String, afterId: Long): List<StoredMessage> =
        pairs[pairId]?.messages?.filter { it.id > afterId }.orEmpty()

    @Synchronized
    fun markJoined(pairId: String) {
        pairs.getOrPut(pairId) { Pair() }.childJoined = true
    }

    @Synchronized
    fun isJoined(pairId: String): Boolean = pairs[pairId]?.childJoined == true

    @Synchronized
    fun stats(): String = "${pairs.size} perechi, ${pairs.values.sumOf { it.messages.size }} mesaje"
}

class StoredMessage(val id: Long, val ciphertext: ByteArray)
