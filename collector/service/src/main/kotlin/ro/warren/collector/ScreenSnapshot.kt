package ro.warren.collector

import android.view.accessibility.AccessibilityNodeInfo
import ro.warren.model.ScreenNode

/**
 * Transformă arborele de accesibilitate într-un [ScreenNode]: doar text și structură.
 *
 * Nodurile invizibile sunt sărite. TikTok și YouTube țin în arbore și video-urile
 * de dinainte și de după cel curent; fără filtrul ăsta am citi postări pe care copilul nu le vede.
 */
internal object ScreenSnapshot {
    private const val MAX_DEPTH = 40
    private const val MAX_NODES = 800

    fun capture(root: AccessibilityNodeInfo): ScreenNode? {
        val budget = intArrayOf(MAX_NODES)
        return root.toScreenNode(0, budget)
    }

    private fun AccessibilityNodeInfo.toScreenNode(depth: Int, budget: IntArray): ScreenNode? {
        if (depth > MAX_DEPTH || budget[0] <= 0 || !isVisibleToUser) return null
        budget[0]--
        val children = (0 until childCount).mapNotNull { index ->
            getChild(index)?.toScreenNode(depth + 1, budget)
        }
        return ScreenNode(
            viewId = viewIdResourceName,
            className = className?.toString(),
            text = text?.toString(),
            contentDescription = contentDescription?.toString(),
            children = children,
        )
    }
}
