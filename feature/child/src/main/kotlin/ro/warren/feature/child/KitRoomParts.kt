package ro.warren.feature.child

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import ro.warren.ui.KidColors
import ro.warren.ui.heartPath
import kotlin.math.roundToInt
import kotlin.math.sin

/** Camera lui Kit: perete, fereastră cu soare, podea de lemn și un covor. Nu primește atingeri. */
@Composable
internal fun RoomBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val floorTop = h * FLOOR_TOP
        drawRect(KidColors.Sunlight)
        // Fereastra, cu cer și soare.
        val win = Offset(w * 0.58f, h * 0.08f)
        val winSize = Size(w * 0.32f, h * 0.3f)
        drawRoundRect(Color(0xFFE8D3B0), win - Offset(8f, 8f), winSize.copy(winSize.width + 16f, winSize.height + 16f), CornerRadius(24f))
        drawRoundRect(KidColors.Sky, win, winSize, CornerRadius(18f))
        drawCircle(KidColors.Sun, radius = winSize.width * 0.16f, center = win + Offset(winSize.width * 0.72f, winSize.height * 0.3f))
        drawLine(Color(0xFFE8D3B0), win + Offset(winSize.width / 2, 0f), win + Offset(winSize.width / 2, winSize.height), 8f)
        drawLine(Color(0xFFE8D3B0), win + Offset(0f, winSize.height / 2), win + Offset(winSize.width, winSize.height / 2), 8f)
        // Podeaua și covorul.
        drawRect(Color(0xFFEBCFA6), Offset(0f, floorTop), Size(w, h - floorTop))
        drawRect(Color(0xFFD9B88A), Offset(0f, floorTop), Size(w, 6f))
        drawOval(KidColors.Mint.copy(alpha = 0.7f), Offset(w * 0.18f, h * (RUG_CENTER_Y - 0.07f)), Size(w * 0.64f, h * 0.14f))
    }
}

/** Unde începe podeaua, ca fracție din înălțimea camerei. */
internal const val FLOOR_TOP = 0.62f

/** Unde e mijlocul covorului, pe înălțimea camerei. Kit pornește de acolo. */
internal const val RUG_CENTER_Y = 0.87f

/** Unde e raftul cu mâncare, ca fracție din înălțimea camerei. */
internal const val SHELF_Y = 0.27f

/** Scândura pe care stă mâncarea, cu două console dedesubt. */
@Composable
internal fun Shelf(at: Offset, width: Float) {
    Canvas(Modifier.fillMaxSize()) {
        val board = 10.dp.toPx()
        drawRoundRect(Color(0xFFC99A66), at, Size(width, board), CornerRadius(board / 2))
        listOf(0.18f, 0.82f).forEach { f ->
            drawRect(Color(0xFFB0835A), Offset(at.x + width * f - 3.dp.toPx(), at.y + board), Size(6.dp.toPx(), 14.dp.toPx()))
        }
    }
}

/** O inimioară care urcă din Kit și se stinge. Se scoate singură din listă la final. */
@Composable
internal fun FloatingHeart(origin: Offset, onDone: () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(1100, easing = LinearEasing))
        onDone()
    }
    val p = progress.value
    val sizePx = 26.dp
    Canvas(
        Modifier
            .offset {
                val half = (sizePx / 2).roundToPx()
                IntOffset((origin.x + sin(p * 9f) * 14f).roundToInt() - half, (origin.y - p * 220f).roundToInt() - half)
            }
            .size(sizePx)
            .alpha(1f - p),
    ) { drawPath(heartPath(), KidColors.ApricotDeep) }
}

/**
 * Atingerile pe Kit, ca la o jucărie: dacă freci cu degetul, îl mângâi; dacă îl ții apăsat,
 * îl ridici și îl poți muta prin cameră. O atingere scurtă îl face să sară (din [ro.warren.ui.kit.Kit]).
 */
internal suspend fun PointerInputScope.detectKitTouches(
    onPetStroke: (Offset) -> Unit,
    onPickUp: () -> Unit,
    onCarry: (Offset) -> Unit,
    onDrop: () -> Unit,
) {
    val longPress = viewConfiguration.longPressTimeoutMillis
    val slop = viewConfiguration.touchSlop
    val petStep = 48.dp.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val deadline = down.uptimeMillis + longPress
        var now = down.uptimeMillis
        var mode = TouchMode.Undecided
        var travelled = 0f
        var nextHeart = petStep
        while (true) {
            val event = if (mode == TouchMode.Undecided) {
                withTimeoutOrNull((deadline - now).coerceAtLeast(1L)) { awaitPointerEvent() }
            } else {
                awaitPointerEvent()
            }
            if (event == null) {
                mode = TouchMode.Carry
                onPickUp()
                continue
            }
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            if (!change.pressed) break
            now = change.uptimeMillis
            if (mode == TouchMode.Undecided && (change.position - down.position).getDistance() > slop) {
                mode = TouchMode.Pet
            }
            when (mode) {
                TouchMode.Pet -> {
                    travelled += change.positionChange().getDistance()
                    if (travelled > nextHeart) {
                        nextHeart += petStep
                        onPetStroke(change.position)
                    }
                    change.consume()
                }
                TouchMode.Carry -> {
                    onCarry(change.positionChange())
                    change.consume()
                }
                TouchMode.Undecided -> Unit
            }
        }
        if (mode == TouchMode.Carry) onDrop()
    }
}

private enum class TouchMode { Undecided, Pet, Carry }
