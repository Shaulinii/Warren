package ro.warren.analysis

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ro.warren.model.ClassifiedItem
import ro.warren.model.Classifier
import ro.warren.model.ContentItem
import ro.warren.model.ContentRepository
import ro.warren.model.ContentSink
import ro.warren.model.RiskCategory
import ro.warren.model.Severity
import ro.warren.model.WarrenAlert

/**
 * Drumul unei postări după ce a fost citită de pe ecran:
 * clasificare → salvare locală (fără duplicate) → reacție imediată la semnale grave.
 *
 * Deriva nu se calculează aici, ci o dată pe zi, din rezumatele zilnice.
 */
class ContentPipeline(
    private val classifier: Classifier,
    private val repository: ContentRepository,
    private val scope: CoroutineScope,
    private val onSevereSignal: (WarrenAlert.SevereSignal) -> Unit,
) : ContentSink {

    override fun submit(item: ContentItem) {
        scope.launch {
            val classification = classifier.classify(item)
            val isNew = repository.saveIfNew(ClassifiedItem(item, classification))
            if (isNew && classification.severity == Severity.SEVERE) {
                val category = classification.risks.minByOrNull { it.ordinal } ?: RiskCategory.SELF_HARM
                onSevereSignal(WarrenAlert.SevereSignal(category, item.seenAtMillis))
            }
        }
    }
}
