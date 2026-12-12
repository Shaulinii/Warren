package ro.warren.feature.parent

import ro.warren.model.RiskCategory
import kotlin.math.roundToInt

/** Numele categoriilor de risc, așa cum le citește un părinte. Temele și platformele sunt în `core:ui`. */
internal val RiskCategory.label: String
    get() = when (this) {
        RiskCategory.BODY_IMAGE -> "diete extreme și imaginea corpului"
        RiskCategory.SELF_HARM -> "autovătămare"
        RiskCategory.DANGEROUS_CHALLENGES -> "provocări periculoase"
        RiskCategory.VIOLENCE -> "violență"
        RiskCategory.GAMBLING -> "jocuri de noroc și pariuri"
        RiskCategory.SUBSTANCES -> "alcool și droguri"
        RiskCategory.EXTREMISM -> "extremism și discurs de ură"
    }

internal fun percent(share: Double): String = "${(share * 100).roundToInt()}%"
