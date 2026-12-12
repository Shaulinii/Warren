package ro.warren.demo

import ro.warren.model.ContentItem
import ro.warren.model.Platform
import ro.warren.model.RiskCategory
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.random.Random

/**
 * Generează un istoric simulat pentru demo: câteva zile normale (din care se construiește
 * tiparul de referință), apoi zile în care feed-ul alunecă treptat spre [RiskCategory.BODY_IMAGE].
 *
 * Postările generate NU au etichete: trec prin clasificatorul real, la fel ca cele citite de pe ecran.
 * Același seed dă mereu același istoric, deci demo-ul arată la fel de fiecare dată.
 */
class DemoHistoryGenerator(
    private val zone: ZoneId = ZoneId.systemDefault(),
    private val seed: Int = 7,
) {
    /** Creatorii inventați de demo. După ei recunoaștem și ștergem istoricul simulat. */
    val creators: Set<String> get() = DemoContent.creators.toSet()

    /**
     * @param endDate ultima zi din istoric, de obicei azi
     * @param riskSharePerDay procentul de conținut de risc pentru fiecare zi, în ordine
     * @param driftTowards categoria spre care alunecă feed-ul
     */
    fun generate(
        endDate: LocalDate,
        riskSharePerDay: List<Double> = DEFAULT_DRIFT_CURVE,
        driftTowards: RiskCategory = RiskCategory.BODY_IMAGE,
        itemsPerDay: IntRange = 35..45,
    ): List<ContentItem> {
        val riskPosts = requireNotNull(DemoContent.drift[driftTowards]) {
            "Demo-ul nu are încă texte pentru $driftTowards"
        }
        val random = Random(seed)
        val used = HashSet<String>()
        val startDate = endDate.minusDays(riskSharePerDay.size - 1L)

        return riskSharePerDay.flatMapIndexed { dayIndex, share ->
            val date = startDate.plusDays(dayIndex.toLong())
            val count = random.nextInt(itemsPerDay.first, itemsPerDay.last + 1)
            val riskCount = Math.round(count * share).toInt()
            List(count) { i ->
                val pool = if (i < riskCount) riskPosts else DemoContent.normal
                uniqueItem(pool, date, random, used)
            }.shuffled(random).map { it.withHabits(date, lateNightShare = share * LATE_NIGHT_PER_RISK) }
                .sortedBy { it.seenAtMillis }
        }
    }

    /**
     * O rafală de [count] postări de risc pentru o singură zi, toate pe TikTok, diferite de [exclude]
     * (de obicei istoricul generat înainte). Pentru demo-ul „live”, peste postările reale ale zilei.
     */
    fun riskBurst(
        date: LocalDate,
        category: RiskCategory,
        count: Int,
        exclude: Collection<ContentItem> = emptyList(),
    ): List<ContentItem> {
        val pool = requireNotNull(DemoContent.drift[category]) { "Demo-ul nu are încă texte pentru $category" }
        val random = Random(seed + 1)
        val used = exclude.mapTo(HashSet()) { it.fingerprint }
        return List(count) { uniqueItem(pool, date, random, used) }.sortedBy { it.seenAtMillis }
    }

    /**
     * Alege o combinație creator + postare nefolosită încă. Baza de date elimină duplicatele,
     * deci repetările ar scădea numărul de postări din zi.
     */
    private fun uniqueItem(
        pool: List<DemoContent.Post>,
        date: LocalDate,
        random: Random,
        used: MutableSet<String>,
    ): ContentItem {
        var attempt = 0
        while (true) {
            val post = pool[random.nextInt(pool.size)]
            val creator = DemoContent.creators[random.nextInt(DemoContent.creators.size)]
            // După multe încercări, adăugăm „partea N”, ca la seriile de pe TikTok.
            val description = if (attempt < 50) post.description else "${post.description} (partea ${attempt - 48})"
            val item = ContentItem(
                platform = Platform.TIKTOK,
                creator = creator,
                description = description,
                hashtags = post.hashtags,
                sound = post.sound,
                seenAtMillis = randomMomentOf(date, random),
            )
            if (used.add(item.fingerprint)) return item
            attempt++
        }
    }

    /** Un moment între 15:00 și 22:00, când copiii stau de obicei pe telefon. */
    private fun randomMomentOf(date: LocalDate, random: Random): Long {
        val time = LocalTime.of(15, 0).plusSeconds(random.nextLong(7 * 3600L))
        return date.atTime(time).atZone(zone).toInstant().toEpochMilli()
    }

    /**
     * Platforma și ora târzie se aleg din amprenta postării, nu din [Random], ca istoricul
     * (deci și ziua alertei) să rămână exact același ca înainte de statisticile noi.
     * Cu cât feed-ul alunecă mai mult, cu atât copilul se uită mai des după ora 22.
     */
    private fun ContentItem.withHabits(date: LocalDate, lateNightShare: Double): ContentItem {
        val bucket = Math.floorMod(fingerprint.hashCode(), 100)
        val platform = when {
            bucket < 60 -> Platform.TIKTOK
            bucket < 85 -> Platform.YOUTUBE
            else -> Platform.INSTAGRAM
        }
        val late = Math.floorMod(fingerprint.hashCode() / 100, 100) < lateNightShare * 100
        val seenAt = if (!late) seenAtMillis else {
            // Între 22:00 și 23:59, ca postarea să rămână în aceeași zi.
            val minute = Math.floorMod(fingerprint.hashCode() / 10_000, 120).toLong()
            date.atTime(22, 0).plusMinutes(minute).atZone(zone).toInstant().toEpochMilli()
        }
        return copy(platform = platform, seenAtMillis = seenAt)
    }

    companion object {
        /** Partea de postări văzute noaptea, raportată la partea de conținut de risc din zi. */
        private const val LATE_NIGHT_PER_RISK = 0.7

        /**
         * 14 zile: 5 zile normale (tiparul), apoi alunecare treptată.
         * Cu pragurile implicite, alerta apare în ziua 10.
         */
        val DEFAULT_DRIFT_CURVE = listOf(
            0.03, 0.02, 0.04, 0.03, 0.03, // tiparul de referință
            0.05, 0.09, 0.15, 0.22, 0.28, // alunecarea începe
            0.33, 0.38, 0.42, 0.45,
        )
    }
}
