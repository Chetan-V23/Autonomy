package com.autonomy.launcher.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import com.autonomy.launcher.llm.ClassificationResult
import android.content.Intent
import android.widget.ImageButton
import com.autonomy.launcher.R
import com.autonomy.launcher.ui.LauncherViewModel
import com.autonomy.launcher.ui.SettingsActivity

class IntentEntryFragment : Fragment() {

    private val viewModel: LauncherViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_intent_entry, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val initialPaddingTop = view.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            v.setPadding(v.paddingLeft, initialPaddingTop + statusBarHeight, v.paddingRight, v.paddingBottom)
            insets
        }

        val etIntention = view.findViewById<EditText>(R.id.etIntention)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmit)
        val tvUnlocksCount = view.findViewById<TextView>(R.id.tvUnlocksCount)
        val btnHelp = view.findViewById<ImageButton>(R.id.btnHelp)

        btnHelp.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }

        btnSubmit.setOnClickListener {
            val intention = etIntention.text.toString().trim()
            if (intention.isNotEmpty()) {
                viewLifecycleOwner.lifecycleScope.launch {
                    val result = viewModel.submitIntent(intention)
                    when (result) {
                        ClassificationResult.PRODUCTIVE -> {
                            Toast.makeText(requireContext(), "✓ Productive — apps unlocked", Toast.LENGTH_SHORT).show()
                        }
                        ClassificationResult.UNPRODUCTIVE -> {
                            Toast.makeText(requireContext(), "⏱ Unproductive — 10 min timer", Toast.LENGTH_SHORT).show()
                        }
                        ClassificationResult.INVALID -> {
                            Toast.makeText(requireContext(), "✗ Try again with a clearer intention", Toast.LENGTH_SHORT).show()
                        }
                    }
                    etIntention.text.clear()
                }
            } else {
                Toast.makeText(requireContext(), "Please enter your intention", Toast.LENGTH_SHORT).show()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.unlocksToday.collect { count ->
                    tvUnlocksCount.text = "Unlocks today: $count"
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadUnlocksToday()
    }
}
