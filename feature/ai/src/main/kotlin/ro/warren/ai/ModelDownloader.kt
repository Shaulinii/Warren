package ro.warren.ai

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.coroutines.coroutineContext

/**
 * Descarcă modelul o singură dată, de pe Hugging Face, la o versiune fixă.
 * Fișierul se acceptă doar dacă are exact mărimea și amprenta SHA-256 așteptate:
 * un model stricat sau înlocuit nu ajunge niciodată să fie încărcat.
 */
internal class ModelDownloader(private val context: Context) {

    /** `true` dacă telefonul e pe o rețea fără limită de date (Wi-Fi). */
    fun onUnmeteredNetwork(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }

    /** Fișierul e complet? Verificarea rapidă, la pornire. Amprenta se verifică la descărcare. */
    fun isComplete(target: File): Boolean = target.exists() && target.length() == MODEL_SIZE

    /** Descarcă în [target], raportând progresul (0–1). Aruncă excepție dacă ceva nu e în regulă. */
    suspend fun download(target: File, onProgress: (Float) -> Unit) {
        val part = File(target.parentFile, target.name + ".part")
        val connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
        }
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("serverul a răspuns ${connection.responseCode}")
            }
            val digest = MessageDigest.getInstance("SHA-256")
            var done = 0L
            var lastReported = -1
            connection.inputStream.use { input ->
                part.outputStream().use { output ->
                    val buffer = ByteArray(256 * 1024)
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        done += read
                        val percent = (done * 100 / MODEL_SIZE).toInt()
                        if (percent != lastReported) {
                            lastReported = percent
                            onProgress(done.toFloat() / MODEL_SIZE)
                        }
                    }
                }
            }
            val hash = digest.digest().joinToString("") { "%02x".format(it) }
            if (done != MODEL_SIZE || hash != MODEL_SHA256) throw IOException("fișierul descărcat nu e cel așteptat")
            if (!part.renameTo(target)) throw IOException("nu am putut salva modelul")
        } finally {
            connection.disconnect()
            part.delete()
        }
    }

    companion object {
        /** EmbeddingGemma 2 (text, 270M), licență Apache 2.0. Versiunea e fixată prin commit. */
        const val MODEL_URL = "https://huggingface.co/litert-community/embeddinggemma-2-text-270m-litert-lm/" +
            "resolve/9be6e8b90982095dc05c2bd162e4b954ee4dbac7/embeddinggemma-2-text-270m.litertlm"
        const val MODEL_SIZE = 164_626_432L
        const val MODEL_SHA256 = "2d079ee2f6f066b1f368e8d7c819f55214eaef1d0513b312321901f30ab286fb"
    }
}
