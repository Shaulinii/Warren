package ro.warren.transport

import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.model.DailySummary
import ro.warren.model.ParentMessage
import ro.warren.model.Platform
import ro.warren.model.RiskCategory
import ro.warren.model.Topic
import ro.warren.model.WarrenAlert
import java.time.LocalDate

/**
 * Transformă un [ParentMessage] în octeți (și înapoi), înainte de criptare.
 *
 * Format text, pe linii, ca să poată fi citit ușor la depanare. Ajunge oricum criptat la server.
 * Prima linie e versiunea formatului:
 * ```
 * WARREN1
 * DRIFT <categorie> <referință> <acum> <zile> <creat la>
 * SEVERE <categorie> <creat la>
 * REQUEST <HELP|TALK|MOOD> <creat la> [stare, doar la MOOD]
 * DAY <dată> <total> <CATEGORIE=n,...|-> <TEMĂ=n,...|-> <PLATFORMĂ=n,...|-> <noaptea> <diversitate|-> <n0,...,n23|->
 * ```
 * Ultimele patru câmpuri din `DAY` au apărut mai târziu; mesajele fără ele se citesc în continuare.
 * Ultimul e numărătoarea pe ore (0–23), din care părintele își alege ora târzie ([ro.warren.model.LateNight]).
 * `decode` întoarce null pentru orice mesaj greșit, nu aruncă excepții.
 */
object ParentMessageCodec {
    private const val HEADER = "WARREN1"

    fun encode(message: ParentMessage): ByteArray {
        val lines = mutableListOf(HEADER)
        when (message) {
            is ParentMessage.Alert -> lines += when (val a = message.alert) {
                is WarrenAlert.Drift ->
                    "DRIFT ${a.category} ${a.baselineShare} ${a.currentShare} ${a.sustainedDays} ${a.createdAtMillis}"
                is WarrenAlert.SevereSignal -> "SEVERE ${a.category} ${a.createdAtMillis}"
            }
            is ParentMessage.DailyReport -> message.summaries.forEach { day ->
                lines += "DAY ${day.date} ${day.totalItems} ${counts(day.riskCounts)} ${counts(day.topicCounts)} " +
                    "${counts(day.platformCounts)} ${day.lateNightItems} ${day.diversity ?: "-"} " +
                    day.hourCounts.joinToString(",").ifEmpty { "-" }
            }
            is ParentMessage.ChildRequest ->
                lines += "REQUEST ${message.kind} ${message.createdAtMillis}" + (message.mood?.let { " $it" } ?: "")
        }
        return lines.joinToString("\n").toByteArray(Charsets.UTF_8)
    }

    fun decode(bytes: ByteArray): ParentMessage? = runCatching {
        val lines = bytes.toString(Charsets.UTF_8).lines()
        require(lines.first() == HEADER)
        val body = lines.drop(1).filter { it.isNotBlank() }.map { it.split(' ') }
        when (body.firstOrNull()?.first()) {
            "DRIFT" -> body.single().let { f ->
                require(f.size == 6)
                ParentMessage.Alert(
                    WarrenAlert.Drift(RiskCategory.valueOf(f[1]), f[2].toDouble(), f[3].toDouble(), f[4].toInt(), f[5].toLong()),
                )
            }
            "SEVERE" -> body.single().let { f ->
                require(f.size == 3)
                ParentMessage.Alert(WarrenAlert.SevereSignal(RiskCategory.valueOf(f[1]), f[2].toLong()))
            }
            "REQUEST" -> body.single().let { f ->
                val kind = ChildRequestKind.valueOf(f[1])
                require(f.size == if (kind == ChildRequestKind.MOOD) 4 else 3)
                ParentMessage.ChildRequest(kind, f[2].toLong(), f.getOrNull(3)?.let(ChildMood::valueOf))
            }
            "DAY", null -> ParentMessage.DailyReport(
                body.map { f ->
                    // 5 câmpuri: rapoartele de la început; 8: cu platforme și ore târzii; 9: și numărătoarea pe ore.
                    require((f.size == 5 || f.size == 8 || f.size == 9) && f[0] == "DAY")
                    val extended = f.size >= 8
                    DailySummary(
                        date = LocalDate.parse(f[1]),
                        totalItems = f[2].toInt(),
                        riskCounts = parse(f[3], RiskCategory::valueOf),
                        topicCounts = parse(f[4], Topic::valueOf),
                        platformCounts = if (extended) parse(f[5], Platform::valueOf) else emptyMap(),
                        lateNightItems = if (extended) f[6].toInt() else 0,
                        diversity = if (extended && f[7] != "-") f[7].toDouble() else null,
                        hourCounts = f.getOrNull(8)?.takeIf { it != "-" }?.split(',')?.map(String::toInt)
                            ?.also { require(it.size == DailySummary.HOURS) }.orEmpty(),
                    )
                },
            )
            else -> error("Tip necunoscut")
        }
    }.getOrNull()

    private fun counts(map: Map<out Enum<*>, Int>): String =
        map.entries.filter { it.value > 0 }.joinToString(",") { "${it.key.name}=${it.value}" }.ifEmpty { "-" }

    private fun <E> parse(text: String, valueOf: (String) -> E): Map<E, Int> =
        if (text == "-") emptyMap()
        else text.split(',').associate { pair ->
            val (key, value) = pair.split('=').also { require(it.size == 2) }
            valueOf(key) to value.toInt()
        }
}
