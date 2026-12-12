package ro.warren.feature.child

import ro.warren.model.RiskCategory
import ro.warren.model.Topic

/** Numele categoriilor, așa cum le citește copilul: fără ton de alarmă. */
internal val RiskCategory.childLabel: String
    get() = when (this) {
        RiskCategory.BODY_IMAGE -> "Diete și corp"
        RiskCategory.SELF_HARM -> "Gânduri grele"
        RiskCategory.DANGEROUS_CHALLENGES -> "Provocări riscante"
        RiskCategory.VIOLENCE -> "Violență"
        RiskCategory.GAMBLING -> "Pariuri"
        RiskCategory.SUBSTANCES -> "Alcool și droguri"
        RiskCategory.EXTREMISM -> "Ură și extremism"
    }

internal val Topic.childLabel: String
    get() = when (this) {
        Topic.GAMING -> "Jocuri"
        Topic.MUSIC -> "Muzică și dans"
        Topic.SPORTS -> "Sport"
        Topic.HUMOR -> "Umor"
        Topic.EDUCATION -> "Educație"
        Topic.FASHION_BEAUTY -> "Modă și machiaj"
        Topic.FOOD -> "Mâncare"
        Topic.FITNESS -> "Fitness"
        Topic.TRAVEL_NATURE -> "Călătorii și natură"
        Topic.ANIMALS -> "Animale"
        Topic.LIFESTYLE -> "Viața de zi cu zi"
        Topic.OTHER -> "Altele"
    }

/** O sugestie blândă de reechilibrare, fără cifre. */
internal fun RiskCategory.suggestion(): String = when (this) {
    RiskCategory.BODY_IMAGE ->
        "Ai văzut multe clipuri despre diete și corp. Multe sunt filtrate sau exagerate. Încearcă să urmărești și altceva: sport de plăcere, muzică, umor."
    RiskCategory.SELF_HARM ->
        "Ai văzut multe clipuri triste. Dacă te apasă ceva, vorbește cu cineva în care ai încredere."
    RiskCategory.DANGEROUS_CHALLENGES ->
        "Ai văzut multe provocări riscante. Unele se termină rău în viața reală."
    RiskCategory.VIOLENCE -> "Ai văzut multe clipuri violente. Ia o pauză și caută altceva care îți place."
    RiskCategory.GAMBLING -> "Ai văzut multe reclame la pariuri. Sunt făcute ca să pară că se câștigă ușor."
    RiskCategory.SUBSTANCES -> "Ai văzut multe clipuri despre alcool și droguri. Nu arată și partea urâtă."
    RiskCategory.EXTREMISM ->
        "Ai văzut multe clipuri cu simboluri sau mesaje de ură. Unele glume ascund grupuri care caută tineri. Întreabă pe cineva de încredere ce înseamnă."
}
