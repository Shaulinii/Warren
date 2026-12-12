package ro.warren.feature.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.warren.model.WarrenAlert

/**
 * Ecranul principal al părintelui: alerta de derivă, graficul, ghidul de conversație.
 *
 * @param report raportul primit de la telefonul copilului, sau `null` dacă nu a venit încă nimic
 * @param onLoadDemo generează 14 zile de istoric simulat (doar pentru prezentare)
 */
@Composable
fun ParentHomeScreen(
    report: ParentReport?,
    loading: Boolean,
    onLoadDemo: () -> Unit,
    /** Șterge raportul demo. `null` când raportul afișat e cel real, venit de la copil. */
    onClear: (() -> Unit)?,
    onDismissSevereSignal: ((WarrenAlert.SevereSignal) -> Unit)? = null,
    children: List<ChildProfileItem> = emptyList(),
    selectedChildId: String? = null,
    onSelectChild: (String) -> Unit = {},
    onAddChild: (() -> Unit)? = null,
    onRenameChild: ((pairId: String, newName: String) -> Unit)? = null,
    onRemoveChild: ((pairId: String) -> Unit)? = null,
) {
    var showManage by rememberSaveable { mutableStateOf(false) }
    val selectedChild = children.firstOrNull { it.pairId == selectedChildId }

    if (showManage) {
        ManageChildrenSheet(
            children = children,
            onAddChild = onAddChild,
            onRename = onRenameChild,
            onRemove = onRemoveChild,
            onDismiss = { showManage = false },
        )
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = if (selectedChild != null) "Feed-ul · ${selectedChild.name}" else "Feed-ul copilului tău",
            style = MaterialTheme.typography.headlineMedium,
        )
        if (children.isNotEmpty() || onAddChild != null) {
            ChildSwitcherBar(
                children = children,
                selectedPairId = selectedChildId,
                onSelect = onSelectChild,
                onAddChild = onAddChild,
                onManageChildren = if (onRenameChild != null || onRemoveChild != null) {
                    { showManage = true }
                } else null,
            )
        }
        report?.severeSignals?.lastOrNull()?.let { signal ->
            SevereSignalCard(
                signal = signal,
                onDismiss = onDismissSevereSignal?.let { dismiss -> { dismiss(signal) } },
            )
        }
        if (report == null || report.summaries.isEmpty()) {
            EmptyState(loading, onLoadDemo)
        } else {
            Report(report)
            if (onClear != null) {
                TextButton(onClick = onClear, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Șterge datele demo")
                }
            }
        }
    }
}

@Composable
private fun Report(report: ParentReport) {
    val alert = report.driftAlert
    val category = report.focusCategory
    Text(
        "Ultimele ${report.summaries.size} zile · ${report.totalItems} postări analizate pe telefonul copilului",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (alert != null) FeedStatusHeroCard(alert) else FeedStatusHeroCard(null)

    SectionCard("Cât din feed e despre ${category.label}") {
        DriftChart(
            summaries = report.summaries,
            category = category,
            baselineShare = report.baseline?.riskShare?.get(category),
            driftDays = alert?.sustainedDays ?: 0,
        )
        Text(
            "Linia punctată e tiparul lui normal" + (if (alert != null) ". Zona chihlimbar sunt zilele peste normal." else "."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    if (alert != null) {
        ConversationGuideCards(alert.category)
    }
    HabitsCard(ViewingHabits.from(report.summaries))
    TopicsCard(report.summaries)
    WeeklySummaryCard(report.summaries)
    report.serverView?.let { ServerViewCard(it, report) }
    Text(
        "Warren nu îți arată postările și nu trimite nimic din conținutul lor. Primești doar categorii și procente, criptate.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun EmptyState(loading: Boolean, onLoadDemo: () -> Unit) {
    SectionCard("Încă nu avem date") {
        Text("Primul raport vine după ce telefonul copilului e asociat și strânge câteva zile de feed.")
        Button(onClick = onLoadDemo, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Text("Încarcă demo: 14 zile de istoric")
            }
        }
    }
}
