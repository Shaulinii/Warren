package ro.warren.feature.parent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import ro.warren.model.DailySummary
import ro.warren.model.RiskCategory
import kotlin.math.ceil

/**
 * Procentul zilnic al unei categorii de risc din feed.
 * Linia punctată e tiparul normal, zona colorată sunt zilele de derivă.
 */
@Composable
internal fun DriftChart(
    summaries: List<DailySummary>,
    category: RiskCategory,
    baselineShare: Double?,
    driftDays: Int,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val colors = MaterialTheme.colorScheme
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)
    val shares = summaries.map { it.riskShare(category).toFloat() }
    // Axa verticală urcă în trepte de 25%, minim până la 50%.
    val top = maxOf(0.5f, ceil((shares.maxOrNull() ?: 0f) * 4f) / 4f)

    Canvas(modifier.fillMaxWidth().height(200.dp)) {
        if (shares.isEmpty()) return@Canvas
        val left = 36.dp.toPx()
        val chartHeight = size.height - 22.dp.toPx()
        val right = size.width - 12.dp.toPx()
        val step = if (shares.size > 1) (right - left) / (shares.size - 1) else 0f
        fun x(i: Int) = if (shares.size > 1) left + step * i else left + (right - left) / 2
        fun y(v: Float) = chartHeight * (1 - v / top)

        // Grila orizontală și procentele din stânga.
        listOf(0f, top / 2, top).forEach { v ->
            drawLine(colors.onSurface.copy(alpha = 0.1f), Offset(left, y(v)), Offset(size.width, y(v)), 1.dp.toPx())
            val text = measurer.measure(percent(v.toDouble()), labelStyle)
            drawText(text, topLeft = Offset(0f, y(v) - text.size.height / 2f))
        }

        // Zona zilelor de derivă.
        val driftStart = shares.size - driftDays
        if (driftDays > 0 && driftStart >= 0) {
            val start = (x(driftStart) - step / 2).coerceAtLeast(left)
            drawRect(colors.error.copy(alpha = 0.08f), Offset(start, 0f), Size(size.width - start, chartHeight))
        }

        // Tiparul normal.
        baselineShare?.let {
            drawLine(
                color = colors.onSurfaceVariant,
                start = Offset(left, y(it.toFloat())),
                end = Offset(size.width, y(it.toFloat())),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
            )
        }

        // Linia zilelor: verde normal, roșie în derivă.
        val inDrift = { i: Int -> driftDays > 0 && i >= driftStart }
        for (i in 1 until shares.size) {
            drawLine(
                color = if (inDrift(i)) colors.error else colors.primary,
                start = Offset(x(i - 1), y(shares[i - 1])),
                end = Offset(x(i), y(shares[i])),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        shares.forEachIndexed { i, v ->
            drawCircle(if (inDrift(i)) colors.error else colors.primary, 4.dp.toPx(), Offset(x(i), y(v)))
        }

        // Ziua din lună, la fiecare două zile și pentru ultima.
        summaries.forEachIndexed { i, day ->
            if (i % 2 == (summaries.size - 1) % 2) {
                val text = measurer.measure(day.date.dayOfMonth.toString(), labelStyle)
                drawText(text, topLeft = Offset(x(i) - text.size.width / 2f, size.height - text.size.height))
            }
        }
    }
}
