package ro.warren.collector.youtube

import ro.warren.collector.common.LayoutParser
import ro.warren.model.Platform

/**
 * Citește YouTube Shorts-ul vizibil. Pe orice alt ecran din YouTube întoarce null.
 *
 * Logica de citire e comună tuturor platformelor ([LayoutParser]). Ce e specific YouTube
 * stă în [YouTubeLayout].
 *
 * Responsabil: Gabone. Vezi collector/youtube/README.md.
 */
class YouTubeShortsParser : LayoutParser(
    platform = Platform.YOUTUBE,
    packageNames = setOf(
        "com.google.android.youtube", // YouTube oficial
        "app.revanced.android.youtube", // YouTube ReVanced: aceeași interfață, alt pachet
    ),
    layout = YouTubeLayout.layout,
)
