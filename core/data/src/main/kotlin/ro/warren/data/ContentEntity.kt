package ro.warren.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import ro.warren.model.Classification
import ro.warren.model.ClassifiedItem
import ro.warren.model.ContentItem
import ro.warren.model.Platform
import ro.warren.model.RiskCategory
import ro.warren.model.Severity
import ro.warren.model.Topic
import java.time.Instant
import java.time.ZoneId

/** Un rând din baza de date. Amprenta e cheia primară, deci duplicatele sunt respinse automat. */
@Entity(tableName = "content")
internal data class ContentEntity(
    @PrimaryKey val fingerprint: String,
    val platform: String,
    val creator: String?,
    val description: String?,
    /** Hashtag-urile, separate prin spațiu. */
    val hashtags: String,
    val sound: String?,
    val seenAtMillis: Long,
    /** Ziua vizionării, ca număr de zile de la epoch, pentru rezumatele zilnice. */
    val epochDay: Long,
    val topics: String,
    val risks: String,
    val severity: String,
) {
    fun toModel() = ClassifiedItem(
        item = ContentItem(
            platform = Platform.valueOf(platform),
            creator = creator,
            description = description,
            hashtags = hashtags.split(' ').filter { it.isNotBlank() },
            sound = sound,
            seenAtMillis = seenAtMillis,
        ),
        classification = Classification(
            topics = topics.splitEnum<Topic>(),
            risks = risks.splitEnum<RiskCategory>(),
            severity = Severity.valueOf(severity),
        ),
    )

    companion object {
        fun from(value: ClassifiedItem, zone: ZoneId) = ContentEntity(
            fingerprint = value.item.fingerprint,
            platform = value.item.platform.name,
            creator = value.item.creator,
            description = value.item.description,
            hashtags = value.item.hashtags.joinToString(" "),
            sound = value.item.sound,
            seenAtMillis = value.item.seenAtMillis,
            epochDay = Instant.ofEpochMilli(value.item.seenAtMillis).atZone(zone).toLocalDate().toEpochDay(),
            topics = value.classification.topics.joinToString(",") { it.name },
            risks = value.classification.risks.joinToString(",") { it.name },
            severity = value.classification.severity.name,
        )
    }
}

private inline fun <reified E : Enum<E>> String.splitEnum(): Set<E> =
    split(',').filter { it.isNotBlank() }.map { enumValueOf<E>(it) }.toSet()
