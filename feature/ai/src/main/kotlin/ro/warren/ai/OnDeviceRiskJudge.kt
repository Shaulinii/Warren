package ro.warren.ai

import android.content.Context
import android.util.Log
import com.google.mediapipe.tasks.decision.ChoiceQuestion
import com.google.mediapipe.tasks.decision.DecisionMaker
import com.google.mediapipe.tasks.decision.DecisionMakerOptions
import ro.warren.model.RiskCategory
import java.io.File

/**
 * Modelul AI de pe telefon (EmbeddingGemma 2, prin MediaPipe Decision Maker).
 * Textul nu pleacă nicăieri: modelul rulează local, fără internet.
 *
 * Modelul (~165 MB) nu e în APK: îl descarcă [AiModelManager] când părintele pornește analiza.
 * Cât timp analiza e oprită ([isActive] e `false`) sau modelul lipsește, [judge] întoarce `null`
 * și Warren merge doar cu cuvinte cheie.
 */
class OnDeviceRiskJudge(
    context: Context,
    private val isActive: () -> Boolean,
    private val onLoadFailed: (Throwable) -> Unit = {},
    private val threshold: Double = DEFAULT_THRESHOLD,
) {
    private val appContext = context.applicationContext
    val modelFile = File(context.getExternalFilesDir(null), MODEL_NAME)

    private val question = ChoiceQuestion(criteria = AiCriteria.options, normalizePrior = true)
    private var decisionMaker: DecisionMaker? = null
    private var loadFailed = false

    /** Categoria de risc pentru [text] și probabilitatea ei, sau `null` dacă e conținut obișnuit. */
    @Synchronized
    fun judge(text: String): Pair<RiskCategory, Double>? {
        if (!isActive()) return null
        val dm = load() ?: return null
        val result = dm.evaluate(text, question)
        val probabilities = result.probabilities.mapValues { (_, p) -> (p as Number).toDouble() }
        val (category, probability) = AiCriteria.bestCategory(probabilities)
        val topRisk = AiCriteria.bestRisk(probabilities)
        Log.d(TAG, "best=${category ?: "obișnuit"} ${"%.2f".format(probability)} risk=${topRisk.first} ${"%.2f".format(topRisk.second)}")
        if (category == null) return null
        return if (probability >= threshold) category to probability else null
    }

    /** Eliberează memoria modelului. Se reîncarcă singur la următoarea folosire. */
    @Synchronized
    fun unload() {
        (decisionMaker as? AutoCloseable)?.close()
        decisionMaker = null
        loadFailed = false
    }

    private fun load(): DecisionMaker? {
        decisionMaker?.let { return it }
        if (loadFailed || !modelFile.exists()) return null
        return runCatching {
            val options = DecisionMakerOptions.builder()
                .setModelPath(modelFile.absolutePath)
                .setMaxNumTokens(MAX_TOKENS)
                .build()
            DecisionMaker.createFromOptions(appContext, options).also { it.prewarm(question) }
        }.onSuccess {
            decisionMaker = it
        }.onFailure {
            Log.e(TAG, "Modelul nu s-a putut încărca", it)
            loadFailed = true
            onLoadFailed(it)
        }.getOrNull()
    }

    companion object {
        const val MODEL_NAME = "embeddinggemma-2-text-270m.litertlm"
        /**
         * Un risc contează doar dacă bate tot conținutul obișnuit adunat **și** are cel puțin atât.
         * Inițial 0,3 (ales pe cele 30 de postări din [AiSelfCheck]); ridicat la 0,45 după un test pe ~1500 de
         * postări reale TikTok (călătorii, natură), unde 0,3 marca drept riscuri cam 1 din 4 postări judecate.
         */
        const val DEFAULT_THRESHOLD = 0.45
        private const val MAX_TOKENS = 256
        private const val TAG = "WarrenAI"
    }
}
