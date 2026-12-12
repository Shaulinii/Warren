package ro.warren.feature.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.warren.ui.WarrenColors

data class ChildProfileItem(
    val pairId: String,
    val name: String,
    val hasAlert: Boolean = false,
)

/** Bară stilizată de comutare rapidă între profilurile copiilor + acțiuni rapide de adăugare și gestionare. */
@Composable
internal fun ChildSwitcherBar(
    children: List<ChildProfileItem>,
    selectedPairId: String?,
    onSelect: (String) -> Unit,
    onAddChild: (() -> Unit)?,
    onManageChildren: (() -> Unit)?,
) {
    val dark = isSystemInDarkTheme()
    val dotColor = if (dark) WarrenColors.AmberLight else WarrenColors.Amber
    val pillShape = RoundedCornerShape(50)

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(children, key = { it.pairId }) { child ->
            val selected = child.pairId == selectedPairId
            val initial = child.name.trim().firstOrNull()?.uppercase() ?: "?"
            FilterChip(
                selected = selected,
                onClick = { onSelect(child.pairId) },
                shape = pillShape,
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerHighest,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(child.name, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                        if (child.hasAlert) {
                            Text("●", color = dotColor, fontWeight = FontWeight.Bold)
                        }
                    }
                },
            )
        }
        if (onAddChild != null) {
            item(key = "add_child") {
                AssistChip(
                    onClick = onAddChild,
                    shape = pillShape,
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    label = { Text("+ Copil", fontWeight = FontWeight.Medium) },
                )
            }
        }
        if (children.isNotEmpty() && onManageChildren != null) {
            item(key = "manage_children") {
                AssistChip(
                    onClick = onManageChildren,
                    shape = pillShape,
                    label = { Text("⚙ Gestionează") },
                )
            }
        }
    }
}
