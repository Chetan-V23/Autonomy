package com.autonomy.launcher.llm

sealed class ClassificationResult {
    data class Classification(val type: ClassificationType) : ClassificationResult()
    data class QueryAnswer(val answer: String) : ClassificationResult()
}
