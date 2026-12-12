package ro.warren.collector.tiktok

import ro.warren.collector.common.AnchoredScope
import ro.warren.collector.common.IdLocator
import ro.warren.collector.common.NodeMatchers.idEndsWith
import ro.warren.collector.common.NodeMatchers.textStartsWith
import ro.warren.collector.common.ParserLayout
import ro.warren.collector.common.PatternLocator
import ro.warren.collector.common.PrefixLocator
import ro.warren.collector.common.ScreenRules.allOf
import ro.warren.collector.common.ScreenRules.anyOf
import ro.warren.collector.common.ScreenRules.hasId
import ro.warren.collector.common.ScreenRules.hasNode
import ro.warren.collector.common.ScreenRules.hasText
import ro.warren.collector.common.ScreenRules.not
import ro.warren.collector.common.or

/**
 * Tot ce știm despre interfața TikTok. Când TikTok face un update și parserul nu mai
 * găsește postările, aici se repară.
 *
 * Folosim doar ID-urile care par stabile (title, desc, user_avatar). ID-urile scurte,
 * obfuscate (de tipul „gg1”, „psc”), se schimbă de la o versiune la alta, așa că pentru
 * ele căutăm după text. Textele depind de limba telefonului. Cele în engleză sunt
 * verificate pe telefon; cele în română sunt presupuse și trebuie verificate.
 *
 * Verificat pe: TikTok din decembrie 2026, telefon în engleză. Vezi README-ul modulului.
 */
internal object TikTokLayout {
    private const val CREATOR_ID = ":id/title"
    private const val DESCRIPTION_ID = ":id/desc"
    private const val AVATAR_ID = ":id/user_avatar"

    /** Butonul de like există doar pe un video din feed, câte unul pe fiecare video. */
    private val likeButton = textStartsWith("Like video", "Apreciază videoclipul")

    /** Transmisiunile LIVE au alt layout și nu le citim. */
    private val liveStream = anyOf(hasId(":id/tv_live_title"), hasId(":id/tv_live_nickname"))

    /** Reclamele apar în feed ca video-uri obișnuite, dar cu eticheta „Sponsored”. */
    private val sponsored = hasText(Regex("^(Sponsored|Sponsorizat|Ad|Reclamă)$", RegexOption.IGNORE_CASE))

    val layout = ParserLayout(
        isFeedPost = allOf(
            anyOf(hasId(DESCRIPTION_ID), hasNode(likeButton)),
            not(liveStream),
            not(sponsored),
        ),
        // Fiecare video e o pagină separată. În timpul derulării se văd două pagini deodată,
        // așa că citim doar din pagina care conține descrierea (sau creatorul) și butonul de like.
        postScope = AnchoredScope(
            anchors = listOf(idEndsWith(DESCRIPTION_ID), idEndsWith(CREATOR_ID)),
            companion = likeButton,
        ),
        creator = IdLocator(CREATOR_ID) or
            PatternLocator(Regex("^(.+?) (profile|profil)$", RegexOption.IGNORE_CASE), idSuffix = AVATAR_ID),
        description = IdLocator(DESCRIPTION_ID),
        sound = PrefixLocator("Sound: ", "Sunet: "),
    )
}
