package ro.warren.collector.common

import ro.warren.model.ScreenNode

/**
 * Alege partea din ecran care aparține postării curente.
 *
 * În timpul derulării, pe ecran sunt două video-uri deodată. Fără o zonă clară, parserul
 * ar putea lua creatorul de la un video și sunetul de la vecinul lui.
 */
fun interface PostScope {
    /** Subarborele postării, sau null dacă pe ecran nu e nicio postare. */
    fun select(screen: ScreenNode): ScreenNode?

    companion object {
        /** Tot ecranul. Pentru platformele care arată o singură postare odată. */
        val WHOLE_SCREEN = PostScope { it }
    }
}

/**
 * Zona postării e cel mai mic subarbore care conține și o [ancoră][anchors], și un [însoțitor][companion].
 *
 * Exemplu TikTok: fiecare video e o pagină separată, iar descrierea (ancora) și butonul de like
 * (însoțitorul) stau în aceeași pagină. Cel mai mic strămoș comun e chiar pagina video-ului,
 * deci tot ce citim de acolo ține de același video.
 *
 * Ancorele se încearcă în ordine: dacă prima lipsește (un video fără descriere), se trece la următoarea.
 */
class AnchoredScope(
    private val anchors: List<NodeMatcher>,
    private val companion: NodeMatcher,
) : PostScope {

    override fun select(screen: ScreenNode): ScreenNode? {
        val path = anchors.firstNotNullOfOrNull { anchor -> screen.pathTo(anchor) } ?: return null
        // De la părintele ancorei în sus: primul strămoș care conține și însoțitorul.
        return path.asReversed().firstOrNull { ancestor -> ancestor.walk().any(companion::matches) }
    }
}

/** Drumul de la rădăcină până la primul nod care se potrivește, inclusiv. Null dacă nu există. */
private fun ScreenNode.pathTo(target: NodeMatcher): List<ScreenNode>? {
    if (target.matches(this)) return listOf(this)
    for (child in children) {
        child.pathTo(target)?.let { return listOf(this) + it }
    }
    return null
}
