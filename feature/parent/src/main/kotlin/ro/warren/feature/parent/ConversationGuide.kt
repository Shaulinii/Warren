package ro.warren.feature.parent

import ro.warren.model.RiskCategory

/**
 * Ghidul de conversație: cum începe părintele discuția, fără să-l acuze pe copil
 * și fără să-i spună că i-a citit feed-ul.
 */
internal object ConversationGuide {

    private val common = listOf(
        "Alege un moment liniștit: o plimbare, drumul cu mașina, nu imediat după ce ai citit alerta.",
        "Începe cu curiozitate, nu cu reproșuri: „Ce urmărești pe TikTok în ultima vreme?”",
        "Explică-i cum funcționează algoritmul: dacă se uită la un video, primește încă zece la fel. Nu e vina copilului.",
        "Arată-i cum apasă lung pe un video și alege „Nu sunt interesat”, ca feed-ul să se schimbe.",
    )

    private val specific = mapOf(
        RiskCategory.BODY_IMAGE to listOf(
            "Nu comenta greutatea sau corpul copilului, nici pe ale altora. Vorbește despre energie, sport și cum se simte.",
            "Discutați despre filtre și unghiuri: multe corpuri „perfecte” de pe TikTok nu arată așa în realitate.",
            "Fii atent dacă sare peste mese, se cântărește des sau se retrage. Atunci cere ajutorul medicului de familie sau al unui psiholog.",
        ),
        RiskCategory.GAMBLING to listOf(
            "Întreabă ce crede despre cei care „câștigă mult” în clipuri: cine plătește, de fapt, reclamele?",
            "Verifică dacă are acces la cardul tău sau la conturi de plată.",
        ),
        RiskCategory.DANGEROUS_CHALLENGES to listOf(
            "Întreabă ce provocări sunt la modă la școală și ce crede despre ele, fără să le interzici direct.",
        ),
        RiskCategory.VIOLENCE to listOf(
            "Întreabă cum s-a simțit după ce a văzut astfel de clipuri și dacă s-a speriat.",
        ),
        RiskCategory.SUBSTANCES to listOf(
            "Vorbiți despre ce e real și ce e reclamă în clipurile cu alcool, vape sau droguri.",
        ),
        RiskCategory.EXTREMISM to listOf(
            "Întreabă ce înseamnă pentru copil simbolurile sau glumele din clipuri. Mulți copii le preiau fără să le știe sensul.",
            "Nu ridiculiza și nu acuza: grupurile extremiste caută tocmai copii care se simt neînțeleși acasă.",
            "Dacă vezi amenințări concrete sau recrutare, poți semnala la Poliția Română sau la Salvați Copiii (oradenet.ro).",
        ),
        RiskCategory.SELF_HARM to listOf(
            "Întreabă direct și calm cum se simte. Întrebarea nu îi dă idei, îi arată că poate vorbi cu tine.",
            "Telefonul Copilului: 116 111, gratuit. În caz de pericol imediat: 112.",
        ),
    )

    val openingSteps: List<String> get() = common.take(2)

    val resetSteps: List<String> get() = common.drop(2)

    fun specificSteps(category: RiskCategory): List<String> = specific[category].orEmpty()

    fun stepsFor(category: RiskCategory): List<String> = openingSteps + specificSteps(category) + resetSteps
}
