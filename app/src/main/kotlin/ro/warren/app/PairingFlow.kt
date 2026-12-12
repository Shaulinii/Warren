package ro.warren.app

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
        Role.PARENT -> ParentQrPairing(
            container = container,
            reusePending = true,
            onPaired = { onPaired() },
        )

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

/**
 * Ecranul QR pentru asocierea unui copil pe telefonul părintelui.
 * Folosește aceeași pereche de chei a părintelui, dar un `pairId` distinct pentru fiecare copil.
 */
@Composable
internal fun ParentQrPairing(
    container: AppContainer,
    reusePending: Boolean,
    onPaired: (pairId: String) -> Unit,
    onCancel: (() -> Unit)? = null,
) {
    val payload = remember(reusePending) { container.parentPairingPayload(reusePending) }
    var childName by rememberSaveable(payload.pairId) { mutableStateOf("") }
    val confirm = {
        container.settings.addPairedChild(payload.pairId, childName)
        if (reusePending) container.settings.pendingPairId = null
        onPaired(payload.pairId)
    }
    LaunchedEffect(payload.pairId) {
        while (!container.relay.isJoined(payload.pairId)) delay(1_000)
        confirm()
    }
    ParentPairingScreen(
        payload = payload,
        onManualConfirm = if (BuildConfig.DEBUG) confirm else null,
        childName = childName,
        onChildNameChange = { childName = it },
        onCancel = onCancel,
    )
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

private fun AppContainer.parentPairingPayload(reusePending: Boolean): PairingPayload {
    val publicBytes = settings.ownPublicKey
    val privateBytes = settings.ownPrivateKey
    val parentPublic = if (publicBytes != null && privateBytes != null) {
        publicBytes
    } else {
        val keys = WarrenKeys.generate()
        WarrenKeys.encodePublic(keys.public).also { settings.ownPublicKey = it }
            .also { settings.ownPrivateKey = WarrenKeys.encodePrivate(keys.private) }
    }

    val pairId = if (reusePending) {
        settings.pendingPairId ?: UUID.randomUUID().toString().also { settings.pendingPairId = it }
    } else {
        UUID.randomUUID().toString()
    }

    return PairingPayload(pairId = pairId, parentPublicKey = parentPublic)
}
