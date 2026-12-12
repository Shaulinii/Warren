package ro.warren.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ro.warren.model.ClassifiedItem
import ro.warren.model.ContentRepository
import ro.warren.model.DailySummary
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
            .map { (day, rows) ->
                val items = rows.map { it.toModel().classification }
                DailySummary(
                    date = LocalDate.ofEpochDay(day),
                    totalItems = rows.size,
                    riskCounts = items.flatMap { it.risks }.groupingBy { it }.eachCount(),
                    topicCounts = items.flatMap { it.topics }.groupingBy { it }.eachCount(),
                )
            }

    override fun recent(limit: Int): Flow<List<ClassifiedItem>> =
        dao.recent(limit).map { rows -> rows.map { it.toModel() } }

    override suspend fun clear() = dao.clear()

    /** Șterge postările acestor creatori (folosit ca să scoatem istoricul demo). Întoarce câte au fost șterse. */
    suspend fun deleteByCreators(creators: Collection<String>): Int = dao.deleteByCreators(creators.toList())

    companion object {
        fun create(context: Context, zone: ZoneId = ZoneId.systemDefault()): RoomContentRepository =
            RoomContentRepository(WarrenDatabase.create(context).content(), zone)
    }
}
