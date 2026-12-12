package ro.warren.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Culorile Warren, din identitatea vizuală cu Kit: pale, calme, fără roșu aprins.
 * Le schimbăm doar aici.
 */
object WarrenColors {
    /** Fundalul de bază. */
    val Oat = Color(0xFFF7F1E6)
    val OatDark = Color(0xFFEFE7D8)
    val Cream = Color(0xFFFBF7EF)
    /** Titluri, butoane principale. */
    val Forest = Color(0xFF2F5D4A)
    val Sage = Color(0xFF8FC1A3)
    val SageDeep = Color(0xFF5E9E7A)
    val SagePale = Color(0xFFE3EFE6)
    val Butter = Color(0xFFF3E2A9)
    /** Textul obișnuit. */
    val Ink = Color(0xFF2B3330)
    val InkSoft = Color(0xFF4A5450)
    /** Atenție blândă: fundal corai pal, text închis. */
    val CoralPale = Color(0xFFF8E1D5)
    val CoralInk = Color(0xFF8A3B30)
    /** În loc de roșu: teracotă, lizibilă pe fundalul deschis. */
    val Terracotta = Color(0xFFA8473A)

    // Kit
    val Fur = Color(0xFFD3E0EB)
    val FurShade = Color(0xFFB9C5CF)
    val Peach = Color(0xFFF4C9B4)
    val Blush = Color(0xFFF2B6A4)
    val Nose = Color(0xFFE59484)
    val Tongue = Color(0xFFEE9F93)
}

private val Light = lightColorScheme(
    primary = WarrenColors.Forest,
    onPrimary = WarrenColors.Cream,
    primaryContainer = WarrenColors.SagePale,
    onPrimaryContainer = WarrenColors.Forest,
    secondary = WarrenColors.SageDeep,
    onSecondary = Color.White,
    secondaryContainer = WarrenColors.SagePale,
    onSecondaryContainer = WarrenColors.Ink,
    tertiaryContainer = WarrenColors.Butter,
    onTertiaryContainer = WarrenColors.Ink,
    background = WarrenColors.Oat,
    surface = WarrenColors.Oat,
    onBackground = WarrenColors.Ink,
    onSurface = WarrenColors.Ink,
    surfaceContainer = WarrenColors.OatDark,
    surfaceVariant = WarrenColors.OatDark,
    onSurfaceVariant = WarrenColors.InkSoft,
    outline = Color(0xFF8C948F),
    error = WarrenColors.Terracotta,
    onError = Color.White,
    errorContainer = WarrenColors.CoralPale,
    onErrorContainer = WarrenColors.CoralInk,
)

private val Dark = darkColorScheme(
    primary = WarrenColors.Sage,
    onPrimary = Color(0xFF0B3321),
    background = Color(0xFF151A19),
    surface = Color(0xFF151A19),
    onBackground = Color(0xFFE6EBE8),
    onSurface = Color(0xFFE6EBE8),
    surfaceContainer = Color(0xFF202826),
    surfaceVariant = Color(0xFF202826),
    onSurfaceVariant = Color(0xFFAAB6AF),
    outline = Color(0xFF5E6B64),
    secondaryContainer = Color(0xFF2B4A3B),
    onSecondaryContainer = WarrenColors.SagePale,
    error = Color(0xFFF0B9A8),
    errorContainer = Color(0xFF4A2A22),
    onErrorContainer = WarrenColors.CoralPale,
)

/** Colțuri rotunde, prietenoase. */
private val WarrenShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
)

@Composable
fun WarrenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) Dark else Light,
        shapes = WarrenShapes,
        content = content,
    )
}
