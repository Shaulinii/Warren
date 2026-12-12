package ro.warren.feature.parent

import ro.warren.model.RiskCategory

internal data class GuideCard(
    val emoji: String,
    val title: String,
    val points: List<String>,
)

/**
 * Ghidul de conversație împărțit în 3 carduri pe care părintele le poate glisa:
 * „Cum deschizi subiectul”, „Ce să nu spui”, „Unde ceri ajutor”.
 */
internal object ConversationGuide {

    fun cardsFor(category: RiskCategory): List<GuideCard> = listOf(
        GuideCard(
            emoji = "💬",
            title = "Cum deschizi subiectul",
            points = openPoints(category),
        ),
        GuideCard(
            emoji = "🚫",
            title = "Ce să nu spui",
            points = avoidPoints(category),
        ),
        GuideCard(
            emoji = "🤝",
            title = "Unde ceri ajutor",
            points = helpPoints(category),
        ),
    )

    fun stepsFor(category: RiskCategory): List<String> = cardsFor(category).flatMap { it.points }

    private fun openPoints(category: RiskCategory): List<String> = buildList {
        add("Alege un moment liniștit (o plimbare, drumul cu mașina), nu imediat după alertă.")
        add(
            when (category) {
                RiskCategory.BODY_IMAGE -> "Întreabă cu curiozitate despre filtre și standarde: „Ce mai apare pe TikTok despre sport sau alimentație?”"
                RiskCategory.GAMBLING -> "Întreabă-l ce părere are despre cei care „câștigă ușor” în clipuri și cine plătește reclamele."
                RiskCategory.DANGEROUS_CHALLENGES -> "Întreabă ce provocări circulă la școală și ce crede el despre ele."
                RiskCategory.VIOLENCE -> "Întreabă-l dacă a văzut clipuri dure recent și cum l-au făcut să se simtă."
                RiskCategory.SUBSTANCES -> "Vorbiți deschis despre ce e real și ce e reclamă în clipurile cu vape, alcool sau droguri."
                RiskCategory.EXTREMISM -> "Întreabă-l ce înseamnă pentru el simbolurile sau glumele din clipuri. Mulți copii le preiau fără să le știe sensul."
                RiskCategory.SELF_HARM -> "Întreabă-l calm și direct cum se simte zilele astea — îi arăți că poate vorbi cu tine despre orice."
            },
        )
        add("Explică-i cum merge algoritmul: dacă se uită la un clip, primește zece la fel. Nu e vina lui; îl poți ajuta cu „Nu sunt interesat”.")
    }

    private fun avoidPoints(category: RiskCategory): List<String> = buildList {
        add("Nu îi spune că i-ai urmărit feed-ul și nu îl certa pentru ce a apărut pe ecran.")
        add("Nu îi lua telefonul brusc și nu interzice aplicația pe loc — îl face să se ascundă.")
        add(
            when (category) {
                RiskCategory.BODY_IMAGE -> "Nu comenta greutatea sau corpul lui, nici pe ale altora; evită etichetele „prea slab” sau „prea gras”."
                RiskCategory.GAMBLING -> "Nu îl face „naiv” și nu minimaliza presiunea anturajului; verifică discret accesul la carduri."
                RiskCategory.DANGEROUS_CHALLENGES -> "Nu da ordine fără explicații — tinerii reacționează mai bine când înțeleg riscul concret."
                RiskCategory.VIOLENCE -> "Nu îi spune că „exagerează” dacă pare speriat sau afectat."
                RiskCategory.SUBSTANCES -> "Nu ține o predică; întrebările calme lasă ușa deschisă."
                RiskCategory.EXTREMISM -> "Nu-l ridiculiza și nu-l acuza: grupurile extremiste caută tocmai copii care se simt neînțeleși acasă."
                RiskCategory.SELF_HARM -> "Nu minimaliza ce simte („trece”, „alții o duc mai rău”) și nu promite secrete dacă e în pericol."
            },
        )
    }

    private fun helpPoints(category: RiskCategory): List<String> = buildList {
        when (category) {
            RiskCategory.BODY_IMAGE ->
                add("Dacă sare peste mese, se cântărește des sau se izolează, cere sfatul medicului de familie sau al unui psiholog.")
            RiskCategory.EXTREMISM ->
                add("Dacă vezi amenințări concrete sau recrutare, poți semnala la Poliția Română sau la Salvați Copiii (oradenet.ro).")
            else ->
                add("Dacă observi retragere, somn prost sau schimbări bruște de dispoziție, vorbește cu consilierul școlar sau un psiholog.")
        }
        add("Telefonul Copilului: 116 111 (gratuit, confidențial, în fiecare zi).")
        add("În caz de pericol imediat: sună la 112.")
    }
}
