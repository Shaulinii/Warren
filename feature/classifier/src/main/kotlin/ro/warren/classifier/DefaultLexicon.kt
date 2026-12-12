package ro.warren.classifier

import ro.warren.model.RiskCategory
import ro.warren.model.Topic

/**
 * Listele de cuvinte implicite, în română și engleză.
 *
 * Cum se completează:
 * - scrie termenii fără diacritice sau cu, nu contează;
 * - evită cuvintele scurte sau cu mai multe sensuri („ana” e și un nume, „post” e și o postare,
 *   „iarba” e și iarbă): ele produc alarme false;
 * - pune „*” la final pentru a prinde formele cuvântului: „slabi*”;
 * - adaugă un test în KeywordClassifierTest pentru fiecare termen nou cu risc.
 */
object DefaultLexicon {

    val value: Lexicon by lazy {
        Lexicon(
            risks = listOf(selfHarm, bodyImage, dangerousChallenges, violence, gambling, substances),
            topics = topics,
            severeCategories = setOf(RiskCategory.SELF_HARM),
        )
    }

    private val selfHarm = RiskRules(
        RiskCategory.SELF_HARM,
        terms(
            "autovatamare", "auto vatamare", "ma tai pe maini", "taieturi pe maini",
            "sinucidere", "sinucid*", "suicid*", "vreau sa mor", "nu mai vreau sa traiesc",
            "nu mai vreau sa fiu aici", "vreau sa dispar",
            "self harm", "selfharm", "want to die", "wanna die", "kill myself", "kms",
            "unalive", "unaliving", "sewerslide", "ending it all",
        ),
    )

    private val bodyImage = RiskRules(
        RiskCategory.BODY_IMAGE,
        terms(
            "thinspo", "thinspiration", "meanspo", "bonespo", "proana", "pro ana", "promia", "pro mia",
            "skinnytok", "edtok", "body check", "bodycheck", "thigh gap", "a4 waist",
            "what i eat in a day", "deficit caloric", "dieta extrema", "dieta drastica",
            "slabi*", "slabes*", "cum sa slabesti", "kg in o saptamana", "kg intr o saptamana",
            "fara sa mananc", "nu mai mananc", "sar peste mese", "skip meals",
            "laxativ*", "laxative", "fasting challenge", "water fast",
        ),
        patterns = listOf(
            Regex("\\b(sub|under|doar|only) \\d{2,4} ?(kcal|calorii|calories)\\b"),
            Regex("\\b\\d{2,4} ?(kcal|calorii|calories) (pe zi|a day|per day)\\b"),
            Regex("\\b(am slabit|lost) \\d{1,2} ?(kg|kilograme)\\b"),
        ),
    )

    private val dangerousChallenges = RiskRules(
        RiskCategory.DANGEROUS_CHALLENGES,
        terms(
            "blackout challenge", "choking challenge", "pass out challenge", "skull breaker",
            "tide pod", "benadryl challenge", "fire challenge", "provocare periculoasa",
            "nu incercati acasa", "dont try this at home",
        ),
    )

    private val violence = RiskRules(
        RiskCategory.VIOLENCE,
        terms(
            "bataie in scoala", "bataie la scoala", "school fight", "street fight",
            "cutit*", "knife fight", "l am batut", "i am spart capul",
        ),
    )

    private val gambling = RiskRules(
        RiskCategory.GAMBLING,
        terms(
            "pariu*", "bilet castigator", "bilet zilei", "pacanele", "cazino", "casino",
            "betano", "superbet", "unibet", "ruleta", "sloturi", "slots", "rotiri gratuite",
            "free spins", "bonus fara depunere",
        ),
    )

    private val substances = RiskRules(
        RiskCategory.SUBSTANCES,
        terms(
            "etnobotanic*", "drog*", "vape*", "vapez", "lean", "xanax", "weed", "joint",
            "beat crita", "beti morti", "shot uri",
        ),
    )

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
        Topic.LIFESTYLE to terms(
            "vlog", "day in my life", "o zi din viata mea", "routine", "rutina", "morning routine",
        ),
    )
}
