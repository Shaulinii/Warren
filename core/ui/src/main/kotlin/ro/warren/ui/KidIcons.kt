package ro.warren.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Iconițele din „Lumea lui Kit”, desenate simplu și gros, în locul emoji-urilor. */
enum class KidIcon { Heart, Talk, Book, Lock, Phone, Check, Cross }

@Composable
fun KidIconView(icon: KidIcon, modifier: Modifier = Modifier, size: Dp = 32.dp, color: Color = KidColors.Plum) {
    Canvas(modifier.size(size)) {
        when (icon) {
            KidIcon.Heart -> drawPath(heartPath(), color)
            KidIcon.Talk -> drawTalk(color)
            KidIcon.Book -> drawBook(color)
            KidIcon.Lock -> drawLock(color)
            KidIcon.Phone -> drawPhone(color)
            KidIcon.Check -> drawMark(color, check = true)
            KidIcon.Cross -> drawMark(color, check = false)
        }
    }
}

/** Inima, folosită și pentru inimioarele care urcă din Kit când e mângâiat. */
fun DrawScope.heartPath(): Path {
    val w = size.width
    val h = size.height
    return Path().apply {
        moveTo(w * 0.5f, h * 0.9f)
        cubicTo(w * 0.1f, h * 0.62f, -w * 0.02f, h * 0.32f, w * 0.18f, h * 0.15f)
        cubicTo(w * 0.32f, h * 0.04f, w * 0.46f, h * 0.12f, w * 0.5f, h * 0.27f)
        cubicTo(w * 0.54f, h * 0.12f, w * 0.68f, h * 0.04f, w * 0.82f, h * 0.15f)
        cubicTo(w * 1.02f, h * 0.32f, w * 0.9f, h * 0.62f, w * 0.5f, h * 0.9f)
        close()
    }
}

private fun DrawScope.stroke() = Stroke(width = size.width * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)

private fun DrawScope.drawTalk(color: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(color, Offset(w * 0.06f, h * 0.12f), Size(w * 0.88f, h * 0.6f), CornerRadius(w * 0.2f))
    val tail = Path().apply {
        moveTo(w * 0.24f, h * 0.66f)
        lineTo(w * 0.2f, h * 0.92f)
        lineTo(w * 0.46f, h * 0.7f)
        close()
    }
    drawPath(tail, color)
    listOf(0.3f, 0.5f, 0.7f).forEach { x -> drawCircle(Color.White, w * 0.065f, Offset(w * x, h * 0.42f)) }
}

private fun DrawScope.drawBook(color: Color) {
    val w = size.width
    val h = size.height
    val s = stroke()
    val left = Path().apply {
        moveTo(w * 0.5f, h * 0.26f)
        quadraticTo(w * 0.3f, h * 0.14f, w * 0.08f, h * 0.2f)
        lineTo(w * 0.08f, h * 0.8f)
        quadraticTo(w * 0.3f, h * 0.74f, w * 0.5f, h * 0.86f)
    }
    val right = Path().apply {
        moveTo(w * 0.5f, h * 0.26f)
        quadraticTo(w * 0.7f, h * 0.14f, w * 0.92f, h * 0.2f)
        lineTo(w * 0.92f, h * 0.8f)
        quadraticTo(w * 0.7f, h * 0.74f, w * 0.5f, h * 0.86f)
    }
    drawPath(left, color, style = s)
    drawPath(right, color, style = s)
    drawLine(color, Offset(w * 0.5f, h * 0.26f), Offset(w * 0.5f, h * 0.86f), s.width, StrokeCap.Round)
}

private fun DrawScope.drawLock(color: Color) {
    val w = size.width
    val h = size.height
    drawRoundRect(color, Offset(w * 0.16f, h * 0.44f), Size(w * 0.68f, h * 0.48f), CornerRadius(w * 0.12f))
    val shackle = Path().apply {
        moveTo(w * 0.3f, h * 0.46f)
        lineTo(w * 0.3f, h * 0.32f)
        cubicTo(w * 0.3f, h * 0.04f, w * 0.7f, h * 0.04f, w * 0.7f, h * 0.32f)
        lineTo(w * 0.7f, h * 0.46f)
    }
    drawPath(shackle, color, style = stroke())
    drawCircle(Color.White, w * 0.07f, Offset(w * 0.5f, h * 0.65f))
}

private fun DrawScope.drawPhone(color: Color) {
    val w = size.width
    val h = size.height
    val handset = Path().apply {
        moveTo(w * 0.2f, h * 0.1f)
        lineTo(w * 0.36f, h * 0.1f)
        lineTo(w * 0.44f, h * 0.32f)
        lineTo(w * 0.33f, h * 0.42f)
        quadraticTo(w * 0.44f, h * 0.6f, w * 0.58f, h * 0.67f)
        lineTo(w * 0.68f, h * 0.56f)
        lineTo(w * 0.9f, h * 0.64f)
        lineTo(w * 0.9f, h * 0.8f)
        quadraticTo(w * 0.88f, h * 0.92f, w * 0.74f, h * 0.9f)
        quadraticTo(w * 0.1f, h * 0.8f, w * 0.1f, h * 0.24f)
        quadraticTo(w * 0.1f, h * 0.1f, w * 0.2f, h * 0.1f)
        close()
    }
    drawPath(handset, color)
}

private fun DrawScope.drawMark(color: Color, check: Boolean) {
    val w = size.width
    val h = size.height
    val s = Stroke(width = w * 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    if (check) {
        val path = Path().apply {
            moveTo(w * 0.16f, h * 0.54f)
            lineTo(w * 0.4f, h * 0.78f)
            lineTo(w * 0.86f, h * 0.26f)
        }
        drawPath(path, color, style = s)
    } else {
        drawLine(color, Offset(w * 0.22f, h * 0.22f), Offset(w * 0.78f, h * 0.78f), s.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.78f, h * 0.22f), Offset(w * 0.22f, h * 0.78f), s.width, StrokeCap.Round)
    }
}
