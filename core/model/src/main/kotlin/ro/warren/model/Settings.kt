package ro.warren.model

/** Rolul telefonului, ales o singură dată la configurare. */
enum class Role { PARENT, CHILD }

/** Cât vede copilul din propriul raport. Alege părintele. */
enum class ChildVisibility {
    /** Doar ecranul de criză, când e cazul. */
    MINIMAL,
    /** Sugestii de reechilibrare, fără cifre. */
    PARTIAL,
    /** Raportul complet și sugestiile. */
    FULL;

    companion object {
        /** Valoarea implicită după vârsta copilului. */
        fun defaultForAge(age: Int): ChildVisibility = when {
            age < 11 -> MINIMAL
            age < 14 -> PARTIAL
            else -> FULL
        }
    }
}

/**
 * Cum arată aplicația copilului. Se alege din vârsta dată de părinte când adaugă copilul.
 * Fără vârstă (asocieri mai vechi) rămâne designul obișnuit, [TEEN].
 */
enum class AgeTier {
    /** Sub 11 ani: „Lumea lui Kit”, jucăușă, cu Kit care vorbește și 2–3 butoane mari. */
    YOUNG,
    /** De la 11 ani: designul calm, cu raportul propriu și setări. */
    TEEN;

    companion object {
        const val TEEN_FROM_AGE = 11

        fun fromAge(age: Int?): AgeTier = if (age != null && age < TEEN_FROM_AGE) YOUNG else TEEN
    }
}
