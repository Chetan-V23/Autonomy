package com.autonomy.launcher.ui

import android.Manifest
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.widget.ViewPager2
import com.autonomy.launcher.R
import com.autonomy.launcher.timer.TimerService
import com.autonomy.launcher.ui.adapter.LauncherPagerAdapter
import kotlinx.coroutines.launch

class LauncherActivity : AppCompatActivity() {

    private val TAG = "LauncherActivity"
    private val REQUEST_CODE_POST_NOTIFICATIONS = 101
    private lateinit var viewPager: ViewPager2
    private val viewModel: LauncherViewModel by viewModels()
    private lateinit var emergencyUnlockDetector: EmergencyUnlockDetector

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                Log.d(TAG, "Screen turned off. Locking apps.")
                viewModel.lock()
            }
        }
    }

    private val roleLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { _ ->
            if (isMyselfDefaultLauncher()) {
                Log.d(TAG, "Successfully set as default launcher")
            } else {
                Log.d(TAG, "User cancelled or failed to set default launcher")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WidgetHostManager.init(this)
        setContentView(R.layout.activity_launcher)

        emergencyUnlockDetector = EmergencyUnlockDetector {
            viewModel.unlock()
            Toast.makeText(this, "Emergency unlock activated", Toast.LENGTH_SHORT).show()
            window.decorView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }

        viewPager = findViewById(R.id.viewPager)
        viewPager.adapter = LauncherPagerAdapter(this)
        // Set initial page to IntentEntryFragment (index 1) without animation
        viewPager.setCurrentItem(1, false)

        // Intercept back button to prevent exiting the launcher
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Do nothing: this is the launcher home screen
                Log.d(TAG, "Back button pressed - ignored as this is the home screen")
            }
        })

        // Request default launcher if not already set
        if (!isMyselfDefaultLauncher()) {
            requestDefaultLauncher()
        }

        // Request SYSTEM_ALERT_WINDOW permission if not granted
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }

        // Register receiver for screen off events
        registerReceiver(screenOffReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF))

        // Observe state flow for timer service and locking transitions
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    handleStateChange(state)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        WidgetHostManager.startListening()
    }

    override fun onStop() {
        super.onStop()
        WidgetHostManager.stopListening()
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(screenOffReceiver)
    }

    private fun handleStateChange(state: LauncherState) {
        Log.d(TAG, "handleStateChange: $state")
        when (state) {
            LauncherState.TIMED_UNLOCK -> {
                // Request POST_NOTIFICATIONS permission if needed on Android 13+
                checkAndRequestNotificationsPermission()

                // Start foreground service
                val serviceIntent = Intent(this, TimerService::class.java)
                ContextCompat.startForegroundService(this, serviceIntent)
            }
            LauncherState.LOCKED, LauncherState.UNLOCKED -> {
                // Stop service on Lock or standard full Unlock
                val serviceIntent = Intent(this, TimerService::class.java)
                stopService(serviceIntent)
            }
        }
    }

    private fun checkAndRequestNotificationsPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_CODE_POST_NOTIFICATIONS
                )
            }
        }
    }

    private fun isMyselfDefaultLauncher(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolveInfo?.activityInfo?.packageName == packageName
    }

    private fun requestDefaultLauncher() {
        val roleManager = getSystemService(RoleManager::class.java)
        if (roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
            if (!roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                roleLauncher.launch(intent)
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        Log.d(TAG, "onNewIntent called with intent: $intent")
        val timerExpired = intent?.getBooleanExtra(TimerService.EXTRA_TIMER_EXPIRED, false) ?: false
        if (timerExpired) {
            Log.d(TAG, "Timer expired! Resetting state to LOCKED.")
            viewModel.lock()
        }
        // Reset ViewPager to the IntentEntryFragment (index 1) without animation
        if (::viewPager.isInitialized) {
            viewPager.setCurrentItem(1, false)
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        emergencyUnlockDetector.onTouchEvent(ev)
        return super.dispatchTouchEvent(ev)
    }
}
