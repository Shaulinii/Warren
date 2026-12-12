package ro.warren.ai

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/** Starea analizei AI, așa cum o vede părintele în setări. */
sealed interface AiState {
    data object Off : AiState
    data object WaitingForWifi : AiState
    data class Downloading(val progress: Float) : AiState
    data object Ready : AiState
    data class Failed(val reason: String) : AiState
}

/**
 * Pornește și oprește analiza AI, după alegerea părintelui.
 *
 * - Pornită: descarcă modelul (doar pe Wi-Fi), apoi [judge] îl folosește.
 * - Oprită: modelul se descarcă din memorie și se șterge de pe telefon (165 MB eliberați).
 *
 * [isEnabled] și [saveEnabled] vin din setările aplicației, ca modulul să nu depindă de stocare.
 */
class AiModelManager(
    context: Context,
    private val scope: CoroutineScope,
    private val isEnabled: () -> Boolean,
    private val saveEnabled: (Boolean) -> Unit,
) {
    private val downloader = ModelDownloader(context.applicationContext)
    private val stateFlow = MutableStateFlow<AiState>(AiState.Off)
    val state: StateFlow<AiState> = stateFlow

    val judge = OnDeviceRiskJudge(
        context,
        isActive = { stateFlow.value == AiState.Ready },
        onLoadFailed = { stateFlow.value = AiState.Failed("modelul nu a putut fi încărcat") },
    )
    private var job: Job? = null

    /** La pornirea aplicației: reia de unde a rămas. */
    fun start() {
        if (isEnabled()) ensureModel()
    }

    fun setEnabled(enabled: Boolean) {
        saveEnabled(enabled)
        if (enabled) ensureModel() else turnOff()
    }

    /** După „Așteaptă Wi-Fi” sau o eroare. */
    fun retry() {
        if (!isEnabled()) return
        judge.unload()
        ensureModel()
    }

    private fun ensureModel() {
        if (job?.isActive == true) return
        if (downloader.isComplete(judge.modelFile)) {
            stateFlow.value = AiState.Ready
            return
        }
        if (!downloader.onUnmeteredNetwork()) {
            stateFlow.value = AiState.WaitingForWifi
            return
        }
        stateFlow.value = AiState.Downloading(0f)
        job = scope.launch(Dispatchers.IO) {
            try {
                judge.modelFile.parentFile?.mkdirs()
                downloader.download(judge.modelFile) { stateFlow.value = AiState.Downloading(it) }
                stateFlow.value = AiState.Ready
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Descărcarea modelului a eșuat", e)
                stateFlow.value = AiState.Failed(e.message ?: "eroare necunoscută")
            }
        }
    }

    private fun turnOff() {
        job?.cancel()
        job = null
        stateFlow.value = AiState.Off
        judge.unload()
        judge.modelFile.delete()
    }

    private companion object {
        const val TAG = "WarrenAI"
    }
}
