package com.autonomy.launcher.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.autonomy.launcher.ui.fragments.AppDrawerFragment
import com.autonomy.launcher.ui.fragments.IntentEntryFragment
import com.autonomy.launcher.ui.fragments.StatsFragment

class LauncherPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> StatsFragment()
            1 -> IntentEntryFragment()
            2 -> AppDrawerFragment()
            else -> throw IllegalArgumentException("Invalid position $position")
        }
    }
}
