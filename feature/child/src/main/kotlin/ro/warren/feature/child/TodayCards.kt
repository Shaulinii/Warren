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
import ro.warren.model.LateNight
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
internal fun suggestion(
    today: DailySummary?,
    riskHint: String? = null,
    /** Ora târzie pentru vârsta copilului. */
    lateNight: LateNight = LateNight.forAge(null),
): String {
    val diversity = today?.diversity
    val lateItems = today?.lateNightItems(lateNight) ?: 0
    return when {
        today != null && lateNight.fromHour != null && lateItems >= MIN_LATE_NIGHT_ITEMS &&
            lateItems.toDouble() / today.totalItems.coerceAtLeast(1) >= 0.3 ->
            "Ai derulat mult seara târziu. Somnul contează: încearcă să lași telefonul după ora ${lateNight.fromHour}."
        today != null && today.totalItems >= LONG_SCROLL_ITEMS ->
            "Ai derulat mult azi. Poate e un moment bun pentru o pauză."
        riskHint != null -> riskHint
        diversity != null && diversity < 0.6 ->
            "Feed-ul tău s-a învârtit azi în jurul acelorași lucruri. Algoritmul îți arată mai mult din ce te-a ținut pe ecran."
        else -> "Nimic de semnalat azi."
    }
}
