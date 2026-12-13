package ro.warren.feature.parent

import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.model.ParentMessage
import ro.warren.model.RiskCategory
import ro.warren.ui.label

/** Cât de urgent e un lucru din cardul de atenție. Ordinea de aici e ordinea din card și din listă. */
enum class AttentionLevel { HELP, SEVERE, TALK, DRIFT, MOOD }

/** Un rând din cardul de atenție: ce s-a întâmplat, pe scurt, și categoria pentru sfaturi, dacă are. */
data class AttentionItem(
    val level: AttentionLevel,
    val title: String,
    val body: String,
    val atMillis: Long?,
    val category: RiskCategory? = null,
)

/** Cât timp rămân în card cererile copilului și semnalele grave. Mai vechi de atât, nu mai sunt „acum”. */
const val ATTENTION_WINDOW_MILLIS: Long = 7L * 24 * 60 * 60 * 1000

/**
 * Tot ce cere atenția părintelui, adunat într-o listă, cel mai urgent primul:
 * cererea de ajutor, semnalul grav, „vreau să vorbim”, deriva, o zi proastă spusă de copil.
 * Din fiecare fel apare doar cel mai recent, ca să nu se umple cardul.
 */
fun ParentReport.attentionItems(
    childName: String,
    nowMillis: Long = System.currentTimeMillis(),
    handled: Map<AttentionLevel, Long> = emptyMap(),
): List<AttentionItem> {
    val since = nowMillis - ATTENTION_WINDOW_MILLIS
    val recentRequests = requests.filter { it.createdAtMillis >= since }
    fun latest(kind: ChildRequestKind) = recentRequests.filter { it.kind == kind }.maxByOrNull { it.createdAtMillis }

    val items = mutableListOf<AttentionItem>()
    latest(ChildRequestKind.HELP)?.let { items += it.toItem(AttentionLevel.HELP, childName) }
    severeSignals.lastOrNull { it.createdAtMillis >= since }?.let { signal ->
        items += AttentionItem(
            level = AttentionLevel.SEVERE,
            title = "Semnal grav: ${signal.category.label}",
            body = "A dat peste conținut îngrijorător. Warren i-a arătat pe loc numerele de ajutor.",
            atMillis = signal.createdAtMillis,
            category = signal.category,
        )
    }
    latest(ChildRequestKind.TALK)?.let { items += it.toItem(AttentionLevel.TALK, childName) }
    driftAlert?.let { alert ->
        items += AttentionItem(
            level = AttentionLevel.DRIFT,
            title = "Feed-ul alunecă spre ${alert.category.label}",
            body = "${alert.sustainedDays} zile la rând: ${percent(alert.currentShare)} din feed, față de " +
                "${percent(alert.baselineShare)} de obicei. Nu înseamnă că s-a întâmplat ceva rău.",
            atMillis = null,
            category = alert.category,
        )
    }
    latest(ChildRequestKind.MOOD)?.takeIf { it.mood == ChildMood.SAD || it.mood == ChildMood.ANGRY }
        ?.let { items += it.toItem(AttentionLevel.MOOD, childName) }
    // Ce a rezolvat părintele dispare; o cerere nouă, venită după, apare din nou.
    return items.filterNot { item -> item.atMillis != null && item.atMillis <= (handled[item.level] ?: 0L) }
        .sortedBy { it.level.ordinal }
}

/** Ce cere atenția la copilul ăsta, fără ce a rezolvat deja părintele. */
fun ParentChildProfile.attention(nowMillis: Long = System.currentTimeMillis()): List<AttentionItem> =
    report?.attentionItems(name, nowMillis, handled).orEmpty()

/** Cel mai urgent lucru nerezolvat al copilului. Lista copiilor se sortează după el. */
fun ParentChildProfile.topAttention(nowMillis: Long = System.currentTimeMillis()): AttentionLevel? =
    attention(nowMillis).firstOrNull()?.level

/** Lucrurile care s-au întâmplat o dată (o cerere, un semnal) se pot marca rezolvate; deriva trece singură. */
val AttentionItem.canResolve: Boolean get() = atMillis != null

/** Cel mai urgent lucru al copilului, sau null dacă totul e liniștit. Lista copiilor se sortează după el. */
fun ParentReport?.topAttention(childName: String = "", nowMillis: Long = System.currentTimeMillis()): AttentionLevel? =
    this?.attentionItems(childName, nowMillis)?.firstOrNull()?.level

/** Eticheta scurtă, pentru lista copiilor și pentru meniul de sus. */
val AttentionLevel.shortLabel: String
    get() = when (this) {
        AttentionLevel.HELP -> "Cere ajutor"
        AttentionLevel.SEVERE -> "Semnal grav"
        AttentionLevel.TALK -> "Vrea să vorbiți"
        AttentionLevel.DRIFT -> "Derivă detectată"
        AttentionLevel.MOOD -> "Zi grea"
    }

/** Ce a cerut copilul el însuși (ajutor, o discuție, o zi grea), față de ce a observat Warren în feed. */
val AttentionLevel.fromChild: Boolean
    get() = this == AttentionLevel.HELP || this == AttentionLevel.TALK || this == AttentionLevel.MOOD

/** Ce a spus copilul despre cum se simte, dacă e o zi bună. Apare pe cardul liniștit. */
fun ParentReport.goodMoodLine(nowMillis: Long = System.currentTimeMillis()): String? {
    val mood = requests.filter { it.kind == ChildRequestKind.MOOD && it.createdAtMillis >= nowMillis - ATTENTION_WINDOW_MILLIS }
        .maxByOrNull { it.createdAtMillis }?.mood ?: return null
    if (mood == ChildMood.SAD || mood == ChildMood.ANGRY) return null
    return "Ți-a spus că se simte ${mood.parentLabel}."
}

private fun ParentMessage.ChildRequest.toItem(level: AttentionLevel, childName: String) =
    AttentionItem(level, parentTitle(childName), parentBody(), createdAtMillis)
