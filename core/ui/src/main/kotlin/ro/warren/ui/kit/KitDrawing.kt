package ro.warren.ui.kit

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import ro.warren.ui.WarrenColors

/**
 * Cum stă Kit într-un cadru: totul în unitățile desenului original (200 × 250),
 * aceleași ca în SVG-ul din identitatea vizuală.
 */
internal data class KitPose(
    val mood: KitMood,
    val eyeX: Float = 0f,
    val eyeY: Float = 0f,
    val headX: Float = 0f,
    val headY: Float = 0f,
    val tilt: Float = 0f,
    val earL: Float = 0f,
    val earR: Float = 0f,
    val blink: Boolean = false,
    val breath: Float = 0f,
    val hop: Float = 0f,
)

private fun path(d: String): Path = PathParser().parsePathString(d).toPath()

/** Formele lui Kit, citite o singură dată din textul SVG. */
private object KitShapes {
    val earR = path("M112 104 C110 70 113 42 127 31 C140 22 161 32 169 51 C173 61 165 68 157 62 C151 57 147 53 143 55 C139 72 140 90 142 104 Z")
    val earRInner = path("M120 100 C119 76 121 54 128 44 C132 39 136 43 136 50 C134 68 134 86 135 100 Z")
    val earFold = path("M143 55 C147 53 151 57 157 62 C163 66 169 62 168 55")
    val scarf = path("M58 176 Q100 196 142 176 L144 188 Q100 210 56 188 Z")
    val scarfTail = path("M120 192 L132 222 L118 220 L112 196 Z")
    val brows = path("M64 107 Q72 101 82 101 M118 101 Q128 101 136 107")
    val eyesHappy = path("M64 129 Q74 115 84 129 M116 129 Q126 115 136 129")
    val eyesShut = path("M64 125 Q74 134 84 125 M116 125 Q126 134 136 125")
    val nose = path("M93 141 Q100 137 107 141 Q104 148 100 148 Q96 148 93 141 Z")
    val mouthSmile = path("M100 148 L100 152 M92 153 Q96 158 100 152 Q104 158 108 153")
    val philtrum = path("M100 148 L100 151")
    val mouthOpen = path("M90 152 Q100 151 110 152 Q108 165 100 165 Q92 165 90 152 Z")
    val tongue = path("M95 161 Q100 157 105 161 Q103 164 100 164 Q97 164 95 161 Z")
    val zBig = path("M160 84 L172 84 L160 96 L172 96")
    val zSmall = path("M176 68 L184 68 L176 76 L184 76")
}

private val Ink = WarrenColors.Ink
private val MouthDark = Color(0xFF5B3A38)

private fun DrawScope.oval(color: Color, cx: Float, cy: Float, rx: Float, ry: Float, alpha: Float = 1f) =
    drawOval(color, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2), alpha = alpha)

private fun stroke(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)

/** Desenează Kit în tot cadrul, păstrând proporția 4:5. */
internal fun DrawScope.drawKit(p: KitPose) {
    val unit = minOf(size.width / 200f, size.height / 250f)
    val left = (size.width - 200f * unit) / 2f
    val top = size.height - 250f * unit
    translate(left, top) {
        scale(unit, unit, pivot = Offset.Zero) {
            oval(Ink, 100f, 246f, 58f, 5f, alpha = 0.07f)
            translate(0f, p.hop) {
                head(p) { ears(p) }
                body()
                head(p) { face(p) }
                if (p.mood == KitMood.Sleepy) {
                    drawPath(KitShapes.zBig, WarrenColors.FurShade, style = stroke(3f), alpha = 0.6f + p.breath * -0.2f)
                    drawPath(KitShapes.zSmall, WarrenColors.FurShade, style = stroke(2.4f), alpha = 0.9f + p.breath * 0.2f)
                }
            }
        }
    }
}

/** Capul și urechile se mișcă împreună: respiră, se uită după deget, se înclină. */
private inline fun DrawScope.head(p: KitPose, block: DrawScope.() -> Unit) {
    translate(p.headX, p.headY + p.breath) {
        rotate(p.tilt, pivot = Offset(100f, 190f)) { block() }
    }
}

private fun DrawScope.ears(p: KitPose) {
    rotate(p.earL, pivot = Offset(74f, 104f)) {
        rotate(-8f, pivot = Offset(74f, 100f)) {
            drawRoundRect(WarrenColors.Fur, Offset(58f, 6f), Size(32f, 104f), CornerRadius(16f))
            drawRoundRect(WarrenColors.Peach, Offset(66f, 20f), Size(16f, 72f), CornerRadius(8f))
        }
    }
    rotate(p.earR, pivot = Offset(126f, 104f)) {
        drawPath(KitShapes.earR, WarrenColors.Fur)
        drawPath(KitShapes.earRInner, WarrenColors.Peach)
        drawPath(KitShapes.earFold, WarrenColors.FurShade, style = stroke(3f))
    }
}

private fun DrawScope.body() {
    oval(WarrenColors.Fur, 100f, 212f, 50f, 36f)
    oval(WarrenColors.Cream, 100f, 220f, 30f, 24f)
    oval(WarrenColors.Cream, 78f, 244f, 16f, 7f)
    oval(WarrenColors.Cream, 122f, 244f, 16f, 7f)
    drawPath(KitShapes.scarf, WarrenColors.Sage)
    drawPath(KitShapes.scarfTail, WarrenColors.SageDeep.copy(alpha = 0.55f))
}

private fun DrawScope.face(p: KitPose) {
    oval(WarrenColors.Fur, 100f, 132f, 72f, 60f)
    oval(WarrenColors.Cream, 100f, 152f, 30f, 21f)
    oval(WarrenColors.Blush, 60f, 150f, 13f, 8f, alpha = 0.75f)
    oval(WarrenColors.Blush, 140f, 150f, 13f, 8f, alpha = 0.75f)
    if (p.mood == KitMood.Concerned) drawPath(KitShapes.brows, Ink, style = stroke(2.6f))
    eyes(p)
    mouth(p.mood)
    drawPath(KitShapes.nose, WarrenColors.Nose)
}

private fun DrawScope.eyes(p: KitPose) {
    val open = p.mood == KitMood.Calm || p.mood == KitMood.Curious || p.mood == KitMood.Concerned
    when {
        p.mood == KitMood.Happy -> drawPath(KitShapes.eyesHappy, Ink, style = stroke(4.2f))
        p.mood == KitMood.Sleepy || (open && p.blink) -> drawPath(KitShapes.eyesShut, Ink, style = stroke(4f))
        else -> translate(p.eyeX, p.eyeY) {
            val rx = if (p.mood == KitMood.Curious) 10.5f else 9.5f
            val ry = when (p.mood) { KitMood.Curious -> 13.5f; KitMood.Concerned -> 11f; else -> 12f }
            for (cx in floatArrayOf(74f, 126f)) {
                oval(Ink, cx, 126f, rx, ry)
                drawCircle(Color.White, 3.4f, Offset(cx + 3.5f, 120.5f))
                drawCircle(Color.White, 1.4f, Offset(cx - 3f, 131f), alpha = 0.7f)
            }
        }
    }
}

private fun DrawScope.mouth(mood: KitMood) {
    when (mood) {
        KitMood.Happy -> {
            drawPath(KitShapes.philtrum, Ink, style = stroke(2.4f))
            drawPath(KitShapes.mouthOpen, MouthDark)
            drawPath(KitShapes.mouthOpen, Ink, style = stroke(2.4f))
            drawPath(KitShapes.tongue, WarrenColors.Tongue)
        }
        KitMood.Concerned -> {
            drawPath(KitShapes.philtrum, Ink, style = stroke(2.4f))
            oval(MouthDark, 100f, 156f, 4f, 3.4f)
        }
        else -> drawPath(KitShapes.mouthSmile, Ink, style = stroke(2.4f))
    }
}
