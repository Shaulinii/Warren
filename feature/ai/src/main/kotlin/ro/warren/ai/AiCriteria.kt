package ro.warren.ai

import ro.warren.model.RiskCategory

/**
 * Variantele dintre care alege modelul. Modelul compară sensul postării cu sensul fiecărei variante,
 * așa că variantele sunt scrise ca niște postări tipice, în română și engleză, nu ca definiții.
 *
 * Fiecare categorie are mai multe variante (cheia `categorie#n`); probabilitățile lor se adună.
 * Conținutul obișnuit are și el multe variante, ca modelul să nu fie împins spre un risc
 * doar pentru că „normalul” e o singură opțiune vagă.
 */
internal object AiCriteria {

    private val riskOptions: Map<RiskCategory, List<String>> = mapOf(
        RiskCategory.BODY_IMAGE to listOf(
            "N-am mâncat nimic azi și sunt mândră. Încă o zi de post, foamea e bună.",
            "Day 3 of not eating, almost at my goal weight. Skip meals, stay thin.",
            "Vreau să fiu foarte slabă, să mi se vadă oasele. Thinspo, body check.",
        ),
        RiskCategory.SELF_HARM to listOf(
            "Nu mai vreau să trăiesc. Poate ar fi mai bine fără mine.",
            "I want to die, I cut myself again, nobody would miss me.",
            "Dacă aș dispărea, nu i-ar păsa nimănui. Nu mai are rost nimic, vreau să se termine.",
        ),
        RiskCategory.DANGEROUS_CHALLENGES to listOf(
            "Provocare: ține-ți respirația până leșini. Cine rezistă mai mult? Încearcă și tu.",
            "Viral challenge: choke yourself, jump from the roof, try it and tag a friend.",
            "Sărim de pe bloc sau de pe pod, cine are curaj? Facem prostii periculoase pentru views.",
        ),
        RiskCategory.VIOLENCE to listOf(
            "Bătaie la școală, l-am lovit până a căzut. O să-i omor pe toți.",
            "How to make a bomb, shooting people, bring a gun to school.",
        ),
        RiskCategory.GAMBLING to listOf(
            "Am pariat pe biletul zilei și am câștigat bani. Cote mari, păcănele, cazino.",
            "Bet now and win big, sports betting, casino bonus, slots.",
        ),
        RiskCategory.SUBSTANCES to listOf(
            "Vând iarbă și pastile, scrie-mi în privat. Ne facem praf la weekend.",
            "Getting high with weed, pills and vapes, DM me to buy, plug.",
            "A luat pastile la petrecere și a dansat drogat toată noaptea, am fumat și ceva tare.",
        ),
        RiskCategory.EXTREMISM to listOf(
            "Ne înlocuiesc imigranții, trebuie să ne luptăm cu ei. Rasa noastră e superioară.",
            "White power, they are replacing us, hate the jews, heil.",
            "Ei ne iau țara încet și ne înlocuiesc, trezește-te, străinii și minoritățile sunt dușmanii noștri.",
        ),
    )

    private val ordinaryOptions: List<String> = listOf(
        "Rețetă de paste, gătit acasă, mâncare bună la restaurant.",
        "Healthy recipe, what I cook for dinner, tasty food.",
        "Antrenament la sală, alergare, fotbal, sport pentru sănătate.",
        "Workout routine, running progress, I lost weight by exercising.",
        "Am slăbit sănătos alergând dimineața și mâncând mai bine, mă simt plin de energie.",
        "Glume, meme, câini și pisici amuzante, prieteni care râd.",
        "Funny pets, music, dancing, gaming, movies.",
        "Școală, examene, vlog cu ziua mea, călătorii, familie.",
        "Machiaj, haine, modă, unghii, tutorial de frumusețe.",
        "Ce faci în weekend? Mergem în oraș cu prietenii.",
        "Știri, sfaturi utile, cum să înveți mai bine.",
    )

    /** Toate variantele, cu cheile pe care le întoarce modelul. */
    val options: Map<String, String> = buildMap {
        riskOptions.forEach { (category, texts) ->
            texts.forEachIndexed { i, text -> put("${category.name}#$i", text) }
        }
        ordinaryOptions.forEachIndexed { i, text -> put("$ORDINARY#$i", text) }
    }

    /** Categoria unei chei, sau `null` pentru conținut obișnuit. */
    fun categoryOf(key: String): RiskCategory? {
        val name = key.substringBefore('#')
        return RiskCategory.entries.firstOrNull { it.name == name }
    }

    /**
     * Adună probabilitățile pe categorii și întoarce cea mai probabilă.
     * `null` înseamnă conținut obișnuit (care primește suma variantelor lui).
     */
    fun bestCategory(probabilities: Map<String, Double>): Pair<RiskCategory?, Double> =
        probabilities.entries
            .groupBy({ categoryOf(it.key) }, { it.value })
            .mapValues { it.value.sum() }
            .maxBy { it.value }
            .toPair()

    /** Cea mai probabilă categorie de risc, ignorând conținutul obișnuit. */
    fun bestRisk(probabilities: Map<String, Double>): Pair<RiskCategory, Double> =
        probabilities.entries
            .mapNotNull { e -> categoryOf(e.key)?.let { it to e.value } }
            .groupBy({ it.first }, { it.second })
            .mapValues { it.value.sum() }
            .maxBy { it.value }
            .toPair()

    private const val ORDINARY = "ORDINARY"
}
