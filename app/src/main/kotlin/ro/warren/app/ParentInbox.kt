package ro.warren.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import ro.warren.analysis.SustainedDriftDetector
import ro.warren.crypto.EciesCipher
import ro.warren.crypto.WarrenKeys
import ro.warren.feature.parent.ParentReport
import ro.warren.feature.parent.ServerView
import ro.warren.model.DailySummary
import ro.warren.model.ParentMessage
import ro.warren.model.WarrenAlert
import ro.warren.transport.ParentMessageCodec

/**
 * Pe telefonul părintelui: plicurile de la releu → decriptate cu cheia privată (care nu pleacă
 * de pe telefon) → raportul afișat. Fiecare raport zilnic nou îl înlocuiește pe cel vechi.
 * Un flux pe copil, după perechea lui ([pairId]). Cheia părintelui e aceeași pentru toți copiii.
 */
internal fun AppContainer.liveParentReports(pairId: String): Flow<ParentReport> {
    val publicKey = settings.ownPublicKey?.let(WarrenKeys::decodePublic) ?: return emptyFlow()
    val privateKey = settings.ownPrivateKey?.let(WarrenKeys::decodePrivate) ?: return emptyFlow()
    val cipher = EciesCipher(publicKey, privateKey, pairId = pairId)
    val detector = driftDetector as? SustainedDriftDetector ?: SustainedDriftDetector()

    return flow {
        var summaries = emptyList<DailySummary>()
        val alerts = mutableListOf<WarrenAlert>()
        val requests = mutableListOf<ParentMessage.ChildRequest>()
        var messages = 0
        var bytes = 0
        relay.receive(pairId).collect { envelope ->
            messages++
            bytes += envelope.ciphertext.size
            val message = runCatching { ParentMessageCodec.decode(cipher.decrypt(envelope.ciphertext)) }.getOrNull()
            when (message) {
                is ParentMessage.DailyReport -> {
                    // Raportul nou e adevărul curent: alertele de derivă vechi cad, cele încă valabile vin imediat după el.
                    summaries = message.summaries
                    alerts.removeAll { it !is WarrenAlert.SevereSignal }
                }
                is ParentMessage.Alert -> if (message.alert !in alerts) alerts += message.alert
                is ParentMessage.ChildRequest -> if (message !in requests) requests += message
                null -> return@collect
            }
            emit(
                ParentReport(
                    summaries = summaries,
                    baseline = detector.buildBaseline(summaries),
                    alerts = alerts.toList(),
                    requests = requests.sortedBy { it.createdAtMillis },
                    serverView = ServerView(
                        pairId = pairId,
                        messages = messages,
                        bytes = bytes,
                        sampleHex = envelope.ciphertext.joinToString("") { "%02x".format(it) },
                    ),
                ),
            )
        }
    }.conflate().flowOn(Dispatchers.Default)
}
