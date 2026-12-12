package ro.warren.demo

import ro.warren.model.ContentItem
import ro.warren.model.RiskCategory
import java.time.LocalDate

/**
 * Generează un istoric simulat pentru demo: câteva zile normale (tiparul de referință),
 * apoi zile în care feed-ul alunecă treptat spre [RiskCategory.BODY_IMAGE].
 *
 * Postările generate trec prin același drum ca cele reale (clasificare, salvare),
 * deci demo-ul arată exact ce ar face aplicația în 14 zile.
 *
 * TODO: postările normale și cele de derivă, cu texte realiste în română.
 */
class DemoHistoryGenerator {
    fun generate(
        startDate: LocalDate,
        days: Int = 14,
        driftTowards: RiskCategory = RiskCategory.BODY_IMAGE,
    ): List<ContentItem> = emptyList()
}
