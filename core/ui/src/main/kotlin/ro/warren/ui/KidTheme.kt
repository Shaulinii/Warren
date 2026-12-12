package ro.warren.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * „Lumea lui Kit”: culorile pentru copiii sub 11 ani. Calde și vesele, tot fără roșu aprins.
 * Mereu luminoasă: un copil mic recunoaște mai ușor butoanele colorate.
 */
object KidColors {
    val Sunlight = Color(0xFFFFF4DC)
    val Paper = Color(0xFFFFFBF2)
    val Apricot = Color(0xFFFFB38A)
    val ApricotDeep = Color(0xFFD9653A)
    val Sky = Color(0xFFBFE3F5)
    val SkyDeep = Color(0xFF2F78A8)
    val Sun = Color(0xFFFFD66B)
    val SunDeep = Color(0xFFE0A82E)
    val Mint = Color(0xFFBDE8CF)
    val MintDeep = Color(0xFF5FAE85)
    val SkyEdge = Color(0xFF8CC3E0)
    val ApricotEdge = Color(0xFFE88E62)
    val Rust = Color(0xFF9E4526)
    val Plum = Color(0xFF3D2C4F)
    val PlumSoft = Color(0xFF6B5A7A)
}

private val KidScheme = lightColorScheme(
    primary = KidColors.ApricotDeep,
    onPrimary = Color.White,
    primaryContainer = KidColors.Apricot,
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
    surfaceContainer = KidColors.Paper,
    surfaceVariant = KidColors.Paper,
    onSurfaceVariant = KidColors.PlumSoft,
    error = KidColors.ApricotDeep,
    errorContainer = KidColors.Apricot,
    onErrorContainer = KidColors.Plum,
)

/** Colțuri foarte rotunde: totul arată ca o jucărie moale. */
private val KidShapes = Shapes(
    small = RoundedCornerShape(20.dp),
    medium = RoundedCornerShape(32.dp),
    large = RoundedCornerShape(44.dp),
)

@Composable
fun KidTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = KidScheme, shapes = KidShapes, typography = KidTypography, content = content)
}
