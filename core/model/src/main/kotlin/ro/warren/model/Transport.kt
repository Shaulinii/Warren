package ro.warren.model

import kotlinx.coroutines.flow.Flow

/** Ce poate primi părintele de la telefonul copilului. Doar cifre și categorii. */
sealed interface ParentMessage {
    data class Alert(val alert: WarrenAlert) : ParentMessage
    data class DailyReport(val summaries: List<DailySummary>) : ParentMessage

    /**
     * Copilul a apăsat el însuși un buton: cere ajutor, vrea să vorbească sau își împarte starea.
     * Pleacă doar când copilul alege, nu automat. [mood] e completat doar pentru [ChildRequestKind.MOOD].
     */
    data class ChildRequest(
        val kind: ChildRequestKind,
        val createdAtMillis: Long,
        val mood: ChildMood? = null,
    ) : ParentMessage
}

/** Ce poate cere copilul din aplicația lui. */
enum class ChildRequestKind {
    /** „Am nevoie de ajutor”: ajunge la părinte ca notificare urgentă. */
    HELP,
    /** „Vreau să vorbim”: o rugăminte liniștită, fără urgență. */
    TALK,
    /** Copilul a ales să-i arate părintelui cum se simte azi. */
    MOOD,
}

/** Starea aleasă de copil. Rămâne pe telefonul lui, dacă nu alege să o trimită. */
enum class ChildMood { GREAT, GOOD, OK, SAD, ANGRY }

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
