package ro.warren.feature.child

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private const val BREATH_MILLIS = 4000

/** Un cerc care crește și scade încet: inspiră 4 secunde, expiră 4 secunde. */
@Composable
internal fun BreathingCircle(modifier: Modifier = Modifier) {
    var inhale by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(BREATH_MILLIS.toLong())
            inhale = !inhale
        }
    }
    val scale by animateFloatAsState(if (inhale) 1f else 0.6f, tween(BREATH_MILLIS), label = "breath")
    Box(modifier.size(180.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(180.dp).scale(scale)
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
        )
        Text(if (inhale) "Inspiră" else "Expiră", style = MaterialTheme.typography.titleMedium)
    }
}
