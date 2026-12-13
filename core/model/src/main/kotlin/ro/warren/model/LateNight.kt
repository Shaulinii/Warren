package ro.warren.model

/**
 * De la ce oră se socotește „noaptea târziu” pentru un copil. Fereastra ține de la [fromHour]
 * până dimineața la [UNTIL]. Părintele o poate muta pentru fiecare copil, la orice oră, sau o poate
 * opri de tot ([OFF], `fromHour == null`): atunci nimic nu e „prea târziu”.
 *
 * Implicit vine din vârstă ([forAge]), după recomandările de somn ale pediatrilor (AAP, AASM):
 * copiii de 6–12 ani au nevoie de 9–12 ore de somn, adolescenții de 13–18 ani de 8–10 ore.
 * Cu trezirea pe la 7 pentru școală, telefonul ar trebui lăsat pe la 21:00, respectiv 22:00.
 */
data class LateNight(val fromHour: Int?) {
    init {
        require(fromHour == null || fromHour in 0..23) { "Ora trebuie să fie între 0 și 23" }
    }

    val enabled: Boolean get() = fromHour != null

    /** Ora [hour] (0–23) cade în fereastra de noapte târzie. */
    fun contains(hour: Int): Boolean {
        val from = fromHour ?: return false
        return if (from >= UNTIL) hour >= from || hour < UNTIL else hour in from until UNTIL
    }

    companion object {
        /** Dimineața, de la ora asta nu mai e „noaptea târziu”. */
        const val UNTIL = 6

        /** Până la vârsta asta inclusiv, ora recomandată e [YOUNGER_HOUR]. */
        const val YOUNGER_UNTIL_AGE = 12
        const val YOUNGER_HOUR = 21
        const val OLDER_HOUR = 22

        /** Fără limită: părintele nu vrea nicio oră târzie. */
        val OFF = LateNight(null)

        /** Ora recomandată pentru vârsta [age]. Fără vârstă, ca la adolescenți. */
        fun recommendedHour(age: Int?): Int =
            if (age != null && age <= YOUNGER_UNTIL_AGE) YOUNGER_HOUR else OLDER_HOUR

        fun forAge(age: Int?): LateNight = LateNight(recommendedHour(age))
    }
}
