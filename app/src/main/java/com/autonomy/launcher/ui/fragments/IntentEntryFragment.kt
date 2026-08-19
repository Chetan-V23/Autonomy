package com.autonomy.launcher.ui.fragments

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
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
import androidx.activity.OnBackPressedCallback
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
import com.autonomy.launcher.data.WidgetCellEntry
import com.autonomy.launcher.data.prefs.SettingsPreferences
import com.autonomy.launcher.llm.ClassificationResult
import com.autonomy.launcher.llm.ClassificationType
import com.autonomy.launcher.ui.CellLayout
import com.autonomy.launcher.ui.CellLayoutParams
import com.autonomy.launcher.ui.LauncherAppWidgetHostView
import com.autonomy.launcher.ui.LauncherState
import com.autonomy.launcher.ui.LauncherViewModel
import com.autonomy.launcher.ui.ResizeFrame
import com.autonomy.launcher.ui.WidgetGridHelper
import com.autonomy.launcher.ui.WidgetHostManager
import com.autonomy.launcher.ui.dialogs.HomeScreenCustomizeSheet
import com.autonomy.launcher.ui.dialogs.WidgetPickerBottomSheet
import kotlinx.coroutines.launch

class IntentEntryFragment : Fragment() {

    private val screenIndex = 1
    private val viewModel: LauncherViewModel by activityViewModels()

    private lateinit var widgetCellLayout: CellLayout
    private lateinit var quickAccessContainer: LinearLayout
    private lateinit var etIntention: EditText
    private lateinit var btnSubmit: Button

    private var activeResizeFrame: ResizeFrame? = null
    private var resizeBackCallback: OnBackPressedCallback? = null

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

        widgetCellLayout = view.findViewById(R.id.widgetCellLayout)
        quickAccessContainer = view.findViewById(R.id.quickAccessContainer)
        etIntention = view.findViewById(R.id.etIntention)
        btnSubmit = view.findViewById(R.id.btnSubmit)

        val rootLayout = view.findViewById<View>(R.id.rootLayout)
        val svWidgets = view.findViewById<View>(R.id.svWidgets)

        val longClickListener = View.OnLongClickListener {
            if (activeResizeFrame != null) {
                activeResizeFrame?.detach()
                activeResizeFrame = null
                resizeBackCallback?.remove()
                resizeBackCallback = null
            } else {
                showCustomizeSheet()
            }
            true
        }

        view.setOnLongClickListener(longClickListener)
        rootLayout.setOnLongClickListener(longClickListener)
        svWidgets.setOnLongClickListener(longClickListener)
        widgetCellLayout.setOnLongClickListener(longClickListener)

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
        loadWidgetsIfNeeded()
        loadQuickAccessIcons()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        activeResizeFrame?.detach()
        activeResizeFrame = null
        resizeBackCallback?.remove()
        resizeBackCallback = null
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

        val defaultSpans = WidgetGridHelper.getDefaultSpans(providerInfo)
        val density = resources.displayMetrics.density
        val cellWidthPx = widgetCellLayout.cellWidthPx
        val cellHeightPx = widgetCellLayout.cellHeightPx
        val widthDp = if (density > 0 && cellWidthPx > 0) ((defaultSpans.first * cellWidthPx) / density).toInt() else defaultSpans.first * 80
        val heightDp = if (density > 0 && cellHeightPx > 0) ((defaultSpans.second * cellHeightPx) / density).toInt() else defaultSpans.second * 80
        val options = android.os.Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, heightDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, heightDp)
        }

        val canBind = appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, providerInfo.provider, options)
        if (canBind) {
            checkConfigureOrAdd(appWidgetId, providerInfo)
        } else {
            val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, providerInfo.provider)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS, options)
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
        val defaultSpan = WidgetGridHelper.getDefaultSpans(info)
        val pos = widgetCellLayout.findFirstAvailable(defaultSpan.first, defaultSpan.second)
        val entry = WidgetCellEntry(appWidgetId, pos.first, pos.second, defaultSpan.first, defaultSpan.second)
        createAndAddWidgetView(entry, info)
        SettingsPreferences.addWidgetCellEntry(screenIndex, entry)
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

    private fun createAndAddWidgetView(entry: WidgetCellEntry, info: AppWidgetProviderInfo) {
        val hostView = WidgetHostManager.createView(requireContext(), entry.id, info)
        val lp = CellLayoutParams(entry.cellX, entry.cellY, entry.spanX, entry.spanY, entry.id)
        hostView.layoutParams = lp
        widgetCellLayout.markOccupied(entry.cellX, entry.cellY, entry.spanX, entry.spanY, entry.id)

        val minSpans = WidgetGridHelper.getMinSpans(info)
        val onLongClickAction = {
            val currentLp = hostView.layoutParams as? CellLayoutParams
            val currentEntry = if (currentLp != null) {
                WidgetCellEntry(entry.id, currentLp.cellX, currentLp.cellY, currentLp.spanX, currentLp.spanY)
            } else {
                entry
            }
            enterResizeMode(entry.id, hostView, currentEntry, minSpans)
        }

        (hostView as? LauncherAppWidgetHostView)?.setOnWidgetLongClickListener {
            onLongClickAction()
        }
        hostView.setOnLongClickListener {
            onLongClickAction()
            true
        }

        widgetCellLayout.addView(hostView)
        hostView.post {
            if (isAdded) {
                WidgetGridHelper.updateWidgetSize(
                    requireContext(),
                    entry.id,
                    hostView,
                    entry.spanX,
                    entry.spanY,
                    widgetCellLayout.cellWidthPx,
                    widgetCellLayout.cellHeightPx,
                    resources.displayMetrics.density
                )
            }
        }
    }

    private fun enterResizeMode(
        appWidgetId: Int,
        hostView: View,
        entry: WidgetCellEntry,
        minSpans: Pair<Int, Int>
    ) {
        activeResizeFrame?.detach()
        resizeBackCallback?.remove()

        val frame = ResizeFrame(requireContext())
        frame.onResizeCommitted = { id, newCellX, newCellY, newSpanX, newSpanY ->
            val lp = hostView.layoutParams as? CellLayoutParams
            if (lp != null) {
                widgetCellLayout.clearOccupied(lp.cellX, lp.cellY, lp.spanX, lp.spanY)
                lp.cellX = newCellX
                lp.cellY = newCellY
                lp.spanX = newSpanX
                lp.spanY = newSpanY
                widgetCellLayout.markOccupied(newCellX, newCellY, newSpanX, newSpanY, id)
                widgetCellLayout.requestLayout()
                WidgetGridHelper.updateWidgetSize(
                    requireContext(),
                    id,
                    hostView as AppWidgetHostView,
                    newSpanX,
                    newSpanY,
                    widgetCellLayout.cellWidthPx,
                    widgetCellLayout.cellHeightPx,
                    resources.displayMetrics.density
                )
                SettingsPreferences.updateWidgetCellEntry(screenIndex, id, newCellX, newCellY, newSpanX, newSpanY)
            }
        }
        frame.onRemoveRequested = { id, view ->
            showRemoveWidgetDialog(id, view)
        }
        frame.onDismiss = {
            activeResizeFrame = null
            resizeBackCallback?.remove()
            resizeBackCallback = null
        }

        val backCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                activeResizeFrame?.detach()
                activeResizeFrame = null
                remove()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backCallback)
        resizeBackCallback = backCallback

        frame.attachTo(
            parentLayout = widgetCellLayout,
            targetView = hostView,
            targetWidgetId = appWidgetId,
            cellX = entry.cellX,
            cellY = entry.cellY,
            spanX = entry.spanX,
            spanY = entry.spanY,
            minSpanX = minSpans.first,
            minSpanY = minSpans.second
        )
        activeResizeFrame = frame
    }

    private fun showRemoveWidgetDialog(appWidgetId: Int, view: View) {
        AlertDialog.Builder(requireContext())
            .setTitle("Remove widget")
            .setMessage("Remove this widget from the screen?")
            .setPositiveButton("Remove") { _, _ ->
                activeResizeFrame?.detach()
                activeResizeFrame = null
                resizeBackCallback?.remove()
                resizeBackCallback = null

                val lp = view.layoutParams as? CellLayoutParams
                if (lp != null) {
                    widgetCellLayout.clearOccupied(lp.cellX, lp.cellY, lp.spanX, lp.spanY)
                }
                WidgetHostManager.deleteId(appWidgetId)
                SettingsPreferences.removeWidgetCellEntry(screenIndex, appWidgetId)
                widgetCellLayout.removeView(view)
                widgetCellLayout.requestLayout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadWidgetsIfNeeded() {
        val currentEntries = SettingsPreferences.getWidgetCellEntries(screenIndex)
        val currentWidgetIds = mutableListOf<Int>()
        for (i in 0 until widgetCellLayout.childCount) {
            val child = widgetCellLayout.getChildAt(i)
            val lp = child.layoutParams as? CellLayoutParams
            if (lp != null && lp.widgetId != -1) {
                currentWidgetIds.add(lp.widgetId)
            }
        }
        val savedWidgetIds = currentEntries.map { it.id }
        if (currentWidgetIds != savedWidgetIds) {
            loadWidgets()
        }
    }

    private fun loadWidgets() {
        activeResizeFrame?.detach()
        activeResizeFrame = null
        resizeBackCallback?.remove()
        resizeBackCallback = null

        widgetCellLayout.removeAllViews()
        widgetCellLayout.clearAllOccupied()
        val appWidgetManager = AppWidgetManager.getInstance(requireContext())
        val entries = SettingsPreferences.getWidgetCellEntries(screenIndex)
        for (entry in entries) {
            val info = appWidgetManager.getAppWidgetInfo(entry.id)
            if (info != null) {
                createAndAddWidgetView(entry, info)
            } else {
                SettingsPreferences.removeWidgetCellEntry(screenIndex, entry.id)
                WidgetHostManager.deleteId(entry.id)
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
