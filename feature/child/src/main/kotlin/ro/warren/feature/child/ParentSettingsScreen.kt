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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.warren.model.ChildVisibility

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
            ChildVisibility.entries.forEach { option ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = option == visibility, onClick = { onVisibilityChange(option) })
                    Text(option.description, style = MaterialTheme.typography.bodyMedium)
                }
            }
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

private val ChildVisibility.description: String
    get() = when (this) {
        ChildVisibility.MINIMAL -> "Nimic, doar ecranul de criză"
        ChildVisibility.PARTIAL -> "Sugestii, fără cifre"
        ChildVisibility.FULL -> "Tot: categorii, procente și sugestii"
    }
