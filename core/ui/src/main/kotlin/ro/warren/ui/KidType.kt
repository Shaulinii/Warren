package ro.warren.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import ro.warren.core.ui.R

/**
 * Nunito, un font rotunjit (licență OFL, în `res/font`), doar pentru „Lumea lui Kit”.
 * Literele rotunde par prietenoase și se citesc ușor de copiii care abia au învățat să citească.
 * Are toate diacriticele românești (ș, ț cu virgulă).
 */
val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

/** Textele mari sunt mai groase: un copil vede întâi forma cuvântului. */
internal val KidTypography: Typography = Typography().let { base ->
    fun TextStyle.kid(weight: FontWeight) = copy(fontFamily = Nunito, fontWeight = weight)
    Typography(
        displayLarge = base.displayLarge.kid(FontWeight.ExtraBold),
        displayMedium = base.displayMedium.kid(FontWeight.ExtraBold),
        displaySmall = base.displaySmall.kid(FontWeight.ExtraBold),
        headlineLarge = base.headlineLarge.kid(FontWeight.ExtraBold),
        headlineMedium = base.headlineMedium.kid(FontWeight.ExtraBold),
        headlineSmall = base.headlineSmall.kid(FontWeight.ExtraBold),
        titleLarge = base.titleLarge.kid(FontWeight.Bold),
        titleMedium = base.titleMedium.kid(FontWeight.Bold),
        titleSmall = base.titleSmall.kid(FontWeight.Bold),
        bodyLarge = base.bodyLarge.kid(FontWeight.SemiBold),
        bodyMedium = base.bodyMedium.kid(FontWeight.SemiBold),
        bodySmall = base.bodySmall.kid(FontWeight.SemiBold),
        labelLarge = base.labelLarge.kid(FontWeight.Bold),
        labelMedium = base.labelMedium.kid(FontWeight.Bold),
        labelSmall = base.labelSmall.kid(FontWeight.Bold),
    )
}
