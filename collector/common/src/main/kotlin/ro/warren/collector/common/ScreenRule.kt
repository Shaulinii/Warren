package ro.warren.collector.common

import ro.warren.model.ScreenNode

/**
 * O regulă care spune dacă un ecran are o anumită proprietate,
 * de exemplu „e un video din feed” sau „e o transmisiune LIVE”.
 *
 * Regulile simple se combină cu [allOf][ScreenRules.allOf], [anyOf][ScreenRules.anyOf]
 * și [not][ScreenRules.not], ca fiecare parser să-și descrie ecranele dorite fără `if`-uri imbricate.
 */
fun interface ScreenRule {
    fun matches(screen: ScreenNode): Boolean
}

object ScreenRules {
    /** Cel puțin un nod de pe ecran se potrivește cu [matcher]. */
    fun hasNode(matcher: NodeMatcher) = ScreenRule { screen -> screen.walk().any(matcher::matches) }

    /** Există un nod cu ID-ul care se termină cu [idSuffix]. */
    fun hasId(idSuffix: String) = hasNode(NodeMatchers.idEndsWith(idSuffix))

    /** Există un text sau o descriere care se potrivește cu [pattern]. */
    fun hasText(pattern: Regex) = hasNode(NodeMatchers.textMatches(pattern))

    /** Există un text sau o descriere care începe cu unul dintre [prefixes], fără să conteze literele mari. */
    fun hasTextStartingWith(vararg prefixes: String) = hasNode(NodeMatchers.textStartsWith(*prefixes))

    fun allOf(vararg rules: ScreenRule) = ScreenRule { screen -> rules.all { it.matches(screen) } }

    fun anyOf(vararg rules: ScreenRule) = ScreenRule { screen -> rules.any { it.matches(screen) } }

    fun not(rule: ScreenRule) = ScreenRule { screen -> !rule.matches(screen) }
}
