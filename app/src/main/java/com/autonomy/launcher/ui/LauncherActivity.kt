package com.autonomy.launcher.ui

import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.autonomy.launcher.R
import com.autonomy.launcher.ui.adapter.LauncherPagerAdapter

class LauncherActivity : AppCompatActivity() {

    private val TAG = "LauncherActivity"
    private lateinit var viewPager: ViewPager2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_launcher)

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
                startActivity(intent)
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        Log.d(TAG, "onNewIntent called with intent: $intent")
        // Reset ViewPager to the IntentEntryFragment (index 1) without animation
        if (::viewPager.isInitialized) {
            viewPager.setCurrentItem(1, false)
        }
    }
}
