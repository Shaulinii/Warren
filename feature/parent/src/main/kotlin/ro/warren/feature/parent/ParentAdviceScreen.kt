package ro.warren.feature.parent

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.warren.model.RiskCategory

/**
 * Pagina dedicată de sfaturi pentru părinte: ghidul de conversație,
 * sfaturi pe categorii de risc și resurse de sprijin.
 */
@Composable
internal fun ParentAdviceScreen(
    children: List<ParentChildProfile>,
    selectedCategory: RiskCategory,
    onSelectCategory: (RiskCategory) -> Unit,
) {
    val activeAlert = findActiveAlert(children)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Sfaturi pentru părinte", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Cum deschizi discuția calm, fără reproșuri și fără să spui că i-ai verificat feed-ul.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        activeAlert?.let { (childName, category, isSevere) ->
            ActiveAlertHighlight(
                childName = childName,
                category = category,
                isSevere = isSevere,
                isSelected = selectedCategory == category,
                onSelect = { onSelectCategory(category) },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RiskCategory.entries.forEach { category ->
                FilterChip(
                    selected = category == selectedCategory,
                    onClick = { onSelectCategory(category) },
                    label = { Text(category.chipLabel) },
                )
            }
        }

        NumberedAdviceCard("Cum începi discuția", ConversationGuide.openingSteps)
        val specific = ConversationGuide.specificSteps(selectedCategory)
        if (specific.isNotEmpty()) {
            NumberedAdviceCard("Specific: ${selectedCategory.label}", specific)
        }
        NumberedAdviceCard("Cum resetați algoritmul împreună", ConversationGuide.resetSteps)

        SectionCard("Unde ceri ajutor") {
            Text("• Telefonul Copilului: 116 111 (gratuit, confidențial)", style = MaterialTheme.typography.bodyMedium)
            Text("• Salvați Copiii România: oradenet.ro", style = MaterialTheme.typography.bodyMedium)
            Text("• Urgență imediată: 112", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ActiveAlertHighlight(
    childName: String,
    category: RiskCategory,
    isSevere: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val prefix = if (isSevere) "Semnal grav activ" else "Derivă activă"
            Text(
                "$prefix la $childName: ${category.label}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            if (!isSelected) {
                FilledTonalButton(onClick = onSelect) {
                    Text("Afișează sfaturile pentru ${category.chipLabel}")
                }
            }
        }
    }
}

@Composable
private fun NumberedAdviceCard(title: String, steps: List<String>) {
    SectionCard(title) {
        steps.forEachIndexed { index, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${index + 1}.", fontWeight = FontWeight.Bold)
                Text(step, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private data class ActiveAlertInfo(
    val childName: String,
    val category: RiskCategory,
    val isSevere: Boolean,
)

private fun findActiveAlert(children: List<ParentChildProfile>): ActiveAlertInfo? {
    children.forEach { child ->
        val severe = child.report?.severeSignals?.lastOrNull()
        if (severe != null) return ActiveAlertInfo(child.name, severe.category, isSevere = true)
    }
    children.forEach { child ->
        val drift = child.report?.driftAlert
        if (drift != null) return ActiveAlertInfo(child.name, drift.category, isSevere = false)
    }
    return null
}

private val RiskCategory.chipLabel: String
    get() = when (this) {
        RiskCategory.BODY_IMAGE -> "Imagine corporală"
        RiskCategory.SELF_HARM -> "Autovătămare"
        RiskCategory.DANGEROUS_CHALLENGES -> "Provocări"
        RiskCategory.VIOLENCE -> "Violență"
        RiskCategory.GAMBLING -> "Jocuri de noroc"
        RiskCategory.SUBSTANCES -> "Substanțe"
        RiskCategory.EXTREMISM -> "Extremism"
    }
