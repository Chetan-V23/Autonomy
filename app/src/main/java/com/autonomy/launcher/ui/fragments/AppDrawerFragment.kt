package com.autonomy.launcher.ui.fragments

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.autonomy.launcher.R
import com.autonomy.launcher.data.AppInfo
import com.autonomy.launcher.data.AppRepository
import com.autonomy.launcher.data.prefs.SettingsPreferences
import com.autonomy.launcher.ui.LauncherState
import com.autonomy.launcher.ui.LauncherViewModel
import com.autonomy.launcher.ui.adapter.AppListAdapter
import kotlinx.coroutines.launch

class AppDrawerFragment : Fragment() {

    private var allApps: List<AppInfo> = emptyList()
    private var adapter: AppListAdapter? = null
    private var etSearch: EditText? = null
    private val viewModel: LauncherViewModel by activityViewModels()

    private var launcherApps: LauncherApps? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val reloadRunnable = Runnable {
        loadApps()
    }

    private val launcherAppsCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String?, user: UserHandle?) {
            scheduleReload()
        }

        override fun onPackageAdded(packageName: String?, user: UserHandle?) {
            scheduleReload()
        }

        override fun onPackageChanged(packageName: String?, user: UserHandle?) {
            scheduleReload()
        }

        override fun onPackagesAvailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) {
            scheduleReload()
        }

        override fun onPackagesUnavailable(packageNames: Array<out String>?, user: UserHandle?, replacing: Boolean) {
            scheduleReload()
        }
    }

    private fun scheduleReload() {
        mainHandler.removeCallbacks(reloadRunnable)
        mainHandler.postDelayed(reloadRunnable, 300L)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_app_drawer, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val initialPaddingTop = view.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            v.setPadding(v.paddingLeft, initialPaddingTop + statusBarHeight, v.paddingRight, v.paddingBottom)
            insets
        }

        val rvApps = view.findViewById<RecyclerView>(R.id.rvApps)
        val searchView = view.findViewById<EditText>(R.id.etSearch)
        etSearch = searchView

        val appAdapter = AppListAdapter(
            onItemClick = { appInfo ->
                launchApp(appInfo)
            },
            onItemLongClick = { appInfo, anchorView ->
                showAppContextMenu(appInfo, anchorView)
            }
        )
        appAdapter.setWhitelistedPackages(SettingsPreferences.getWhitelistedPackages())
        rvApps.adapter = appAdapter
        rvApps.itemAnimator = null
        adapter = appAdapter

        val lApps = requireContext().getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        launcherApps = lApps
        lApps.registerCallback(launcherAppsCallback)

        loadApps()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    val isLocked = state == LauncherState.LOCKED
                    appAdapter.setLocked(isLocked)
                }
            }
        }

        searchView.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterApps(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun setMenuVisibility(isMenuVisible: Boolean) {
        super.setMenuVisibility(isMenuVisible)
        if (isMenuVisible) {
            etSearch?.let { editText ->
                editText.requestFocus()
                editText.post {
                    val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                    imm?.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT)
                }
            }
        } else {
            etSearch?.let { editText ->
                val imm = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.hideSoftInputFromWindow(editText.windowToken, 0)
            }
        }
    }

    private fun loadApps() {
        if (!isAdded) return
        val repository = AppRepository(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                allApps = repository.getInstalledApps()
                filterApps(etSearch?.text?.toString() ?: "")
            } catch (e: Exception) {
                if (isAdded) {
                    Toast.makeText(requireContext(), "Error loading apps: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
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
            etSearch?.text?.clear()
            filterApps("")

            val lApps = launcherApps ?: (requireContext().getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps)
            lApps.startMainActivity(appInfo.componentName, appInfo.userHandle, null, null)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), "App cannot be launched: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Toast.makeText(requireContext(), "App launch denied: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error launching app: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAppContextMenu(appInfo: AppInfo, anchorView: View) {
        val popup = PopupMenu(requireContext(), anchorView)
        popup.menu.add(0, 1, 0, "Add to Home Screen")
        popup.menu.add(0, 2, 1, "Uninstall")
        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                1 -> {
                    val componentKey = appInfo.componentName.flattenToString()
                    SettingsPreferences.addQuickAccessApp(1, componentKey)
                    Toast.makeText(requireContext(), "Added to Home Screen", Toast.LENGTH_SHORT).show()
                    true
                }
                2 -> {
                    uninstallApp(appInfo)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun uninstallApp(appInfo: AppInfo) {
        try {
            if (appInfo.userHandle == Process.myUserHandle()) {
                val uninstallIntent = Intent(Intent.ACTION_DELETE).apply {
                    data = Uri.parse("package:${appInfo.packageName}")
                }
                startActivity(uninstallIntent)
            } else {
                val lApps = launcherApps ?: (requireContext().getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps)
                lApps.startAppDetailsActivity(appInfo.componentName, appInfo.userHandle, null, null)
            }
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Could not uninstall app: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        adapter?.setWhitelistedPackages(SettingsPreferences.getWhitelistedPackages())
        etSearch?.text?.clear()
        filterApps("")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mainHandler.removeCallbacks(reloadRunnable)
        launcherApps?.unregisterCallback(launcherAppsCallback)
        launcherApps = null
        adapter = null
        etSearch = null
    }
}
