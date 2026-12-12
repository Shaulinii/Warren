package ro.warren.app

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ro.warren.analysis.ContentPipeline
import ro.warren.ai.AiSelfCheck
import ro.warren.ai.AiModelManager
import ro.warren.ai.AiState
import ro.warren.analysis.SustainedDriftDetector
import ro.warren.classifier.AiAssistedClassifier
import ro.warren.classifier.AiVerdict
import ro.warren.classifier.KeywordClassifier
import ro.warren.collector.instagram.InstagramReelsParser
import ro.warren.collector.tiktok.TikTokParser
import ro.warren.collector.youtube.YouTubeShortsParser
import ro.warren.data.RoomContentRepository
import ro.warren.data.ParentProfileStore
import ro.warren.model.Role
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
    val appContext: Context = context.applicationContext
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settings = SettingsStore(context)
    /** Pe telefonul părintelui: numele lui, copiii asociați și notificările. */
    val parentProfile = ParentProfileStore(context, settings)
    private val roomRepository = RoomContentRepository.create(context)
    val repository: ContentRepository = roomRepository

    /** Scoate din baza locală postările generate de demo. Cele reale rămân. */
    suspend fun removeDemoHistory(): Int = roomRepository.deleteByCreators(demo.creators)

    val parsers: List<PlatformParser> = listOf(
        TikTokParser(),
        YouTubeShortsParser(),
        InstagramReelsParser(),
    )

    /** Doar cuvinte cheie: rapid și previzibil. Îl folosește istoricul demo, ca alerta să apară mereu în ziua 10. */
    val keywordClassifier: Classifier = KeywordClassifier()

    /** Analiza AI de pe telefon, pornită de părinte din setări. Oprită, Warren merge doar cu cuvinte cheie. */
    val ai = AiModelManager(context, appScope, isEnabled = { settings.aiEnabled }, saveEnabled = { settings.aiEnabled = it })

    /** Postările citite live: cuvinte cheie, apoi AI-ul pentru ce n-au prins cuvintele. */
    val classifier: Classifier = AiAssistedClassifier(
        keywords = keywordClassifier,
        judge = { text -> ai.judge.judge(text)?.let { (category, p) -> AiVerdict(category, p) } },
    )
    val driftDetector: DriftDetector = SustainedDriftDetector()
    // Criptarea (EciesCipher) se creează per pereche, din cheile schimbate prin QR. Vezi SecureChannel.
    // Demo-ul de 14 zile rulează ambele capete pe același telefon, în memorie.
    val transport: AlertTransport = InMemoryTransport()
    // Datele reale merg de la copil la părinte prin serverul-releu (server/relay). Vezi ParentLink și ParentInbox.
    val relay = RelayTransport(BuildConfig.RELAY_URL)
    val demo = DemoHistoryGenerator()

    /** Încercările de PIN, ținute la nivel de aplicație ca blocarea să nu dispară la rotirea ecranului. */
    val pinAttempts = PinAttempts()

    val severeSignals = SevereSignalHandler(context.applicationContext, onAlert = { sendSevereSignal(it) })

    /** Rapoartele și notificările tuturor copiilor, pe telefonul părintelui. */
    val parentHub by lazy { ParentHub(this, parentProfile, ParentNotifier(appContext)) }

    val pipeline = ContentPipeline(classifier, repository, appScope, severeSignals::handle)

    init {
        ai.start()
        // Pe telefonul părintelui, alertele vin și cât timp aplicația e blocată cu PIN.
        if (settings.role == Role.PARENT) parentHub.sync()
        // Postările salvate primesc temele din lista de cuvinte actuală (de ex. după ce am adăugat teme noi).
        appScope.launch {
            val changed = roomRepository.retagTopics { keywordClassifier.classify(it).topics }
            if (changed > 0) Log.i("Warren", "Teme recalculate pentru $changed postări")
        }
        // Când modelul e gata, îl încărcăm din timp, ca prima postare să nu aștepte.
        // În debug rulăm și postările de test (adb logcat -s WarrenAI).
        appScope.launch {
            ai.state.first { it == AiState.Ready }
            if (BuildConfig.DEBUG) AiSelfCheck.run(ai.judge) else ai.judge.judge("pregătire")
        }
    }
}
