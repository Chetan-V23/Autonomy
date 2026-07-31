package com.autonomy.launcher.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.autonomy.launcher.AutonomyApplication
import com.autonomy.launcher.data.db.UsageEventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StatsViewModel(
    private val repository: UsageEventRepository? = null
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

    data class UiState(
        val chartData: List<Pair<String, Int>> = emptyList(),
        val dailyAverage: Double = 0.0,
        val totalUnlocks: Int = 0
    )

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun loadStats(days: Int = 10) {
        viewModelScope.launch {
            val repo = eventRepository ?: return@launch
            val dailyUnlocks = repo.getDailyUnlocks(days)
            val total = repo.getTotalUnlocks(days)
            
            val activeDays = repo.getActiveDays(days)
            val avg = if (activeDays > 0) total.toDouble() / activeDays else 0.0
            
            _uiState.value = UiState(
                chartData = dailyUnlocks,
                dailyAverage = avg,
                totalUnlocks = total
            )
        }
    }
}
