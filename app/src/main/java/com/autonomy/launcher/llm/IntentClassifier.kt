package com.autonomy.launcher.llm

interface IntentClassifier {
    suspend fun classify(text: String): ClassificationResult
}
