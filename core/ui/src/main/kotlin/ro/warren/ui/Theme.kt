package ro.warren.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Culorile Warren. Le schimbăm doar aici. */
object WarrenColors {
    val Green = Color(0xFF2E6B4F)
    val GreenLight = Color(0xFF8FC9A9)
    val Sand = Color(0xFFF6F1E7)
    val Ink = Color(0xFF1D2521)
    val Alert = Color(0xFFB3261E)
}

private val Light = lightColorScheme(
    primary = WarrenColors.Green,
    background = WarrenColors.Sand,
    surface = WarrenColors.Sand,
    onBackground = WarrenColors.Ink,
    onSurface = WarrenColors.Ink,
    error = WarrenColors.Alert,
)

private val Dark = darkColorScheme(
    primary = WarrenColors.GreenLight,
    error = Color(0xFFF2B8B5),
)

@Composable
fun WarrenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        content = content,
    )
}
