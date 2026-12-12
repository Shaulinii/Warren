package ro.warren.collector.common

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.warren.collector.common.ScreenRules.allOf
import ro.warren.collector.common.ScreenRules.anyOf
import ro.warren.collector.common.ScreenRules.hasId
import ro.warren.collector.common.ScreenRules.hasText
import ro.warren.collector.common.ScreenRules.hasTextStartingWith
import ro.warren.collector.common.ScreenRules.not
import ro.warren.model.ScreenNode

class ScreenRulesTest {
    private val screen = ScreenNode(
        children = listOf(
            ScreenNode(viewId = "app:id/desc", text = "Ziua 3 #fyp"),
            ScreenNode(contentDescription = "Like video. 807 likes"),
        ),
    )

    @Test
    fun `regulile simple`() {
        assertTrue(hasId(":id/desc").matches(screen))
        assertFalse(hasId(":id/live").matches(screen))
        assertTrue(hasText(Regex("#fyp")).matches(screen))
        assertTrue(hasTextStartingWith("like video").matches(screen))
        assertFalse(hasTextStartingWith("Sponsored").matches(screen))
    }

    @Test
    fun `combinarea regulilor`() {
        assertTrue(allOf(hasId(":id/desc"), not(hasId(":id/live"))).matches(screen))
        assertFalse(allOf(hasId(":id/desc"), hasId(":id/live")).matches(screen))
        assertTrue(anyOf(hasId(":id/live"), hasId(":id/desc")).matches(screen))
    }
}
