package ro.warren.app

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers
import ro.warren.analysis.ContentPipeline
import ro.warren.analysis.SustainedDriftDetector
import ro.warren.classifier.KeywordClassifier
import ro.warren.collector.instagram.InstagramReelsParser
import ro.warren.collector.tiktok.TikTokParser
import ro.warren.collector.youtube.YouTubeShortsParser
import ro.warren.crypto.DevOnlyPlaintextCipher
import ro.warren.data.RoomContentRepository
import ro.warren.data.SettingsStore
import ro.warren.demo.DemoHistoryGenerator
import ro.warren.model.AlertTransport
import ro.warren.model.Classifier
import ro.warren.model.ContentRepository
import ro.warren.model.DriftDetector
import ro.warren.model.E2eCipher
import ro.warren.model.PlatformParser
import ro.warren.transport.InMemoryTransport

/**
 * Singurul loc unde se aleg implementările. Ca să înlocuiești o piesă
 * (alt clasificator, transportul prin releu, un parser nou), schimbi o linie aici.
 */
class AppContainer(context: Context) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settings = SettingsStore(context)
    val repository: ContentRepository = RoomContentRepository.create(context)

    val parsers: List<PlatformParser> = listOf(
        TikTokParser(),
        YouTubeShortsParser(),
        InstagramReelsParser(),
    )

    val classifier: Classifier = KeywordClassifier()
    val driftDetector: DriftDetector = SustainedDriftDetector()
    val cipher: E2eCipher = DevOnlyPlaintextCipher()
    val transport: AlertTransport = InMemoryTransport()
    val demo = DemoHistoryGenerator()

    val pipeline = ContentPipeline(classifier, repository, appScope) { alert ->
        // TODO: deschide CrisisScreen pe telefonul copilului și trimite alerta criptată părintelui.
        Log.w("Warren", "Semnal grav: $alert")
    }
}
