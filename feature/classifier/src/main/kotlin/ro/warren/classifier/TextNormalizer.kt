package ro.warren.classifier

import java.text.Normalizer

/**
 * Aduce textul la o formă comparabilă: litere mici, fără diacritice, fără punctuație.
 * „Slăbește RAPID!!!” → „slabeste rapid”.
 */
internal object TextNormalizer {
    private val combiningMarks = Regex("\\p{Mn}+")
    private val nonAlphanumeric = Regex("[^\\p{L}\\p{N}]+")

    fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
            .replace(combiningMarks, "")
            .replace(nonAlphanumeric, " ")
            .trim()

    fun tokens(text: String): List<String> =
        normalize(text).split(' ').filter { it.isNotEmpty() }
}
