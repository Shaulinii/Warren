package ro.warren.feature.pairing

import androidx.compose.runtime.Composable
import ro.warren.model.Role
import ro.warren.ui.PlaceholderScreen

/**
 * Asocierea prin QR: părintele afișează un cod, copilul îl scanează.
 * Codul conține cheia publică a părintelui și identificatorul perechii.
 *
 * TODO: generarea și scanarea codului QR, schimbul de chei.
 */
@Composable
fun PairingScreen(role: Role) {
    PlaceholderScreen(
        title = "Asociere",
        body = if (role == Role.PARENT) "Aici va apărea codul QR de scanat cu telefonul copilului."
        else "Aici se va deschide camera, ca să scanezi codul de pe telefonul părintelui.",
    )
}
