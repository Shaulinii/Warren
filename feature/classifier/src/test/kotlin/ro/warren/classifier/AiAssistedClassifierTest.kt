package ro.warren.classifier

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.model.ContentItem
import ro.warren.model.Platform
import ro.warren.model.RiskCategory
import ro.warren.model.Severity

class AiAssistedClassifierTest {

    private val asked = mutableListOf<String>()
    private fun classifier(verdict: AiVerdict?) = AiAssistedClassifier(KeywordClassifier(), judge = { asked += it; verdict })
    private fun post(text: String, vararg tags: String) =
        ContentItem(Platform.TIKTOK, "@cineva", text, tags.toList(), null, 0L)

    @Test
    fun `cuvintele cheie au prioritate si AI-ul nu mai e intrebat`() {
        val result = classifier(AiVerdict(RiskCategory.GAMBLING, 0.9)).classify(post("thinspo de dimineata, fara mancare"))
        assertEquals(setOf(RiskCategory.BODY_IMAGE), result.risks)
        assertTrue(asked.isEmpty())
    }

    @Test
    fun `AI-ul prinde ce ratează cuvintele, dar doar ca tendinta`() {
        val result = classifier(AiVerdict(RiskCategory.SELF_HARM, 0.82))
            .classify(post("totul e gri de ceva vreme si nu mai vad niciun rost"))
        assertEquals(setOf(RiskCategory.SELF_HARM), result.risks)
        assertEquals(Severity.WATCH, result.severity)
        assertTrue(result.matchedTerms.contains("AI 82%"))
        assertEquals(1, asked.size)
    }

    @Test
    fun `fara verdict ramane clasificarea cu cuvinte cheie`() {
        val result = classifier(null).classify(post("antrenament de picioare pentru incepatori"))
        assertTrue(result.risks.isEmpty())
        assertEquals(Severity.NONE, result.severity)
    }

    @Test
    fun `textele scurte si erorile AI-ului nu schimba nimic`() {
        assertTrue(classifier(AiVerdict(RiskCategory.VIOLENCE, 0.99)).classify(post("lol 😂")).risks.isEmpty())
        assertTrue(asked.isEmpty())
        val broken = AiAssistedClassifier(KeywordClassifier(), judge = { error("modelul a cazut") })
        assertTrue(broken.classify(post("o descriere suficient de lunga pentru model")).risks.isEmpty())
    }

    @Test
    fun `AI-ul vede descrierea si hashtag-urile`() {
        classifier(null).classify(post("o zi obisnuita cu prietenii", "liceu", "fyp"))
        assertEquals(listOf("o zi obisnuita cu prietenii #liceu #fyp"), asked)
    }

    @Test
    fun `postarile cu o tema recunoscuta nu merg la AI`() {
        val result = classifier(AiVerdict(RiskCategory.EXTREMISM, 0.51))
            .classify(post("When an entire country turns white, so much snow"))
        assertTrue(result.risks.isEmpty())
        assertTrue(asked.isEmpty())
    }
}
