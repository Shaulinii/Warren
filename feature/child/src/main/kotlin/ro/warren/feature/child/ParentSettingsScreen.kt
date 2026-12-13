package ro.warren.feature.child

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.warren.model.ChildVisibility
import kotlin.math.roundToInt

/**
 * Setările de pe telefonul copilului, deschise doar după PIN-ul părintelui.
 * Aici părintele alege cât vede copilul din propriul feed ([ChildVisibility])
 * și dacă pornește analiza AI ([AiSettingCard]).
 *
 * TODO: alegerea vârstei.
 */
@Composable
fun ParentSettingsScreen(
    onReset: () -> Unit,
    onBack: () -> Unit,
    visibility: ChildVisibility = ChildVisibility.MINIMAL,
    onVisibilityChange: ((ChildVisibility) -> Unit)? = null,
    collectorEnabled: Boolean = true,
    onEnableCollector: () -> Unit = {},
    /** Cardul pentru analiza AI. `null` îl ascunde. */
    aiSetting: (@Composable () -> Unit)? = null,
) {
    var confirming by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (!collectorEnabled) CollectorOffCard(onEnableCollector)
        Text("Setări pentru părinte", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Ai deschis setările cu PIN-ul tău. Copilul nu poate opri sau reseta Warren fără el.",
            style = MaterialTheme.typography.bodyLarge,
        )
        if (onVisibilityChange != null) {
            Text("Ce vede copilul din propriul feed", style = MaterialTheme.typography.titleMedium)
            VisibilitySlider(visibility, onVisibilityChange)
        }
        aiSetting?.invoke()
        if (!confirming) {
            Button(onClick = { confirming = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Resetează Warren pe acest telefon")
            }
        } else {
            Text(
                "Se șterg rolul, PIN-ul și asocierea. Va trebui să configurezi telefonul din nou.",
                color = MaterialTheme.colorScheme.error,
            )
            Button(
                onClick = onReset,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Da, resetează") }
            TextButton(onClick = { confirming = false }) { Text("Anulează") }
        }
        TextButton(onClick = onBack) { Text("Înapoi") }
    }
}

/** Trei trepte, de la „nimic” la „tot”. Sub slider apare ce înseamnă treapta aleasă. */
@Composable
private fun VisibilitySlider(visibility: ChildVisibility, onChange: (ChildVisibility) -> Unit) {
    val options = ChildVisibility.entries
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Slider(
            value = visibility.ordinal.toFloat(),
            onValueChange = { onChange(options[it.roundToInt().coerceIn(0, options.lastIndex)]) },
            valueRange = 0f..options.lastIndex.toFloat(),
            steps = options.size - 2,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            options.forEach { option ->
                Text(
                    option.shortName,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (option == visibility) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(visibility.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
    }
}

private val ChildVisibility.shortName: String
    get() = when (this) {
        ChildVisibility.MINIMAL -> "Nimic"
        ChildVisibility.PARTIAL -> "Sugestii"
        ChildVisibility.FULL -> "Tot"
    }

private val ChildVisibility.description: String
    get() = when (this) {
        ChildVisibility.MINIMAL -> "Nimic, doar ecranul de criză"
        ChildVisibility.PARTIAL -> "Sugestii, fără cifre"
        ChildVisibility.FULL -> "Tot: categorii, procente și sugestii"
    }
