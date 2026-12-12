package ro.warren.transport

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.filter
import ro.warren.model.AlertTransport
import ro.warren.model.EncryptedEnvelope

/**
 * Transport în memorie: mesajele ajung doar în același proces.
 * Folosit în dezvoltare și când demo-ul rulează pe un singur telefon.
 *
 * Varianta reală, prin server-releu, va fi RelayTransport (vezi server/relay/README.md).
 */
class InMemoryTransport : AlertTransport {
    private val bus = MutableSharedFlow<EncryptedEnvelope>(replay = 16, extraBufferCapacity = 64)

    override suspend fun send(envelope: EncryptedEnvelope) = bus.emit(envelope)

    override fun receive(pairId: String): Flow<EncryptedEnvelope> = bus.filter { it.pairId == pairId }
}
