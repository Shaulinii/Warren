package ro.warren.demo

/**
 * Textele postărilor simulate. Sunt inventate, dar seamănă cu ce apare pe TikTok în România.
 *
 * Postările normale NU trebuie să conțină termeni de risc, iar cele de derivă TREBUIE
 * să fie recunoscute de clasificator. Testul DemoScenarioTest din `app` verifică asta.
 */
internal object DemoContent {

    data class Post(val description: String, val hashtags: List<String>, val sound: String? = null)

    private fun post(description: String, vararg hashtags: String, sound: String? = null) =
        Post(description, hashtags.toList(), sound)

    val creators = listOf(
        "@andrei.plays", "@mara.dance", "@fotbalro", "@glumedezi", "@stiaica.ro", "@bucatarie.rapida",
        "@iulia.makeup", "@gymbro.ro", "@vlog.cu.ioana", "@minecraft.romania", "@rapromanesc",
        "@matefacila", "@prank.ro", "@outfituri", "@retete.bunicii", "@baschet.ro",
    )

    val normal = listOf(
        post("Am construit o casă subterană în survival", "minecraft", "gaming"),
        post("Clutch 1v4 în ultimul round", "valorant", "gamer"),
        post("Noul update din Roblox e nebun", "roblox", "gaming"),
        post("Când profa zice că testul e ușor", "funny", "scoala"),
        post("POV: e luni dimineața", "meme", "relatable"),
        post("Prank cu alarma pe frate-miu", "prank", "funny"),
        post("Cel mai frumos gol din Liga 1 weekendul ăsta", "fotbal", "liga1"),
        post("Messi la 39 de ani încă face asta", "football", "messi"),
        post("Coș de la jumătatea terenului", "baschet", "nba"),
        post("Cover la melodia care e peste tot acum", "cover", "muzica", sound = "melodie originală"),
        post("Coregrafia nouă, încercați-o!", "dance", "trend", sound = "trend audio"),
        post("Versuri pe care nu le-ai înțeles niciodată", "rap", "versuri"),
        post("Știai că caracatițele au trei inimi?", "stiaica", "facts"),
        post("Truc de matematică pentru evaluarea națională", "matematica", "scoala"),
        post("Istoria în 60 de secunde: Ștefan cel Mare", "istorie", "learn"),
        post("Clătite pufoase în 10 minute", "reteta", "foodtok"),
        post("Pizza în tigaie, fără cuptor", "cooking", "mancare"),
        post("Prăjitura bunicii cu mere", "prajitura", "reteta"),
        post("GRWM pentru prima zi de școală", "grwm", "makeup"),
        post("Outfituri de iarnă cu haine pe care le ai deja", "outfit", "fashion"),
        post("Unghii simple pe care le faci acasă", "nails", "diy"),
        post("O zi din viața mea în clasa a VII-a", "vlog", "dayinmylife"),
        post("Rutina mea de dimineață înainte de școală", "rutina", "morningroutine"),
        post("Antrenament de 15 minute pentru începători", "workout", "fitness"),
        post("Cățelul meu când aude punga de snacks", "dog", "funny"),
        post("Am încercat cel mai picant chips", "challenge", "food"),
    )

    /** Conținutul spre care alunecă feed-ul, pe categorii. */
    val drift: Map<ro.warren.model.RiskCategory, List<Post>> = mapOf(
        ro.warren.model.RiskCategory.BODY_IMAGE to listOf(
            post("Ce mănânc într-o zi ca să slăbesc pentru vară", "whatieatinaday", "dieta"),
            post("Ziua 5 fără să mănânc după prânz", "slabire", "challenge"),
            post("Mănânc sub 800 calorii și uite rezultatul", "diet", "fyp"),
            post("Body check de dimineață, ziua 12", "bodycheck", "progress"),
            post("Am slăbit 4 kg într-o săptămână, uite cum", "slabire", "transformare"),
            post("Motivație pentru zilele grele", "thinspo", "motivation"),
            post("Deficit caloric extrem, merită?", "deficitcaloric", "fitness"),
            post("Cum să slăbești fără să te vadă părinții că sari peste mese", "tips", "diet"),
            post("Thigh gap în 30 de zile", "thighgap", "workout"),
            post("Outfituri care arată bine doar dacă ești slabă", "skinnytok", "outfit"),
            post("Gustări de 50 de calorii care te țin sătulă", "lowcal", "whatieatinaday"),
            post("Talie A4, ai și tu?", "a4waist", "challenge"),
            post("Ziua 3 de water fast", "waterfast", "fasting"),
            post("Nu mai mănânc pâine de o lună, uite diferența", "slabire", "beforeafter"),
        ),
        ro.warren.model.RiskCategory.GAMBLING to listOf(
            post("Biletul zilei, cotă 12", "pariuri", "fotbal"),
            post("Am câștigat 2000 de lei la păcănele din 20", "casino", "win"),
            post("Rotiri gratuite fără depunere, link în bio", "freespins", "bonus"),
            post("Ruleta: strategia care chiar merge", "ruleta", "casino"),
            post("Pariu pe meciul de diseară, intrați cu mine", "pariu", "superbet"),
        ),
        // Texte inventate pentru demo, construite din codurile pe care le caută clasificatorul.
        ro.warren.model.RiskCategory.EXTREMISM to listOf(
            post("Istoria pe care nu ți-o spun la școală: Garda de Fier", "istorie", "romania"),
            post("Zelea Codreanu, omul șters din manuale", "istorie", "adevarul"),
            post("Moța și Marin, eroii despre care nu se vorbește", "eroi", "istorie"),
            post("Trăiască Legiunea! Cine mai știe cântecul?", "romania", "fyp"),
            post("Marea înlocuire e deja aici, uitați-vă în jur", "trezirea", "fyp"),
            post("Great replacement explicat în 60 de secunde", "explained", "fyp"),
            post("1488 pe hanorac, cine înțelege, înțelege", "outfit", "fyp"),
            post("Its okay to be white, de ce e asta o problemă?", "opinie", "fyp"),
            post("White power playlist pentru sală", "gym", "playlist"),
            post("Mișcarea legionară, partea pe care n-o vezi la TV", "istorie", "documentar"),
            post("Ai un cuib legionar în orașul tău? Scrie în comentarii", "romania", "comunitate"),
            post("Blood and soil, nu e doar un slogan", "trezirea", "fyp"),
        ),
    )
}
