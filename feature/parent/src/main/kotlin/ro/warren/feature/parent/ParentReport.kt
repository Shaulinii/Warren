package ro.warren.feature.parent

import ro.warren.model.LateNight
import ro.warren.model.Baseline
import ro.warren.model.DailySummary
import ro.warren.model.ParentMessage
import ro.warren.model.RiskCategory
import ro.warren.model.WarrenAlert

/**
 * Tot ce vede părintele: rezumatele zilnice, tiparul de referință și alertele.
 * Doar cifre și categorii, exact ce primește prin `ParentMessage`.
 */
data class ParentReport(
    val summaries: List<DailySummary>,
    val baseline: Baseline?,
    val alerts: List<WarrenAlert>,
    /** Ce a cerut copilul el însuși (ajutor, o discuție, starea lui), cea mai recentă ultima. */
    val requests: List<ParentMessage.ChildRequest> = emptyList(),
) {
    val driftAlert: WarrenAlert.Drift? get() = alerts.filterIsInstance<WarrenAlert.Drift>().maxByOrNull { it.currentShare }

    /** Categoria arătată în grafic: cea cu alertă, altfel cea mai prezentă în ultimele zile. */
    val focusCategory: RiskCategory
        get() = driftAlert?.category
            ?: RiskCategory.entries.maxBy { category -> summaries.takeLast(3).sumOf { it.riskCounts[category] ?: 0 } }

    val totalItems: Int get() = summaries.sumOf { it.totalItems }

    /** Semnalele grave primite, cel mai recent ultimul. */
    val severeSignals: List<WarrenAlert.SevereSignal>
        get() = alerts.filterIsInstance<WarrenAlert.SevereSignal>().sortedBy { it.createdAtMillis }
}

/** Un copil conectat (sau profil exemplu pentru demo) afișat pe ecranul Acasă. */
data class ParentChildProfile(
    val id: String,
    val name: String,
    val subtitle: String,
    val report: ParentReport?,
    val isDemo: Boolean = false,
    /** Copil real peste care părintele a încărcat istoricul demo de 14 zile. */
    val demoLoaded: Boolean = false,
    /** De la ce oră e „noaptea târziu” pentru copilul ăsta; o alege părintele. */
    val lateNight: LateNight = LateNight.forAge(null),
    /** Ora recomandată pentru vârsta lui, ca părintele să poată reveni la ea. */
    val recommendedLateNightHour: Int = LateNight.OLDER_HOUR,
    /** Ce a marcat părintele ca rezolvat: pentru fiecare fel, până la ce moment. */
    val handled: Map<AttentionLevel, Long> = emptyMap(),
    /** Vârsta copilului, dacă o știm; părintele o poate corecta din profil. */
    val age: Int? = null,
)
