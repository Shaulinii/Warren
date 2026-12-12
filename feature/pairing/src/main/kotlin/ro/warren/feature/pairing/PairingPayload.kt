package ro.warren.feature.pairing

import ro.warren.crypto.WarrenKeys
import java.util.Base64

/**
 * Datele codate în codul QR afișat pe telefonul părintelui și scanat de telefonul copilului.
 *
 * Formatul textului din QR:
 * `warren://pair?v=1&id=<pairId>&pk=<cheia publică a părintelui>[&age=<vârsta copilului>]`
 *
 * - `v`: versiunea formatului (`1`); orice altă versiune este refuzată.
 * - `id`: identificatorul unic al perechii (`pairId`), generat de părinte.
 * - `pk`: cheia publică a părintelui (91 de octeți, P-256 codată X.509) în Base64 URL-safe,
 *   fără `=` la final (exact 122 de caractere).
 * - `age`: opțional, vârsta copilului (3–18), aleasă de părinte. Din ea, telefonul copilului
 *   își alege designul (`AgeTier`). Codurile fără `age` se citesc în continuare.
 *
 * Cheia privată a părintelui nu apare niciodată în codul QR și rămâne doar pe telefonul lui.
 */
data class PairingPayload(
    val pairId: String,
    val parentPublicKey: ByteArray,
    val age: Int? = null,
) {
    /** Codează datele perechii în URI-ul care va fi transformat în cod QR. */
    fun encode(): String {
        val encodedKey = Base64.getUrlEncoder().withoutPadding().encodeToString(parentPublicKey)
        return "${PREFIX}v=$VERSION&id=$pairId&pk=$encodedKey" + (age?.let { "&age=$it" } ?: "")
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PairingPayload) return false
        return pairId == other.pairId && parentPublicKey.contentEquals(other.parentPublicKey) && age == other.age
    }

    override fun hashCode(): Int = 31 * (31 * pairId.hashCode() + parentPublicKey.contentHashCode()) + (age ?: 0)

    companion object {
        const val VERSION = 1
        const val KEY_SIZE = WarrenKeys.PUBLIC_KEY_SIZE
        const val KEY_CHARS = 122
        val AGES = 3..18
        private const val PREFIX = "warren://pair?"
        private val PK_REGEX = Regex("^[A-Za-z0-9_-]{$KEY_CHARS}$")

        /**
         * Decodează și validează textul citit din codul QR.
         * Întoarce `null` pentru orice cod invalid, fără să arunce excepții.
         */
        fun decode(text: String): PairingPayload? = runCatching {
            if (!text.startsWith(PREFIX)) return@runCatching null
            val query = text.removePrefix(PREFIX)
            val params = buildMap {
                for (part in query.split('&')) {
                    val pair = part.split('=', limit = 2)
                    if (pair.size != 2) return@runCatching null
                    put(pair[0], pair[1])
                }
            }
            if (params["v"] != VERSION.toString()) return@runCatching null
            val pairId = params["id"]?.takeIf { it.isNotBlank() } ?: return@runCatching null
            val pk = params["pk"] ?: return@runCatching null
            if (!PK_REGEX.matches(pk)) return@runCatching null

            val keyBytes = Base64.getUrlDecoder().decode(pk)
            if (keyBytes.size != KEY_SIZE) return@runCatching null
            if (WarrenKeys.decodePublic(keyBytes) == null) return@runCatching null

            val age = params["age"]?.let { it.toIntOrNull()?.takeIf { a -> a in AGES } ?: return@runCatching null }

            PairingPayload(pairId = pairId, parentPublicKey = keyBytes, age = age)
        }.getOrNull()

        /** Generează un payload valid pentru asocierea fără cameră în modul debug. */
        fun demo(): PairingPayload = PairingPayload(
            pairId = "demo-pair",
            parentPublicKey = WarrenKeys.encodePublic(WarrenKeys.generate().public),
        )
    }
}
