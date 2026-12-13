package ro.warren.feature.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/** Lista notificărilor primite, cea mai nouă prima. Apeși una și ajungi la raportul copilului. */
@Composable
internal fun ParentNotificationsScreen(
    notifications: List<ParentNotification>,
    onBack: () -> Unit,
    onOpen: (ParentNotification) -> Unit,
    now: Long = System.currentTimeMillis(),
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Înapoi") }
            Text("Notificări", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        }
        if (notifications.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Kit(mood = KitMood.Sleepy, size = 120.dp)
                Text(
                    "Nicio notificare încă. Te anunțăm când feed-ul unui copil se schimbă susținut sau apare un semnal grav.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return
        }
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(notifications, key = { it.id }) { NotificationCard(it, now, onClick = { onOpen(it) }) }
        }
    }
}

@Composable
private fun NotificationCard(notification: ParentNotification, now: Long, onClick: () -> Unit) {
    val colors = when {
        // Ce a rezolvat părintele rămâne în istoric, dar liniștit, fără culoare.
        notification.resolved -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        notification.severe -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        notification.unread -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        else -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    }
    Card(onClick = onClick, colors = colors, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InitialAvatar(notification.childName, size = 40.dp, alert = notification.unread && !notification.resolved, color = MaterialTheme.colorScheme.surface)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        notification.childName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        listOfNotNull(if (notification.resolved) "Rezolvat" else null, ago(notification.atMillis, now)).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (notification.resolved) FontWeight.SemiBold else null,
                        color = if (notification.resolved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    notification.title + if (notification.count > 1) " · de ${notification.count} ori" else "",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (notification.unread && !notification.resolved) FontWeight.Bold else FontWeight.Medium,
                )
                Text(notification.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private val ParentNotification.title: String
    get() = request?.parentTitle(childName)
        ?: if (severe) "Semnal grav: ${category?.label}" else "Feed-ul alunecă spre ${category?.label}"

private val ParentNotification.body: String
    get() = request?.parentBody() ?: if (severe) {
        "Pe telefon s-a deschis ecranul de sprijin. Vorbește cu copilul cât mai curând."
    } else {
        "Acum ${percent(share)} din feed, câteva zile la rând. Vezi graficul și ghidul de conversație."
    }

private fun ago(atMillis: Long, now: Long): String {
    val minutes = ChronoUnit.MINUTES.between(Instant.ofEpochMilli(atMillis), Instant.ofEpochMilli(now)).coerceAtLeast(0)
    return when {
        minutes < 1 -> "acum"
        minutes < 60 -> "acum $minutes min"
        minutes < 24 * 60 -> "acum ${minutes / 60} h"
        else -> DateTimeFormatter.ofPattern("d MMM").withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(atMillis))
    }
}
