package com.autonomy.launcher.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.autonomy.launcher.R
import com.autonomy.launcher.ui.StatsViewModel
import com.autonomy.launcher.ui.views.BarChartView
import kotlinx.coroutines.launch
import java.util.Locale

class StatsFragment : Fragment() {

    private val viewModel: StatsViewModel by viewModels()

    private lateinit var barChartView: BarChartView
    private lateinit var tvDailyAverage: TextView
    private lateinit var tvTotalUnlocks: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val initialPaddingTop = view.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            v.setPadding(v.paddingLeft, initialPaddingTop + statusBarHeight, v.paddingRight, v.paddingBottom)
            insets
        }

        barChartView = view.findViewById(R.id.barChartView)
        tvDailyAverage = view.findViewById(R.id.tvDailyAverage)
        tvTotalUnlocks = view.findViewById(R.id.tvTotalUnlocks)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    barChartView.setData(state.chartData)
                    tvDailyAverage.text = String.format(Locale.US, "%.1f unlocks", state.dailyAverage)
                    tvTotalUnlocks.text = state.totalUnlocks.toString()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Reload stats every time fragment is visible/resumed
        viewModel.loadStats(10)
    }
}
