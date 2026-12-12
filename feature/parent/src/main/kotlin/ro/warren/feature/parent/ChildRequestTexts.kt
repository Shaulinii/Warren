package ro.warren.feature.parent

import ro.warren.model.ChildMood
import ro.warren.model.ChildRequestKind
import ro.warren.model.ParentMessage

/**
 * Textele pentru ce a cerut copilul el însuși, folosite în notificări, în listă și pe cardul din raport.
 * Ton liniștit: copilul a avut încredere să ceară, părintele nu trebuie speriat.
 */
fun ParentMessage.ChildRequest.parentTitle(childName: String): String = when (kind) {
    ChildRequestKind.HELP -> "$childName are nevoie de ajutor"
    ChildRequestKind.TALK -> "$childName vrea să vorbiți"
    ChildRequestKind.MOOD -> "$childName ți-a spus cum se simte: ${mood?.emoji.orEmpty()} ${mood?.parentLabel.orEmpty()}".trimEnd()
}

fun ParentMessage.ChildRequest.parentBody(): String = when (kind) {
    ChildRequestKind.HELP ->
        "A apăsat singur „Am nevoie de ajutor”. Sună-l sau du-te la el acum. Pe telefonul lui are și numerele 116 111 și 112."
    ChildRequestKind.TALK ->
        "A apăsat „Vreau să vorbim”. Nu e o urgență: găsiți azi un moment liniștit, doar voi doi."
    ChildRequestKind.MOOD -> when (mood) {
        ChildMood.SAD, ChildMood.ANGRY -> "A ales să-ți spună. Întreabă-l blând cum a fost ziua, fără să insiști."
        else -> "A ales să-ți spună. Un semn bun de încredere între voi."
    }
}

/** Cererea e urgentă: notificare cu prioritate mare și card colorat. */
val ParentMessage.ChildRequest.urgent: Boolean get() = kind == ChildRequestKind.HELP

val ChildMood.emoji: String
    get() = when (this) {
        ChildMood.GREAT -> "😄"
        ChildMood.GOOD -> "🙂"
        ChildMood.OK -> "😐"
        ChildMood.SAD -> "😢"
        ChildMood.ANGRY -> "😠"
    }

val ChildMood.parentLabel: String
    get() = when (this) {
        ChildMood.GREAT -> "foarte bine"
        ChildMood.GOOD -> "bine"
        ChildMood.OK -> "așa și așa"
        ChildMood.SAD -> "trist"
        ChildMood.ANGRY -> "supărat"
    }
