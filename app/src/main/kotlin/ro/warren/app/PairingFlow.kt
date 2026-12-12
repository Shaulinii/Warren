package ro.warren.app

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ro.warren.crypto.WarrenKeys
import ro.warren.feature.pairing.ChildPairingScreen
import ro.warren.feature.pairing.PairingPayload
import ro.warren.feature.pairing.ParentPairingScreen
import ro.warren.model.Role
import java.util.UUID

/**
 * Leagă ecranele de asociere prin QR de `SettingsStore`, de cheile din `core:crypto` și de releu.
 *
 * Copilul scanează → anunță releul → telefonul părintelui, care întreabă releul la fiecare secundă,
 * trece singur mai departe. Releul află doar `pairId`, nu și cheile.
 */
@Composable
internal fun PairingFlow(
    role: Role,
    container: AppContainer,
    onPaired: () -> Unit,
) {
    when (role) {
        Role.PARENT -> {
            val payload = remember { container.parentPairingPayload() }
            val confirm = {
                container.settings.pairId = payload.pairId
                container.settings.pendingPairId = null
                onPaired()
            }
            LaunchedEffect(payload.pairId) {
                while (!container.relay.isJoined(payload.pairId)) delay(1_000)
                confirm()
            }
            ParentPairingScreen(
                payload = payload,
                onManualConfirm = if (BuildConfig.DEBUG) confirm else null,
            )
        }

        Role.CHILD -> {
            ChildPairingScreen(
                onPaired = { payload ->
                    container.settings.pairId = payload.pairId
                    container.settings.peerPublicKey = payload.parentPublicKey
                    container.announceJoined(payload.pairId)
                    onPaired()
                },
                showDemoButton = BuildConfig.DEBUG,
            )
        }
    }
}

/** Anunță releul că acest telefon a scanat codul. Încearcă până reușește, chiar dacă releul pornește mai târziu. */
private fun AppContainer.announceJoined(pairId: String) = appScope.launch {
    var wait = 1_000L
    while (true) {
        val ok = runCatching { relay.announceJoined(pairId) }
            .onFailure { Log.w("Warren", "Releul nu răspunde încă: ${it.message}") }
            .isSuccess
        if (ok) {
            runCatching { sendReportToParent() }
            return@launch
        }
        delay(wait)
        wait = (wait * 2).coerceAtMost(30_000)
    }
}

private fun AppContainer.parentPairingPayload(): PairingPayload {
    val existingId = settings.pendingPairId
    val existingPublic = settings.ownPublicKey
    val existingPrivate = settings.ownPrivateKey
    if (existingId != null && existingPublic != null && existingPrivate != null) {
        return PairingPayload(pairId = existingId, parentPublicKey = existingPublic)
    }

    val keys = WarrenKeys.generate()
    val publicBytes = WarrenKeys.encodePublic(keys.public)
    val privateBytes = WarrenKeys.encodePrivate(keys.private)
    val pairId = UUID.randomUUID().toString()

    settings.ownPublicKey = publicBytes
    settings.ownPrivateKey = privateBytes
    settings.pendingPairId = pairId
    return PairingPayload(pairId = pairId, parentPublicKey = publicBytes)
}
