package ro.warren.feature.child

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Ce poate primi Kit de mâncare în camera lui. Desenate, nu emoji. */
internal enum class KitFood { Carrot, Apple, Lettuce }

/** Ce spune Kit după ce mănâncă. */
internal val KitFood.thanks: String
    get() = when (this) {
        KitFood.Carrot -> "Mmm, morcovul e preferatul meu! Mulțumesc!"
        KitFood.Apple -> "Ce măr dulce! Mulțumesc!"
        KitFood.Lettuce -> "Crunch, crunch! Salata e foarte bună."
    }

@Composable
internal fun KitFoodView(food: KitFood, modifier: Modifier = Modifier, size: Dp = 52.dp) {
    Canvas(modifier.size(size)) {
        when (food) {
            KitFood.Carrot -> drawCarrot()
            KitFood.Apple -> drawApple()
            KitFood.Lettuce -> drawLettuce()
        }
    }
}

private val Leaf = Color(0xFF6DBE6A)
private val LeafDeep = Color(0xFF3F8F4A)

private fun DrawScope.drawCarrot() {
    val w = size.width
    val h = size.height
    rotate(-35f) {
        listOf(-0.08f, 0f, 0.08f).forEach { dx ->
            drawLine(Leaf, Offset(w * 0.5f, h * 0.3f), Offset(w * (0.5f + dx * 2.2f), h * 0.04f), w * 0.08f, StrokeCap.Round)
        }
        val body = Path().apply {
            moveTo(w * 0.32f, h * 0.3f)
            quadraticTo(w * 0.5f, h * 0.22f, w * 0.68f, h * 0.3f)
            lineTo(w * 0.52f, h * 0.98f)
            quadraticTo(w * 0.5f, h * 1.0f, w * 0.48f, h * 0.98f)
            close()
        }
        drawPath(body, Color(0xFFF28C38))
        listOf(0.46f, 0.62f, 0.78f).forEach { y ->
            drawLine(Color(0xFFD06A1E), Offset(w * 0.42f, h * y), Offset(w * 0.52f, h * y), w * 0.035f, StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawApple() {
    val w = size.width
    val h = size.height
    val body = Path().apply {
        moveTo(w * 0.5f, h * 0.3f)
        cubicTo(w * 0.24f, h * 0.14f, w * 0.02f, h * 0.36f, w * 0.12f, h * 0.64f)
        cubicTo(w * 0.2f, h * 0.88f, w * 0.38f, h * 0.98f, w * 0.5f, h * 0.9f)
        cubicTo(w * 0.62f, h * 0.98f, w * 0.8f, h * 0.88f, w * 0.88f, h * 0.64f)
        cubicTo(w * 0.98f, h * 0.36f, w * 0.76f, h * 0.14f, w * 0.5f, h * 0.3f)
        close()
    }
    drawPath(body, Color(0xFFE5534B))
    drawCircle(Color.White.copy(alpha = 0.45f), w * 0.07f, Offset(w * 0.3f, h * 0.44f))
    drawLine(Color(0xFF7A4B2A), Offset(w * 0.5f, h * 0.32f), Offset(w * 0.54f, h * 0.1f), w * 0.06f, StrokeCap.Round)
    rotate(25f, Offset(w * 0.66f, h * 0.16f)) {
        drawOval(Leaf, Offset(w * 0.56f, h * 0.08f), Size(w * 0.24f, h * 0.13f))
    }
}

private fun DrawScope.drawLettuce() {
    val w = size.width
    val h = size.height
    drawOval(LeafDeep, Offset(w * 0.06f, h * 0.22f), Size(w * 0.88f, h * 0.7f))
    drawOval(Leaf, Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.66f))
    drawOval(Color(0xFFA6DE8E), Offset(w * 0.28f, h * 0.3f), Size(w * 0.44f, h * 0.44f))
    drawLine(LeafDeep, Offset(w * 0.5f, h * 0.36f), Offset(w * 0.5f, h * 0.82f), w * 0.04f, StrokeCap.Round)
}
