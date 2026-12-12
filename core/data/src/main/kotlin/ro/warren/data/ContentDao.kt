package ro.warren.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ContentDao {
    /** Întoarce -1 dacă rândul exista deja. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: ContentEntity): Long

    @Query("SELECT * FROM content WHERE epochDay BETWEEN :fromDay AND :toDay")
    suspend fun between(fromDay: Long, toDay: Long): List<ContentEntity>

    @Query("SELECT * FROM content ORDER BY seenAtMillis DESC LIMIT :limit")
    fun recent(limit: Int): Flow<List<ContentEntity>>

    @Query("SELECT * FROM content")
    suspend fun all(): List<ContentEntity>

    @Query("UPDATE content SET topics = :topics WHERE fingerprint = :fingerprint")
    suspend fun updateTopics(fingerprint: String, topics: String)

    @Query("DELETE FROM content")
    suspend fun clear()

    @Query("DELETE FROM content WHERE creator IN (:creators)")
    suspend fun deleteByCreators(creators: List<String>): Int
}
