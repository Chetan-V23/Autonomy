package com.autonomy.launcher.ui.fragments

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.content.res.Resources
import android.os.Bundle
import android.os.Process
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.autonomy.launcher.R
import com.autonomy.launcher.data.prefs.SettingsPreferences
import com.autonomy.launcher.llm.ClassificationResult
import com.autonomy.launcher.llm.ClassificationType
import com.autonomy.launcher.ui.LauncherAppWidgetHostView
import com.autonomy.launcher.ui.LauncherState
import com.autonomy.launcher.ui.LauncherViewModel
import com.autonomy.launcher.ui.WidgetHostManager
import com.autonomy.launcher.ui.dialogs.HomeScreenCustomizeSheet
import com.autonomy.launcher.ui.dialogs.WidgetPickerBottomSheet
import kotlinx.coroutines.launch

class IntentEntryFragment : Fragment() {

    private val screenIndex = 1
    private val viewModel: LauncherViewModel by activityViewModels()

    private lateinit var widgetContainer: LinearLayout
    private lateinit var quickAccessContainer: LinearLayout
    private lateinit var etIntention: EditText
    private lateinit var btnSubmit: Button

    private var pendingWidgetId: Int = -1
    private var pendingProviderInfo: AppWidgetProviderInfo? = null

    private val widgetBindLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val id = pendingWidgetId
                val info = pendingProviderInfo
                if (id != -1 && info != null) {
                    checkConfigureOrAdd(id, info)
                }
            } else {
                cleanupPendingWidget()
            }
        }

    private val widgetConfigLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val id = pendingWidgetId
                val info = pendingProviderInfo
                if (id != -1 && info != null) {
                    completeAddWidget(id, info)
                }
            } else {
                cleanupPendingWidget()
            }
        }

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

        widgetContainer = view.findViewById(R.id.widgetContainer)
        quickAccessContainer = view.findViewById(R.id.quickAccessContainer)
        etIntention = view.findViewById(R.id.etIntention)
        btnSubmit = view.findViewById(R.id.btnSubmit)

        val rootLayout = view.findViewById<View>(R.id.rootLayout)
        val svWidgets = view.findViewById<View>(R.id.svWidgets)

        val longClickListener = View.OnLongClickListener {
            showCustomizeSheet()
            true
        }

        view.setOnLongClickListener(longClickListener)
        rootLayout.setOnLongClickListener(longClickListener)
        svWidgets.setOnLongClickListener(longClickListener)
        widgetContainer.setOnLongClickListener(longClickListener)

        btnSubmit.setOnClickListener {
            val intention = etIntention.text.toString().trim()
            if (intention.isNotEmpty()) {
                viewLifecycleOwner.lifecycleScope.launch {
                    val result = viewModel.submitIntent(intention)
                    when (result) {
                        is ClassificationResult.Classification -> {
                            when (result.type) {
                                ClassificationType.PRODUCTIVE -> {
                                    Toast.makeText(requireContext(), "✓ Productive — apps unlocked", Toast.LENGTH_SHORT).show()
                                }
                                ClassificationType.ROUTINE -> {
                                    Toast.makeText(requireContext(), "✓ Routine — apps unlocked", Toast.LENGTH_SHORT).show()
                                }
                                ClassificationType.UNPRODUCTIVE -> {
                                    val durationMinutes = SettingsPreferences.getTimerDurationMinutes()
                                    Toast.makeText(requireContext(), "⏱ Unproductive — $durationMinutes min timer", Toast.LENGTH_SHORT).show()
                                }
                                ClassificationType.INVALID -> {
                                    Toast.makeText(requireContext(), "✗ Try again with a clearer intention", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        is ClassificationResult.QueryAnswer -> {
                            AlertDialog.Builder(requireContext())
                                .setTitle("Answer")
                                .setMessage(result.answer)
                                .setPositiveButton("Dismiss", null)
                                .show()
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
                viewModel.state.collect {
                    loadQuickAccessIcons()
                }
            }
        }

        loadWidgets()
        loadQuickAccessIcons()
    }

    override fun onResume() {
        super.onResume()
        loadWidgets()
        loadQuickAccessIcons()
    }

    private fun showCustomizeSheet() {
        val sheet = HomeScreenCustomizeSheet.newInstance(
            onWidgetsClicked = {
                startAddWidgetFlow()
            },
            onWallpaperClicked = {
                try {
                    startActivity(Intent(Intent.ACTION_SET_WALLPAPER))
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Could not open wallpaper picker", Toast.LENGTH_SHORT).show()
                }
            }
        )
        sheet.show(parentFragmentManager, HomeScreenCustomizeSheet.TAG)
    }

    private fun startAddWidgetFlow() {
        val sheet = WidgetPickerBottomSheet.newInstance { providerInfo ->
            onWidgetSelected(providerInfo)
        }
        sheet.show(parentFragmentManager, WidgetPickerBottomSheet.TAG)
    }

    private fun onWidgetSelected(providerInfo: AppWidgetProviderInfo) {
        val appWidgetManager = AppWidgetManager.getInstance(requireContext())
        val appWidgetId = WidgetHostManager.allocateId()
        if (appWidgetId == -1) {
            Toast.makeText(requireContext(), "Could not allocate widget", Toast.LENGTH_SHORT).show()
            return
        }
        pendingWidgetId = appWidgetId
        pendingProviderInfo = providerInfo

        val canBind = appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, providerInfo.provider)
        if (canBind) {
            checkConfigureOrAdd(appWidgetId, providerInfo)
        } else {
            val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, providerInfo.provider)
            }
            widgetBindLauncher.launch(bindIntent)
        }
    }

    private fun checkConfigureOrAdd(appWidgetId: Int, info: AppWidgetProviderInfo) {
        if (info.configure != null) {
            val configIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                component = info.configure
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            pendingWidgetId = appWidgetId
            pendingProviderInfo = info
            widgetConfigLauncher.launch(configIntent)
        } else {
            completeAddWidget(appWidgetId, info)
        }
    }

    private fun completeAddWidget(appWidgetId: Int, info: AppWidgetProviderInfo) {
        createAndAddWidgetView(appWidgetId, info)
        SettingsPreferences.addWidgetId(screenIndex, appWidgetId)
        pendingWidgetId = -1
        pendingProviderInfo = null
    }

    private fun cleanupPendingWidget() {
        if (pendingWidgetId != -1) {
            WidgetHostManager.deleteId(pendingWidgetId)
            pendingWidgetId = -1
            pendingProviderInfo = null
        }
    }

    private fun createAndAddWidgetView(appWidgetId: Int, info: AppWidgetProviderInfo) {
        val hostView = WidgetHostManager.createView(requireContext(), appWidgetId, info)
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            val margin = (14 * Resources.getSystem().displayMetrics.density).toInt()
            setMargins(0, margin, 0, margin)
        }
        hostView.layoutParams = lp
        (hostView as? LauncherAppWidgetHostView)?.setOnWidgetLongClickListener {
            showRemoveWidgetDialog(appWidgetId, hostView)
        }
        hostView.setOnLongClickListener {
            showRemoveWidgetDialog(appWidgetId, hostView)
            true
        }
        widgetContainer.addView(hostView)
    }

    private fun showRemoveWidgetDialog(appWidgetId: Int, view: View) {
        AlertDialog.Builder(requireContext())
            .setTitle("Remove widget")
            .setMessage("Remove this widget from the home screen?")
            .setPositiveButton("Remove") { _, _ ->
                WidgetHostManager.deleteId(appWidgetId)
                SettingsPreferences.removeWidgetId(screenIndex, appWidgetId)
                widgetContainer.removeView(view)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadWidgets() {
        widgetContainer.removeAllViews()
        val appWidgetManager = AppWidgetManager.getInstance(requireContext())
        val ids = SettingsPreferences.getWidgetIds(screenIndex)
        for (id in ids) {
            val info = appWidgetManager.getAppWidgetInfo(id)
            if (info != null) {
                createAndAddWidgetView(id, info)
            } else {
                SettingsPreferences.removeWidgetId(screenIndex, id)
                WidgetHostManager.deleteId(id)
            }
        }
    }

    private fun loadQuickAccessIcons() {
        if (!isAdded) return
        quickAccessContainer.removeAllViews()
        val pm = requireContext().packageManager
        val launcherApps = requireContext().getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
        val savedKeys = SettingsPreferences.getQuickAccessApps(screenIndex)
        val whitelistedPackages = SettingsPreferences.getWhitelistedPackages()
        val isLocked = viewModel.state.value == LauncherState.LOCKED
        val density = resources.displayMetrics.density
        val iconSizePx = (56 * density).toInt()
        val marginPx = (10 * density).toInt()

        for (key in savedKeys) {
            val componentName = ComponentName.unflattenFromString(key)
            if (componentName == null) {
                SettingsPreferences.removeQuickAccessApp(screenIndex, key)
                continue
            }
            try {
                val activityInfo = pm.getActivityInfo(componentName, 0)
                val iconDrawable = activityInfo.loadIcon(pm)
                val isWhitelisted = componentName.packageName in whitelistedPackages
                val effectiveLocked = isLocked && !isWhitelisted

                val imageView = ImageView(requireContext()).apply {
                    layoutParams = LinearLayout.LayoutParams(iconSizePx, iconSizePx).apply {
                        setMargins(marginPx, 0, marginPx, 0)
                    }
                    setImageDrawable(iconDrawable)
                    contentDescription = activityInfo.loadLabel(pm)
                    alpha = if (effectiveLocked) 0.4f else 1.0f
                    isClickable = true
                    isFocusable = true
                    val typedValue = TypedValue()
                    requireContext().theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, typedValue, true)
                    setBackgroundResource(typedValue.resourceId)
                    setOnClickListener {
                        if (!effectiveLocked) {
                            try {
                                val launchIntent = pm.getLaunchIntentForPackage(componentName.packageName)
                                if (launchIntent != null) {
                                    startActivity(launchIntent)
                                } else {
                                    launcherApps.startMainActivity(componentName, Process.myUserHandle(), null, null)
                                }
                            } catch (e: Exception) {
                                Toast.makeText(requireContext(), "Could not launch app", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    setOnLongClickListener {
                        showRemoveQuickAccessDialog(key, this)
                        true
                    }
                }
                quickAccessContainer.addView(imageView)
            } catch (e: PackageManager.NameNotFoundException) {
                SettingsPreferences.removeQuickAccessApp(screenIndex, key)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    private fun showRemoveQuickAccessDialog(componentKey: String, iconView: View) {
        AlertDialog.Builder(requireContext())
            .setTitle("Remove shortcut")
            .setMessage("Remove this app shortcut from the home screen?")
            .setPositiveButton("Remove") { _, _ ->
                SettingsPreferences.removeQuickAccessApp(screenIndex, componentKey)
                quickAccessContainer.removeView(iconView)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
