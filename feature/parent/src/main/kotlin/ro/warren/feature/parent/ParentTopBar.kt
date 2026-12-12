package ro.warren.feature.parent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Bara de sus a părintelui: copilul curent (apeși și alegi alt copil sau adaugi unul),
 * clopoțelul cu notificările necitite și profilul părintelui.
 */
@Composable
internal fun ParentTopBar(
    children: List<ParentChildProfile>,
    selectedChild: ParentChildProfile?,
    parentName: String,
    unread: Int,
    onSelectChild: (String?) -> Unit,
    onAddChild: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f)) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.clickable { menuOpen = true },
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    InitialAvatar(selectedChild?.name ?: "★", size = 36.dp, alert = selectedChild?.hasAlert == true)
                    Column {
                        Text(
                            selectedChild?.name ?: "Toți copiii",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            selectedChild?.statusLabel ?: "${children.size} profiluri",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text("▾", style = MaterialTheme.typography.titleMedium)
                }
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Toți copiii") },
                    leadingIcon = { InitialAvatar("★", size = 28.dp) },
                    onClick = { menuOpen = false; onSelectChild(null) },
                )
                children.forEach { child ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(child.name, fontWeight = if (child.id == selectedChild?.id) FontWeight.Bold else null)
                                Text(child.statusLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        },
                        leadingIcon = { InitialAvatar(child.name, size = 28.dp, alert = child.hasAlert) },
                        onClick = { menuOpen = false; onSelectChild(child.id) },
                    )
                }
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("Adaugă un copil", color = MaterialTheme.colorScheme.primary) },
                    leadingIcon = { Text("＋", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium) },
                    onClick = { menuOpen = false; onAddChild() },
                )
            }
        }
        IconButton(onClick = onOpenNotifications, modifier = Modifier.semantics { contentDescription = "Notificări" }) {
            BellIcon(unread)
        }
        IconButton(onClick = onOpenProfile, modifier = Modifier.semantics { contentDescription = "Profilul meu" }) {
            InitialAvatar(parentName.ifBlank { "P" }, size = 32.dp, color = MaterialTheme.colorScheme.primaryContainer)
        }
    }
}

/** Starea scurtă a copilului, aceeași ca pe cardul din lista copiilor. */
internal val ParentChildProfile.statusLabel: String
    get() = when {
        report?.severeSignals?.isNotEmpty() == true -> "Semnal grav"
        report?.driftAlert != null -> "Derivă detectată"
        report != null && report.summaries.isNotEmpty() -> if (isDemo) "Ca de obicei · demo" else "Ca de obicei"
        else -> "Aștept date"
    }

internal val ParentChildProfile.hasAlert: Boolean
    get() = report?.severeSignals?.isNotEmpty() == true || report?.driftAlert != null

@Composable
internal fun InitialAvatar(
    name: String,
    size: Dp,
    alert: Boolean = false,
    color: Color = MaterialTheme.colorScheme.secondaryContainer,
) {
    val alertColor = MaterialTheme.colorScheme.error
    Box(Modifier.size(size)) {
        Box(
            modifier = Modifier.size(size).background(color, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                style = if (size > 32.dp) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        if (alert) {
            Canvas(Modifier.size(size)) {
                drawCircle(alertColor, radius = this.size.minDimension * 0.14f, center = this.center.copy(x = this.size.width * 0.86f, y = this.size.height * 0.14f))
            }
        }
    }
}

@Composable
private fun BellIcon(unread: Int) {
    val tint = MaterialTheme.colorScheme.onSurface
    Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(24.dp)) {
            val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            val w = size.width
            val h = size.height
            val bell = Path().apply {
                moveTo(w * 0.18f, h * 0.74f)
                lineTo(w * 0.82f, h * 0.74f)
                quadraticTo(w * 0.72f, h * 0.62f, w * 0.72f, h * 0.44f)
                quadraticTo(w * 0.70f, h * 0.16f, w * 0.50f, h * 0.15f)
                quadraticTo(w * 0.30f, h * 0.16f, w * 0.28f, h * 0.44f)
                quadraticTo(w * 0.28f, h * 0.62f, w * 0.18f, h * 0.74f)
                close()
            }
            drawPath(bell, tint, style = stroke)
            drawLine(tint, start = center.copy(x = w * 0.42f, y = h * 0.86f), end = center.copy(x = w * 0.58f, y = h * 0.86f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
        if (unread > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(16.dp)
                    .background(MaterialTheme.colorScheme.error, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (unread > 9) "9+" else unread.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onError,
                )
            }
        }
    }
}
