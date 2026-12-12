package ro.warren.ui.kit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow

/**
 * Unde ține copilul degetul pe ecran, ca Kit să se uite după el.
 *
 * Ecranul pune [kitGazeSource] pe elementul rădăcină și oferă obiectul prin [LocalKitGaze].
 * Atingerile nu sunt consumate: butoanele și derularea merg ca înainte.
 */
class KitGaze {
    /** Poziția degetului în coordonatele ferestrei, sau `null` când nu atinge nimeni ecranul. */
    var pointer: Offset? by mutableStateOf(null)
        internal set

    internal var origin: Offset = Offset.Zero
}

/** Privirea pe care o urmărește [Kit] când nu primește una explicit. */
val LocalKitGaze = staticCompositionLocalOf<KitGaze?> { null }

@Composable
fun rememberKitGaze(): KitGaze = remember { KitGaze() }

/** Ascultă atingerile din acest element (fără să le consume) și le dă lui [gaze]. */
fun Modifier.kitGazeSource(gaze: KitGaze): Modifier = this
    .onGloballyPositioned { gaze.origin = it.positionInWindow() }
    .pointerInput(gaze) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull() ?: continue
                gaze.pointer = when (event.type) {
                    PointerEventType.Release, PointerEventType.Exit -> null
                    else -> gaze.origin + change.position
                }
            }
        }
    }
