package com.autonomy.launcher.llm

import org.junit.Assert.assertEquals
import org.junit.Test

class GeminiNanoClassifierTest {

    private val classifier = GeminiNanoClassifier(FakeClassifier())

    @Test
    fun testParseResponseExact() {
        assertEquals(ClassificationResult.Classification(ClassificationType.PRODUCTIVE), classifier.parseResponse("PRODUCTIVE"))
        assertEquals(ClassificationResult.Classification(ClassificationType.ROUTINE), classifier.parseResponse("ROUTINE"))
        assertEquals(ClassificationResult.Classification(ClassificationType.UNPRODUCTIVE), classifier.parseResponse("UNPRODUCTIVE"))
        assertEquals(ClassificationResult.Classification(ClassificationType.INVALID), classifier.parseResponse("INVALID"))
    }

    @Test
    fun testParseResponseTrimmingAndCase() {
        assertEquals(ClassificationResult.Classification(ClassificationType.PRODUCTIVE), classifier.parseResponse("  productive  "))
        assertEquals(ClassificationResult.Classification(ClassificationType.ROUTINE), classifier.parseResponse("routine\n"))
        assertEquals(ClassificationResult.Classification(ClassificationType.UNPRODUCTIVE), classifier.parseResponse("unproductive\n"))
        assertEquals(ClassificationResult.Classification(ClassificationType.INVALID), classifier.parseResponse("invalid"))
    }

    @Test
    fun testParseResponseKeywordContains() {
        assertEquals(ClassificationResult.Classification(ClassificationType.PRODUCTIVE), classifier.parseResponse("This is PRODUCTIVE text"))
        assertEquals(ClassificationResult.Classification(ClassificationType.ROUTINE), classifier.parseResponse("This is ROUTINE task"))
        assertEquals(ClassificationResult.Classification(ClassificationType.UNPRODUCTIVE), classifier.parseResponse("It is UNPRODUCTIVE indeed"))
        assertEquals(ClassificationResult.Classification(ClassificationType.INVALID), classifier.parseResponse("Result is INVALID!"))
    }

    @Test
    fun testParseResponseQueryAnswer() {
        assertEquals(
            ClassificationResult.QueryAnswer("56.78 litres"),
            classifier.parseResponse("ANSWER: 56.78 litres")
        )
        assertEquals(
            ClassificationResult.QueryAnswer("Paris"),
            classifier.parseResponse("answer: Paris")
        )
    }

    @Test
    fun testParseResponseDefault() {
        assertEquals(ClassificationResult.Classification(ClassificationType.PRODUCTIVE), classifier.parseResponse("random gibberish response"))
        assertEquals(ClassificationResult.Classification(ClassificationType.PRODUCTIVE), classifier.parseResponse(null))
    }
}
