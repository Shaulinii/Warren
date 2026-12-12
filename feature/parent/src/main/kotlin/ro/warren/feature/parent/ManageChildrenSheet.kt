package ro.warren.feature.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.warren.ui.WarrenColors

/**
 * Foaie modală Material 3 pentru administrarea profilurilor copiilor:
 * avatar cu inițială, stare conexiune/alertă, redenumire rapidă și ștergere QR cu confirmare.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ManageChildrenSheet(
    children: List<ChildProfileItem>,
    onAddChild: (() -> Unit)?,
    onRename: ((String, String) -> Unit)?,
    onRemove: ((String) -> Unit)?,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editingId by remember { mutableStateOf<String?>(null) }
    var draftName by remember { mutableStateOf("") }
    var confirmRemoveId by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Profiluri copii", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "${children.size} ${if (children.size == 1) "copil asociat" else "copii asociați"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (onAddChild != null) {
                    FilledTonalButton(onClick = { onDismiss(); onAddChild() }, shape = RoundedCornerShape(50)) {
                        Text("+ Adaugă")
                    }
                }
            }

            if (children.isEmpty()) {
                Text(
                    text = "Nu există niciun copil asociat încă.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            children.forEach { child ->
                ManagedChildCard(
                    child = child,
                    isEditing = editingId == child.pairId,
                    draftName = draftName,
                    isConfirmingRemove = confirmRemoveId == child.pairId,
                    onStartEdit = { confirmRemoveId = null; editingId = child.pairId; draftName = child.name },
                    onDraftChange = { draftName = it },
                    onSaveEdit = { onRename?.invoke(child.pairId, draftName); editingId = null },
                    onCancelEdit = { editingId = null },
                    onStartRemove = { editingId = null; confirmRemoveId = child.pairId },
                    onConfirmRemove = { confirmRemoveId = null; onRemove?.invoke(child.pairId) },
                    onCancelRemove = { confirmRemoveId = null },
                    canRename = onRename != null,
                    canRemove = onRemove != null,
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ManagedChildCard(
    child: ChildProfileItem,
    isEditing: Boolean,
    draftName: String,
    isConfirmingRemove: Boolean,
    onStartEdit: () -> Unit,
    onDraftChange: (String) -> Unit,
    onSaveEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onStartRemove: () -> Unit,
    onConfirmRemove: () -> Unit,
    onCancelRemove: () -> Unit,
    canRename: Boolean,
    canRemove: Boolean,
) {
    val dark = isSystemInDarkTheme()
    val amber = if (dark) WarrenColors.AmberLight else WarrenColors.Amber
    val avatarBg = when {
        child.hasAlert && dark -> WarrenColors.AmberDarkSurface
        child.hasAlert -> WarrenColors.AmberPale
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val avatarText = if (child.hasAlert) amber else MaterialTheme.colorScheme.onSecondaryContainer

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(avatarBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = child.name.trim().firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = avatarText,
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(child.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (child.hasAlert) "● Alertă activă" else "Conectat · QR ${child.pairId.take(6)}…",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (child.hasAlert) amber else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            when {
                isEditing -> {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = onDraftChange,
                        label = { Text("Nume nou") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                        TextButton(onClick = onCancelEdit) { Text("Anulează") }
                        Button(onClick = onSaveEdit, enabled = draftName.isNotBlank(), shape = RoundedCornerShape(12.dp)) {
                            Text("Salvează")
                        }
                    }
                }
                isConfirmingRemove -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Ștergi profilul „${child.name}”? Telefonul copilului nu va mai trimite rapoarte aici.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                            TextButton(onClick = onCancelRemove) {
                                Text("Păstrează", color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                            Button(
                                onClick = onConfirmRemove,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                ),
                            ) {
                                Text("Șterge")
                            }
                        }
                    }
                }
                else -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (canRename) {
                            FilledTonalButton(
                                onClick = onStartEdit,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("✎ Redenumește")
                            }
                        }
                        if (canRemove) {
                            OutlinedButton(
                                onClick = onStartRemove,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            ) {
                                Text("Șterge QR")
                            }
                        }
                    }
                }
            }
        }
    }
}
