package ro.warren.feature.child

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.ui.ChunkyButton
import ro.warren.ui.KidColors
import ro.warren.ui.KidIcon
import ro.warren.ui.KidIconView
import ro.warren.ui.MoodFace

/** Cele cinci fețe din balonul lui Kit. Copilul apasă una, fără să trebuiască să citească. */
@Composable
internal fun MoodFaces(selected: ChildMood?, onPick: (ChildMood) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        ChildMood.entries.forEach { mood ->
            val chosen = mood == selected
            Box(
                Modifier.size(56.dp)
                    .background(if (chosen) KidColors.SunDeep else Color.Transparent, CircleShape)
                    .padding(4.dp)
                    .clickable { onPick(mood) }
                    .semantics { contentDescription = mood.childLabel },
            ) { MoodFace(mood, size = 48.dp) }
        }
    }
}

/** Ajutorul și discuția cu părintele: două butoane mari, cu iconiță și un singur cuvânt. */
@Composable
internal fun HelpButtons(onRequest: (ChildRequestKind) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconChunky(KidIcon.Heart, "Ajutor", KidColors.Apricot, KidColors.ApricotEdge, Modifier.weight(1f)) {
            onRequest(ChildRequestKind.HELP)
        }
        IconChunky(KidIcon.Talk, "Vorbim", KidColors.Sky, KidColors.SkyEdge, Modifier.weight(1f)) {
            onRequest(ChildRequestKind.TALK)
        }
    }
}

/** Cartea: povestea lui Kit despre ce face el pe telefon. */
@Composable
internal fun StoryButton(onOpen: () -> Unit) {
    Box(
        Modifier.size(64.dp).background(KidColors.Mint, CircleShape).clickable(onClick = onOpen)
            .semantics { contentDescription = "Povestea lui Kit" },
        contentAlignment = Alignment.Center,
    ) { KidIconView(KidIcon.Book, size = 34.dp) }
}

/** Butonul pentru prezentare, lângă carte. Deschide meniul cu acțiunile demo. */
@Composable
internal fun DemoMenuButton(onOpen: () -> Unit) {
    Box(
        Modifier.size(64.dp).background(KidColors.Sky, CircleShape).clickable(onClick = onOpen)
            .semantics { contentDescription = "Meniul demo" },
        contentAlignment = Alignment.Center,
    ) { Text("Demo", style = MaterialTheme.typography.labelLarge, color = KidColors.Plum) }
}

/** Acțiunile demo într-o fereastră separată, ca ecranul copilului să rămână fix, fără derulare. */
@Composable
internal fun DemoMenu(actions: ChildDemoActions, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Demo") },
        text = { DemoButtons(actions) },
        confirmButton = { TextButton(onClick = onClose) { Text("Închide") } },
    )
}

@Composable
private fun IconChunky(
    icon: KidIcon,
    word: String,
    color: Color,
    edge: Color,
    modifier: Modifier,
    height: androidx.compose.ui.unit.Dp = 96.dp,
    onClick: () -> Unit,
) {
    ChunkyButton(onClick, color, edge, modifier = modifier, height = height) {
        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            KidIconView(icon, size = if (height > 70.dp) 40.dp else 26.dp)
            Text(word, style = MaterialTheme.typography.titleMedium, color = KidColors.Plum)
        }
    }
}
