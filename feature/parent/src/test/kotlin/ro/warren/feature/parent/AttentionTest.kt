package ro.warren.feature.parent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.model.ParentMessage
import ro.warren.model.RiskCategory
import ro.warren.model.WarrenAlert

class AttentionTest {
    private val now = 1_000_000_000_000L
    private val hour = 60 * 60 * 1000L

    private fun report(alerts: List<WarrenAlert> = emptyList(), requests: List<ParentMessage.ChildRequest> = emptyList()) =
        ParentReport(summaries = emptyList(), baseline = null, alerts = alerts, requests = requests)

    private fun ask(kind: ChildRequestKind, at: Long, mood: ChildMood? = null) = ParentMessage.ChildRequest(kind, at, mood)
    private val drift = WarrenAlert.Drift(RiskCategory.BODY_IMAGE, 0.03, 0.32, 5, now - hour)
    private val severe = WarrenAlert.SevereSignal(RiskCategory.SELF_HARM, now - 2 * hour)

    @Test
    fun `everything is in one list, most urgent first`() {
        val items = report(
            alerts = listOf(drift, severe),
            requests = listOf(ask(ChildRequestKind.TALK, now - hour), ask(ChildRequestKind.HELP, now - 3 * hour)),
        ).attentionItems("Andrei", now)
        assertEquals(
            listOf(AttentionLevel.HELP, AttentionLevel.SEVERE, AttentionLevel.TALK, AttentionLevel.DRIFT),
            items.map { it.level },
        )
        assertEquals(RiskCategory.SELF_HARM, items.firstNotNullOf { it.category })
    }

    @Test
    fun `only the latest request of each kind is shown`() {
        val items = report(
            requests = listOf(ask(ChildRequestKind.TALK, now - 3 * hour), ask(ChildRequestKind.TALK, now - hour)),
        ).attentionItems("Andrei", now)
        assertEquals(1, items.size)
        assertEquals(now - hour, items.single().atMillis)
    }

    @Test
    fun `old requests and signals drop out, drift stays while it lasts`() {
        val old = now - ATTENTION_WINDOW_MILLIS - hour
        val items = report(
            alerts = listOf(drift, WarrenAlert.SevereSignal(RiskCategory.SELF_HARM, old)),
            requests = listOf(ask(ChildRequestKind.HELP, old)),
        ).attentionItems("Andrei", now)
        assertEquals(listOf(AttentionLevel.DRIFT), items.map { it.level })
    }

    @Test
    fun `a good mood is not an alert, a bad one is`() {
        val good = report(requests = listOf(ask(ChildRequestKind.MOOD, now - hour, ChildMood.GOOD)))
        assertTrue(good.attentionItems("Andrei", now).isEmpty())
        assertEquals("Ți-a spus că se simte bine.", good.goodMoodLine(now))

        val sad = report(requests = listOf(ask(ChildRequestKind.MOOD, now - hour, ChildMood.SAD)))
        assertEquals(AttentionLevel.MOOD, sad.topAttention("Andrei", now))
        assertNull(sad.goodMoodLine(now))
    }

    @Test
    fun `children sort by their most urgent thing`() {
        val calm = report()
        val talk = report(requests = listOf(ask(ChildRequestKind.TALK, now - hour)))
        val help = report(requests = listOf(ask(ChildRequestKind.HELP, now - hour)))
        val sorted = listOf("calm" to calm, "talk" to talk, "help" to help)
            .sortedBy { it.second.topAttention(nowMillis = now)?.ordinal ?: Int.MAX_VALUE }
            .map { it.first }
        assertEquals(listOf("help", "talk", "calm"), sorted)
    }

    @Test
    fun `what the parent resolved disappears until something new comes`() {
        val help = ask(ChildRequestKind.HELP, now - 2 * hour)
        val handled = mapOf(AttentionLevel.HELP to help.createdAtMillis)
        val resolved = report(alerts = listOf(drift), requests = listOf(help)).attentionItems("Andrei", now, handled)
        assertEquals(listOf(AttentionLevel.DRIFT), resolved.map { it.level })

        val again = report(alerts = listOf(drift), requests = listOf(help, ask(ChildRequestKind.HELP, now - hour)))
            .attentionItems("Andrei", now, handled)
        assertEquals(AttentionLevel.HELP, again.first().level)
    }

    @Test
    fun `drift cannot be resolved by hand, requests can`() {
        val items = report(alerts = listOf(drift), requests = listOf(ask(ChildRequestKind.TALK, now - hour)))
            .attentionItems("Andrei", now)
        assertEquals(listOf(true, false), items.map { it.canResolve })
    }
}
