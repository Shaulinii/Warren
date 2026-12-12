package ro.warren.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

const val PIN_LENGTH = 4

/**
 * Ecran de introducere a unui PIN de [PIN_LENGTH] cifre, cu tastatură proprie.
 * Când s-au introdus toate cifrele, apelează [onComplete] și golește câmpul.
 *
 * @param error mesaj afișat sub puncte (PIN greșit, nu se potrivesc), sau null
 * @param enabled false blochează tastatura (de exemplu după prea multe încercări)
 * @param onCancel dacă nu e null, apare butonul „Înapoi”
 */
@Composable
fun PinPad(
    title: String,
    subtitle: String,
    error: String? = null,
    enabled: Boolean = true,
    onCancel: (() -> Unit)? = null,
    onComplete: (String) -> Unit,
) {
    var digits by remember(title) { mutableStateOf("") }

    fun press(d: Char) {
        if (!enabled || digits.length >= PIN_LENGTH) return
        digits += d
        if (digits.length == PIN_LENGTH) {
            val pin = digits
            digits = ""
            onComplete(pin)
        }
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(PIN_LENGTH) { i ->
                val filled = i < digits.length
                Box(
                    Modifier.size(16.dp).background(
                        if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        CircleShape,
                    ),
                )
            }
        }
        Text(
            error ?: " ",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        val rows = listOf("123", "456", "789")
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { d -> Key(d.toString(), enabled) { press(d) } }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.width(KEY_SIZE.dp))
                Key("0", enabled) { press('0') }
                Key("⌫", enabled && digits.isNotEmpty()) { digits = digits.dropLast(1) }
            }
        }
        if (onCancel != null) {
            TextButton(onClick = onCancel) { Text("Înapoi") }
        }
    }
}

private const val KEY_SIZE = 76

@Composable
private fun Key(label: String, enabled: Boolean, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        modifier = Modifier.size(KEY_SIZE.dp),
    ) {
        Text(label, style = MaterialTheme.typography.titleLarge)
    }
}
