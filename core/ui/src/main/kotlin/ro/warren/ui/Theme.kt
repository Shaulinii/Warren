package ro.warren.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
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

/**
 * Aceeași paletă caldă ca în „Lumea lui Kit” (fundal însorit, cer, mentă, soare), pentru toată aplicația,
 * dar cu verdele Warren pentru butoane și tot ce e „normal”. Atenția rămâne caisă închisă, ca în grafice
 * să se vadă clar diferența dintre o zi obișnuită și derivă.
 */
private val Light = lightColorScheme(
    primary = WarrenColors.Forest,
    onPrimary = Color.White,
    primaryContainer = KidColors.Mint,
    onPrimaryContainer = KidColors.Plum,
    secondary = KidColors.SkyDeep,
    onSecondary = Color.White,
    secondaryContainer = KidColors.Sky,
    onSecondaryContainer = KidColors.Plum,
    tertiaryContainer = KidColors.Sun,
    onTertiaryContainer = KidColors.Plum,
    background = KidColors.Sunlight,
    surface = KidColors.Sunlight,
    onBackground = KidColors.Plum,
    onSurface = KidColors.Plum,
    // Cardurile: hârtie caldă peste fundalul însorit, în loc de lila implicit din Material.
    surfaceContainerLowest = KidColors.Paper,
    surfaceContainerLow = KidColors.Paper,
    surfaceContainer = KidColors.Paper,
    surfaceContainerHigh = KidColors.Paper,
    surfaceContainerHighest = KidColors.Paper,
    surfaceBright = KidColors.Paper,
    surfaceDim = KidColors.Sunlight,
    surfaceVariant = Color(0xFFEDE0C8),
    onSurfaceVariant = KidColors.PlumSoft,
    outline = Color(0xFFB8A99A),
    outlineVariant = Color(0xFFE6D9C6),
    error = KidColors.Rust,
    onError = Color.White,
    errorContainer = Color(0xFFFCE3D4),
    onErrorContainer = KidColors.Rust,
)

/** Colțuri rotunde, prietenoase. */
private val WarrenShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
)

/**
 * Tema Warren, mereu luminoasă: aceeași pe toate telefoanele, oricare ar fi tema sistemului,
 * ca demo-ul să arate la fel pe scenă.
 */
@Composable
fun WarrenTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Light, shapes = WarrenShapes, content = content)
}
