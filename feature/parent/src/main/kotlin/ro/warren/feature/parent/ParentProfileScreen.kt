package ro.warren.feature.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import ro.warren.ui.kit.Kit
import ro.warren.ui.kit.KitMood

/** Profilul părintelui: numele, copiii (adaugi, redenumești, scoți), notificările, PIN-ul, resetarea. */
@Composable
internal fun ParentProfileScreen(
    account: ParentAccount,
    children: List<ParentChildProfile>,
    actions: ParentAccountActions,
    onOpenNotifications: () -> Unit,
    onBack: () -> Unit,
) {
    var renaming by rememberSaveable { mutableStateOf<String?>(null) }
    var removing by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmReset by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Înapoi") }
            Text("Profilul meu", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        }

        ProfileSection("Tu") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Kit(mood = KitMood.Happy, size = 64.dp)
                Text(
                    if (account.name.isBlank()) "Bun venit! Cum să-ți spunem?" else "Bună, ${account.name}!",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            NameField(account.name, label = "Numele tău", onSave = actions.onRename)
        }

        ProfileSection("Copiii") {
            children.forEach { child ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InitialAvatar(child.name, size = 40.dp, alert = child.hasAlert)
                    Column(Modifier.weight(1f)) {
                        Text(child.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (child.isDemo) "Profil exemplu · demo" else child.statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!child.isDemo) {
                        TextButton(onClick = { renaming = child.id }) { Text("Editează") }
                    }
                }
            }
            Button(onClick = actions.onAddChild, modifier = Modifier.fillMaxWidth()) { Text("＋ Adaugă un copil (cod QR)") }
        }

        ProfileSection("Notificări") {
            SettingSwitch(
                title = "Derivă în feed",
                subtitle = "Când feed-ul unui copil alunecă spre o temă riscantă, câteva zile la rând.",
                checked = account.notifyDrift,
                onChange = actions.onNotifyDriftChange,
            )
            SettingSwitch(
                title = "Semnale grave",
                subtitle = "Vin mereu. Nu se pot opri, pentru că pot însemna că un copil e în pericol.",
                checked = true,
                onChange = null,
            )
            if (!account.systemNotificationsAllowed) {
                FilledTonalButton(onClick = actions.onAllowSystemNotifications, modifier = Modifier.fillMaxWidth()) {
                    Text("Permite notificările pe telefon")
                }
            }
            OutlinedButton(onClick = onOpenNotifications, modifier = Modifier.fillMaxWidth()) { Text("Vezi toate notificările") }
        }

        ProfileSection("Securitate") {
            Text(
                "PIN-ul protejează rapoartele pe acest telefon și setările Warren de pe telefonul copilului.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = actions.onChangePin, modifier = Modifier.fillMaxWidth()) { Text("Schimbă PIN-ul") }
        }

        ProfileSection("Resetare") {
            Text(
                "Șterge de pe acest telefon profilul, copiii asociați, notificările și PIN-ul. Telefoanele copiilor trebuie asociate din nou.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Resetează Warren", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    renaming?.let { id ->
        val child = children.firstOrNull { it.id == id }
        if (child != null) {
            RenameChildDialog(
                current = child.name,
                onDismiss = { renaming = null },
                onSave = { actions.onRenameChild(id, it); renaming = null },
                onRemove = { renaming = null; removing = id },
            )
        }
    }
    removing?.let { id ->
        val child = children.firstOrNull { it.id == id }
        if (child != null) {
            ConfirmDialog(
                title = "Scoți profilul: ${child.name}?",
                text = "Nu mai primești rapoarte și alerte de la telefonul copilului. Poți adăuga profilul din nou cu un cod QR nou.",
                confirm = "Scoate",
                onDismiss = { removing = null },
                onConfirm = { actions.onRemoveChild(id); removing = null },
            )
        }
    }
    if (confirmReset) {
        ConfirmDialog(
            title = "Resetezi Warren?",
            text = "Se șterg profilul tău, copiii asociați, notificările și PIN-ul de pe acest telefon.",
            confirm = "Resetează",
            onDismiss = { confirmReset = false },
            onConfirm = { confirmReset = false; actions.onReset() },
        )
    }
}

@Composable
private fun ProfileSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChange: ((Boolean) -> Unit)?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (onChange != null) {
            Switch(checked = checked, onCheckedChange = onChange)
        } else {
            Text("Mereu", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
internal fun NameField(current: String, label: String, onSave: (String) -> Unit) {
    var text by rememberSaveable(current) { mutableStateOf(current) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it.take(30) },
            label = { Text(label) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.weight(1f),
        )
        Button(onClick = { onSave(text.trim()) }, enabled = text.isNotBlank() && text.trim() != current) { Text("Salvează") }
    }
}
