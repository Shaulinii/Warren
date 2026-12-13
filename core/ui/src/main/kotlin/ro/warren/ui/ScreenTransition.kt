package ro.warren.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Trecerea jucăușă dintre ecrane, aceeași în toată aplicația.
 *
 * Înainte (ecran nou, de exemplu PIN-ul după „Setări pentru părinte”): noul ecran „sare” din mic,
 * cu un arc ușor elastic, iar cel vechi se dă puțin în spate și se stinge.
 * Înapoi: invers, ca un zoom-out. Direcția o dă [depth]: un ecran mai adânc înseamnă „înainte”.
 *
 * Conținutul primește starea lui, nu pe cea curentă: în timpul animației ecranul vechi se desenează
 * în continuare cu datele lui.
 */
@Composable
fun <S> PlayfulScreens(
    target: S,
    modifier: Modifier = Modifier,
    depth: (S) -> Int = { 0 },
    content: @Composable (S) -> Unit,
) {
    AnimatedContent(
        targetState = target,
        modifier = modifier,
        transitionSpec = { playfulTransition(forward = depth(targetState) >= depth(initialState)) },
        label = "screens",
    ) { state -> content(state) }
}

/** Pop la intrare, zoom ușor și fade la ieșire. */
fun playfulTransition(forward: Boolean): ContentTransform {
    val pop = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
    val enter = fadeIn(tween(durationMillis = 200)) +
        scaleIn(animationSpec = pop, initialScale = if (forward) 0.86f else 1.1f)
    val exit = fadeOut(tween(durationMillis = 150)) +
        scaleOut(animationSpec = tween(durationMillis = 200), targetScale = if (forward) 1.08f else 0.9f)
    return enter togetherWith exit
}
