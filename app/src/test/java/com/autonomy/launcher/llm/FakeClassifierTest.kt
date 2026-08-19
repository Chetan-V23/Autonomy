package com.autonomy.launcher.llm

import com.autonomy.launcher.ui.LauncherState
import com.autonomy.launcher.ui.LauncherViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FakeClassifierTest {

    private val classifier = FakeClassifier()

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testProductiveIntents() = runTest {
        val result = classifier.classify("I want to check my email")
        assertEquals(ClassificationResult.Classification(ClassificationType.PRODUCTIVE), result)
    }

    @Test
    fun testUnproductiveIntents() = runTest {
        val result = classifier.classify("I want to scroll instagram")
        assertEquals(ClassificationResult.Classification(ClassificationType.UNPRODUCTIVE), result)
    }

    @Test
    fun testRoutineIntents() = runTest {
        assertEquals(
            ClassificationResult.Classification(ClassificationType.ROUTINE),
            classifier.classify("I want to order food")
        )
        assertEquals(
            ClassificationResult.Classification(ClassificationType.ROUTINE),
            classifier.classify("I want to check weather")
        )
    }

    @Test
    fun testQueryDetection() = runTest {
        val expected = ClassificationResult.QueryAnswer("I can only answer questions when Gemini Nano is available.")

        assertEquals(expected, classifier.classify("How many litres in 15 gallons"))
        assertEquals(expected, classifier.classify("What time is it in Tokyo"))
        assertEquals(expected, classifier.classify("Why is the sky blue"))
        assertEquals(expected, classifier.classify("When is the meeting"))
        assertEquals(expected, classifier.classify("Where is the store"))
        assertEquals(expected, classifier.classify("Who is the president"))
        assertEquals(expected, classifier.classify("Which way to go"))
        assertEquals(expected, classifier.classify("Is it raining outside?"))
    }

    @Test
    fun testInvalidIntentsTooShort() = runTest {
        val invalid = ClassificationResult.Classification(ClassificationType.INVALID)
        assertEquals(invalid, classifier.classify("ab"))
        assertEquals(invalid, classifier.classify("email"))
        assertEquals(invalid, classifier.classify("work"))
        assertEquals(invalid, classifier.classify("scroll"))
        assertEquals(invalid, classifier.classify("short inten"))
    }

    @Test
    fun testAmbiguousIntentsDefaultToProductive() = runTest {
        val result = classifier.classify("I want to do something")
        assertEquals(ClassificationResult.Classification(ClassificationType.PRODUCTIVE), result)
    }

    @Test
    fun testViewModelTransitionsProductive() = runTest {
        val viewModel = LauncherViewModel(classifierOverride = classifier)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)

        val result = viewModel.submitIntent("I want to check my email")
        assertEquals(ClassificationResult.Classification(ClassificationType.PRODUCTIVE), result)
        assertEquals(LauncherState.UNLOCKED, viewModel.state.value)
    }

    @Test
    fun testViewModelTransitionsRoutine() = runTest {
        val viewModel = LauncherViewModel(classifierOverride = classifier)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)

        val result = viewModel.submitIntent("I want to order food")
        assertEquals(ClassificationResult.Classification(ClassificationType.ROUTINE), result)
        assertEquals(LauncherState.UNLOCKED, viewModel.state.value)
    }

    @Test
    fun testViewModelTransitionsUnproductive() = runTest {
        val viewModel = LauncherViewModel(classifierOverride = classifier)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)

        val result = viewModel.submitIntent("I want to scroll instagram")
        assertEquals(ClassificationResult.Classification(ClassificationType.UNPRODUCTIVE), result)
        assertEquals(LauncherState.TIMED_UNLOCK, viewModel.state.value)
    }

    @Test
    fun testViewModelTransitionsInvalid() = runTest {
        val viewModel = LauncherViewModel(classifierOverride = classifier)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)

        val invalid = ClassificationResult.Classification(ClassificationType.INVALID)

        val result1 = viewModel.submitIntent("ab")
        assertEquals(invalid, result1)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)

        val result2 = viewModel.submitIntent("short inten")
        assertEquals(invalid, result2)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)
    }

    @Test
    fun testViewModelTransitionsQueryAnswer() = runTest {
        val viewModel = LauncherViewModel(classifierOverride = classifier)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)

        val expected = ClassificationResult.QueryAnswer("I can only answer questions when Gemini Nano is available.")
        val result = viewModel.submitIntent("How many litres in 15 gallons")

        assertEquals(expected, result)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)
    }
}
