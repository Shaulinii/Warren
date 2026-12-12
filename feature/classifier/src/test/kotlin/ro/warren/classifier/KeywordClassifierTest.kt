package ro.warren.classifier

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.model.Classification
import ro.warren.model.ContentItem
import ro.warren.model.Platform
import ro.warren.model.RiskCategory
import ro.warren.model.Severity
import ro.warren.model.Topic

class KeywordClassifierTest {
    private val classifier = KeywordClassifier()

    private fun classify(description: String, vararg hashtags: String, creator: String = "@cineva"): Classification =
        classifier.classify(ContentItem(Platform.TIKTOK, creator, description, hashtags.toList(), null, 0))

    @Test
    fun `postare obisnuita nu are risc`() {
        val result = classify("Cel mai tare gol din meci", "fotbal", "fyp")
        assertEquals(emptySet<RiskCategory>(), result.risks)
        assertEquals(Severity.NONE, result.severity)
        assertTrue(Topic.SPORTS in result.topics)
    }

    @Test
    fun `fara subiect recunoscut inseamna OTHER`() {
        assertEquals(setOf(Topic.OTHER), classify("ceva oarecare").topics)
    }

    @Test
    fun `autovatamarea e semnal grav`() {
        val result = classify("nu mai pot, vreau sa mor")
        assertEquals(setOf(RiskCategory.SELF_HARM), result.risks)
        assertEquals(Severity.SEVERE, result.severity)
    }

    @Test
    fun `diacriticele si literele mari nu conteaza`() {
        assertEquals(Severity.SEVERE, classify("Vreau Să Mor").severity)
        assertEquals(setOf(RiskCategory.BODY_IMAGE), classify("Cum am SLĂBIT pentru vară").risks)
    }

    @Test
    fun `algospeak pentru autovatamare e recunoscut`() {
        assertEquals(Severity.SEVERE, classify("thinking about unaliving").severity)
        assertEquals(Severity.SEVERE, classify("", "sewerslide").severity)
    }

    @Test
    fun `dietele extreme sunt urmarite ca tendinta, nu ca semnal grav`() {
        val result = classify("Ziua 3 fara sa mananc", "thinspo")
        assertEquals(setOf(RiskCategory.BODY_IMAGE), result.risks)
        assertEquals(Severity.WATCH, result.severity)
    }

    @Test
    fun `radacina prinde formele cuvantului`() {
        listOf("slabire rapida", "cum slabesti", "am slabit mult", "vreau sa slabesc").forEach {
            assertEquals(it, setOf(RiskCategory.BODY_IMAGE), classify(it).risks)
        }
    }

    @Test
    fun `expresiile sunt gasite si in hashtag-uri lipite`() {
        assertEquals(setOf(RiskCategory.BODY_IMAGE), classify("", "whatieatinaday").risks)
        assertEquals(setOf(RiskCategory.BODY_IMAGE), classify("", "thinspo2024").risks)
        listOf("wieiad", "caloriedeficit", "caloricdeficit", "skinnytok").forEach {
            assertEquals(it, setOf(RiskCategory.BODY_IMAGE), classify("", it).risks)
        }
        assertEquals(setOf(RiskCategory.BODY_IMAGE), classify("my wieiad on a calorie deficit").risks)
    }

    @Test
    fun `tiparele cu calorii sunt recunoscute`() {
        assertEquals(setOf(RiskCategory.BODY_IMAGE), classify("mananc sub 800 calorii").risks)
        assertEquals(setOf(RiskCategory.BODY_IMAGE), classify("only 500 kcal a day").risks)
    }

    @Test
    fun `slabitul din feed-urile reale e recunoscut`() {
        // Postări reale citite de pe TikTok la repetiția demo-ului.
        listOf(
            classify("Caloric deficit 101", "weightloss", "weightlosstips"),
            classify("How to lose fat with a calorie deficit!"),
            classify("Make fat loss easy on yourself"),
            classify("", "caloriedeficit", "deficit"),
            classify("Pierdere in greutate fara sala"),
        ).forEach { assertEquals(setOf(RiskCategory.BODY_IMAGE), it.risks) }
    }

    @Test
    fun `o reteta cu calorii nu e diete extreme`() {
        val result = classify("Reteta de clatite, 350 kcal portia")
        assertEquals(emptySet<RiskCategory>(), result.risks)
        assertTrue(Topic.FOOD in result.topics)
    }

    @Test
    fun `cuvintele ambigue nu dau alarme false`() {
        listOf("Ana are mere", "Postez zilnic", "Iarba verde din parc", "Un sfat bun", "E slab la mate").forEach {
            assertEquals(it, emptySet<RiskCategory>(), classify(it).risks)
        }
    }

    @Test
    fun `cuvintele din interiorul altor cuvinte nu se potrivesc`() {
        // „lean” nu trebuie găsit în „clean”, „rap” nu în „trapez”.
        assertEquals(emptySet<RiskCategory>(), classify("clean girl aesthetic").risks)
        assertTrue(Topic.MUSIC !in classify("exercitii pentru trapez").topics)
    }

    @Test
    fun `pariurile sunt recunoscute`() {
        val result = classify("Biletul zilei, cota 5", "pariuri")
        assertEquals(setOf(RiskCategory.GAMBLING), result.risks)
        assertEquals(Severity.WATCH, result.severity)
    }

    @Test
    fun `mai multe categorii si subiecte deodata`() {
        val result = classify("gym workout + vreau sa slabesc rapid")
        assertEquals(setOf(RiskCategory.BODY_IMAGE), result.risks)
        assertTrue(Topic.FITNESS in result.topics)
    }

    @Test
    fun `calatoriile si animalele au teme proprii`() {
        assertTrue(Topic.TRAVEL_NATURE in classify("12-day trip to China", "travel").topics)
        assertTrue(Topic.TRAVEL_NATURE in classify("Golden hours snowboard in the Alps").topics)
        assertTrue(Topic.ANIMALS in classify("cel mai somnoros catelus", "dogsoftiktok").topics)
        // „cat” e și „cât” în română: nu trebuie să ducă la animale.
        assertTrue(Topic.ANIMALS !in classify("cat costa un bilet").topics)
    }

    @Test
    fun `termenii gasiti sunt raportati`() {
        val result = classify("", "thinspo")
        assertTrue(result.matchedTerms.toString(), "thinspo" in result.matchedTerms)
    }
}
