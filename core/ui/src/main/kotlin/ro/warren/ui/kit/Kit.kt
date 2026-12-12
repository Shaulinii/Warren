package ro.warren.ui.kit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.random.Random

/** Fețele lui Kit. Niciuna nu e supărată sau speriată. */
enum class KitMood {
    /** Ecranul principal, zilele obișnuite. */
    Calm,
    /** Asociere reușită, o săptămână echilibrată. Apare scurt și când e atins. */
    Happy,
    /** Primii pași, explicații, ecrane goale. */
    Curious,
    /** Pauză, seară, Warren oprit. */
    Sleepy,
    /** Alertele pentru părinte: blând, fără panică. */
    Concerned,
}

/**
 * Kit, iepurașul Warren. Clipește, respiră, se uită după deget și sare când e atins.
 *
 * @param size lățimea; înălțimea e 5/4 din ea
 * @param gaze de unde vine degetul; implicit cel oferit de ecran prin [LocalKitGaze]
 */
@Composable
fun Kit(
    modifier: Modifier = Modifier,
    mood: KitMood = KitMood.Calm,
    size: Dp = 160.dp,
    gaze: KitGaze? = LocalKitGaze.current,
    onTap: (() -> Unit)? = null,
) {
    var center by remember { mutableStateOf(Offset.Unspecified) }
    var widthPx by remember { mutableStateOf(1f) }
    val look = rememberLook(gaze?.pointer, center, widthPx)

    var blink by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2400, 5600))
            blink = true
            delay(140)
            blink = false
        }
    }

    var joy by remember { mutableStateOf(false) }
    val hop = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val shown = if (joy) KitMood.Happy else mood

    val breath by rememberInfiniteTransition(label = "breath").animateFloat(
        initialValue = 0f,
        targetValue = -1.8f,
        animationSpec = infiniteRepeatable(tween(1900), RepeatMode.Reverse),
        label = "breath",
    )
    val gentle = spring<Float>(stiffness = Spring.StiffnessLow)
    val eyeX by animateFloatAsState(look.x * 6f, gentle, label = "eyeX")
    val eyeY by animateFloatAsState(look.y * 5f, gentle, label = "eyeY")
    val headX by animateFloatAsState(look.x * 4f, gentle, label = "headX")
    val headY by animateFloatAsState(look.y * 3f, gentle, label = "headY")
    val tilt by animateFloatAsState(look.x * 5f + if (shown == KitMood.Curious) -7f else 0f, gentle, label = "tilt")
    val (earLTarget, earRTarget) = earsFor(shown)
    val earL by animateFloatAsState(earLTarget - look.x * 4.8f, gentle, label = "earL")
    val earR by animateFloatAsState(earRTarget - look.x * 4.8f, gentle, label = "earR")

    Canvas(
        modifier
            .size(size, size * 1.25f)
            .onGloballyPositioned {
                center = it.boundsInWindow().center
                widthPx = it.size.width.toFloat().coerceAtLeast(1f)
            }
            .semantics { contentDescription = "Kit, iepurașul Warren" }
            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button) {
                onTap?.invoke()
                scope.launch {
                    joy = true
                    hop.animateTo(-14f, tween(140))
                    hop.animateTo(0f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow))
                    delay(700)
                    joy = false
                }
            },
    ) {
        drawKit(
            KitPose(
                mood = shown, eyeX = eyeX, eyeY = eyeY, headX = headX, headY = headY, tilt = tilt,
                earL = earL, earR = earR, blink = blink, breath = breath, hop = hop.value,
            ),
        )
    }
}

private fun earsFor(mood: KitMood): Pair<Float, Float> = when (mood) {
    KitMood.Calm -> 0f to 0f
    KitMood.Happy -> 5f to -7f
    KitMood.Curious -> 2f to -6f
    KitMood.Sleepy -> -17f to 15f
    KitMood.Concerned -> -9f to 8f
}

/**
 * Direcția privirii, între -1 și 1 pe fiecare axă. Când degetul pleacă de pe ecran,
 * Kit se mai uită o clipă acolo, apoi revine încet la mijloc.
 */
@Composable
private fun rememberLook(pointer: Offset?, center: Offset, widthPx: Float): Offset {
    val live = if (pointer != null && center.isSpecified) direction(pointer - center, widthPx) else null
    val last = remember { object { var value = Offset.Zero } }
    var resting by remember { mutableStateOf(true) }
    SideEffect { if (live != null) last.value = live }
    LaunchedEffect(pointer == null) {
        if (pointer == null) {
            delay(1500)
            resting = true
        } else {
            resting = false
        }
    }
    return live ?: if (resting) Offset.Zero else last.value
}

private fun direction(delta: Offset, widthPx: Float): Offset {
    val distance = hypot(delta.x, delta.y).coerceAtLeast(1f)
    val reach = (distance / (widthPx * 0.9f)).coerceAtMost(1f)
    return Offset(delta.x / distance * reach, delta.y / distance * reach)
}
