package ro.warren.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ro.warren.model.ChildMood

/**
 * O față desenată pentru starea zilei, în locul emoji-urilor: un cerc colorat, doi ochi și o gură.
 * Aceeași față apare la copil, când alege, și la părinte, când o primește.
 */
@Composable
fun MoodFace(mood: ChildMood, modifier: Modifier = Modifier, size: Dp = 56.dp) {
    Canvas(modifier.size(size)) { drawMoodFace(mood) }
}

private val ChildMood.faceColor: Color
    get() = when (this) {
        ChildMood.GREAT -> KidColors.Sun
        ChildMood.GOOD -> KidColors.Mint
        ChildMood.OK -> Color(0xFFE6DCCB)
        ChildMood.SAD -> KidColors.Sky
        ChildMood.ANGRY -> KidColors.Apricot
    }

private fun DrawScope.drawMoodFace(mood: ChildMood) {
    val w = size.minDimension
    val c = Offset(size.width / 2, size.height / 2)
    val ink = KidColors.Plum
    val line = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
    drawCircle(mood.faceColor, radius = w / 2, center = c)

    // Ochii: închiși de bucurie la „super”, rotunzi în rest.
    val eyeY = c.y - w * 0.1f
    listOf(-1f, 1f).forEach { side ->
        val eye = Offset(c.x + side * w * 0.17f, eyeY)
        if (mood == ChildMood.GREAT) {
            val arc = Path().apply {
                moveTo(eye.x - w * 0.07f, eye.y + w * 0.02f)
                quadraticTo(eye.x, eye.y - w * 0.07f, eye.x + w * 0.07f, eye.y + w * 0.02f)
            }
            drawPath(arc, ink, style = line)
        } else {
            drawCircle(ink, radius = w * 0.055f, center = eye)
        }
        // Sprâncenele lăsate spre nas la „supărat”.
        if (mood == ChildMood.ANGRY) {
            drawLine(
                ink,
                Offset(eye.x - side * w * 0.1f, eye.y - w * 0.15f),
                Offset(eye.x + side * w * 0.06f, eye.y - w * 0.09f),
                strokeWidth = w * 0.055f,
                cap = StrokeCap.Round,
            )
        }
    }

    // Gura: cât de mult se curbează în sus sau în jos.
    val smile = when (mood) {
        ChildMood.GREAT -> 0.2f
        ChildMood.GOOD -> 0.11f
        ChildMood.OK -> 0f
        ChildMood.SAD -> -0.1f
        ChildMood.ANGRY -> -0.07f
    }
    val mouthY = c.y + w * 0.17f
    val half = w * if (mood == ChildMood.GREAT) 0.2f else 0.16f
    val mouth = Path().apply {
        moveTo(c.x - half, mouthY)
        quadraticTo(c.x, mouthY + w * smile, c.x + half, mouthY)
    }
    drawPath(mouth, ink, style = line)

    // O lacrimă mică la „trist”.
    if (mood == ChildMood.SAD) {
        drawCircle(KidColors.SkyDeep, radius = w * 0.045f, center = Offset(c.x + w * 0.2f, eyeY + w * 0.13f))
    }
}
