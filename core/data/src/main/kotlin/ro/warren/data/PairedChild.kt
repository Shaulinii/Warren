package ro.warren.data

/** Profilul unui copil asociat pe telefonul părintelui. */
data class PairedChild(
    val pairId: String,
    val name: String,
)

/** Serializare simplă (fără dependențe JSON) pentru lista de copii din SharedPreferences. */
internal object PairedChildCodec {
    fun encode(list: List<PairedChild>): String =
        list.joinToString("\n") { child ->
            val safeName = child.name.replace('\t', ' ').replace('\n', ' ').trim()
            "${child.pairId}\t$safeName"
        }

    fun decode(raw: String?): List<PairedChild> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split('\t', limit = 2)
                if (parts.size != 2) return@mapNotNull null
                val id = parts[0].trim()
                val name = parts[1].trim()
                if (id.isEmpty() || name.isEmpty()) null else PairedChild(id, name)
            }
            .toList()
    }
}
