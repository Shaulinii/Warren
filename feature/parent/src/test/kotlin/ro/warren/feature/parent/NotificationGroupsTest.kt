package ro.warren.feature.parent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.model.ChildRequestKind
import ro.warren.model.ParentMessage
import ro.warren.model.RiskCategory
import java.time.ZoneOffset

class NotificationGroupsTest {
    private val day = 24 * 60 * 60 * 1000L
    private val start = 20_000 * day + 10 * 60 * 60 * 1000L // ora 10, în UTC
    private val minute = 60 * 1000L

    private fun ask(kind: ChildRequestKind, at: Long, child: String = "a", unread: Boolean = false) = ParentNotification(
        id = "$child-$kind-$at", childId = child, childName = child, severe = false, category = null, share = 0.0,
        atMillis = at, unread = unread, request = ParentMessage.ChildRequest(kind, at),
    )

    private fun drift(at: Long) = ParentNotification(
        id = "drift-$at", childId = "a", childName = "a", severe = false, category = RiskCategory.BODY_IMAGE,
        share = 0.3, atMillis = at, unread = false,
    )

    @Test
    fun `repeated presses on the same day become one, newest first`() {
        val shown = listOf(
            ask(ChildRequestKind.TALK, start),
            ask(ChildRequestKind.TALK, start + minute, unread = true),
            ask(ChildRequestKind.TALK, start + 2 * minute),
            ask(ChildRequestKind.HELP, start + 3 * minute),
        ).forDisplay(handledOf = { emptyMap() }, zone = ZoneOffset.UTC)
        assertEquals(listOf(ChildRequestKind.HELP to 1, ChildRequestKind.TALK to 3), shown.map { it.request!!.kind to it.count })
        assertEquals(start + 2 * minute, shown[1].atMillis)
        assertTrue(shown[1].unread)
    }

    @Test
    fun `other days and other children stay apart`() {
        val shown = listOf(
            ask(ChildRequestKind.TALK, start),
            ask(ChildRequestKind.TALK, start + day),
            ask(ChildRequestKind.TALK, start, child = "b"),
        ).forDisplay(handledOf = { emptyMap() }, zone = ZoneOffset.UTC)
        assertEquals(3, shown.size)
    }

    @Test
    fun `resolved requests are marked, drift never is`() {
        val handled = mapOf(AttentionLevel.HELP to start + minute)
        val shown = listOf(ask(ChildRequestKind.HELP, start), drift(start))
            .forDisplay(handledOf = { handled }, zone = ZoneOffset.UTC)
        assertTrue(shown.first { it.request != null }.resolved)
        assertFalse(shown.first { it.request == null }.resolved)
    }
}
