package ro.warren.collector.common

import ro.warren.model.ScreenNode

/**
 * Găsește valoarea unui singur câmp pe ecran: creatorul, descrierea, sunetul...
 *
 * Fiecare implementare știe o singură metodă de căutare (după ID, după prefix, după tipar).
 * Metodele se combină cu [or]: dacă prima nu găsește nimic, se încearcă următoarea.
 * Așa un parser poate avea o variantă principală și variante de rezervă pentru când
 * platforma își schimbă interfața.
 */
fun interface FieldLocator {
    /** Valoarea găsită, sau null dacă lipsește. Nu aruncă excepții. */
    fun locate(screen: ScreenNode): String?

    companion object {
        /** Un câmp pe care platforma nu îl afișează. Întoarce mereu null. */
        val NONE = FieldLocator { null }
    }
}

/** Încearcă întâi locatorul curent, apoi [fallback]. */
infix fun FieldLocator.or(fallback: FieldLocator): FieldLocator = FirstOf(listOf(this, fallback))

/** Primul locator care găsește o valoare nevidă câștigă. */
class FirstOf(private val locators: List<FieldLocator>) : FieldLocator {
    override fun locate(screen: ScreenNode): String? =
        locators.firstNotNullOfOrNull { locator -> locator.locate(screen)?.takeIf { it.isNotBlank() } }
}
