package ro.warren.feature.parent

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp

/**
 * Grafic compact pe 7 zile cu timpul zilnic estimat în aplicațiile monitorizate.
 * Zilele normale folosesc culoarea primară, iar zilele în derivă sunt marcate discret cu culoarea de alertă.
 */
@Composable
internal fun WeeklyTimeChart(
    days: List<DayUsage>,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val colors = MaterialTheme.colorScheme
    val dayStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)
    val todayStyle = dayStyle.copy(color = colors.onSurface, fontWeight = FontWeight.SemiBold)
    val valueStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)

    Canvas(modifier) {
        if (days.isEmpty()) return@Canvas
        val topPad = 18.dp.toPx()
        val bottomPad = 20.dp.toPx()
        val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(16.dp.toPx())
        val slotWidth = size.width / days.size
        val barWidth = (slotWidth * 0.48f).coerceAtMost(28.dp.toPx())
        val maxMinutes = (days.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(30)
        val peakIndex = days.indices.maxByOrNull { days[it].minutes } ?: -1
        val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

        days.forEachIndexed { i, day ->
            val left = slotWidth * i + (slotWidth - barWidth) / 2f
            val centerX = left + barWidth / 2f

            // Fundal discret pentru fiecare zi, ca proporția să fie clară și la valori mici.
            drawRoundRect(
                color = colors.onSurface.copy(alpha = 0.07f),
                topLeft = Offset(left, topPad),
                size = Size(barWidth, chartHeight),
                cornerRadius = corner,
            )

            if (day.minutes > 0) {
                val ratio = (day.minutes.toFloat() / maxMinutes).coerceIn(0f, 1f)
                val barHeight = (chartHeight * ratio).coerceAtLeast(4.dp.toPx())
                val barTop = topPad + chartHeight - barHeight
                drawRoundRect(
                    color = if (day.inDrift) colors.error else colors.primary,
                    topLeft = Offset(left, barTop),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner,
                )

                val showPeak = i == peakIndex
                val showToday = i == days.lastIndex && days.lastIndex - peakIndex >= 2
                if (showPeak || showToday) {
                    val text = measurer.measure(formatDuration(day.minutes), valueStyle)
                    val labelX = (centerX - text.size.width / 2f)
                        .coerceIn(0f, (size.width - text.size.width).coerceAtLeast(0f))
                    val labelY = (barTop - text.size.height - 2.dp.toPx()).coerceAtLeast(0f)
                    drawText(text, topLeft = Offset(labelX, labelY))
                }
            }

            val dayText = measurer.measure(shortDayLabel(day.date), if (i == days.lastIndex) todayStyle else dayStyle)
            drawText(
                dayText,
                topLeft = Offset(centerX - dayText.size.width / 2f, size.height - dayText.size.height),
            )
        }
    }
}
