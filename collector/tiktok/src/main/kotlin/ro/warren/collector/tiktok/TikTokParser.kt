package ro.warren.collector.tiktok

import ro.warren.collector.common.LayoutParser
import ro.warren.model.Platform

/**
 * Citește postarea vizibilă din TikTok.
 *
 * Logica de citire e comună tuturor platformelor ([LayoutParser]). Ce e specific TikTok
 * (ID-uri, texte, ce ecrane sărim) stă în [TikTokLayout].
 *
 * Responsabil: Gabone. Vezi collector/tiktok/README.md.
 */
class TikTokParser : LayoutParser(
    platform = Platform.TIKTOK,
    packageNames = setOf(
        "com.zhiliaoapp.musically", // TikTok internațional
        "com.ss.android.ugc.trill", // TikTok în unele regiuni
    ),
    layout = TikTokLayout.layout,
)
