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
    val SandDark = Color(0xFFEDE5D6)
    val GreenPale = Color(0xFFD6EADF)
    val AlertPale = Color(0xFFF8DEDA)
    val Amber = Color(0xFFB56917)
    val AmberLight = Color(0xFFF2BE72)
    val AmberPale = Color(0xFFFBECD6)
    val AmberDarkSurface = Color(0xFF3A2A14)
    val GreenDarkSurface = Color(0xFF1F382B)
    val AmberInk = Color(0xFF4A2B08)
}

private val Light = lightColorScheme(
    primary = WarrenColors.Green,
    background = WarrenColors.Sand,
    surface = WarrenColors.Sand,
    onBackground = WarrenColors.Ink,
    onSurface = WarrenColors.Ink,
    error = WarrenColors.Alert,
    errorContainer = WarrenColors.AlertPale,
    onErrorContainer = Color(0xFF5C1410),
    secondaryContainer = WarrenColors.GreenPale,
    onSecondaryContainer = WarrenColors.Ink,
    surfaceContainer = WarrenColors.SandDark,
    surfaceVariant = WarrenColors.SandDark,
    onSurfaceVariant = Color(0xFF55605A),
)

private val Dark = darkColorScheme(
    primary = WarrenColors.GreenLight,
    onPrimary = Color(0xFF0B3321),
    background = Color(0xFF131917),
    surface = Color(0xFF131917),
    onBackground = Color(0xFFE3E9E5),
    onSurface = Color(0xFFE3E9E5),
    surfaceContainer = Color(0xFF1E2622),
    surfaceVariant = Color(0xFF1E2622),
    onSurfaceVariant = Color(0xFFAAB6AF),
    outline = Color(0xFF5E6B64),
    secondaryContainer = Color(0xFF2B4A3B),
    onSecondaryContainer = Color(0xFFD6EADF),
    error = Color(0xFFF2B8B5),
    errorContainer = Color(0xFF4A1F1B),
    onErrorContainer = Color(0xFFFFDAD5),
)

@Composable
fun WarrenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        content = content,
    )
}
