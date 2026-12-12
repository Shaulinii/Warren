package ro.warren.app

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers
import ro.warren.analysis.ContentPipeline
import ro.warren.analysis.SustainedDriftDetector
import ro.warren.classifier.KeywordClassifier
import ro.warren.collector.instagram.InstagramReelsParser
import ro.warren.collector.tiktok.TikTokParser
import ro.warren.collector.youtube.YouTubeShortsParser
import ro.warren.data.RoomContentRepository
import ro.warren.data.SettingsStore
import ro.warren.demo.DemoHistoryGenerator
import ro.warren.model.AlertTransport
import ro.warren.model.Classifier
import ro.warren.model.ContentRepository
import ro.warren.model.DriftDetector
import ro.warren.model.PlatformParser
import ro.warren.transport.InMemoryTransport
import ro.warren.transport.RelayTransport

/**
 * Singurul loc unde se aleg implementările. Ca să înlocuiești o piesă
 * (alt clasificator, transportul prin releu, un parser nou), schimbi o linie aici.
 */
class AppContainer(context: Context) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settings = SettingsStore(context)
    private val roomRepository = RoomContentRepository.create(context)
    val repository: ContentRepository = roomRepository

    /** Scoate din baza locală postările generate de demo. Cele reale rămân. */
    suspend fun removeDemoHistory(): Int = roomRepository.deleteByCreators(demo.creators)

    val parsers: List<PlatformParser> = listOf(
        TikTokParser(),
        YouTubeShortsParser(),
        InstagramReelsParser(),
    )

    val classifier: Classifier = KeywordClassifier()
    val driftDetector: DriftDetector = SustainedDriftDetector()
    // Criptarea (EciesCipher) se creează per pereche, din cheile schimbate prin QR. Vezi SecureChannel.
    // Demo-ul de 14 zile rulează ambele capete pe același telefon, în memorie.
    val transport: AlertTransport = InMemoryTransport()
    // Datele reale merg de la copil la părinte prin serverul-releu (server/relay). Vezi ParentLink și ParentInbox.
    val relay = RelayTransport(BuildConfig.RELAY_URL)
    val demo = DemoHistoryGenerator()

    /** Încercările de PIN, ținute la nivel de aplicație ca blocarea să nu dispară la rotirea ecranului. */
    val pinAttempts = PinAttempts()

    val parentNotifier = ParentNotifier(
        context = context.applicationContext,
        policy = NotificationPolicy(
            history = object : NotificationHistory {
                override fun lastNotifiedAt(key: String) = settings.lastNotifiedAt(key)
                override fun lastNotifiedShare(key: String) = settings.lastNotifiedShare(key)
                override fun recordNotified(key: String, atMillis: Long, share: Double?) =
                    settings.recordNotified(key, atMillis, share)
            },
        ),
    )

    val severeSignals = SevereSignalHandler(context.applicationContext, onAlert = { sendSevereSignal(it) })

    val pipeline = ContentPipeline(classifier, repository, appScope, severeSignals::handle)
}
