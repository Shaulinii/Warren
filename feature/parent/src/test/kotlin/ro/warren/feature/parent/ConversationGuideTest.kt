package ro.warren.feature.parent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.model.RiskCategory

class ConversationGuideTest {
    @Test
    fun `toate categoriile au exact 3 carduri cu titlurile corecte si puncte nevide`() {
        val expectedTitles = listOf("Cum deschizi subiectul", "Ce să nu spui", "Unde ceri ajutor")

        for (category in RiskCategory.entries) {
            val cards = ConversationGuide.cardsFor(category)
            assertEquals(3, cards.size)
            assertEquals(expectedTitles, cards.map { it.title })
            cards.forEach { card ->
                assertTrue("Cardul ${card.title} pentru $category trebuie să aibă puncte", card.points.isNotEmpty())
                assertTrue(card.points.all { it.isNotBlank() })
            }
        }
    }
}
