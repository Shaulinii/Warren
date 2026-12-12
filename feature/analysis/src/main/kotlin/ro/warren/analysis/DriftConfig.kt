package ro.warren.analysis

/**
 * Pragurile detectării derivei. Toate într-un singur loc, ca să poată fi reglate ușor.
 */
data class DriftConfig(
    /** Câte zile cu date suficiente formează tiparul de referință. */
    val baselineDays: Int = 5,
    /** Sub atâtea postări, o zi e ignorată: procentele ar fi fără sens. */
    val minItemsPerDay: Int = 15,
    /** Creșterea minimă față de referință, în puncte procentuale (0.10 = 10 pp). */
    val minAbsoluteIncrease: Double = 0.10,
    /** Procentul zilei trebuie să fie de cel puțin atâtea ori procentul de referință. */
    val minRatio: Double = 2.0,
    /** Câte zile la rând peste tipar declanșează alerta. */
    val sustainedDays: Int = 3,
)
