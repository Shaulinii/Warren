package ro.warren.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ro.warren.model.ClassifiedItem
import ro.warren.model.ContentItem
import ro.warren.model.ContentRepository
import ro.warren.model.DailySummary
import ro.warren.model.FeedStats
import ro.warren.model.Topic
import java.time.LocalDate
import java.time.ZoneId

/** Implementarea [ContentRepository] cu Room. Datele stau doar pe acest telefon. */
class RoomContentRepository private constructor(
    private val dao: ContentDao,
    private val zone: ZoneId,
) : ContentRepository {

    override suspend fun saveIfNew(item: ClassifiedItem): Boolean =
        dao.insert(ContentEntity.from(item, zone)) != -1L

    override suspend fun dailySummaries(from: LocalDate, to: LocalDate): List<DailySummary> =
        dao.between(from.toEpochDay(), to.toEpochDay())
            .groupBy { it.epochDay }
            .toSortedMap()
            .map { (day, rows) -> FeedStats.summarize(LocalDate.ofEpochDay(day), rows.map { it.toModel() }, zone) }

    override fun recent(limit: Int): Flow<List<ClassifiedItem>> =
        dao.recent(limit).map { rows -> rows.map { it.toModel() } }

    override suspend fun clear() = dao.clear()

    /** Șterge postările acestor creatori (folosit ca să scoatem istoricul demo). Întoarce câte au fost șterse. */
    suspend fun deleteByCreators(creators: Collection<String>): Int = dao.deleteByCreators(creators.toList())

    /**
     * Recalculează temele postărilor salvate, după ce s-a schimbat lista de cuvinte. Riscurile și severitatea
     * rămân cum au fost. Întoarce câte postări și-au schimbat temele.
     */
    suspend fun retagTopics(topicsFor: (ContentItem) -> Set<Topic>): Int {
        var changed = 0
        for (row in dao.all()) {
            val topics = topicsFor(row.toModel().item).joinToString(",") { it.name }
            if (topics != row.topics) {
                dao.updateTopics(row.fingerprint, topics)
                changed++
            }
        }
        return changed
    }

    companion object {
        fun create(context: Context, zone: ZoneId = ZoneId.systemDefault()): RoomContentRepository =
            RoomContentRepository(WarrenDatabase.create(context).content(), zone)
    }
}
