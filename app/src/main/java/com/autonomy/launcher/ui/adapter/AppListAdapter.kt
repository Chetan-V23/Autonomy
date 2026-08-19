package com.autonomy.launcher.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.autonomy.launcher.R
import com.autonomy.launcher.data.AppInfo

class AppListAdapter(
    private val onItemClick: (AppInfo) -> Unit,
    private val onItemLongClick: (AppInfo, View) -> Unit = { _, _ -> }
) : ListAdapter<AppInfo, AppListAdapter.AppViewHolder>(AppInfoDiffCallback()) {

    private var isLocked: Boolean = true
    private var whitelistedPackages: Set<String> = emptySet()

    fun setLocked(locked: Boolean) {
        if (this.isLocked != locked) {
            this.isLocked = locked
            notifyDataSetChanged()
        }
    }

    fun setWhitelistedPackages(whitelist: Set<String>) {
        if (this.whitelistedPackages != whitelist) {
            this.whitelistedPackages = whitelist
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
        return AppViewHolder(view, onItemClick, onItemLongClick)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        holder.bind(getItem(position), isLocked, whitelistedPackages)
    }

    class AppViewHolder(
        itemView: View,
        private val onItemClick: (AppInfo) -> Unit,
        private val onItemLongClick: (AppInfo, View) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val ivAppIcon: ImageView = itemView.findViewById(R.id.ivAppIcon)
        private val tvAppName: TextView = itemView.findViewById(R.id.tvAppName)
        private var currentApp: AppInfo? = null
        private var isEffectiveLocked: Boolean = false

        init {
            itemView.setOnClickListener {
                if (!isEffectiveLocked) {
                    currentApp?.let { onItemClick(it) }
                }
            }
            itemView.setOnLongClickListener {
                currentApp?.let { app ->
                    onItemLongClick(app, itemView)
                }
                true
            }
        }

        fun bind(appInfo: AppInfo, isLocked: Boolean, whitelistedPackages: Set<String>) {
            val isWhitelisted = appInfo.packageName in whitelistedPackages
            val effectiveLocked = isLocked && !isWhitelisted
            this.isEffectiveLocked = effectiveLocked
            currentApp = appInfo
            ivAppIcon.setImageDrawable(appInfo.icon)
            tvAppName.text = appInfo.label

            val targetAlpha = if (effectiveLocked) 0.4f else 1.0f
            ivAppIcon.alpha = targetAlpha
            tvAppName.alpha = targetAlpha

            itemView.isClickable = true
            itemView.isFocusable = true
        }
    }

    class AppInfoDiffCallback : DiffUtil.ItemCallback<AppInfo>() {
        override fun areItemsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem.componentName == newItem.componentName && oldItem.userHandle == newItem.userHandle
        }

        override fun areContentsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem.label == newItem.label
        }
    }
}
