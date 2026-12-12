package ro.warren.app

import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ro.warren.analysis.SustainedDriftDetector
import ro.warren.crypto.EciesCipher
import ro.warren.crypto.WarrenKeys
import ro.warren.demo.DemoHistoryGenerator
import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.model.ClassifiedItem
import ro.warren.model.EncryptedEnvelope
import ro.warren.model.ParentMessage
import ro.warren.model.RiskCategory
import ro.warren.model.Role
import ro.warren.model.WarrenAlert
import ro.warren.transport.ParentMessageCodec
import java.time.LocalDate

/**
 * Pe telefonul copilului: ce pleacă spre părinte, prin releu.
 *
 * Doar `ParentMessage` (categorii și cifre), criptat cu cheia publică a părintelui primită prin QR.
 * Postările rămân în baza de date locală.
 */
internal suspend fun AppContainer.sendToParent(message: ParentMessage): Boolean {
    val pairId = settings.pairId ?: return false
    val parentKey = settings.peerPublicKey?.let(WarrenKeys::decodePublic) ?: return false
    val cipher = EciesCipher(parentKey, pairId = pairId)
    relay.send(EncryptedEnvelope(pairId, cipher.encrypt(ParentMessageCodec.encode(message))))
    settings.lastSentAtMillis = System.currentTimeMillis()
    return true
}

/**
 * Copilul a apăsat „Am nevoie de ajutor”, „Vreau să vorbim” sau și-a trimis starea.
 * Încearcă de câteva ori; întoarce true dacă mesajul a ajuns la releu.
 */
internal suspend fun AppContainer.sendChildRequest(kind: ChildRequestKind, mood: ChildMood? = null): Boolean {
    val request = ParentMessage.ChildRequest(kind, System.currentTimeMillis(), mood)
    repeat(3) { attempt ->
        if (runCatching { sendToParent(request) }.getOrDefault(false)) return true
        delay(1_500L * (attempt + 1))
    }
    return false
}

/** Rezultatul unei trimiteri: câte zile și câte postări au intrat în raport. */
internal data class SentReport(val days: Int, val items: Int)

/**
 * Rezumatele reale din ultimele [days] zile → detectarea derivei → raportul zilnic și alertele, criptate.
 * Întoarce null dacă nu avem încă nimic de trimis sau telefonul nu e asociat.
 */
internal suspend fun AppContainer.sendReportToParent(days: Long = 14, today: LocalDate = LocalDate.now()): SentReport? {
    val summaries = repository.dailySummaries(today.minusDays(days - 1), today).filter { it.totalItems > 0 }
    if (summaries.isEmpty()) return null
    val detector = driftDetector as? SustainedDriftDetector ?: SustainedDriftDetector()
    val (_, alerts) = detector.analyze(summaries, System.currentTimeMillis())
    val sent = sendToParent(ParentMessage.DailyReport(summaries))
    if (!sent) return null
    alerts.forEach { sendToParent(ParentMessage.Alert(it)) }
    return SentReport(days = summaries.size, items = summaries.sumOf { it.totalItems })
}

/**
 * Cât timp procesul trăiește (serviciul de accesibilitate îl ține pornit), telefonul copilului
 * verifică la fiecare [checkMillis] câte postări are și trimite raportul de îndată ce s-au strâns
 * [batchSize] postări noi. Restul, sub [batchSize], pleacă oricum după cel mult [maxWaitMillis].
 */
internal fun AppContainer.startChildReports(
    batchSize: Int = 5,
    checkMillis: Long = 3_000,
    maxWaitMillis: Long = 60_000,
) = appScope.launch {
    var lastItems = -1
    var lastSentAt = 0L
    while (true) {
        if (settings.role == Role.CHILD && settings.isPaired) {
            runCatching {
                val today = LocalDate.now()
                val items = repository.dailySummaries(today.minusDays(13), today).sumOf { it.totalItems }
                val now = System.currentTimeMillis()
                val due = lastItems < 0 || kotlin.math.abs(items - lastItems) >= batchSize ||
                    (items != lastItems && now - lastSentAt >= maxWaitMillis)
                if (due) {
                    sendReportToParent()?.let {
                        lastItems = it.items
                        lastSentAt = now
                        Log.i("Warren", "Raport trimis: ${it.items} postări, ${it.days} zile")
                    }
                }
            }.onFailure { Log.w("Warren", "Releul nu răspunde: ${it.message}") }
        }
        delay(checkMillis)
    }
}

/** Un semnal grav pleacă imediat spre părinte. Dacă releul nu răspunde, mai încercăm de câteva ori. */
internal fun AppContainer.sendSevereSignal(alert: WarrenAlert.SevereSignal) = appScope.launch {
    repeat(5) { attempt ->
        val ok = runCatching { sendToParent(ParentMessage.Alert(alert)) }.getOrDefault(false)
        if (ok) return@launch
        delay(2_000L * (attempt + 1))
    }
}

/**
 * Doar pentru prezentare: pune în baza locală a copilului 14 zile de istoric simulat (cu derivă),
 * lângă postările reale, apoi trimite raportul pe drumul real, prin releu.
 */
internal suspend fun AppContainer.removeDemoHistoryAndSend(today: LocalDate = LocalDate.now()): Pair<Int, SentReport?> {
    val removed = removeDemoHistory()
    return removed to sendReportToParent(today = today)
}

/**
 * Doar pentru prezentare, peste datele reale (nu șterge nimic):
 * 1. 13 zile de istoric simulat până ieri: 5 zile normale (tiparul), apoi alunecare spre extremism;
 * 2. azi, peste postările reale, atâtea postări extremiste cât ziua să ajungă la [todayShare].
 * Totul intră câte [perSecond] pe secundă. Rapoartele pleacă singure din [startChildReports], deci
 * părintele vede graficul crescând, iar alerta apare când și ziua de azi trece de prag.
 */
internal suspend fun AppContainer.streamExtremismDemo(
    today: LocalDate = LocalDate.now(),
    pastItemsPerDay: IntRange = 52..58,
    todayShare: Double = 0.2,
    perSecond: Int = 10,
    onProgress: (added: Int, total: Int) -> Unit = { _, _ -> },
): SentReport? {
    val past = demo.generate(
        endDate = today.minusDays(1),
        riskSharePerDay = DemoHistoryGenerator.DEFAULT_DRIFT_CURVE.take(13),
        driftTowards = RiskCategory.EXTREMISM,
        itemsPerDay = pastItemsPerDay,
    )
    val realToday = repository.dailySummaries(today, today).sumOf { it.totalItems }
    // x / (real + x) = share  →  x = share * real / (1 - share)
    val todayCount = maxOf(60, Math.ceil(todayShare * realToday / (1 - todayShare)).toInt())
    val now = System.currentTimeMillis()
    val live = demo.riskBurst(today, RiskCategory.EXTREMISM, todayCount, exclude = past)
        .mapIndexed { i, item -> item.copy(seenAtMillis = now + i * (1000L / perSecond)) }

    val all = past + live
    all.forEachIndexed { index, item ->
        repository.saveIfNew(ClassifiedItem(item, keywordClassifier.classify(item)))
        onProgress(index + 1, all.size)
        delay(1000L / perSecond)
    }
    return sendReportToParent(today = today)
}

internal suspend fun AppContainer.loadDemoHistoryAndSend(today: LocalDate = LocalDate.now()): SentReport? {
    demo.generate(endDate = today).forEach { repository.saveIfNew(ClassifiedItem(it, keywordClassifier.classify(it))) }
    return sendReportToParent(today = today)
}
