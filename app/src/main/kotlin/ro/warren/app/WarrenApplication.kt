package ro.warren.app

import android.app.Application
import ro.warren.collector.CollectorHost
import ro.warren.model.ContentSink
import ro.warren.model.PlatformParser

class WarrenApplication : Application(), CollectorHost {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.startChildReports()
    }

    override val parsers: List<PlatformParser> get() = container.parsers
    override val contentSink: ContentSink get() = container.pipeline
    override val dumpScreens: Boolean get() = BuildConfig.DEBUG
}
