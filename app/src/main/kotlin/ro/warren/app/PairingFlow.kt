package ro.warren.app

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ro.warren.crypto.WarrenKeys
import ro.warren.feature.pairing.ChildNameScreen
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
        Role.PARENT -> ParentAddChildFlow(container, onAdded = { onPaired() }, onCancel = null)

        Role.CHILD -> {
            ChildPairingScreen(
                onPaired = { payload ->
                    container.settings.pairId = payload.pairId
                    container.settings.peerPublicKey = payload.parentPublicKey
                    // Vârsta aleasă de părinte decide designul: Lumea lui Kit sub 11 ani.
                    container.settings.childAge = payload.age
                    container.announceJoined(payload.pairId)
                    onPaired()
                },
                showDemoButton = BuildConfig.DEBUG,
            )
        }
    }
}

/**
 * Pe telefonul părintelui: numele copilului → codul QR → copilul apare în profil.
 * La primul copil nu se poate anula; la următorii, [onCancel] întoarce la profil.
 */
@Composable
internal fun ParentAddChildFlow(
    container: AppContainer,
    onAdded: (pairId: String) -> Unit,
    onCancel: (() -> Unit)?,
) {
    val profile = container.parentProfile
    var name by remember { mutableStateOf(profile.pendingChildName) }
    val cancel = onCancel?.let {
        {
            profile.pendingChildName = null
            profile.pendingChildAge = null
            container.settings.pendingPairId = null
            it()
        }
    }
    val currentName = name
    if (currentName == null) {
        ChildNameScreen(
            onContinue = { newName, age ->
                profile.pendingChildAge = age
                profile.pendingChildName = newName
                name = newName
            },
            onCancel = cancel,
        )
        return
    }
    val payload = remember { container.parentPairingPayload(profile.pendingChildAge) }
    val confirm = {
        profile.addChild(payload.pairId, currentName, payload.age)
        profile.pendingChildName = null
        profile.pendingChildAge = null
        container.settings.pendingPairId = null
        container.parentHub.sync()
        onAdded(payload.pairId)
    }
    LaunchedEffect(payload.pairId) {
        while (!container.relay.isJoined(payload.pairId)) delay(1_000)
        confirm()
    }
    ParentPairingScreen(
        payload = payload,
        onManualConfirm = if (BuildConfig.DEBUG) confirm else null,
        childName = currentName,
        onCancel = cancel,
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

/**
 * Codul QR al părintelui. Cheia părintelui e una singură, pentru toți copiii; fiecare copil primește
 * o pereche nouă (`pairId`). Codul afișat rămâne același dacă aplicația se redeschide înainte de scanare.
 */
private fun AppContainer.parentPairingPayload(age: Int?): PairingPayload {
    if (settings.ownPublicKey == null || settings.ownPrivateKey == null) {
        val keys = WarrenKeys.generate()
        settings.ownPublicKey = WarrenKeys.encodePublic(keys.public)
        settings.ownPrivateKey = WarrenKeys.encodePrivate(keys.private)
    }
    val pairId = settings.pendingPairId ?: UUID.randomUUID().toString().also { settings.pendingPairId = it }
    return PairingPayload(pairId = pairId, parentPublicKey = settings.ownPublicKey!!, age = age)
}
