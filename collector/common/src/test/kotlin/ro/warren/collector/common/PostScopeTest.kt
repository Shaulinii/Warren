package ro.warren.collector.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ro.warren.collector.common.NodeMatchers.idEndsWith
import ro.warren.collector.common.NodeMatchers.textStartsWith
import ro.warren.model.ScreenNode

class PostScopeTest {
    private val scope = AnchoredScope(
        anchors = listOf(idEndsWith(":id/desc"), idEndsWith(":id/title")),
        companion = textStartsWith("Like video"),
    )

    /** Două pagini vizibile deodată, ca în timpul derulării. Doar a doua are descriere. */
    private val previousPage = ScreenNode(
        viewId = "app:id/page",
        children = listOf(
            ScreenNode(contentDescription = "Like video. 1 likes"),
            ScreenNode(contentDescription = "Sound: vecinul"),
        ),
    )
    private val currentPage = ScreenNode(
        viewId = "app:id/page",
        children = listOf(
            ScreenNode(contentDescription = "Like video. 2 likes"),
            ScreenNode(contentDescription = "Sound: al meu"),
            ScreenNode(children = listOf(ScreenNode(viewId = "app:id/desc", text = "descriere"))),
        ),
    )
    private val screen = ScreenNode(children = listOf(ScreenNode(children = listOf(previousPage, currentPage))))

    @Test
    fun `alege pagina care contine ancora si insotitorul`() {
        assertEquals(currentPage, scope.select(screen))
    }

    @Test
    fun `trece la urmatoarea ancora cand prima lipseste`() {
        val page = ScreenNode(
            children = listOf(
                ScreenNode(contentDescription = "Like video. 2 likes"),
                ScreenNode(viewId = "app:id/title", text = "ana"),
            ),
        )
        assertEquals(page, scope.select(ScreenNode(children = listOf(page))))
    }

    @Test
    fun `fara ancora nu exista postare`() {
        assertNull(scope.select(ScreenNode(children = listOf(previousPage))))
    }

    @Test
    fun `fara insotitor nu exista postare`() {
        val screen = ScreenNode(children = listOf(ScreenNode(viewId = "app:id/desc", text = "descriere")))
        assertNull(scope.select(screen))
    }

    @Test
    fun `WHOLE_SCREEN intoarce tot ecranul`() {
        assertEquals(screen, PostScope.WHOLE_SCREEN.select(screen))
    }
}
