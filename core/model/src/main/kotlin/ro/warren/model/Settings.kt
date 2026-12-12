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
