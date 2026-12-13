package ro.warren.feature.parent

import ro.warren.model.ChildRequestKind
import java.time.Instant
import java.time.ZoneId

/**
 * Lista de notificări așa cum o vede părintele: apăsările repetate de același fel, la același copil
 * și în aceeași zi, devin una singură („de 3 ori azi”), iar ce a rezolvat deja părintele e marcat.
 * Deriva nu se rezolvă de mână, deci nu e marcată niciodată.
 *
 * @param handledOf ce a rezolvat părintele la fiecare copil (vezi [ParentChildProfile.handled])
 */
fun List<ParentNotification>.forDisplay(
    handledOf: (childId: String) -> Map<AttentionLevel, Long>,
    zone: ZoneId = ZoneId.systemDefault(),
): List<ParentNotification> =
    sortedByDescending { it.atMillis }
        .groupBy { Triple(it.childId, it.kindKey, Instant.ofEpochMilli(it.atMillis).atZone(zone).toLocalDate()) }
        .values
        .map { same ->
            val newest = same.first()
            val level = newest.attentionLevel
            newest.copy(
                count = same.size,
                unread = same.any { it.unread },
                resolved = level != null && newest.atMillis <= (handledOf(newest.childId)[level] ?: 0L),
            )
        }

/** Ce fel de notificare e, ca să le putem aduna pe cele la fel. */
private val ParentNotification.kindKey: String
    get() = request?.let { "request:${it.kind}:${it.mood}" } ?: "${if (severe) "severe" else "drift"}:$category"

/** Rândul din cardul de atenție care corespunde notificării, dacă se poate rezolva de mână. */
internal val ParentNotification.attentionLevel: AttentionLevel?
    get() = when (request?.kind) {
        ChildRequestKind.HELP -> AttentionLevel.HELP
        ChildRequestKind.TALK -> AttentionLevel.TALK
        ChildRequestKind.MOOD -> AttentionLevel.MOOD
        null -> if (severe) AttentionLevel.SEVERE else null
    }
