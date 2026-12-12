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
import ro.warren.model.ClassifiedItem
import ro.warren.model.DailySummary
import ro.warren.model.Topic
import ro.warren.ui.label

/** Peste atâtea postări într-o zi, cam o oră de video scurte, îi sugerăm o pauză. */
internal const val LONG_SCROLL_ITEMS = 120

/** Sub atâtea postări văzute noaptea, nu spunem nimic despre ora târzie. */
private const val MIN_LATE_NIGHT_ITEMS = 10

/**
 * Sugestia de sub statisticile copilului, fără cifre.
 *
 * Warren nu laudă și nu încurajează derularea: fie atenționează (ore târzii, mult timp,
 * o categorie de risc prea prezentă [riskHint], un feed îngust), fie rămâne neutru.
 */
internal fun suggestion(today: DailySummary?, riskHint: String? = null): String {
    val diversity = today?.diversity
    return when {
        today != null && today.lateNightItems >= MIN_LATE_NIGHT_ITEMS && today.lateNightShare >= 0.3 ->
            "Ai derulat mult seara târziu. Somnul contează: încearcă să lași telefonul după ora 22."
        today != null && today.totalItems >= LONG_SCROLL_ITEMS ->
            "Ai derulat mult azi. Poate e un moment bun pentru o pauză."
        riskHint != null -> riskHint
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
                    classification.risks.map { "⚠ ${it.name}" } +
                    classification.matchedTerms.filter { it.startsWith("AI ") }.map { "semnalat de $it" }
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
