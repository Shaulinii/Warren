package ro.warren.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import ro.warren.ai.AiState
import ro.warren.feature.child.AiSettingCard
import ro.warren.feature.child.AiSettingStatus
import kotlin.math.roundToInt

/** Leagă comutatorul din setările părintelui de [ro.warren.ai.AiModelManager]. */
@Composable
internal fun AiSetting(container: AppContainer) {
    val state by container.ai.state.collectAsState()
    AiSettingCard(
        enabled = state != AiState.Off,
        status = state.toStatus(),
        onToggle = container.ai::setEnabled,
        onRetry = container.ai::retry,
    )
}

private fun AiState.toStatus(): AiSettingStatus = when (this) {
    AiState.Off -> AiSettingStatus("Oprită. Warren folosește doar lista de cuvinte.")
    AiState.WaitingForWifi -> AiSettingStatus(
        "Conectează telefonul la Wi-Fi ca să descarce modelul.",
        isError = true,
        canRetry = true,
    )
    is AiState.Downloading -> AiSettingStatus(
        "Se descarcă modelul: ${(progress * 100).roundToInt()}%",
        progress = progress,
    )
    AiState.Ready -> AiSettingStatus("Pornită. Modelul rulează pe acest telefon, fără internet.")
    is AiState.Failed -> AiSettingStatus("Nu a mers: $reason.", isError = true, canRetry = true)
}
