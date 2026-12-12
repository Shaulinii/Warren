package ro.warren.classifier

import ro.warren.model.Classification
import ro.warren.model.Classifier
import ro.warren.model.ContentItem
import ro.warren.model.RiskCategory
import ro.warren.model.Severity
import ro.warren.model.Topic
import kotlin.math.roundToInt

/** Ce crede modelul AI despre un text: categoria de risc și cât de sigur e (0–1). */
data class AiVerdict(val category: RiskCategory, val probability: Double)

/**
 * Cuvintele cheie decid primele. Doar când ele nu găsesc nici risc, nici temă, textul postării
 * merge la modelul AI de pe telefon ([judge]), ca să prindă aluziile și codurile noi.
 *
 * Reguli:
 * - ce găsește AI-ul e mereu [Severity.WATCH]: contează la tendință, nu deschide ecranul de criză;
 * - textele prea scurte nu merg la AI, pentru că nu au destul context;
 * - postările cu o temă recunoscută (călătorii, mâncare, sport...) nu merg la AI: pe un feed real,
 *   acolo erau aproape toate alarmele false („deszăpezit” → provocări periculoase);
 * - dacă AI-ul lipsește sau dă eroare, rămâne clasificarea cu cuvinte cheie.
 */
class AiAssistedClassifier(
    private val keywords: Classifier,
    private val judge: (text: String) -> AiVerdict?,
    private val minLetters: Int = MIN_LETTERS,
) : Classifier {

    override fun classify(item: ContentItem): Classification {
        val base = keywords.classify(item)
        if (base.risks.isNotEmpty()) return base
        if (base.topics.any { it != Topic.OTHER }) return base
        val text = textFor(item)
        if (text.count { it.isLetter() } < minLetters) return base
        val verdict = runCatching { judge(text) }.getOrNull() ?: return base
        return base.copy(
            risks = setOf(verdict.category),
            severity = Severity.WATCH,
            matchedTerms = base.matchedTerms + "$AI_TAG ${(verdict.probability * 100).roundToInt()}%",
        )
    }

    companion object {
        /** Sub atâtea litere, textul nu are destul context pentru AI. */
        const val MIN_LETTERS = 15

        /** Prefixul din `matchedTerms` care arată că riscul a venit de la AI. */
        const val AI_TAG = "AI"

        /** Ce vede AI-ul dintr-o postare: descrierea și hashtag-urile. Fără creator și sunet. */
        fun textFor(item: ContentItem): String =
            (listOfNotNull(item.description) + item.hashtags.map { "#$it" }).joinToString(" ").trim()
    }
}
