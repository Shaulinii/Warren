package ro.warren.feature.child

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood
import kotlin.math.roundToInt

/** Ce i s-a întâmplat lui Kit în cameră, ca ecranul să-l pună să răspundă în balon. */
internal sealed interface KitRoomEvent {
    data object Petted : KitRoomEvent
    data object Carried : KitRoomEvent
    data class Fed(val food: KitFood) : KitRoomEvent
}

private val KitWidth = 130.dp
private val FoodSize = 56.dp

/**
 * Camera lui Kit, ca un animăluț de jucărie: îl mângâi frecând cu degetul, îl ții apăsat ca să-l
 * muți prin cameră și îi tragi mâncarea de pe farfurie până la el. Nu trimite nimic nicăieri.
 *
 * @param mood fața lui Kit când nu se joacă nimeni cu el
 */
@Composable
internal fun KitRoom(mood: KitMood, onEvent: (KitRoomEvent) -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth().clip(MaterialTheme.shapes.large)) {
        val density = LocalDensity.current
        val roomW = constraints.maxWidth.toFloat()
        val roomH = constraints.maxHeight.toFloat()
        val kitW = with(density) { KitWidth.toPx() }
        val kitH = kitW * 1.25f
        val food = with(density) { FoodSize.toPx() }
        val shelfY = roomH * SHELF_Y
        // Kit stă mereu cu picioarele pe podea și nu ajunge la raftul cu mâncare.
        val minY = maxOf(roomH * FLOOR_TOP + with(density) { 14.dp.toPx() } - kitH, shelfY + with(density) { 10.dp.toPx() })
        val maxY = roomH - kitH - with(density) { 6.dp.toPx() }

        // La început stă în mijlocul covorului, cu picioarele pe centrul lui (vezi RoomBackdrop).
        val onRug = (roomH * RUG_CENTER_Y + with(density) { 6.dp.toPx() } - kitH).coerceIn(minY, maxY)
        var kitPos by remember(roomW, roomH) { mutableStateOf(Offset((roomW - kitW) / 2, onRug)) }
        var carrying by remember { mutableStateOf(false) }
        var cheerful by remember { mutableStateOf(false) }
        val hop = remember { Animatable(0f) }
        val hearts = remember { mutableStateListOf<Pair<Long, Offset>>() }
        val scope = rememberCoroutineScope()
        val haptic = LocalHapticFeedback.current
        var cheerJob by remember { mutableStateOf<Job?>(null) }

        fun cheer(millis: Long, jump: Boolean) {
            cheerJob?.cancel()
            cheerJob = scope.launch {
                cheerful = true
                if (jump) {
                    hop.animateTo(-with(density) { 26.dp.toPx() }, tween(150))
                    hop.animateTo(0f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMediumLow))
                }
                delay(millis)
                cheerful = false
            }
        }

        RoomBackdrop()

        // Raftul cu mâncare, pe peretele din stânga. Ce a mâncat Kit revine după câteva secunde.
        val shelfX = with(density) { 16.dp.toPx() }
        val plate = KitFood.entries.mapIndexed { i, f -> f to Offset(shelfX + food * 0.1f + i * food * 1.05f, shelfY - food) }
        Shelf(Offset(shelfX - food * 0.1f, shelfY), width = food * 3.35f)
        var dragging by remember { mutableStateOf<KitFood?>(null) }
        var dragOffset by remember { mutableStateOf(Offset.Zero) }
        var eatenAt by remember { mutableLongStateOf(0L) }
        val eaten = remember { mutableStateListOf<KitFood>() }
        LaunchedEffect(eatenAt) {
            if (eaten.isNotEmpty()) {
                delay(3500)
                eaten.clear()
            }
        }
        plate.forEach { (item, home) ->
            if (item in eaten) return@forEach
            val offset = if (dragging == item) home + dragOffset else home
            KitFoodView(
                item,
                size = FoodSize,
                modifier = Modifier
                    .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
                    .scale(if (dragging == item) 1.15f else 1f)
                    .pointerInput(item, home) {
                        detectDragGestures(
                            onDragStart = { dragging = item; dragOffset = Offset.Zero },
                            onDragCancel = { dragging = null },
                            onDragEnd = {
                                val center = home + dragOffset + Offset(food / 2, food / 2)
                                val mouth = kitPos + Offset(kitW * 0.5f, kitH * 0.5f)
                                if ((center - mouth).getDistance() < kitW * 0.6f) {
                                    eaten += item
                                    eatenAt = System.currentTimeMillis()
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    cheer(1800, jump = true)
                                    onEvent(KitRoomEvent.Fed(item))
                                }
                                dragging = null
                            },
                        ) { change, delta ->
                            change.consume()
                            dragOffset += delta
                        }
                    },
            )
        }

        val shown = when {
            carrying || cheerful -> KitMood.Happy
            dragging != null -> KitMood.Curious
            else -> mood
        }
        Box(
            Modifier
                .offset { IntOffset(kitPos.x.roundToInt(), (kitPos.y + hop.value).roundToInt()) }
                .scale(if (carrying) 1.08f else 1f)
                .pointerInput(roomW, roomH) {
                    detectKitTouches(
                        onPetStroke = { at ->
                            hearts += System.nanoTime() to (kitPos + at)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (!cheerful) onEvent(KitRoomEvent.Petted)
                            cheer(1200, jump = false)
                        },
                        onPickUp = {
                            carrying = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onEvent(KitRoomEvent.Carried)
                        },
                        onCarry = { delta ->
                            kitPos = Offset(
                                (kitPos.x + delta.x).coerceIn(0f, roomW - kitW),
                                (kitPos.y + delta.y).coerceIn(minY, maxY),
                            )
                        },
                        onDrop = { carrying = false },
                    )
                },
        ) {
            Kit(mood = shown, size = KitWidth)
        }

        hearts.toList().forEach { (id, origin) ->
            androidx.compose.runtime.key(id) {
                FloatingHeart(origin) { hearts.removeAll { it.first == id } }
            }
        }
    }
}
