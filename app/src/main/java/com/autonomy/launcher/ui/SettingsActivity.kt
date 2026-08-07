package com.autonomy.launcher.ui

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.autonomy.launcher.R
import com.autonomy.launcher.data.AppRepository
import com.autonomy.launcher.data.prefs.SettingsPreferences
import com.autonomy.launcher.ui.dialogs.WhitelistPickerDialog
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private val durationOptions = listOf(2, 3, 5, 10, 15)
    private val durationLabels = listOf("2 min", "3 min", "5 min", "10 min", "15 min")

    private lateinit var spinnerTimerDuration: Spinner
    private lateinit var tileAddWhitelist: View
    private lateinit var llWhitelistedIcons: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        spinnerTimerDuration = findViewById(R.id.spinnerTimerDuration)
        tileAddWhitelist = findViewById(R.id.tileAddWhitelist)
        llWhitelistedIcons = findViewById(R.id.llWhitelistedIcons)

        setupSpinner()
        setupWhitelistTile()
        populateWhitelistedApps()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            durationLabels
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTimerDuration.adapter = adapter

        val currentMinutes = SettingsPreferences.getTimerDurationMinutes()
        val initialPosition = durationOptions.indexOf(currentMinutes).let { if (it >= 0) it else 3 }
        spinnerTimerDuration.setSelection(initialPosition, false)

        spinnerTimerDuration.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedMinutes = durationOptions[position]
                SettingsPreferences.setTimerDurationMinutes(selectedMinutes)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupWhitelistTile() {
        tileAddWhitelist.setOnClickListener {
            val dialog = WhitelistPickerDialog.newInstance()
            dialog.onDismissCallback = {
                populateWhitelistedApps()
            }
            dialog.show(supportFragmentManager, WhitelistPickerDialog.TAG)
        }
    }

    private fun populateWhitelistedApps() {
        lifecycleScope.launch {
            val whitelistedPackages = SettingsPreferences.getWhitelistedPackages()
            val repository = AppRepository(this@SettingsActivity)
            val allApps = repository.getInstalledApps()

            val whitelistedApps = allApps.filter { it.packageName in whitelistedPackages }
                .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })

            llWhitelistedIcons.removeAllViews()

            val iconSizeDp = 48
            val density = resources.displayMetrics.density
            val sizePx = (iconSizeDp * density).toInt()
            val marginPx = (8 * density).toInt()

            for (app in whitelistedApps) {
                val imageView = ImageView(this@SettingsActivity).apply {
                    layoutParams = LinearLayout.LayoutParams(sizePx, sizePx).apply {
                        setMargins(marginPx, 0, marginPx, 0)
                    }
                    setImageDrawable(app.icon)
                    contentDescription = app.label
                }
                llWhitelistedIcons.addView(imageView)
            }
        }
    }
}
