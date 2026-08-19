package com.autonomy.launcher.llm

class FakeClassifier : IntentClassifier {

    private val questionWords = listOf("how", "what", "why", "when", "where", "who", "which")

    private val unproductiveKeywords = listOf(
        "instagram", "tiktok", "reddit", "youtube", "twitter",
        "snapchat", "game", "scroll", "reels", "memes"
    )

    private val routineKeywords = listOf(
        "food", "order", "weather", "alarm", "pay",
        "shop", "buy", "delivery", "uber", "grocery"
    )

    private val productiveKeywords = listOf(
        "email", "work", "bank", "calendar", "call",
        "maps", "navigate", "study", "exercise", "read",
        "code", "meeting"
    )

    override suspend fun classify(text: String): ClassificationResult {
        val trimmed = text.trim()
        val lowerText = trimmed.lowercase()

        if (lowerText.endsWith("?") || questionWords.any { lowerText.startsWith(it) }) {
            return ClassificationResult.QueryAnswer("I can only answer questions when Gemini Nano is available.")
        }

        if (trimmed.length < 12) {
            return ClassificationResult.Classification(ClassificationType.INVALID)
        }

        // Check unproductive keywords first
        if (unproductiveKeywords.any { lowerText.contains(it) }) {
            return ClassificationResult.Classification(ClassificationType.UNPRODUCTIVE)
        }

        // Check routine keywords second
        if (routineKeywords.any { lowerText.contains(it) }) {
            return ClassificationResult.Classification(ClassificationType.ROUTINE)
        }

        // Check productive keywords third
        if (productiveKeywords.any { lowerText.contains(it) }) {
            return ClassificationResult.Classification(ClassificationType.PRODUCTIVE)
        }

        // Ambiguous input defaults to productive
        return ClassificationResult.Classification(ClassificationType.PRODUCTIVE)
    }
}
