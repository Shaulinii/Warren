package ro.warren.collector.tiktok

import ro.warren.model.ContentItem
import ro.warren.model.Platform
import ro.warren.model.PlatformParser
import ro.warren.model.ScreenNode

/**
 * Citește postarea vizibilă din TikTok.
 *
 * Responsabil: Gabone. Vezi collector/tiktok/README.md.
 */
class TikTokParser : PlatformParser {
    override val platform = Platform.TIKTOK

    override val packageNames = setOf(
        "com.zhiliaoapp.musically", // TikTok internațional
        "com.ss.android.ugc.trill", // TikTok în unele regiuni
    )

    override fun parse(screen: ScreenNode, seenAtMillis: Long): ContentItem? {
        // TODO(Gabone): găsește creatorul, descrierea, hashtag-urile și sunetul în arbore.
        //  Pornește de la ce afișează `adb logcat -s WarrenTree` pe un telefon real.
        return null
    }
}
