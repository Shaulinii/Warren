package ro.warren.feature.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Arată ce a văzut serverul în drum: octeți criptați, nimic despre copil. */
@Composable
internal fun ServerViewCard(view: ServerView) {
    SectionCard("Ce a văzut serverul") {
        Text(
            "Raportul a venit criptat de pe telefonul copilului. Serverul a primit doar asta:",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            view.sampleHex.chunked(2).joinToString(" "),
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 6,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                .padding(12.dp),
        )
        Text(
            "${view.messages} mesaje · ${view.bytes} octeți · pereche ${view.pairId.take(13)}…\n" +
                "Cheia care le deschide există doar pe telefonul tău.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
