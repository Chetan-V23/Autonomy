package com.autonomy.launcher.llm

import android.util.Log
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.common.FeatureStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class GeminiNanoClassifier(
    private val fallback: FakeClassifier
) : IntentClassifier {

    private val client by lazy { Generation.getClient() }

    override suspend fun classify(text: String): ClassificationResult {
        try {
            val status = client.checkStatus()
            Log.d("GeminiNanoClassifier", "Model status: $status")

            when (status) {
                FeatureStatus.AVAILABLE -> {
                    val result = withTimeoutOrNull(5000) {
                        val prompt = """
                            You are an intent classifier for a mindful phone usage app.
                            Classify the user's stated intention into exactly one category.
                            Respond with ONLY one word: PRODUCTIVE, UNPRODUCTIVE, or INVALID.

                            PRODUCTIVE: work, studying, banking, navigation, communication, health, learning
                            UNPRODUCTIVE: social media scrolling, gaming, watching random videos, browsing memes
                            INVALID: gibberish, nonsensical text, too vague to determine intent

                            Examples:
                            "I want to check my work email" → PRODUCTIVE
                            "I want to scroll through Instagram" → UNPRODUCTIVE
                            "I want to watch TikTok reels" → UNPRODUCTIVE
                            "I need to navigate to the office" → PRODUCTIVE
                            "asdfghjkl" → INVALID
                            "I want to study for my exam" → PRODUCTIVE
                            "I want to play mobile games" → UNPRODUCTIVE

                            Now classify: "$text"
                        """.trimIndent()

                        val response = client.generateContent(prompt)
                        val responseText = response.candidates.firstOrNull()?.text
                        parseResponse(responseText)
                    }

                    if (result != null) {
                        return result
                    } else {
                        Log.w("GeminiNanoClassifier", "Inference timed out. Falling back to FakeClassifier.")
                        return fallback.classify(text)
                    }
                }
                FeatureStatus.DOWNLOADABLE -> {
                    Log.i("GeminiNanoClassifier", "Model status is DOWNLOADABLE. Triggering download and falling back to FakeClassifier.")
                    triggerDownload()
                    return fallback.classify(text)
                }
                FeatureStatus.DOWNLOADING -> {
                    Log.i("GeminiNanoClassifier", "Model status is DOWNLOADING. Falling back to FakeClassifier.")
                    return fallback.classify(text)
                }
                FeatureStatus.UNAVAILABLE -> {
                    Log.w("GeminiNanoClassifier", "Model status is UNAVAILABLE. Falling back to FakeClassifier.")
                    return fallback.classify(text)
                }
                else -> {
                    Log.w("GeminiNanoClassifier", "Unknown status $status. Falling back to FakeClassifier.")
                    return fallback.classify(text)
                }
            }
        } catch (e: Exception) {
            Log.e("GeminiNanoClassifier", "Exception occurred during classification. Falling back to FakeClassifier.", e)
            return fallback.classify(text)
        }
    }

    private fun triggerDownload() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                client.download().collect { downloadStatus ->
                    Log.d("GeminiNanoClassifier", "Download status update: $downloadStatus")
                }
            } catch (e: Exception) {
                Log.e("GeminiNanoClassifier", "Failed to download model", e)
            }
        }
    }

    internal fun parseResponse(response: String?): ClassificationResult {
        if (response == null) return ClassificationResult.PRODUCTIVE

        val trimmedUpper = response.trim().uppercase()

        // 1. Exact match
        try {
            return ClassificationResult.valueOf(trimmedUpper)
        } catch (e: IllegalArgumentException) {
            // Fall through to keyword searching
        }

        // 2. Contains keyword (case-insensitive)
        val hasUnproductive = trimmedUpper.contains("UNPRODUCTIVE")
        val hasInvalid = trimmedUpper.contains("INVALID")
        val hasProductive = trimmedUpper.contains("PRODUCTIVE")

        if (hasUnproductive) {
            return ClassificationResult.UNPRODUCTIVE
        }
        if (hasInvalid) {
            return ClassificationResult.INVALID
        }
        if (hasProductive) {
            return ClassificationResult.PRODUCTIVE
        }

        return ClassificationResult.PRODUCTIVE
    }
}
