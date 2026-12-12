package ro.warren.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import ro.warren.crypto.WarrenKeys
import ro.warren.feature.pairing.ChildPairingScreen
import ro.warren.feature.pairing.PairingPayload
import ro.warren.feature.pairing.ParentPairingScreen
import ro.warren.model.Role
import java.util.UUID

/** Leagă ecranele de asociere prin QR de `SettingsStore` și de cheile din `core:crypto`. */
@Composable
internal fun PairingFlow(
    role: Role,
    container: AppContainer,
    onPaired: () -> Unit,
) {
    when (role) {
        Role.PARENT -> {
            val payload = remember { container.parentPairingPayload() }
            ParentPairingScreen(payload = payload) {
                container.settings.pairId = payload.pairId
                container.settings.pendingPairId = null
                onPaired()
            }
        }

        Role.CHILD -> {
            ChildPairingScreen(
                onPaired = { payload ->
                    container.settings.pairId = payload.pairId
                    container.settings.peerPublicKey = payload.parentPublicKey
                    onPaired()
                },
                showDemoButton = BuildConfig.DEBUG,
            )
        }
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
