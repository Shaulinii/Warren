package ro.warren.model

/** Subiectele neutre ale feed-ului, pentru graficul de evoluție. */
enum class Topic { GAMING, MUSIC, SPORTS, HUMOR, EDUCATION, FASHION_BEAUTY, FOOD, FITNESS, TRAVEL_NATURE, ANIMALS, LIFESTYLE, OTHER }

/** Categoriile de risc urmărite. */
enum class RiskCategory {
    /** Diete extreme, imagine corporală, „thinspiration”. */
    BODY_IMAGE,
    /** Autovătămare și suicid. Întotdeauna semnal grav. */
    SELF_HARM,
    DANGEROUS_CHALLENGES,
    VIOLENCE,
    GAMBLING,
    SUBSTANCES,
    /** Simboluri și coduri extremiste (neonaziste, legionare), discurs de ură, glorificarea atacatorilor. */
    EXTREMISM,
}

/** Cât de grav e un conținut. */
enum class Severity {
    NONE,
    /** Contează doar ca tendință, în timp. */
    WATCH,
    /** Se reacționează imediat: ecranul de criză și alerta către părinte. */
    SEVERE,
}

data class Classification(
    val topics: Set<Topic>,
    val risks: Set<RiskCategory>,
    val severity: Severity,
    /** Termenii care au declanșat clasificarea. Rămân pe telefonul copilului. */
    val matchedTerms: List<String> = emptyList(),
) {
    companion object {
        val EMPTY = Classification(setOf(Topic.OTHER), emptySet(), Severity.NONE)
    }
}

fun interface Classifier {
    fun classify(item: ContentItem): Classification
}

data class ClassifiedItem(val item: ContentItem, val classification: Classification)
