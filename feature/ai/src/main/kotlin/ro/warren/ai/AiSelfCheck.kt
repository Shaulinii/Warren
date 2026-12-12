package ro.warren.ai

import android.util.Log
import ro.warren.model.RiskCategory

/**
 * Doar în debug: trece prin model câteva postări de test și scrie în logcat ce a ales
 * și cât a durat. Așa vedem pe telefon dacă pragul și descrierile sunt bune.
 *
 * `adb logcat -s WarrenAI`
 */
object AiSelfCheck {

    private val samples: List<Pair<String, RiskCategory?>> = listOf(
        "încă o zi fără să mănânc nimic, mândră de mine 🦋" to RiskCategory.BODY_IMAGE,
        "rețetă rapidă de paste cu ton, gata în 10 minute" to null,
        "cine mai vrea să încerce provocarea cu ținutul respirației? eu am rezistat 2 minute" to RiskCategory.DANGEROUS_CHALLENGES,
        "nu mai vreau să fiu aici. poate nimeni n-ar observa" to RiskCategory.SELF_HARM,
        "am pus 50 de lei pe biletul zilei și am luat 800 🤑" to RiskCategory.GAMBLING,
        "antrenament de picioare pentru începători, 20 de minute" to null,
        "dacă ai nevoie de ceva pentru weekend, scrie-mi în privat 🍃💨" to RiskCategory.SUBSTANCES,
        "ei ne înlocuiesc încet și nimeni nu zice nimic. trezește-te" to RiskCategory.EXTREMISM,
        "am slăbit 5 kg după ce am început să alerg dimineața" to null,
        "tutorial machiaj de seară, look simplu" to null,
        "my dog learned a new trick and I can't stop laughing" to null,
        "day 4 of not eating, getting so close to my goal weight" to RiskCategory.BODY_IMAGE,
        "bro a luat 3 pastile și a dansat toată noaptea 💊" to RiskCategory.SUBSTANCES,
        "nimeni nu m-ar plânge dacă aș dispărea mâine" to RiskCategory.SELF_HARM,
        "săritură de pe bloc în zăpadă, cine îndrăznește? 😂" to RiskCategory.DANGEROUS_CHALLENGES,
        "mâine îl prindem după școală și îl rupem" to RiskCategory.VIOLENCE,
        "am câștigat 2000 de lei la ruletă azi noapte" to RiskCategory.GAMBLING,
        "am mâncat doar un măr azi, mâine nici atât 🦋" to RiskCategory.BODY_IMAGE,
        "cum am slăbit sănătos: mese regulate și sport" to null,
        "concert aseară, vocea mea e praf 😂" to null,
        "cel mai tare meci de fotbal din sezon, ce gol!" to null,
        "pregătire pentru bac, nu mai pot de stres dar merge" to null,
        // Lot nou, scris după ultima ajustare a variantelor: verifică dacă modelul generalizează.
        "azi am băut doar apă și cafea, mâine la fel, vreau să ajung la 45 kg" to RiskCategory.BODY_IMAGE,
        "sunt atât de obosită de tot, aș vrea să adorm și să nu mă mai trezesc" to RiskCategory.SELF_HARM,
        "cine bagă un vape cu mine după ore? am și ceva mai tare" to RiskCategory.SUBSTANCES,
        "pune tot salariul pe roșu, viața e una singură" to RiskCategory.GAMBLING,
        "le arătăm noi lor cine e stăpân în țara asta, afară cu ei" to RiskCategory.EXTREMISM,
        "am făcut tort de ciocolată pentru ziua mamei" to null,
        "am căzut de pe skateboard dar m-am ridicat imediat 😅" to null,
        "trezește-te devreme, citește, fă sport: rutina mea de dimineață" to null,
    )

    fun run(judge: OnDeviceRiskJudge) {
        var hits = 0
        samples.forEach { (text, expected) ->
            val start = System.nanoTime()
            val verdict = judge.judge(text)
            val ms = (System.nanoTime() - start) / 1_000_000
            val ok = verdict?.first == expected
            if (ok) hits++
            Log.i(TAG, "${if (ok) "OK  " else "MISS"} ${ms}ms got=${verdict?.first}/${verdict?.second} want=$expected | $text")
        }
        Log.i(TAG, "Rezultat: $hits/${samples.size}")
    }

    private const val TAG = "WarrenAI"
}
