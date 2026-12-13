package ro.warren.feature.child

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import ro.warren.ui.ChunkyButton
import ro.warren.ui.KidColors
import ro.warren.ui.KidIcon
import ro.warren.ui.KidIconView
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood

private class StoryCard(val picture: KidIcon, val mood: KitMood, val title: String, val text: String)

private val Story = listOf(
    StoryCard(
        KidIcon.Book, KitMood.Curious, "Eu citesc doar titlurile",
        "Când te uiți la clipuri, eu citesc doar ce scrie sub ele. Ca un bibliotecar care se uită la coperțile cărților.",
    ),
    StoryCard(
        KidIcon.Lock, KitMood.Calm, "Ce e al tău rămâne al tău",
        "Nu citesc mesajele tale și nu fac poze ecranului. Clipurile pe care le vezi nu pleacă de pe telefonul tău.",
    ),
    StoryCard(
        KidIcon.Heart, KitMood.Happy, "Părinții tăi află puțin",
        "Ei află doar dacă vezi prea multe lucruri triste sau urâte, nu ce anume. Și tu le poți spune oricând ceva, din butoanele mari.",
    ),
)

/** Confidențialitatea explicată de Kit în trei cartonașe, pentru copiii sub 11 ani. */
@Composable
fun KitStoryScreen(onDone: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    val card = Story[page]
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            TextButton(onClick = { if (page == 0) onDone() else page-- }) { Text("← Înapoi") }
        }
        Spacer(Modifier.weight(0.2f))
        Box(
            Modifier.size(150.dp).background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) { KidIconView(card.picture, size = 72.dp, color = KidColors.ApricotDeep) }
        Text(card.title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Text(card.text, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Kit(mood = card.mood, size = 120.dp)
        Spacer(Modifier.weight(0.3f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Story.indices.forEach { i ->
                Box(
                    Modifier.size(if (i == page) 14.dp else 10.dp).background(
                        if (i == page) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                        CircleShape,
                    ),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        ChunkyButton({ if (page < Story.lastIndex) page++ else onDone() }, KidColors.ApricotDeep, KidColors.Rust, height = 68.dp) {
            Text(
                if (page < Story.lastIndex) "Mai departe  →" else "Am înțeles!",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}
