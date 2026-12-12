package ro.warren.model

import java.security.MessageDigest

/** Platformele din care Warren poate citi postări. */
enum class Platform { TIKTOK, YOUTUBE, INSTAGRAM, WEB }

/**
 * O postare văzută de copil, redusă la text. Nu conține imagini, video sau capturi de ecran.
 *
 * Asta produce fiecare parser de platformă și asta circulă prin aplicație.
 * Nu părăsește niciodată telefonul copilului.
 */
data class ContentItem(
    val platform: Platform,
    /** Numele creatorului, de obicei cu „@” în față. */
    val creator: String?,
    /** Descrierea postării, fără hashtag-uri dacă se pot separa. */
    val description: String?,
    /** Hashtag-urile, cu litere mici și fără „#”. */
    val hashtags: List<String>,
    /** Sunetul sau melodia folosită, dacă platforma o afișează. */
    val sound: String?,
    /** Momentul în care a fost văzută, în milisecunde de la epoch. */
    val seenAtMillis: Long,
) {
    /**
     * Amprenta postării, folosită ca să eliminăm duplicatele.
     * Nu include momentul vizionării, deci aceeași postare are mereu aceeași amprentă.
     */
    val fingerprint: String by lazy {
        val raw = listOf(platform.name, creator.orEmpty(), description.orEmpty(), sound.orEmpty())
            .joinToString("\u0000")
        MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    /** Tot textul postării la un loc, pentru clasificare. */
    val allText: String
        get() = listOfNotNull(creator, description, sound).joinToString(" ") +
            hashtags.joinToString(" ", prefix = " ") { "#$it" }
}

/** Utilitare de text comune tuturor parserelor. */
object Hashtags {
    private val regex = Regex("#([\\p{L}\\p{N}_]+)")

    /** Extrage hashtag-urile dintr-un text: „Salut #FYP #slăbire” → [fyp, slăbire]. */
    fun extract(text: String): List<String> =
        regex.findAll(text).map { it.groupValues[1].lowercase() }.distinct().toList()

    /** Scoate hashtag-urile din text și curăță spațiile rămase. */
    fun strip(text: String): String = regex.replace(text, "").replace(Regex("\\s+"), " ").trim()
}
