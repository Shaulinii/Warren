package ro.warren.model

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Stocarea locală, pe telefonul copilului. Implementarea e în `core:data`. */
interface ContentRepository {
    /** Salvează postarea. Întoarce false dacă era deja salvată (duplicat). */
    suspend fun saveIfNew(item: ClassifiedItem): Boolean

    /** Rezumatele zilnice între cele două date, inclusiv. Zilele fără date lipsesc. */
    suspend fun dailySummaries(from: LocalDate, to: LocalDate): List<DailySummary>

    /** Ultimele postări salvate, cele mai noi primele. */
    fun recent(limit: Int): Flow<List<ClassifiedItem>>

    suspend fun clear()
}
