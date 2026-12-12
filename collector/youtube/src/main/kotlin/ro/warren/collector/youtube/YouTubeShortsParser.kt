package ro.warren.collector.youtube

import ro.warren.model.ContentItem
import ro.warren.model.Platform
import ro.warren.model.PlatformParser
import ro.warren.model.ScreenNode

/**
 * Citește YouTube Shorts-ul vizibil.
 *
 * Responsabil: Gabone. Vezi collector/youtube/README.md.
 */
class YouTubeShortsParser : PlatformParser {
    override val platform = Platform.YOUTUBE

    override val packageNames = setOf("com.google.android.youtube")

    override fun parse(screen: ScreenNode, seenAtMillis: Long): ContentItem? {
        // TODO(Gabone): recunoaște ecranul de Shorts și citește creatorul, titlul, hashtag-urile și sunetul.
        //  Pe alte ecrane din YouTube (pagina principală, căutare, video lung) întoarce null.
        return null
    }
}
