package ro.warren.app

import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.model.ParentMessage

/**
 * Cererile copilului intră în istoricul notificărilor ca o categorie text:
 * `REQUEST_HELP`, `REQUEST_TALK` sau `REQUEST_MOOD_SAD`. Aici e drumul dus-întors.
 */
private const val PREFIX = "REQUEST_"

internal val ParentMessage.ChildRequest.storedCategory: String
    get() = PREFIX + kind.name + (mood?.let { "_${it.name}" } ?: "")

internal fun parseStoredRequest(category: String, atMillis: Long): ParentMessage.ChildRequest? {
    if (!category.startsWith(PREFIX)) return null
    val parts = category.removePrefix(PREFIX).split('_', limit = 2)
    val kind = ChildRequestKind.entries.firstOrNull { it.name == parts[0] } ?: return null
    val mood = parts.getOrNull(1)?.let { name -> ChildMood.entries.firstOrNull { it.name == name } }
    return ParentMessage.ChildRequest(kind, atMillis, mood)
}
