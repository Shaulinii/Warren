package ro.warren.feature.parent

import ro.warren.model.RiskCategory
import ro.warren.model.Topic
import kotlin.math.roundToInt

/** Numele categoriilor, așa cum le citește un părinte. */
internal val RiskCategory.label: String
    get() = when (this) {
        RiskCategory.BODY_IMAGE -> "diete extreme și imaginea corpului"
        RiskCategory.SELF_HARM -> "autovătămare"
        RiskCategory.DANGEROUS_CHALLENGES -> "provocări periculoase"
        RiskCategory.VIOLENCE -> "violență"
        RiskCategory.GAMBLING -> "jocuri de noroc și pariuri"
        RiskCategory.SUBSTANCES -> "alcool și droguri"
    }

internal val Topic.label: String
    get() = when (this) {
        Topic.GAMING -> "Jocuri"
        Topic.MUSIC -> "Muzică și dans"
        Topic.SPORTS -> "Sport"
        Topic.HUMOR -> "Umor"
        Topic.EDUCATION -> "Educație"
        Topic.FASHION_BEAUTY -> "Modă și machiaj"
        Topic.FOOD -> "Mâncare"
        Topic.FITNESS -> "Fitness"
        Topic.LIFESTYLE -> "Viața de zi cu zi"
        Topic.OTHER -> "Altele"
    }

internal fun percent(share: Double): String = "${(share * 100).roundToInt()}%"
