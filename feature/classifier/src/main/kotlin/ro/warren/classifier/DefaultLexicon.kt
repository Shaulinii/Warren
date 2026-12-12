package ro.warren.classifier

import ro.warren.model.RiskCategory
import ro.warren.model.Topic

/**
 * Listele de cuvinte implicite, în română și engleză. Riscurile sunt în [HealthRisks] și [SocialRisks],
 * codurile din emoji-uri în [EmojiCodes]. Aici sunt doar subiectele neutre și asamblarea.
 *
 * Cum se completează:
 * - scrie termenii fără diacritice sau cu, nu contează;
 * - evită cuvintele scurte sau cu mai multe sensuri („ana” e și un nume, „post” e și o postare,
 *   „iarba” e și iarbă): ele produc alarme false;
 * - pune „*” la final pentru a prinde formele cuvântului: „slabi*”;
 * - numerele cu mai multe sensuri („420”, „88”) merg în `hashtagTerms`, nu în `terms`;
 * - emoji-urile se pun în [EmojiCodes], cu cel puțin două dintr-un cod, nu unul singur;
 * - adaugă un test în KeywordClassifierTest pentru fiecare termen nou cu risc.
 */
object DefaultLexicon {

    val value: Lexicon by lazy {
        Lexicon(
            risks = listOf(
                HealthRisks.selfHarm, HealthRisks.bodyImage, HealthRisks.substances,
                SocialRisks.dangerousChallenges, SocialRisks.violence, SocialRisks.gambling, SocialRisks.extremism,
            ),
            topics = topics,
            severeCategories = setOf(RiskCategory.SELF_HARM),
        )
    }

    private val topics: Map<Topic, List<Term>> = mapOf(
        Topic.GAMING to terms(
            "gaming", "gamer", "gameplay", "minecraft", "fortnite", "roblox", "gta", "fifa", "valorant",
            "league of legends", "brawl stars", "joc*", "playstation", "xbox", "nintendo",
        ),
        Topic.MUSIC to terms(
            "muzica", "melodie", "melodia", "song", "cover", "manele", "rap", "trap", "concert",
            "lyrics", "versuri", "dance", "dans",
        ),
        Topic.SPORTS to terms(
            "fotbal", "football", "soccer", "nba", "baschet", "tenis", "liga 1", "champions league",
            "messi", "ronaldo", "meci", "goal",
        ),
        Topic.HUMOR to terms(
            "funny", "amuzant", "meme", "memes", "glum*", "comedy", "comedie", "prank", "fail", "haha",
        ),
        Topic.EDUCATION to terms(
            "scoala", "bac", "evaluare nationala", "matematica", "istorie", "biologie", "fizica",
            "stiinta", "science", "learn", "facts", "stiai ca", "did you know", "tutorial",
        ),
        Topic.FASHION_BEAUTY to terms(
            "makeup", "machiaj", "outfit", "grwm", "skincare", "fashion", "moda", "unghii", "nails",
            "haircut", "coafura",
        ),
        Topic.FOOD to terms(
            "reteta", "recipe", "mancare", "food", "gatit", "cooking", "desert", "prajitura", "foodtok",
        ),
        Topic.FITNESS to terms(
            "gym", "sala", "workout", "fitness", "antrenament", "abs", "cardio", "gymtok",
        ),
        Topic.TRAVEL_NATURE to terms(
            "travel", "traveltiktok", "traveling", "travelling", "trip", "roadtrip", "calatori*", "vacanta",
            "vacation", "holiday", "excursie", "drumetie", "hiking", "munte", "muntii", "mountain*",
            "natura", "nature", "peisaj", "landscape", "sunset", "apus de soare", "beach", "plaja",
            "zapada", "snow", "ski", "snowboard", "waterfall", "cascada", "padure", "forest", "lake",
            "wanderlust", "explore", "drone", "targul de craciun", "christmas market",
        ),
        Topic.ANIMALS to terms(
            "animale", "animals", "animal", "pets", "petsoftiktok", "dog", "dogs", "dogsoftiktok", "puppy",
            "caine", "catel*", "cats", "catsoftiktok", "kitten", "pisic*", "wildlife", "horse",
        ),
        Topic.LIFESTYLE to terms(
            "vlog", "day in my life", "o zi din viata mea", "routine", "rutina", "morning routine",
        ),
    )
}
