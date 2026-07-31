package com.autonomy.launcher.ui.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.autonomy.launcher.R
import com.autonomy.launcher.data.AppInfo
import com.autonomy.launcher.data.AppRepository
import com.autonomy.launcher.ui.LauncherState
import com.autonomy.launcher.ui.LauncherViewModel
import com.autonomy.launcher.ui.adapter.AppListAdapter
import kotlinx.coroutines.launch

class AppDrawerFragment : Fragment() {

    private var allApps: List<AppInfo> = emptyList()
    private var adapter: AppListAdapter? = null
    private val viewModel: LauncherViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_app_drawer, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvApps = view.findViewById<RecyclerView>(R.id.rvApps)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)

        val appAdapter = AppListAdapter { appInfo ->
            launchApp(appInfo)
        }
        rvApps.adapter = appAdapter
        rvApps.itemAnimator = null
        adapter = appAdapter

        val repository = AppRepository(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                allApps = repository.getInstalledApps()
                filterApps(etSearch.text.toString())
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error loading apps: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    val isLocked = state == LauncherState.LOCKED
                    appAdapter.setLocked(isLocked)
                }
            }
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterApps(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterApps(query: String) {
        val currentAdapter = adapter ?: return
        if (query.isEmpty()) {
            currentAdapter.submitList(allApps)
        } else {
            val filtered = allApps.filter {
                it.label.contains(query, ignoreCase = true)
            }
            currentAdapter.submitList(filtered)
        }
    }

    private fun launchApp(appInfo: AppInfo) {
        try {
            val pm = requireContext().packageManager
            val launchIntent = pm.getLaunchIntentForPackage(appInfo.packageName)
            if (launchIntent != null) {
                startActivity(launchIntent)
            } else {
                Toast.makeText(requireContext(), "App cannot be launched", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error launching app: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        adapter = null
    }
}
