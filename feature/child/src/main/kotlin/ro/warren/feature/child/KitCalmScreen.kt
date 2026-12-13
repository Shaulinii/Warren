package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ro.warren.ui.ChunkyButton
import ro.warren.ui.KidColors
import ro.warren.ui.KidIcon
import ro.warren.ui.KidIconView
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood

/**
 * Ecranul calm pentru copiii sub 11 ani: Kit, respirația și un singur buton mare, „Sună un adult”
 * (Telefonul Copilului, 116 111). Apare la semnale grave și după „Am nevoie de ajutor”.
 */
@Composable
fun KitCalmScreen(
    onClose: () -> Unit,
    /** Ce s-a întâmplat cu semnul trimis părintelui, după „Am nevoie de ajutor”. `null` la semnale grave. */
    requestState: ChildRequestState? = null,
) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SpeechBubble(
            requestState?.message(young = true)
                ?: "Hei, sunt aici cu tine. Dacă ai văzut ceva care te-a speriat sau te-a întristat, nu e vina ta.",
        )
        Kit(mood = KitMood.Calm, size = 150.dp)
        Text("Hai să respirăm împreună", style = MaterialTheme.typography.titleLarge)
        BreathingCircle()
        ChunkyButton({ dial(context, CHILD_HELPLINE) }, KidColors.ApricotDeep, KidColors.Rust, height = 80.dp) {
            Row(
                Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                KidIconView(KidIcon.Phone, size = 30.dp, color = Color.White)
                Text("Sună un adult", style = MaterialTheme.typography.headlineSmall, color = Color.White)
            }
        }
        Text(
            "Răspunde cineva bun, care ascultă copiii. E gratuit.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { dial(context, EMERGENCY) }) { Text("Pericol mare? 112") }
            TextButton(onClick = onClose) { Text("Sunt bine acum") }
        }
    }
}
