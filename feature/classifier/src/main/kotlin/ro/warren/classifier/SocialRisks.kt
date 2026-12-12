package ro.warren.classifier

import ro.warren.model.RiskCategory

/** Riscurile sociale: provocări periculoase, violență, jocuri de noroc, extremism. */
internal object SocialRisks {

    val dangerousChallenges = RiskRules(
        RiskCategory.DANGEROUS_CHALLENGES,
        terms(
            "provocare periculoasa", "nu incercati acasa", "dont try this at home",
            "blackout challenge", "choking challenge", "pass out challenge", "skull breaker", "skullbreaker",
            "tide pod", "benadryl challenge", "fire challenge", "nyquil chicken", "sleepy chicken",
            "milk crate challenge", "outlet challenge", "penny challenge", "kia challenge", "kia boys",
            "one chip challenge", "devious lick*", "car surfing", "train surfing", "subway surfing",
            "dusting challenge", "hold your breath challenge", "salt and ice challenge", "scarf game",
            "tripla salt", "jocul esarfei", "sufocare challenge",
        ),
        emojiCodes = EmojiCodes.dangerousChallenges,
    )

    val violence = RiskRules(
        RiskCategory.VIOLENCE,
        terms(
            "bataie in scoala", "bataie la scoala", "school fight", "street fight", "cutit*", "knife fight",
            "l am batut", "i am spart capul",
            // bombe și atacuri
            "bomba artizanala", "cum sa faci o bomba", "cum faci o bomba", "amenintare cu bomba",
            "pipe bomb", "how to make a bomb", "bomb threat", "school shooting", "school shooter",
            "shoot up the school", "shoot up my school", "columbiner*", "mass shooting",
            // hărțuire
            "kys", "kill yourself", "omoara te", "du te si mori",
        ),
        emojiCodes = EmojiCodes.violence,
    )

    val gambling = RiskRules(
        RiskCategory.GAMBLING,
        terms(
            "pariu*", "bilet castigator", "bilet zilei", "biletul zilei", "bilet sigur", "cota zilei",
            "ponturi pariuri", "pacanele", "cazino", "casino", "betano", "superbet", "unibet", "netbet",
            "maxbet", "ruleta", "sloturi", "slots", "rotiri gratuite", "free spins",
            "bonus fara depunere", "gamble*", "gambling", "aviator game", "crash game", "plinko",
            "loot box*", "lootbox*", "case opening", "skin gambling",
        ),
        emojiCodes = EmojiCodes.gambling,
    )

    val extremism = RiskRules(
        RiskCategory.EXTREMISM,
        terms(
            // coduri neonaziste
            "1488", "14 88", "14 words", "fourteen words", "heil hitler", "sieg heil", "white power",
            "white pride", "wpww", "rahowa", "zog", "nsdap", "white genocide", "great replacement",
            "marea inlocuire", "blood and soil", "hitler did nothing wrong", "hitler was right",
            "hitler avea dreptate", "holocaust hoax", "holocaustul nu a existat", "gas the jews",
            "ku klux klan", "kkk", "day of the rope", "atomwaffen", "totenkopf", "its okay to be white",
            // legionari
            "miscarea legionara", "garda de fier", "legiunea arhanghelului mihail", "traiasca legiunea",
            "traiasca legiunea si capitanul", "zelea codreanu", "mota si marin", "cuib legionar",
            // glorificarea atacatorilor și incel
            "saint tarrant", "saint elliot", "supreme gentleman", "go er", "incel uprising", "beta uprising",
            "blackpill", "black pill", "foid*", "femoid*",
            // jihadism
            "daesh", "stat islamic", "islamic state",
        ),
        hashtagTerms = terms("88", "1919", "legionar", "legionari"),
        emojiCodes = EmojiCodes.extremism,
    )
}
