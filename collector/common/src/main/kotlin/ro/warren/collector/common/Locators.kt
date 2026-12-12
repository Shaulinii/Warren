package ro.warren.collector.common

import ro.warren.model.ScreenNode

/**
 * Textul nodului cu ID-ul care se termină cu [idSuffix], de exemplu „:id/desc”.
 *
 * Varianta cea mai precisă, dar și cea mai fragilă: ID-urile se pot schimba la un update.
 */
class IdLocator(private val idSuffix: String) : FieldLocator {
    override fun locate(screen: ScreenNode): String? = screen.findById(idSuffix)?.visibleText
}

/**
 * Textul de după un prefix cunoscut, căutat în tot ecranul.
 *
 * Exemplu: TikTok descrie butonul de sunet prin „Sound: original sound - ana”,
 * deci `PrefixLocator("Sound: ")` întoarce „original sound - ana”.
 * Prefixele depind de limba telefonului, așa că se pot da mai multe.
 */
class PrefixLocator(private val prefixes: List<String>) : FieldLocator {
    constructor(vararg prefixes: String) : this(prefixes.toList())

    override fun locate(screen: ScreenNode): String? =
        screen.walk().firstNotNullOfOrNull { node ->
            node.texts().firstNotNullOfOrNull { text ->
                prefixes.firstOrNull { text.startsWith(it, ignoreCase = true) }
                    ?.let { text.substring(it.length).trim() }
            }
        }
}

/**
 * Prima potrivire a lui [pattern] în textele de pe ecran. Întoarce primul grup capturat,
 * sau toată potrivirea dacă tiparul nu are grupuri.
 *
 * Cu [idSuffix] se caută doar în nodul cu ID-ul respectiv, ca să nu prindem text din altă parte.
 */
class PatternLocator(
    private val pattern: Regex,
    private val idSuffix: String? = null,
) : FieldLocator {
    override fun locate(screen: ScreenNode): String? {
        val nodes = if (idSuffix == null) screen.walk() else listOfNotNull(screen.findById(idSuffix)).asSequence()
        return nodes.firstNotNullOfOrNull { node ->
            node.texts().firstNotNullOfOrNull { text ->
                pattern.find(text)?.let { match -> match.groupValues.getOrNull(1) ?: match.value }
            }
        }
    }
}
