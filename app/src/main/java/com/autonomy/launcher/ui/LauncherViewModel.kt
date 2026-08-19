package com.autonomy.launcher.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

import com.autonomy.launcher.AutonomyApplication
import com.autonomy.launcher.data.db.UsageEventRepository
import com.autonomy.launcher.data.db.UsageEventType
import com.autonomy.launcher.llm.ClassificationResult
import com.autonomy.launcher.llm.ClassificationType
import com.autonomy.launcher.llm.FakeClassifier
import com.autonomy.launcher.llm.GeminiNanoClassifier
import com.autonomy.launcher.llm.IntentClassifier

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class LauncherViewModel(
    private val repository: UsageEventRepository? = null,
    private val classifierOverride: IntentClassifier? = null
) : ViewModel() {

    private val eventRepository: UsageEventRepository? by lazy {
        repository ?: run {
            try {
                AutonomyApplication.instance.repository
            } catch (e: Exception) {
                null
            }
        }
    }

    private val classifier: IntentClassifier = classifierOverride ?: GeminiNanoClassifier(FakeClassifier())

    private val _state = MutableStateFlow(LauncherState.LOCKED)
    val state: StateFlow<LauncherState> = _state.asStateFlow()

    private val _unlocksToday = MutableStateFlow(0)
    val unlocksToday: StateFlow<Int> = _unlocksToday.asStateFlow()

    init {
        loadUnlocksToday()
    }

    fun loadUnlocksToday() {
        viewModelScope.launch {
            val repo = eventRepository ?: return@launch
            _unlocksToday.value = repo.getTotalUnlocks(1)
        }
    }

    suspend fun submitIntent(text: String): ClassificationResult {
        val result = classifier.classify(text)
        when (result) {
            is ClassificationResult.Classification -> {
                if (text.isNotBlank()) {
                    eventRepository?.recordEvent(UsageEventType.SUBMISSION)
                }
                when (result.type) {
                    ClassificationType.PRODUCTIVE, ClassificationType.ROUTINE -> {
                        unlock()
                        eventRepository?.recordEvent(UsageEventType.UNLOCK)
                        loadUnlocksToday()
                    }
                    ClassificationType.UNPRODUCTIVE -> {
                        timedUnlock()
                        eventRepository?.recordEvent(UsageEventType.UNLOCK)
                        eventRepository?.recordEvent(UsageEventType.UNPRODUCTIVE_JUDGMENT)
                        loadUnlocksToday()
                    }
                    ClassificationType.INVALID -> {
                        lock()
                    }
                }
            }
            is ClassificationResult.QueryAnswer -> {
                // No state change, no events recorded
            }
        }
        return result
    }

    fun unlock() {
        _state.value = LauncherState.UNLOCKED
    }

    fun timedUnlock() {
        _state.value = LauncherState.TIMED_UNLOCK
    }

    fun lock() {
        _state.value = LauncherState.LOCKED
    }
}
