package ro.warren.classifier

/**
 * Coduri din emoji-uri și simboluri. Surse: ghidul DEA „Emoji Drug Code Decoded”, baza de date ADL
 * „Hate on Display”, ghiduri pentru părinți (Bark, The White Hatter) și coduri semnalate de echipă.
 *
 * Codurile se schimbă repede: tratează lista ca pe un instantaneu și completeaz-o.
 * Un emoji singur nu dovedește nimic, de aceea aproape toate cer cel puțin două.
 */
internal object EmojiCodes {

    /** Emoji-uri din ghidul DEA. Niciunul nu e suficient singur. */
    private val drugs = setOf(
        "❄", "⛄", "🎱", "🔑", "💎", "💙", "🧪", "🐉", "🤎", "🚌", "💊", "🅿",
        "🍃", "🌲", "🥦", "🍀", "🌴", "💨", "🍄", "🍇", "🥤", "🍯", "⛽", "💉",
    )

    val substances = listOf(
        // „Plug” e dealer-ul: 🔌 lângă orice emoji de drog.
        EmojiCode("🔌 + drog", drugs, minDistinct = 1, requires = setOf("🔌")),
        // Fără ⛄ și 🌲: ❄⛄🌲 e o postare de Crăciun, nu cocaină.
        EmojiCode("cocaină", setOf("❄", "🎱", "🔑", "👃"), minDistinct = 2),
        EmojiCode("metamfetamină", setOf("💎", "💙"), minDistinct = 1, requires = setOf("🧪")),
        EmojiCode("heroină", setOf("🐉", "🤎"), minDistinct = 2),
        EmojiCode("pastile", setOf("💊", "🚌", "🅿", "🍫"), minDistinct = 2),
        // 🍃🌲🍀 singure sunt natură; cu 💨 (fum) devin cod.
        EmojiCode("marijuana", setOf("🍃", "🌲", "🥦", "🍀", "🌴"), minDistinct = 2, requires = setOf("💨")),
        EmojiCode("lean", setOf("🍇", "🥤", "💜"), minDistinct = 3),
    )

    val bodyImage = listOf(
        // „star wing” → „starving”.
        EmojiCode("⭐🪽", setOf("⭐🪽"), minDistinct = 1),
        EmojiCode("🌟🪽", setOf("🌟🪽"), minDistinct = 1),
        EmojiCode("emoji diete", setOf("⚖", "🦴", "📉", "🦋", "🚫🍽", "🤢"), minDistinct = 2),
    )

    /** Autovătămarea deschide ecranul de criză, deci aici intră doar combinații clare. */
    val selfHarm = listOf(
        // 🩸 singur apare și în postări despre menstruație; cu lama 🪒 nu.
        EmojiCode("🪒🩸", setOf("🪒"), minDistinct = 1, requires = setOf("🩸")),
        EmojiCode("🦋🩸", setOf("🦋🩸", "🦋🩹", "🦋🪒"), minDistinct = 1),
    )

    val violence = listOf(
        // 💣🔥💥 e și „piesa e bombă”; doar lângă școală devine amenințare.
        EmojiCode("armă + școală", setOf("🔫", "💣", "🧨", "🔪", "🗡"), minDistinct = 1, requires = setOf("🏫")),
    )

    val dangerousChallenges = listOf(
        EmojiCode("🚇🏄", setOf("🚇🏄", "🚆🏄", "🚗🏄"), minDistinct = 1),
    )

    val gambling = listOf(
        EmojiCode("🎰", setOf("🎰"), minDistinct = 1),
        EmojiCode("pariuri", setOf("🎲", "💰", "🤑", "💸", "🃏", "⚽"), minDistinct = 3, requires = setOf("🤑")),
    )

    val extremism = listOf(
        EmojiCode("svastică", setOf("卐"), minDistinct = 1),
        EmojiCode("SS", setOf("ᛋᛋ", "⚡⚡", "ϟϟ"), minDistinct = 1),
        EmojiCode("88 / 14", setOf("𝟖𝟖", "1️⃣4️⃣8️⃣8️⃣", "8️⃣8️⃣"), minDistinct = 1),
        EmojiCode("🥛👌", setOf("🥛", "👌", "🐸", "⚡⚡"), minDistinct = 3),
    )
}
