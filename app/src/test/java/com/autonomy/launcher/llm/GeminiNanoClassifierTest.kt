package com.autonomy.launcher.llm

import org.junit.Assert.assertEquals
import org.junit.Test

class GeminiNanoClassifierTest {

    private val classifier = GeminiNanoClassifier(FakeClassifier())

    @Test
    fun testParseResponseExact() {
        assertEquals(ClassificationResult.PRODUCTIVE, classifier.parseResponse("PRODUCTIVE"))
        assertEquals(ClassificationResult.UNPRODUCTIVE, classifier.parseResponse("UNPRODUCTIVE"))
        assertEquals(ClassificationResult.INVALID, classifier.parseResponse("INVALID"))
    }

    @Test
    fun testParseResponseTrimmingAndCase() {
        assertEquals(ClassificationResult.PRODUCTIVE, classifier.parseResponse("  productive  "))
        assertEquals(ClassificationResult.UNPRODUCTIVE, classifier.parseResponse("unproductive\n"))
        assertEquals(ClassificationResult.INVALID, classifier.parseResponse("invalid"))
    }

    @Test
    fun testParseResponseKeywordContains() {
        assertEquals(ClassificationResult.PRODUCTIVE, classifier.parseResponse("This is PRODUCTIVE text"))
        assertEquals(ClassificationResult.UNPRODUCTIVE, classifier.parseResponse("It is UNPRODUCTIVE indeed"))
        assertEquals(ClassificationResult.INVALID, classifier.parseResponse("Result is INVALID!"))
    }

    @Test
    fun testParseResponseDefault() {
        assertEquals(ClassificationResult.PRODUCTIVE, classifier.parseResponse("random gibberish response"))
        assertEquals(ClassificationResult.PRODUCTIVE, classifier.parseResponse(null))
    }
}
