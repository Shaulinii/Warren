package ro.warren.collector.common

/**
 * Scoate din textul citit zgomotul adăugat de interfața aplicației:
 * „See translation”, „… more”, caractere invizibile, spații în plus.
 *
 * Fiecare platformă poate adăuga propriile tipare peste cele implicite, cu [plus].
 */
class TextCleaner(private val noise: List<Regex>) {

    fun clean(text: String?): String? {
        if (text == null) return null
        // Întâi caracterele invizibile: TikTok pune „word joiner” în jurul lui „more”,
        // iar fără pasul ăsta tiparele de mai jos nu s-ar potrivi.
        val visible = text.replace(INVISIBLE, "").replace(NO_BREAK_SPACE, " ")
        val cleaned = noise.fold(visible) { acc, regex -> regex.replace(acc, " ") }
            .replace(WHITESPACE, " ")
            .trim()
        return cleaned.ifEmpty { null }
    }

    /** Un curățitor cu tiparele curente plus [extra]. */
    fun plus(vararg extra: Regex) = TextCleaner(noise + extra)

    companion object {
        /** Zero-width space, joiners, word joiner, BOM. */
        private val INVISIBLE = Regex("[\\u200B-\\u200D\\u2060\\uFEFF]")
        private val NO_BREAK_SPACE = Regex("[\\u00A0\\u202F]")
        private val WHITESPACE = Regex("\\s+")

        /** Zgomotul comun platformelor, în engleză și română. Se aplică în ordine. */
        val DEFAULT = TextCleaner(
            listOf(
                Regex("(?i)\\bsee translation\\b"),
                Regex("(?i)\\bvezi traducerea\\b"),
                // „… more” apare doar după un text trunchiat, deci cere „…” sau „...” în față.
                Regex("(?i)(\\.{3}|…)\\s*(more|mai mult)\\b"),
                // Separatorul rămas între „more” și „See translation”, la final.
                Regex("\\s*\\|\\s*$"),
            ),
        )
    }
}
