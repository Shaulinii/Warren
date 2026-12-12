package ro.warren.feature.child

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.ui.ChunkyButton
import ro.warren.ui.KidColors
import ro.warren.ui.speechBubbleShape
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood
import ro.warren.ui.kit.LocalKitGaze
import ro.warren.ui.kit.kitGazeSource
import ro.warren.ui.kit.rememberKitGaze

/**
 * „Lumea lui Kit”, pentru copiii sub 11 ani. Kit vorbește la persoana întâi, iar ecranul are doar
 * trei butoane mari: ajutor, o discuție cu părintele și starea zilei. Fără cifre și fără grafice.
 * Se folosește în `KidTheme`.
 */
@Composable
fun YoungHomeScreen(
    collectorEnabled: Boolean,
    onEnableCollector: () -> Unit,
    paired: Boolean,
    /** „Am nevoie de ajutor” deschide ecranul calm cu „Sună un adult”; restul rămân aici. */
    onRequest: (ChildRequestKind) -> Unit,
    requestState: ChildRequestState?,
    mood: ChildMood?,
    moodShared: Boolean,
    onPickMood: (ChildMood) -> Unit,
    onShareMood: () -> Unit,
    onOpenStory: () -> Unit,
    onParentSettings: () -> Unit,
    demo: ChildDemoActions? = null,
) {
    var moodOpen by rememberSaveable { mutableStateOf(false) }
    val gaze = rememberKitGaze()
    CompositionLocalProvider(LocalKitGaze provides gaze) {
        Column(
            Modifier.fillMaxSize().kitGazeSource(gaze).verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SpeechBubble(kitSays(collectorEnabled, requestState, moodOpen))
            Kit(mood = kitMood(collectorEnabled, requestState, mood), size = 190.dp)
            if (!collectorEnabled) {
                ChunkyButton(onEnableCollector, KidColors.Mint, KidColors.MintDeep, height = 64.dp) {
                    Text("⏰  Trezește-l pe Kit (cu un părinte)", style = MaterialTheme.typography.titleMedium, color = KidColors.Plum)
                }
            }
            if (paired) {
                BigButton("🆘", "Am nevoie de ajutor", KidColors.Apricot, KidColors.ApricotEdge) { onRequest(ChildRequestKind.HELP) }
                BigButton("💬", "Vreau să vorbim", KidColors.Sky, KidColors.SkyEdge) { onRequest(ChildRequestKind.TALK) }
            }
            BigButton("😊", "Cum mă simt azi?", KidColors.Sun, KidColors.SunDeep) { moodOpen = !moodOpen }
            if (moodOpen) {
                MoodCheckIn(mood, moodShared, onPickMood, onShareMood.takeIf { paired } ?: {}, young = true)
            }
            ChunkyButton(onOpenStory, KidColors.Mint, KidColors.MintDeep, height = 64.dp) {
                Text("✨  Ce fac eu pe telefonul tău?", style = MaterialTheme.typography.titleMedium, color = KidColors.Plum)
            }
            DemoButtons(demo)
            TextButton(onClick = onParentSettings) {
                Text("Pentru părinte", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun kitSays(collectorEnabled: Boolean, state: ChildRequestState?, moodOpen: Boolean): String = when {
    state != null && state.kind != ChildRequestKind.HELP -> state.message(young = true)
    !collectorEnabled -> "Zzz… Acum dorm. Roagă un părinte să mă trezească."
    moodOpen -> "Alege o față. Nu există răspuns greșit!"
    else -> "Salut! Eu sunt Kit. Stau cu tine cât te uiți la clipuri și am grijă să fie totul bine."
}

private fun kitMood(collectorEnabled: Boolean, state: ChildRequestState?, mood: ChildMood?): KitMood = when {
    !collectorEnabled -> KitMood.Sleepy
    state?.status == RequestStatus.SENT -> KitMood.Happy
    mood == ChildMood.SAD || mood == ChildMood.ANGRY -> KitMood.Concerned
    else -> KitMood.Happy
}

/** Ce spune Kit, într-un balon alb deasupra lui. */
@Composable
internal fun SpeechBubble(text: String) {
    Box(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer, speechBubbleShape())
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 34.dp),
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

/** Un buton cât jumătate de palmă: o față mare și două-trei cuvinte. Se apasă ca o jucărie. */
@Composable
private fun BigButton(emoji: String, text: String, color: Color, edge: Color, onClick: () -> Unit) {
    ChunkyButton(onClick, color, edge, height = 92.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(emoji, fontSize = 38.sp)
            Text(text, style = MaterialTheme.typography.headlineSmall, color = KidColors.Plum)
        }
    }
}
