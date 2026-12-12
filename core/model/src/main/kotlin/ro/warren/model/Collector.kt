package ro.warren.model

/**
 * O copie simplificată a unui element de pe ecran, construită din arborele de accesibilitate.
 *
 * Parserele primesc acest tip, nu `AccessibilityNodeInfo`. Așa pot fi scrise și testate
 * în Kotlin pur, fără telefon: un test construiește un arbore `ScreenNode` de mână.
 */
data class ScreenNode(
    /** ID-ul view-ului, de exemplu „com.zhiliaoapp.musically:id/desc”. Poate lipsi. */
    val viewId: String? = null,
    /** Clasa Android a view-ului, de exemplu „android.widget.TextView”. */
    val className: String? = null,
    val text: String? = null,
    val contentDescription: String? = null,
    val children: List<ScreenNode> = emptyList(),
) {
    /** Parcurge tot arborele: întâi nodul curent, apoi copiii, în adâncime. */
    fun walk(): Sequence<ScreenNode> = sequence {
        yield(this@ScreenNode)
        children.forEach { yieldAll(it.walk()) }
    }

    /** Primul nod al cărui ID se termină cu [idSuffix], de exemplu „:id/desc”. */
    fun findById(idSuffix: String): ScreenNode? = walk().firstOrNull { it.viewId?.endsWith(idSuffix) == true }

    /** Textul vizibil al nodului: `text`, sau `contentDescription` dacă text lipsește. */
    val visibleText: String?
        get() = text?.takeIf { it.isNotBlank() } ?: contentDescription?.takeIf { it.isNotBlank() }

    /** Afișează arborele indentat, pentru depanare și pentru logcat. */
    fun dump(indent: String = ""): String = buildString {
        append(indent).append(className?.substringAfterLast('.') ?: "?")
        viewId?.let { append(" id=").append(it.substringAfter(":id/")) }
        text?.let { append(" text=\"").append(it.replace("\n", "\\n")).append('"') }
        contentDescription?.let { append(" desc=\"").append(it.replace("\n", "\\n")).append('"') }
        append('\n')
        children.forEach { append(it.dump("$indent  ")) }
    }
}

/**
 * Contractul unui parser de platformă (TikTok, YouTube, Instagram...).
 *
 * Regula de aur: parserul NU știe nimic despre restul aplicației.
 * Primește un ecran, întoarce o postare sau null. Atât.
 */
interface PlatformParser {
    val platform: Platform

    /** Pachetele Android pe care le recunoaște, de exemplu „com.zhiliaoapp.musically”. */
    val packageNames: Set<String>

    /**
     * Citește postarea vizibilă pe ecran.
     *
     * @param screen arborele ecranului, doar text și structură
     * @param seenAtMillis momentul capturii; se copiază în [ContentItem.seenAtMillis]
     * @return postarea, sau null dacă ecranul nu arată un video (meniu, căutare, profil...)
     *
     * Nu are voie să arunce excepții și trebuie să fie rapid (sub câteva milisecunde),
     * pentru că rulează la fiecare derulare.
     */
    fun parse(screen: ScreenNode, seenAtMillis: Long): ContentItem?
}

/** Locul unde serviciul de colectare trimite postările citite. Aplicația decide ce face cu ele. */
fun interface ContentSink {
    fun submit(item: ContentItem)
}
