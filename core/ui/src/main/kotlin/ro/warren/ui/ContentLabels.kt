package ro.warren.ui

import ro.warren.model.Platform
import ro.warren.model.Topic

/** Numele temelor, așa cum apar în ecranele părintelui și ale copilului. */
val Topic.label: String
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

/** Numele platformelor, cu formatul de video scurt pe care îl citim. */
val Platform.label: String
    get() = when (this) {
        Platform.TIKTOK -> "TikTok"
        Platform.YOUTUBE -> "YouTube Shorts"
        Platform.INSTAGRAM -> "Instagram Reels"
        Platform.WEB -> "Browser"
    }
