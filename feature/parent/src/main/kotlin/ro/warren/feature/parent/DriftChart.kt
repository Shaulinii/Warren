package ro.warren.feature.parent

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import ro.warren.model.DailySummary
import ro.warren.model.RiskCategory
import ro.warren.ui.WarrenColors
import kotlin.math.ceil

/**
 * Procentul zilnic al unei categorii de risc din feed, cu animație de intrare,
 * zonă discretă peste tiparul normal și etichetă pe ultima zi („30% azi”).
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
    val dark = isSystemInDarkTheme()
    val amber = if (dark) WarrenColors.AmberLight else WarrenColors.Amber
    val green = if (dark) WarrenColors.GreenLight else WarrenColors.Green
    val badgeTextColor = if (dark) WarrenColors.Ink else Color.White

    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)
    val badgeStyle = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
    val shares = summaries.map { it.riskShare(category).toFloat() }
    val top = maxOf(0.5f, ceil((shares.maxOrNull() ?: 0f) * 4f) / 4f)

    val progress = remember { Animatable(0f) }
    LaunchedEffect(summaries, category) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 850, easing = FastOutSlowInEasing))
    }

    Canvas(modifier.fillMaxWidth().height(216.dp)) {
        if (shares.isEmpty()) return@Canvas
        val left = 36.dp.toPx()
        val topPad = 26.dp.toPx()
        val bottomPad = 22.dp.toPx()
        val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
        val bottomY = topPad + chartHeight
        val right = size.width - 12.dp.toPx()
        val step = if (shares.size > 1) (right - left) / (shares.size - 1) else 0f
        fun x(i: Int) = if (shares.size > 1) left + step * i else left + (right - left) / 2
        fun y(v: Float) = topPad + chartHeight * (1f - (v / top).coerceIn(0f, 1f))

        // Zona discretă de peste tiparul normal.
        val baselineY = baselineShare?.let { y(it.toFloat()) }
        if (baselineY != null && baselineY > topPad) {
            drawRect(amber.copy(alpha = 0.06f), Offset(left, topPad), Size(size.width - left, baselineY - topPad))
        }

        // Zona zilelor de derivă.
        val driftStart = shares.size - driftDays
        if (driftDays > 0 && driftStart >= 0) {
            val startX = (x(driftStart) - step / 2f).coerceAtLeast(left)
            val zoneBottom = baselineY ?: bottomY
            drawRect(amber.copy(alpha = 0.12f), Offset(startX, topPad), Size(size.width - startX, zoneBottom - topPad))
        }

        // Grila orizontală și procentele din stânga.
        listOf(0f, top / 2, top).forEach { v ->
            drawLine(colors.onSurface.copy(alpha = 0.1f), Offset(left, y(v)), Offset(size.width, y(v)), 1.dp.toPx())
            val text = measurer.measure(percent(v.toDouble()), labelStyle)
            drawText(text, topLeft = Offset(0f, y(v) - text.size.height / 2f))
        }

        // Tiparul normal (linie punctată).
        if (baselineY != null) {
            drawLine(
                color = colors.onSurfaceVariant,
                start = Offset(left, baselineY),
                end = Offset(size.width, baselineY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
            )
        }

        // Linia și punctele zilelor, desenate progresiv la intrare.
        val inDrift = { i: Int -> driftDays > 0 && i >= driftStart }
        val totalSegments = (shares.size - 1).coerceAtLeast(1)
        val drawn = progress.value * totalSegments
        for (i in 1 until shares.size) {
            val segFraction = (drawn - (i - 1)).coerceIn(0f, 1f)
            if (segFraction <= 0f) break
            val startPt = Offset(x(i - 1), y(shares[i - 1]))
            val fullEnd = Offset(x(i), y(shares[i]))
            val endPt = Offset(
                startPt.x + (fullEnd.x - startPt.x) * segFraction,
                startPt.y + (fullEnd.y - startPt.y) * segFraction,
            )
            drawLine(
                color = if (inDrift(i)) amber else green,
                start = startPt,
                end = endPt,
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        shares.forEachIndexed { i, v ->
            val showDot = if (shares.size == 1) progress.value > 0f else drawn >= i
            if (showDot) {
                drawCircle(if (inDrift(i)) amber else green, 4.dp.toPx(), Offset(x(i), y(v)))
            }
        }

        // Ziua din lună, la fiecare două zile și pentru ultima.
        summaries.forEachIndexed { i, day ->
            if (i % 2 == (summaries.size - 1) % 2) {
                val text = measurer.measure(day.date.dayOfMonth.toString(), labelStyle)
                drawText(text, topLeft = Offset(x(i) - text.size.width / 2f, size.height - text.size.height))
            }
        }

        // Eticheta pe ultima zi („30% azi”).
        val badgeAlpha = ((progress.value - 0.8f) / 0.2f).coerceIn(0f, 1f)
        if (badgeAlpha > 0f) {
            val lastIdx = shares.lastIndex
            val lastShare = shares[lastIdx]
            val badgeText = measurer.measure("${percent(lastShare.toDouble())} azi", badgeStyle.copy(color = badgeTextColor.copy(alpha = badgeAlpha)))
            val pillW = badgeText.size.width + 14.dp.toPx()
            val pillH = badgeText.size.height + 6.dp.toPx()
            val badgeLeft = (x(lastIdx) - pillW / 2f).coerceIn(left, (size.width - pillW).coerceAtLeast(left))
            val aboveTop = y(lastShare) - pillH - 10.dp.toPx()
            val badgeTop = if (aboveTop >= 0f) aboveTop else (y(lastShare) + 10.dp.toPx()).coerceAtMost(bottomY - pillH)
            val badgeBg = if (inDrift(lastIdx)) amber else green
            drawRoundRect(
                color = badgeBg.copy(alpha = badgeAlpha),
                topLeft = Offset(badgeLeft, badgeTop),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(pillH / 2f),
            )
            drawText(
                badgeText,
                topLeft = Offset(badgeLeft + 7.dp.toPx(), badgeTop + 3.dp.toPx()),
            )
        }
    }
}
