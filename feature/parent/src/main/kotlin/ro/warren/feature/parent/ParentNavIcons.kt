package ro.warren.feature.parent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

// Iconițele din bara de jos, desenate, ca să nu adăugăm biblioteca de iconițe.

@Composable
internal fun HomeIcon() {
    val tint = MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.size(22.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * 0.14f, size.height * 0.46f)
            lineTo(size.width * 0.50f, size.height * 0.14f)
            lineTo(size.width * 0.86f, size.height * 0.46f)
            lineTo(size.width * 0.86f, size.height * 0.86f)
            lineTo(size.width * 0.14f, size.height * 0.86f)
            close()
        }
        drawPath(path, color = tint, style = stroke)
    }
}

@Composable
internal fun AdviceIcon(hasAlert: Boolean) {
    val tint = MaterialTheme.colorScheme.onSurface
    val alertColor = MaterialTheme.colorScheme.error
    Canvas(Modifier.size(22.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * 0.16f, size.height * 0.22f)
            lineTo(size.width * 0.84f, size.height * 0.22f)
            lineTo(size.width * 0.84f, size.height * 0.68f)
            lineTo(size.width * 0.44f, size.height * 0.68f)
            lineTo(size.width * 0.24f, size.height * 0.86f)
            lineTo(size.width * 0.24f, size.height * 0.68f)
            lineTo(size.width * 0.16f, size.height * 0.68f)
            close()
        }
        drawPath(path, color = tint, style = stroke)
        if (hasAlert) {
            drawCircle(
                color = alertColor,
                radius = 3.5.dp.toPx(),
                center = Offset(size.width * 0.84f, size.height * 0.20f),
            )
        }
    }
}
