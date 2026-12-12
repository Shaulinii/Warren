package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.warren.model.ChildVisibility
import ro.warren.model.ClassifiedItem
import ro.warren.model.DailySummary
import ro.warren.model.Topic
import ro.warren.ui.label
import kotlin.math.roundToInt

/**
 * Feed-ul copilului de azi, cât îi permite părintele să vadă ([ChildVisibility]):
 * - [ChildVisibility.MINIMAL]: nimic;
 * - [ChildVisibility.PARTIAL]: o sugestie, fără cifre;
 * - [ChildVisibility.FULL]: cifrele zilei și sugestia.
 *
 * Categoriile de risc nu apar niciodată aici: copilului nu i se arată alerte.
 */
@Composable
fun TodayCard(today: DailySummary?, visibility: ChildVisibility) {
    if (visibility == ChildVisibility.MINIMAL) return
    ChildCard("Feed-ul tău de azi") {
        if (today == null || today.totalItems == 0) {
            Text("Încă n-ai derulat nimic azi.", style = MaterialTheme.typography.bodyMedium)
            return@ChildCard
        }
        if (visibility == ChildVisibility.FULL) {
            Text("Ai văzut ${today.totalItems} postări.", style = MaterialTheme.typography.bodyLarge)
            val platforms = today.platformCounts.entries.sortedByDescending { it.value }
            Text(platforms.joinToString(" · ") { "${it.key.label} ${it.value}" }, style = MaterialTheme.typography.bodyMedium)
            val topics = today.topicCounts.filterKeys { it != Topic.OTHER }.entries.sortedByDescending { it.value }.take(3)
            if (topics.isNotEmpty()) {
                Text("Cel mai des: " + topics.joinToString(", ") { it.key.label.lowercase() }, style = MaterialTheme.typography.bodyMedium)
            }
            today.diversity?.let {
                Text("Varietate: ${(it * 100).roundToInt()} din 100", style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text(suggestion(today), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
    }
}

/** Peste atâtea postări într-o zi, cam o oră de video scurte, îi sugerăm o pauză. */
internal const val LONG_SCROLL_ITEMS = 120

/** Sub atâtea postări văzute noaptea, nu spunem nimic despre ora târzie. */
private const val MIN_LATE_NIGHT_ITEMS = 10

/**
 * O observație despre feed-ul zilei, fără cifre și fără să pomenească riscuri.
 *
 * Warren nu laudă și nu încurajează derularea: fie atenționează (mult timp, ore târzii,
 * un feed îngust), fie rămâne neutru.
 */
internal fun suggestion(today: DailySummary): String {
    val diversity = today.diversity
    return when {
        today.lateNightItems >= MIN_LATE_NIGHT_ITEMS && today.lateNightShare >= 0.3 ->
            "Ai derulat mult seara târziu. Somnul contează: încearcă să lași telefonul după ora 22."
        today.totalItems >= LONG_SCROLL_ITEMS ->
            "Ai derulat mult azi. Poate e un moment bun pentru o pauză."
        diversity != null && diversity < 0.6 ->
            "Feed-ul tău s-a învârtit azi în jurul acelorași lucruri. Algoritmul îți arată mai mult din ce te-a ținut pe ecran."
        else -> "Nimic de semnalat azi."
    }
}

/**
 * Doar pentru prezentare: ultimele postări citite, cu clasificarea lor, ca să se vadă că Warren
 * chiar citește și clasifică ce e pe ecran. Nu apare în versiunea finală.
 */
@Composable
fun RecentPostsCard(posts: List<ClassifiedItem>) {
    ChildCard("Demo: ultimele postări citite") {
        if (posts.isEmpty()) Text("Nimic încă. Deschide TikTok, YouTube Shorts sau Instagram Reels.")
        posts.forEach { (item, classification) ->
            Column {
                Text(
                    "${item.platform.label} · ${item.creator ?: "?"}",
                    style = MaterialTheme.typography.labelLarge,
                )
                item.description?.let { Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2) }
                val tags = classification.topics.filter { it != Topic.OTHER }.map { it.label } +
                    classification.risks.map { "⚠ ${it.name}" }
                Text(
                    tags.ifEmpty { listOf("neclasificat") }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (classification.risks.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun ChildCard(title: String, content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
