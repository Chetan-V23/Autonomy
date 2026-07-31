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
    private val onItemClick: (AppInfo) -> Unit
) : ListAdapter<AppInfo, AppListAdapter.AppViewHolder>(AppInfoDiffCallback()) {

    private var isLocked: Boolean = true

    fun setLocked(locked: Boolean) {
        if (this.isLocked != locked) {
            this.isLocked = locked
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
        return AppViewHolder(view, onItemClick)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        holder.bind(getItem(position), isLocked)
    }

    class AppViewHolder(
        itemView: View,
        private val onItemClick: (AppInfo) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val ivAppIcon: ImageView = itemView.findViewById(R.id.ivAppIcon)
        private val tvAppName: TextView = itemView.findViewById(R.id.tvAppName)
        private var currentApp: AppInfo? = null
        private var isLocked: Boolean = false

        init {
            itemView.setOnClickListener {
                if (!isLocked) {
                    currentApp?.let { onItemClick(it) }
                }
            }
        }

        fun bind(appInfo: AppInfo, isLocked: Boolean) {
            this.isLocked = isLocked
            currentApp = appInfo
            ivAppIcon.setImageDrawable(appInfo.icon)
            tvAppName.text = appInfo.label

            val targetAlpha = if (isLocked) 0.4f else 1.0f
            ivAppIcon.alpha = targetAlpha
            tvAppName.alpha = targetAlpha

            if (isLocked) {
                itemView.isClickable = false
                itemView.isFocusable = false
            } else {
                itemView.isClickable = true
                itemView.isFocusable = true
            }
        }
    }

    class AppInfoDiffCallback : DiffUtil.ItemCallback<AppInfo>() {
        override fun areItemsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem.packageName == newItem.packageName
        }

        override fun areContentsTheSame(oldItem: AppInfo, newItem: AppInfo): Boolean {
            return oldItem.label == newItem.label
        }
    }
}
