package ro.warren.app

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import ro.warren.crypto.EciesCipher
import ro.warren.crypto.WarrenKeys
import ro.warren.model.AlertTransport
import ro.warren.model.EncryptedEnvelope
import ro.warren.model.ParentMessage
import ro.warren.transport.ParentMessageCodec
import java.util.UUID

/**
 * Canalul criptat dintre telefonul copilului și cel al părintelui, pentru o pereche.
 *
 * - [child] criptează cu cheia publică a părintelui (primită prin QR);
 * - [parent] decriptează cu cheia lui privată, care nu pleacă niciodată de pe telefonul lui;
 * - între ei, [transport] (și, mai târziu, serverul) vede doar [EncryptedEnvelope].
 *
 * TODO: după asocierea prin QR, cheile și pairId vin din SettingsStore, nu generate aici.
 */
internal class SecureChannel(private val transport: AlertTransport) {
    val pairId: String = "demo-" + UUID.randomUUID()
    private val parentKeys = WarrenKeys.generate()

    private val child = EciesCipher(parentKeys.public, pairId = pairId)
    private val parent = EciesCipher(parentKeys.public, parentKeys.private, pairId = pairId)

    /** Pe telefonul copilului: mesaj → octeți → criptat → trimis. Întoarce plicul trimis. */
    suspend fun sendFromChild(message: ParentMessage): EncryptedEnvelope =
        EncryptedEnvelope(pairId, child.encrypt(ParentMessageCodec.encode(message)))
            .also { transport.send(it) }

    /** Pe telefonul părintelui: primește [count] plicuri, le decriptează și le decodează. */
    suspend fun receiveOnParent(count: Int): List<ParentMessage> =
        transport.receive(pairId).take(count).map { envelope ->
            ParentMessageCodec.decode(parent.decrypt(envelope.ciphertext))
                ?: error("Mesaj Warren nerecunoscut")
        }.toList()
}
