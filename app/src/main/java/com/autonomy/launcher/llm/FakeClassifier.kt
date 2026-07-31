package com.autonomy.launcher.llm

class FakeClassifier : IntentClassifier {

    private val unproductiveKeywords = listOf(
        "instagram", "tiktok", "reddit", "youtube", "twitter",
        "snapchat", "game", "scroll", "reels", "memes"
    )

    private val productiveKeywords = listOf(
        "email", "work", "bank", "calendar", "call",
        "maps", "navigate", "study", "exercise", "read",
        "code", "meeting"
    )

    override suspend fun classify(text: String): ClassificationResult {
        val trimmed = text.trim()
        if (trimmed.length < 12) {
            return ClassificationResult.INVALID
        }

        val lowerText = trimmed.lowercase()

        // Check unproductive keywords first
        if (unproductiveKeywords.any { lowerText.contains(it) }) {
            return ClassificationResult.UNPRODUCTIVE
        }

        // Check productive keywords second
        if (productiveKeywords.any { lowerText.contains(it) }) {
            return ClassificationResult.PRODUCTIVE
        }

        // Ambiguous input defaults to productive
        return ClassificationResult.PRODUCTIVE
    }
}
