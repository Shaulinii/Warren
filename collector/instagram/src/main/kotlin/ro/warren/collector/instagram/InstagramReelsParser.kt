package ro.warren.collector.instagram

import ro.warren.collector.common.LayoutParser
import ro.warren.model.Platform

/**
 * Citește Reel-ul vizibil din Instagram. Pe feed, profil, căutare sau mesaje întoarce null.
 *
 * Logica de citire e comună tuturor platformelor ([LayoutParser]). Ce e specific Instagram
 * stă în [InstagramLayout].
 *
 * Responsabil: Gabone. Vezi collector/instagram/README.md.
 */
class InstagramReelsParser : LayoutParser(
    platform = Platform.INSTAGRAM,
    packageNames = setOf("com.instagram.android"),
    layout = InstagramLayout.layout,
)
