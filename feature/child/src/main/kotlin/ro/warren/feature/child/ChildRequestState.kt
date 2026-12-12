package ro.warren.feature.child

import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind

/** Unde a ajuns ultimul buton apăsat de copil („Am nevoie de ajutor”, „Vreau să vorbim”, starea). */
enum class RequestStatus { SENDING, SENT, FAILED }

data class ChildRequestState(val kind: ChildRequestKind, val status: RequestStatus)

/** Fețele pentru starea zilei, pe înțelesul copilului. Rămân pe telefon dacă nu le trimite el. */
internal val ChildMood.emoji: String
    get() = when (this) {
        ChildMood.GREAT -> "😄"
        ChildMood.GOOD -> "🙂"
        ChildMood.OK -> "😐"
        ChildMood.SAD -> "😢"
        ChildMood.ANGRY -> "😠"
    }

internal val ChildMood.childLabel: String
    get() = when (this) {
        ChildMood.GREAT -> "Super"
        ChildMood.GOOD -> "Bine"
        ChildMood.OK -> "Așa și așa"
        ChildMood.SAD -> "Trist"
        ChildMood.ANGRY -> "Supărat"
    }

/** Ce îi spunem copilului după ce a apăsat. Pentru cei mici vorbește Kit, la persoana întâi. */
internal fun ChildRequestState.message(young: Boolean): String = when (status) {
    RequestStatus.SENDING -> if (young) "Stai puțin, trimit…" else "Se trimite…"
    RequestStatus.FAILED -> if (young) "N-am reușit să trimit. Încearcă iar sau du-te la un adult." else
        "Nu s-a putut trimite. Încearcă din nou sau sună la 116 111."
    RequestStatus.SENT -> when (kind) {
        ChildRequestKind.HELP -> if (young) "Gata! I-am spus părintelui tău că ai nevoie de ajutor. Vine la tine." else
            "Trimis. Părintele tău a primit o notificare urgentă."
        ChildRequestKind.TALK -> if (young) "Gata! Părintele tău știe că vrei să vorbiți." else
            "Trimis. Părintele tău știe că vrei să vorbiți, fără grabă."
        ChildRequestKind.MOOD -> if (young) "Gata! I-am spus cum te simți." else "Trimis. Părintele tău vede doar fața aleasă."
    }
}
