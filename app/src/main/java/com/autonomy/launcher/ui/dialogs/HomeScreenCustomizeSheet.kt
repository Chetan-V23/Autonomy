package com.autonomy.launcher.ui.dialogs

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.autonomy.launcher.R
import com.autonomy.launcher.ui.SettingsActivity
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class HomeScreenCustomizeSheet : BottomSheetDialogFragment() {

    private var onWidgetsClickListener: (() -> Unit)? = null
    private var onWallpaperClickListener: (() -> Unit)? = null

    fun setOnWidgetsClickListener(listener: () -> Unit) {
        this.onWidgetsClickListener = listener
    }

    fun setOnWallpaperClickListener(listener: () -> Unit) {
        this.onWallpaperClickListener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_home_customize, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.optionWallpaper).setOnClickListener {
            dismiss()
            if (onWallpaperClickListener != null) {
                onWallpaperClickListener?.invoke()
            } else {
                try {
                    val intent = Intent(Intent.ACTION_SET_WALLPAPER)
                    startActivity(Intent.createChooser(intent, "Select Wallpaper"))
                } catch (e: Exception) {
                    // Fallback
                }
            }
        }

        view.findViewById<View>(R.id.optionWidgets).setOnClickListener {
            dismiss()
            onWidgetsClickListener?.invoke()
        }

        view.findViewById<View>(R.id.optionSettings).setOnClickListener {
            dismiss()
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }
    }

    companion object {
        const val TAG = "HomeScreenCustomizeSheet"

        fun newInstance(
            onWidgetsClicked: () -> Unit,
            onWallpaperClicked: (() -> Unit)? = null
        ): HomeScreenCustomizeSheet {
            val sheet = HomeScreenCustomizeSheet()
            sheet.setOnWidgetsClickListener(onWidgetsClicked)
            if (onWallpaperClicked != null) {
                sheet.setOnWallpaperClickListener(onWallpaperClicked)
            }
            return sheet
        }
    }
}
