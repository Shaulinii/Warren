package ro.warren.model

import kotlinx.coroutines.flow.Flow

/** Ce poate primi părintele de la telefonul copilului. Doar cifre și categorii. */
sealed interface ParentMessage {
    data class Alert(val alert: WarrenAlert) : ParentMessage
    data class DailyReport(val summaries: List<DailySummary>) : ParentMessage
}

/** Un mesaj criptat end-to-end. Serverul vede doar asta și nu îl poate citi. */
class EncryptedEnvelope(
    /** Identifică perechea părinte–copil, stabilită la asocierea prin QR. */
    val pairId: String,
    val ciphertext: ByteArray,
)

/** Criptarea end-to-end. Cheile sunt schimbate la asocierea prin QR. Implementarea e în `core:crypto`. */
interface E2eCipher {
    fun encrypt(plaintext: ByteArray): ByteArray
    fun decrypt(ciphertext: ByteArray): ByteArray
}

/** Transportul plicurilor criptate între telefoane. Implementarea e în `feature:transport`. */
interface AlertTransport {
    suspend fun send(envelope: EncryptedEnvelope)
    fun receive(pairId: String): Flow<EncryptedEnvelope>
}
