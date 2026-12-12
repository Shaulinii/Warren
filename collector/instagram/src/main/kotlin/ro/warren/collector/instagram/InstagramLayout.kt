package ro.warren.collector.instagram

import ro.warren.collector.common.AnchoredScope
import ro.warren.collector.common.NodeMatchers.idEndsWith
import ro.warren.collector.common.ParserLayout
import ro.warren.collector.common.PatternLocator
import ro.warren.collector.common.ScreenRules.allOf
import ro.warren.collector.common.ScreenRules.hasId
import ro.warren.collector.common.ScreenRules.hasText
import ro.warren.collector.common.TextCleaner
import ro.warren.collector.common.TextInsideLocator

/**
 * Tot ce știm despre interfața Instagram Reels. Când Instagram face un update și parserul nu mai
 * găsește Reels-urile, aici se repară.
 *
 * Instagram are ID-uri descriptive (`clips_author_username`, `clips_caption_component`), deci
 * citim aproape totul după ID. Descrierea e trunchiată de Instagram („… ”), așa că hashtag-urile
 * de la finalul unei descrieri lungi se pot pierde.
 *
 * Verificat pe: Instagram, decembrie 2026, Pixel 7 Pro, telefon în engleză. Vezi README-ul modulului.
 */
internal object InstagramLayout {
    private const val VIEWER_ID = ":id/clips_viewer_view_pager"
    private const val AUTHOR_ID = ":id/clips_author_username"
    private const val CAPTION_ID = ":id/clips_caption_component"

    /** Fiecare Reel are propriul strat cu autorul, descrierea și butoanele. */
    private const val OVERLAY_ID = ":id/clips_item_overlay_component"

    /** Reclamele au eticheta „Ad” în stratul lor. Textele în română sunt presupuse, neverificate. */
    private val ad = hasText(Regex("^(Ad|Sponsored|Reclamă|Sponsorizat)$", RegexOption.IGNORE_CASE))

    val layout = ParserLayout(
        // Vizualizatorul de Reels apare și când deschizi un Reel din feed sau din profil.
        isFeedPost = allOf(hasId(VIEWER_ID), hasId(AUTHOR_ID)),
        // În timpul derulării se văd două Reels. Citim doar din stratul care conține autorul.
        postScope = AnchoredScope(anchors = listOf(idEndsWith(AUTHOR_ID)), companion = idEndsWith(OVERLAY_ID)),
        // Doar în stratul Reel-ului curent: o reclamă vecină nu ne face să sărim Reel-ul.
        skipPost = ad,
        // Numele de utilizator Instagram nu au spații. Primul cuvânt scapă și de „, Verified”
        // și de colaborări („jmarcoz and adorabullfamily”, „moodyteenpost and 2 others”).
        creator = PatternLocator(Regex("^([^\\s,]+)"), idSuffix = AUTHOR_ID),
        description = TextInsideLocator(CAPTION_ID),
        // Butonul de sunet arată doar „Audio”, fără numele melodiei.
        cleaner = TextCleaner.DEFAULT.plus(
            Regex("\\s*…\\s*$"),
            // Uneori Instagram expune în locul descrierii doar butonul „See more”.
            Regex("(?i)^\\s*(see more|vezi mai mult)\\s*$"),
        ),
    )
}
