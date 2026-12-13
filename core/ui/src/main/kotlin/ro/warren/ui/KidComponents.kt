package ro.warren.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Butonul „jucărie” din aplicațiile pentru copii: are o margine mai închisă dedesubt, ca o piesă de lego.
 * La atingere coboară peste ea, se strânge puțin și vibrează scurt. Copilul simte că a apăsat.
 */
@Composable
fun ChunkyButton(
    onClick: () -> Unit,
    color: Color,
    edge: Color,
    modifier: Modifier = Modifier,
    height: Dp = 88.dp,
    shape: Shape = MaterialTheme.shapes.large,
    content: @Composable BoxScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val depth = 7.dp
    val sink by animateDpAsState(if (pressed) depth else 0.dp, spring(stiffness = Spring.StiffnessHigh), label = "sink")
    val squish by animateFloatAsState(if (pressed) 0.97f else 1f, spring(dampingRatio = 0.4f), label = "squish")
    val haptic = LocalHapticFeedback.current
    Box(
        modifier.fillMaxWidth().height(height + depth).scale(squish)
            .clickable(source, indication = null, role = Role.Button) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
    ) {
        Box(Modifier.fillMaxWidth().height(height).offset(y = depth).background(edge, shape))
        Box(
            Modifier.fillMaxWidth().height(height).offset(y = sink).background(color, shape).padding(horizontal = 24.dp),
            contentAlignment = Alignment.CenterStart,
            content = content,
        )
    }
}

/** Balonul din care vorbește Kit, cu un vârf care arată în jos, spre el. */
fun speechBubbleShape(corner: Dp = 32.dp, tail: Dp = 18.dp): Shape = GenericShape { size, _ ->
    val r = corner.value * 2.6f
    val t = tail.value * 2.6f
    val bottom = size.height - t
    addRoundRect(
        androidx.compose.ui.geometry.RoundRect(0f, 0f, size.width, bottom, androidx.compose.ui.geometry.CornerRadius(r, r)),
    )
    val mid = size.width / 2
    moveTo(mid - t, bottom - 1f)
    lineTo(mid, size.height)
    lineTo(mid + t, bottom - 1f)
    close()
}

/**
 * Fundalul din „Lumea lui Kit”: câteva bule moi și puncte, desenate o singură dată, fără imagini.
 * Stă în spatele conținutului și nu primește atingeri.
 */
@Composable
fun KidBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawCircle(KidColors.Sun.copy(alpha = 0.35f), radius = w * 0.42f, center = Offset(w * 1.02f, h * 0.06f))
        drawCircle(KidColors.Sky.copy(alpha = 0.45f), radius = w * 0.36f, center = Offset(-w * 0.08f, h * 0.36f))
        drawCircle(KidColors.Mint.copy(alpha = 0.40f), radius = w * 0.30f, center = Offset(w * 1.05f, h * 0.62f))
        drawCircle(KidColors.Apricot.copy(alpha = 0.25f), radius = w * 0.34f, center = Offset(w * 0.1f, h * 0.98f))
        val dots = listOf(0.12f to 0.14f, 0.86f to 0.30f, 0.08f to 0.58f, 0.92f to 0.84f, 0.5f to 0.03f, 0.2f to 0.8f)
        dots.forEachIndexed { i, (x, y) ->
            val c = listOf(KidColors.ApricotDeep, KidColors.SkyDeep, KidColors.MintDeep)[i % 3]
            drawCircle(c.copy(alpha = 0.25f), radius = 5.dp.toPx() + (i % 2) * 3.dp.toPx(), center = Offset(w * x, h * y))
        }
    }
}

/** Fundalul cald cu cerculețe, sub un ecran întreg. Folosit în toată aplicația, la orice vârstă și la părinte. */
@Composable
fun WarrenBackground(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        KidBackdrop()
        content()
    }
}
