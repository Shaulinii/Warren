package ro.warren.feature.parent

import ro.warren.model.DailySummary
import ro.warren.model.Platform
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Timpul zilnic, săptămânal și pe aplicații, estimat din numărul de postări din feed
 * (~90 s pe clip scurt). Folosit ca să păstrăm contractele din `core:model` neschimbate.
 */
object ScreenTime {
    const val SECONDS_PER_POST = 90

    fun from(
        summaries: List<DailySummary>,
        today: LocalDate = LocalDate.now(),
        driftDays: Int = 0,
    ): ScreenTimeSummary {
        val start = today.minusDays(6)
        val sorted = summaries.sortedBy { it.date }
        val byDate = sorted.associateBy { it.date }
        val driftDates = if (driftDays > 0) sorted.takeLast(driftDays).map { it.date }.toSet() else emptySet()

        val last7Days = (0L..6L).map { offset ->
            val date = start.plusDays(offset)
            val items = byDate[date]?.totalItems ?: 0
            DayUsage(
                date = date,
                minutes = itemsToMinutes(items),
                inDrift = date in driftDates,
            )
        }

        val todayMinutes = last7Days.last().minutes
        val weekTotalMinutes = last7Days.sumOf { it.minutes }
        val activeDays = last7Days.filter { it.minutes > 0 }
        val dailyAverageMinutes = if (activeDays.isEmpty()) 0 else {
            (activeDays.sumOf { it.minutes }.toDouble() / activeDays.size).roundToInt()
        }

        val weekSummaries = sorted.filter { !it.date.isBefore(start) && !it.date.isAfter(today) }
        val totalPlatformItems = weekSummaries.sumOf { summary ->
            Platform.entries.sumOf { summary.platformCounts[it] ?: 0 }
        }
        val byPlatform = if (totalPlatformItems == 0) emptyList() else {
            Platform.entries
                .mapNotNull { platform ->
                    val count = weekSummaries.sumOf { it.platformCounts[platform] ?: 0 }
                    if (count <= 0) null else AppUsage(
                        platform = platform,
                        minutes = itemsToMinutes(count),
                        share = count.toDouble() / totalPlatformItems,
                    )
                }
                .sortedByDescending { it.minutes }
        }

        return ScreenTimeSummary(
            todayMinutes = todayMinutes,
            weekTotalMinutes = weekTotalMinutes,
            dailyAverageMinutes = dailyAverageMinutes,
            last7Days = last7Days,
            byPlatform = byPlatform,
        )
    }

    internal fun itemsToMinutes(items: Int): Int =
        if (items <= 0) 0 else (items * SECONDS_PER_POST / 60.0).roundToInt()
}

data class DayUsage(
    val date: LocalDate,
    val minutes: Int,
    val inDrift: Boolean = false,
)

data class AppUsage(
    val platform: Platform,
    val minutes: Int,
    val share: Double,
)

data class ScreenTimeSummary(
    val todayMinutes: Int,
    val weekTotalMinutes: Int,
    val dailyAverageMinutes: Int,
    val last7Days: List<DayUsage>,
    val byPlatform: List<AppUsage>,
)

internal fun formatDuration(minutes: Int): String = when {
    minutes <= 0 -> "0 min"
    minutes < 60 -> "$minutes min"
    minutes % 60 == 0 -> "${minutes / 60}h"
    else -> "${minutes / 60}h ${minutes % 60}m"
}

internal fun shortDayLabel(date: LocalDate): String = when (date.dayOfWeek) {
    DayOfWeek.MONDAY -> "L"
    DayOfWeek.TUESDAY -> "Ma"
    DayOfWeek.WEDNESDAY -> "Mi"
    DayOfWeek.THURSDAY -> "J"
    DayOfWeek.FRIDAY -> "V"
    DayOfWeek.SATURDAY -> "S"
    DayOfWeek.SUNDAY -> "D"
}
