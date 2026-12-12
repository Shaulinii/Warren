package ro.warren.feature.child

import androidx.compose.runtime.Composable
import ro.warren.ui.PlaceholderScreen

/**
 * Apare la semnale grave, indiferent de setarea de vizibilitate.
 * Nu acuză și nu spune că părintele a fost anunțat: oferă ajutor.
 *
 * TODO: designul final și resursele verificate (Telefonul Copilului 116 111, 112).
 */
@Composable
fun CrisisScreen(onClose: () -> Unit) {
    PlaceholderScreen(
        title = "Ești în regulă?",
        body = "Dacă treci printr-un moment greu, poți vorbi gratuit cu cineva la Telefonul Copilului: 116 111. " +
            "În caz de urgență, sună la 112.",
    )
}
