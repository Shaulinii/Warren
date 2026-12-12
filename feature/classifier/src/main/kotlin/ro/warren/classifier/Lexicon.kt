package ro.warren.classifier

import ro.warren.model.RiskCategory
import ro.warren.model.Topic

/**
 * Un termen căutat în postare.
 *
 * - `"vreau sa mor"`: expresie, se potrivește doar pe cuvinte întregi, în ordine.
 * - `"slabi*"`: rădăcină, ultimul cuvânt poate continua („slabire”, „slabesti”, „slabit”).
 *
 * Diacriticele și literele mari nu contează.
 */
class Term(raw: String) {
    val isStem: Boolean = raw.endsWith('*')
    val words: List<String> = TextNormalizer.tokens(raw.removeSuffix("*"))

    /** Forma lipită, pentru hashtag-uri: „what i eat in a day” → „whatieatinaday”. */
    private val compact: String = words.joinToString("")

    val label: String = raw

    /** Caută termenul în cuvintele textului. */
    fun matchesTokens(tokens: List<String>): Boolean {
        if (words.isEmpty() || tokens.size < words.size) return false
        return (0..tokens.size - words.size).any { start ->
            words.indices.all { i ->
                val token = tokens[start + i]
                val isLast = i == words.lastIndex
                if (isLast && isStem) token.startsWith(words[i]) else token == words[i]
            }
        }
    }

    /**
     * Caută termenul într-un hashtag deja normalizat. Termenii lungi (cel puțin [MIN_CONTAINED])
     * sunt găsiți și în interiorul hashtag-ului: „thinspo” în „thinspo2024”.
     */
    fun matchesHashtag(hashtag: String): Boolean = when {
        compact.isEmpty() -> false
        hashtag == compact -> true
        isStem && hashtag.startsWith(compact) -> true
        compact.length >= MIN_CONTAINED && compact in hashtag -> true
        else -> false
    }

    private companion object {
        const val MIN_CONTAINED = 6
    }
}

/**
 * Un cod din emoji-uri sau simboluri, căutat în textul brut (normalizarea le șterge).
 *
 * Un emoji singur e adesea nevinovat (❄️ iarna, 🍄 într-o rețetă), așa că un cod cere
 * cel puțin [minDistinct] emoji-uri diferite din [emoji] și, dacă e dat, pe toate din [requires].
 * O secvență ca „⭐🪽” se scrie ca un singur element: se caută lipită, fără spații.
 */
class EmojiCode(
    val label: String,
    emoji: Set<String>,
    private val minDistinct: Int = 2,
    requires: Set<String> = emptySet(),
) {
    private val emoji = emoji.map(::compact).toSet()
    private val requires = requires.map(::compact).toSet()

    fun matches(compactText: String): Boolean =
        requires.all { it in compactText } && emoji.count { it in compactText } >= minDistinct

    companion object {
        private val ignored = Regex("[\\s\uFE0E\uFE0F]+")

        /** Textul fără spații și fără selectorii de variantă (❄️ și ❄ sunt același emoji). */
        fun compact(text: String): String = text.replace(ignored, "")
    }
}

/** Regulile unei categorii de risc. */
class RiskRules(
    val category: RiskCategory,
    val terms: List<Term>,
    /** Tipare pe textul normalizat, pentru ce nu se poate scrie ca listă (de exemplu cifre). */
    val patterns: List<Regex> = emptyList(),
    /** Termeni căutați doar în hashtag-uri: „420” e cod ca #420, dar nu în „420 de lei”. */
    val hashtagTerms: List<Term> = emptyList(),
    val emojiCodes: List<EmojiCode> = emptyList(),
)

/** Toate listele de cuvinte ale clasificatorului. */
class Lexicon(
    val risks: List<RiskRules>,
    val topics: Map<Topic, List<Term>>,
    /** Categoriile care declanșează imediat ecranul de criză și alerta. */
    val severeCategories: Set<RiskCategory>,
)

internal fun terms(vararg raw: String): List<Term> = raw.map(::Term)
