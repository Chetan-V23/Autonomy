package com.autonomy.launcher.llm

import com.autonomy.launcher.ui.LauncherState
import com.autonomy.launcher.ui.LauncherViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before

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
        assertEquals(ClassificationResult.PRODUCTIVE, result)
    }

    @Test
    fun testUnproductiveIntents() = runTest {
        val result = classifier.classify("I want to scroll instagram")
        assertEquals(ClassificationResult.UNPRODUCTIVE, result)
    }

    @Test
    fun testInvalidIntentsTooShort() = runTest {
        // Less than 12 characters is invalid
        assertEquals(ClassificationResult.INVALID, classifier.classify("ab"))
        assertEquals(ClassificationResult.INVALID, classifier.classify("email"))
        assertEquals(ClassificationResult.INVALID, classifier.classify("work"))
        assertEquals(ClassificationResult.INVALID, classifier.classify("scroll"))
        assertEquals(ClassificationResult.INVALID, classifier.classify("short inten"))
    }

    @Test
    fun testAmbiguousIntentsDefaultToProductive() = runTest {
        val result = classifier.classify("I want to do something")
        assertEquals(ClassificationResult.PRODUCTIVE, result)
    }

    @Test
    fun testViewModelTransitionsProductive() = runTest {
        val viewModel = LauncherViewModel(classifierOverride = classifier)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)

        val result = viewModel.submitIntent("I want to check my email")
        assertEquals(ClassificationResult.PRODUCTIVE, result)
        assertEquals(LauncherState.UNLOCKED, viewModel.state.value)
    }

    @Test
    fun testViewModelTransitionsUnproductive() = runTest {
        val viewModel = LauncherViewModel(classifierOverride = classifier)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)

        val result = viewModel.submitIntent("I want to scroll instagram")
        assertEquals(ClassificationResult.UNPRODUCTIVE, result)
        assertEquals(LauncherState.TIMED_UNLOCK, viewModel.state.value)
    }

    @Test
    fun testViewModelTransitionsInvalid() = runTest {
        val viewModel = LauncherViewModel(classifierOverride = classifier)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)

        // "ab" (length 2) is invalid
        val result1 = viewModel.submitIntent("ab")
        assertEquals(ClassificationResult.INVALID, result1)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)

        // "short inten" (length 11) is invalid
        val result2 = viewModel.submitIntent("short inten")
        assertEquals(ClassificationResult.INVALID, result2)
        assertEquals(LauncherState.LOCKED, viewModel.state.value)
    }
}
