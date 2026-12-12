package ro.warren.classifier

import ro.warren.model.Classification
import ro.warren.model.Classifier
import ro.warren.model.ContentItem
import ro.warren.model.Severity
import ro.warren.model.Topic

/**
 * Clasifică o postare după cuvinte cheie și hashtag-uri, în română și engleză.
 * Rulează doar pe telefonul copilului, fără rețea.
 *
 * Severitatea:
 * - SEVERE, dacă apare o categorie din [Lexicon.severeCategories] (autovătămare);
 * - WATCH, dacă apare orice altă categorie de risc; contează doar ca tendință, în timp;
 * - NONE, altfel.
 */
class KeywordClassifier(
    private val lexicon: Lexicon = DefaultLexicon.value,
) : Classifier {

    override fun classify(item: ContentItem): Classification {
        val text = listOfNotNull(item.creator, item.description, item.sound).joinToString(" ")
        val tokens = TextNormalizer.tokens(text)
        val normalizedText = tokens.joinToString(" ")
        val hashtags = item.hashtags.map { TextNormalizer.normalize(it).replace(" ", "") }
        // Emoji-urile dispar la normalizare, așa că le căutăm în textul brut.
        val compactText = EmojiCode.compact(text + item.hashtags.joinToString(""))

        fun Term.matches() = matchesTokens(tokens) || hashtags.any(::matchesHashtag)

        val matched = mutableListOf<String>()

        val risks = lexicon.risks.filter { rules ->
            val found = rules.terms.filter { it.matches() }.map { it.label } +
                rules.hashtagTerms.filter { term -> hashtags.any(term::matchesHashtag) }.map { "#" + it.label } +
                rules.patterns.mapNotNull { it.find(normalizedText)?.value } +
                rules.emojiCodes.filter { it.matches(compactText) }.map { it.label }
            matched += found
            found.isNotEmpty()
        }.map { it.category }.toSet()

        val topics = lexicon.topics
            .filterValues { terms -> terms.any { it.matches() } }
            .keys
            .ifEmpty { setOf(Topic.OTHER) }

        val severity = when {
            risks.any { it in lexicon.severeCategories } -> Severity.SEVERE
            risks.isNotEmpty() -> Severity.WATCH
            else -> Severity.NONE
        }

        return Classification(topics, risks, severity, matched)
    }
}
