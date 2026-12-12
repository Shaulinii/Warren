package ro.warren.collector.instagram

import ro.warren.model.ContentItem
import ro.warren.model.Platform
import ro.warren.model.PlatformParser
import ro.warren.model.ScreenNode

/**
 * PLANIFICAT. Citește Reels-ul vizibil din Instagram.
 *
 * Nu e activat în aplicație: când e gata, se adaugă în lista de parsere din `app` (AppContainer).
 */
class InstagramReelsParser : PlatformParser {
    override val platform = Platform.INSTAGRAM

    override val packageNames = setOf("com.instagram.android")

    override fun parse(screen: ScreenNode, seenAtMillis: Long): ContentItem? = null
}
