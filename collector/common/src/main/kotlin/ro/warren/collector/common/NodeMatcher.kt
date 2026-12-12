package ro.warren.collector.common

import ro.warren.model.ScreenNode

/** Spune dacă un singur nod are o proprietate. Piesa de bază pentru [ScreenRule] și [PostScope]. */
fun interface NodeMatcher {
    fun matches(node: ScreenNode): Boolean
}

object NodeMatchers {
    /** ID-ul nodului se termină cu [idSuffix], de exemplu „:id/desc”. */
    fun idEndsWith(idSuffix: String) = NodeMatcher { it.viewId?.endsWith(idSuffix) == true }

    /** Textul sau descrierea nodului începe cu unul dintre [prefixes], fără să conteze literele mari. */
    fun textStartsWith(vararg prefixes: String) = NodeMatcher { node ->
        node.texts().any { text -> prefixes.any { text.startsWith(it, ignoreCase = true) } }
    }

    /** Textul sau descrierea nodului se potrivește cu [pattern]. */
    fun textMatches(pattern: Regex) = NodeMatcher { node -> node.texts().any { pattern.containsMatchIn(it) } }

    fun anyOf(vararg matchers: NodeMatcher) = NodeMatcher { node -> matchers.any { it.matches(node) } }
}

/** Atât textul, cât și descrierea pentru cititorul de ecran: unele aplicații pun textul doar în ea. */
internal fun ScreenNode.texts(): List<String> =
    listOfNotNull(text, contentDescription).filter { it.isNotBlank() }
