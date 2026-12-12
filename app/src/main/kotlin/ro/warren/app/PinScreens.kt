package ro.warren.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import ro.warren.model.Role
import ro.warren.ui.PinPad

/** Alegerea PIN-ului părintelui: îl scrie de două ori, ca să nu greșească o cifră. */
@Composable
internal fun CreatePinScreen(role: Role, onCreated: (String) -> Unit, onCancel: () -> Unit) {
    var first by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val title = when {
        first != null -> "Scrie PIN-ul încă o dată"
        role == Role.PARENT -> "Alege un PIN"
        else -> "Părinte, alege un PIN pentru acest telefon"
    }
    val subtitle = if (role == Role.PARENT) {
        "Îl ceri la fiecare deschidere a aplicației, ca nimeni altcineva să nu vadă raportul."
    } else {
        "Cu el schimbi setările Warren pe telefonul copilului. Copilul nu îl poate ocoli."
    }

    PinPad(
        title = title,
        subtitle = subtitle,
        error = error,
        onCancel = if (first != null) ({ first = null; error = null }) else onCancel,
    ) { pin ->
        val chosen = first
        when {
            chosen == null -> { first = pin; error = null }
            chosen == pin -> onCreated(pin)
            else -> { first = null; error = "PIN-urile nu se potrivesc. Alege din nou." }
        }
    }
}

/** Cere PIN-ul părintelui. După prea multe greșeli, tastatura se blochează câteva secunde. */
@Composable
internal fun UnlockScreen(
    title: String,
    subtitle: String,
    attempts: PinAttempts,
    check: (String) -> Boolean,
    onUnlocked: () -> Unit,
    onCancel: (() -> Unit)? = null,
) {
    var error by remember { mutableStateOf<String?>(null) }
    var lockedFor by remember { mutableLongStateOf(attempts.remainingLockMillis()) }

    LaunchedEffect(lockedFor > 0) {
        while (lockedFor > 0) {
            error = "Prea multe încercări. Mai așteaptă ${(lockedFor + 999) / 1000} s."
            delay(1_000)
            lockedFor = attempts.remainingLockMillis()
        }
        if (error?.startsWith("Prea multe") == true) error = null
    }

    PinPad(title = title, subtitle = subtitle, error = error, enabled = lockedFor == 0L, onCancel = onCancel) { pin ->
        if (attempts.attempt { check(pin) }) {
            onUnlocked()
        } else {
            lockedFor = attempts.remainingLockMillis()
            if (lockedFor == 0L) error = "PIN greșit."
        }
    }
}
