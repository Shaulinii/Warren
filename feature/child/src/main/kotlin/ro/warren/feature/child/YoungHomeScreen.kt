package ro.warren.feature.child

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.ui.ChunkyButton
import ro.warren.ui.KidColors
import ro.warren.ui.speechBubbleShape
import ro.warren.ui.kit.KitMood
import ro.warren.ui.kit.LocalKitGaze
import ro.warren.ui.kit.kitGazeSource
import ro.warren.ui.kit.rememberKitGaze

/**
 * „Lumea lui Kit”, pentru copiii sub 11 ani, care abia învață să citească. În loc de liste de butoane,
 * Kit stă în camera lui ca un animăluț: îl mângâi, îl muți, îi dai de mâncare. El întreabă în balon
 * „Cum te simți azi?”, iar copilul răspunde apăsând pe o față desenată; fața ajunge direct la părinte. Ajutorul rămâne mereu la vedere.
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
    var reaction by remember { mutableStateOf<String?>(null) }
    var reactionId by remember { mutableIntStateOf(0) }
    fun say(text: String) {
        reaction = text
        reactionId++
    }
    LaunchedEffect(reactionId) {
        delay(3500)
        reaction = null
    }
    LaunchedEffect(requestState) {
        val state = requestState ?: return@LaunchedEffect
        // Starea zilei pleacă singură; Kit vorbește despre ea doar dacă n-a mers.
        val quiet = state.kind == ChildRequestKind.HELP ||
            (state.kind == ChildRequestKind.MOOD && state.status != RequestStatus.FAILED)
        if (!quiet) say(state.message(young = true))
    }
    var askAgain by rememberSaveable { mutableStateOf(false) }
    var demoOpen by rememberSaveable { mutableStateOf(false) }
    val asking = collectorEnabled && (mood == null || askAgain)

    val gaze = rememberKitGaze()
    CompositionLocalProvider(LocalKitGaze provides gaze) {
        // Ecran fix, fără derulare: balonul are mereu aceeași înălțime, ca să nu miște camera.
        Column(
            Modifier.fillMaxSize().kitGazeSource(gaze).padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val text = reaction ?: when {
                !collectorEnabled -> "Zzz… Acum dorm. Roagă un părinte să mă trezească."
                asking -> if (mood == null) "Salut! Eu sunt Kit. Cum te simți azi?" else "Cum te simți acum?"
                else -> "Mângâie-mă, ține-mă apăsat ca să mă muți sau dă-mi ceva bun de mâncare!"
            }
            SpeechBubble(text, height = 180.dp, onTap = { if (collectorEnabled && reaction == null) askAgain = true }) {
                if (reaction == null && asking) {
                    MoodFaces(mood) { picked ->
                        onPickMood(picked)
                        // Copiii mici nu aleg dacă află părintele: starea pleacă direct, criptată.
                        if (paired) onShareMood()
                        askAgain = false
                        say(picked.kitAnswer)
                    }
                }
            }
            KitRoom(
                mood = kitMood(collectorEnabled, asking, mood),
                onEvent = { event ->
                    when (event) {
                        KitRoomEvent.Petted -> say("Hihi, îmi place! Mai mângâie-mă.")
                        KitRoomEvent.Carried -> say("Uau, zbor! Unde mă duci?")
                        is KitRoomEvent.Fed -> say(event.food.thanks)
                    }
                },
                modifier = Modifier.weight(1f),
            )
            if (!collectorEnabled) {
                ChunkyButton(onEnableCollector, KidColors.Mint, KidColors.MintDeep, height = 60.dp) {
                    Text("Trezește-l pe Kit (cu un părinte)", style = MaterialTheme.typography.titleMedium, color = KidColors.Plum)
                }
            }
            if (paired) HelpButtons(onRequest)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StoryButton(onOpenStory)
                if (demo != null) DemoMenuButton { demoOpen = true }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onParentSettings) {
                    Text("Pentru părinte", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    if (demoOpen && demo != null) DemoMenu(demo) { demoOpen = false }
}

/** Ce răspunde Kit după ce copilul alege o față. */
private val ChildMood.kitAnswer: String
    get() = when (this) {
        ChildMood.GREAT, ChildMood.GOOD -> "Ce bine! Mă bucur."
        ChildMood.OK -> "Mulțumesc că mi-ai spus."
        ChildMood.SAD -> "Îmi pare rău. Sunt aici cu tine."
        ChildMood.ANGRY -> "Se mai întâmplă. Sunt aici cu tine."
    }

private fun kitMood(collectorEnabled: Boolean, asking: Boolean, mood: ChildMood?): KitMood = when {
    !collectorEnabled -> KitMood.Sleepy
    asking -> KitMood.Curious
    mood == ChildMood.SAD || mood == ChildMood.ANGRY -> KitMood.Concerned
    else -> KitMood.Calm
}

/** Ce spune Kit, într-un balon deasupra lui. Sub text pot apărea răspunsuri de apăsat. */
@Composable
internal fun SpeechBubble(
    text: String,
    height: Dp? = null,
    onTap: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        Modifier.fillMaxWidth().let { if (height != null) it.height(height) else it }
            .background(MaterialTheme.colorScheme.surfaceContainer, speechBubbleShape())
            .let { if (onTap != null) it.clickable(onClick = onTap) else it }
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        content()
    }
}
