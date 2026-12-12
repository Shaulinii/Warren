package ro.warren.collector.youtube

import ro.warren.collector.common.AnchoredScope
import ro.warren.collector.common.FollowingTextLocator
import ro.warren.collector.common.NodeMatchers.anyOf
import ro.warren.collector.common.NodeMatchers.textMatches
import ro.warren.collector.common.NodeMatchers.textStartsWith
import ro.warren.collector.common.ParserLayout
import ro.warren.collector.common.PatternLocator
import ro.warren.collector.common.ScreenRules.allOf
import ro.warren.collector.common.ScreenRules.hasId
import ro.warren.collector.common.ScreenRules.hasNode
import ro.warren.collector.common.ScreenRules.hasText
import ro.warren.collector.common.ScreenRules.not

/**
 * Tot ce știm despre interfața YouTube Shorts. Când YouTube face un update și parserul nu mai
 * găsește Shorts-urile, aici se repară.
 *
 * Spre deosebire de TikTok, câmpurile din Shorts nu au ID-uri: sunt simple noduri cu text.
 * Le recunoaștem după formă și poziție: creatorul e singurul text de forma „@canal”, iar
 * titlul e primul text de după el. ID-uri folosim doar pentru a recunoaște ecranul de Shorts.
 *
 * Verificat pe: YouTube ReVanced, decembrie 2026, telefon în engleză. Vezi README-ul modulului.
 */
internal object YouTubeLayout {
    /** Containerul paginii de Shorts. Lipsește pe pagina principală, la căutare și la video-urile lungi. */
    private const val SHORTS_ROOT_ID = ":id/reel_watch_fragment_root"

    /** Numele canalului: „@canal”, fără spații. La video-urile lungi apare „@canal Official Artist Channel”. */
    private val creatorHandle = Regex("^(@[\\p{L}\\p{N}._-]+)$")

    /** Butonul de like, câte unul pe fiecare Short. Textele în română sunt presupuse, neverificate. */
    private val likeButton = textStartsWith("like this video", "apreciază acest videoclip")

    /** După titlu urmează sugestia de căutare și butoanele. Acolo ne oprim dacă Short-ul nu are titlu. */
    private val endOfTitleArea = anyOf(textStartsWith("Search \"", "Caută „", "Caută \""), likeButton)

    /** Reclamele apar ca Shorts obișnuite, dar cu eticheta „Sponsored”. */
    private val sponsored = hasText(Regex("^(Sponsored|Sponsorizat|Ad|Reclamă)$", RegexOption.IGNORE_CASE))

    private val creatorNode = textMatches(creatorHandle)

    val layout = ParserLayout(
        isFeedPost = allOf(hasId(SHORTS_ROOT_ID), hasNode(likeButton), not(sponsored)),
        // În timpul derulării se pot vedea două Shorts. Citim doar din cel care are și creatorul, și like-ul.
        postScope = AnchoredScope(anchors = listOf(creatorNode), companion = likeButton),
        creator = PatternLocator(creatorHandle),
        description = FollowingTextLocator(anchor = creatorNode, stopAt = endOfTitleArea),
        // Shorts arată doar „See more videos using this sound”, fără numele melodiei.
    )
}
