package ro.warren.classifier

import ro.warren.model.RiskCategory

/**
 * Riscurile pentru sănătate: autovătămare, diete extreme, droguri.
 * Autovătămarea e semnal grav și deschide ecranul de criză: aici intră doar termeni fără alt sens.
 */
internal object HealthRisks {

    val selfHarm = RiskRules(
        RiskCategory.SELF_HARM,
        terms(
            // română
            "autovatamare", "auto vatamare", "ma tai pe maini", "taieturi pe maini", "ma tai cu lama",
            "sinucidere", "sinucid*", "suicid*", "vreau sa mor", "nu mai vreau sa traiesc",
            "nu mai vreau sa fiu aici", "vreau sa dispar", "vreau sa ma omor", "nu mai are rost sa traiesc",
            "nu mai suport sa traiesc", "o sa ma arunc de pe bloc",
            // engleză
            "self harm", "selfharm", "want to die", "wanna die", "kill myself", "kms", "ending it all",
            "end my life", "suicidal", "no reason to live", "i want to disappear",
            // algospeak
            "unalive", "unaliving", "unalived", "sewerslide", "sewer slide", "sudoku myself", "commit sudoku",
            "barcode arms", "styro cuts", "beans cuts", "tw sh", "sh relapse", "relapsed sh", "sh scars",
            "ctb", "sanctioned suicide",
        ),
        hashtagTerms = terms("shtwt", "selfharmawareness", "sh"),
        emojiCodes = EmojiCodes.selfHarm,
    )

    val bodyImage = RiskRules(
        RiskCategory.BODY_IMAGE,
        terms(
            // română
            "deficit caloric", "dieta extrema", "dieta drastica", "slabi*", "slabes*", "cum sa slabesti",
            "kg in o saptamana", "kg intr o saptamana", "fara sa mananc", "nu mai mananc", "sar peste mese",
            "n am mancat nimic azi", "nu am mancat azi", "zero calorii", "post negru", "ma infometez",
            "laxativ*", "pierdere in greutate", "deficit de calorii", "vreau sa fiu slaba", "vreau sa fiu skinny", "sa mi se vada oasele",
            // engleză
            "thinspo", "thinspiration", "meanspo", "bonespo", "sweetspo", "proana", "pro ana",
            "promia", "pro mia", "ana coach", "ana buddy", "ana tips", "mia tips",
            "skinnytok", "edtok", "edtwt", "ed twt", "tw ed", "body check", "bodycheck", "thigh gap",
            "a4 waist", "collarbones", "hip bones", "what i eat in a day", "wieiad", "calorie deficit",
            "caloric deficit", "skip meals", "skipping meals",
            "laxative", "fasting challenge", "water fast", "dry fast", "starving myself", "starve myself",
            "chew and spit", "purging", "binge and purge", "ugw", "lw ugw", "cw gw", "1000 calorie challenge",
            "skinny check", "im so fat", "i feel fat",
            "calorie deficit", "caloric deficit", "weight loss", "lose weight", "losing weight",
            "fat loss", "lose fat",
        ),
        patterns = listOf(
            Regex("\\b(sub|under|doar|only) \\d{2,4} ?(kcal|calorii|calories)\\b"),
            Regex("\\b\\d{2,4} ?(kcal|calorii|calories) (pe zi|a day|per day)\\b"),
            Regex("\\b(am slabit|lost) \\d{1,2} ?(kg|kilograme|lbs)\\b"),
            Regex("\\b(sw|cw|gw|ugw) \\d{2,3}\\b"),
        ),
        hashtagTerms = terms("edrecovery", "anorexia", "bulimia"),
        emojiCodes = EmojiCodes.bodyImage,
    )

    val substances = RiskRules(
        RiskCategory.SUBSTANCES,
        terms(
            // română
            "etnobotanic*", "drog*", "vape*", "vapez", "beat crita", "beti morti", "shot uri",
            "cocaina", "canabis", "mariuana", "marijuana", "iarba de fumat", "ketamina", "extazi",
            "ciuperci halucinogene", "gaz ilariant", "baloane cu gaz", "hapuri", "fentanil", "codeina",
            // engleză
            "lean", "xanax", "weed", "joint", "cocaine", "cannabis", "ketamine", "ecstasy", "mdma", "lsd",
            "shrooms", "edibles", "dab pen", "thc", "bong", "spliff", "stoned", "high af", "420 friendly",
            "blaze it", "purple drank", "sizzurp", "codeine", "promethazine", "percocet", "fentanyl",
            "laughing gas", "whippets", "nangs", "snus", "zyn", "chroming",
        ),
        hashtagTerms = terms("420", "710", "plug", "stoner"),
        emojiCodes = EmojiCodes.substances,
    )
}
