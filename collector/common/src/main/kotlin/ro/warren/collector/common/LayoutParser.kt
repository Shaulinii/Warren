package ro.warren.collector.common

import ro.warren.model.ContentItem
import ro.warren.model.Hashtags
import ro.warren.model.Platform
import ro.warren.model.PlatformParser
import ro.warren.model.ScreenNode

/**
 * Tot ce trebuie să știm despre interfața unei platforme ca s-o putem citi.
 *
 * Asta e partea care se schimbă când platforma face un update. Logica de citire,
 * din [LayoutParser], rămâne aceeași pentru toate platformele.
 */
data class ParserLayout(
    /** Ecranul e un video din feed? Pe orice alt ecran parserul întoarce null. */
    val isFeedPost: ScreenRule,
    /** Partea din ecran care ține de postarea curentă. Câmpurile se caută doar acolo. */
    val postScope: PostScope = PostScope.WHOLE_SCREEN,
    /**
     * Postări de sărit, verificate doar în zona postării curente, de exemplu reclamele.
     * Spre deosebire de [isFeedPost], o reclamă vecină, vizibilă pe jumătate, nu ne face să sărim postarea curentă.
     */
    val skipPost: ScreenRule = ScreenRule { false },
    val creator: FieldLocator,
    /** Descrierea sau titlul, cu tot cu hashtag-uri. Parserul le separă. */
    val description: FieldLocator,
    val sound: FieldLocator = FieldLocator.NONE,
    val cleaner: TextCleaner = TextCleaner.DEFAULT,
)

/**
 * Un [PlatformParser] construit dintr-un [ParserLayout].
 *
 * O platformă nouă înseamnă de obicei doar un layout nou, fără cod nou de citire.
 * Dacă o platformă are nevoie de ceva ce layout-ul nu poate descrie, își implementează
 * direct [PlatformParser].
 */
open class LayoutParser(
    override val platform: Platform,
    override val packageNames: Set<String>,
    private val layout: ParserLayout,
) : PlatformParser {

    // Contractul cere să nu aruncăm excepții: orice problemă înseamnă „nicio postare”.
    override fun parse(screen: ScreenNode, seenAtMillis: Long): ContentItem? =
        runCatching { read(screen, seenAtMillis) }.getOrNull()

    private fun read(screen: ScreenNode, seenAtMillis: Long): ContentItem? {
        if (!layout.isFeedPost.matches(screen)) return null
        val post = layout.postScope.select(screen) ?: return null
        if (layout.skipPost.matches(post)) return null

        val creator = layout.cleaner.clean(layout.creator.locate(post))
        val fullDescription = layout.cleaner.clean(layout.description.locate(post))
        // Fără creator și fără descriere nu avem ce clasifica.
        if (creator == null && fullDescription == null) return null

        return ContentItem(
            platform = platform,
            creator = creator,
            description = fullDescription?.let(Hashtags::strip)?.ifEmpty { null },
            hashtags = fullDescription?.let(Hashtags::extract).orEmpty(),
            sound = layout.cleaner.clean(layout.sound.locate(post)),
            seenAtMillis = seenAtMillis,
        )
    }
}
