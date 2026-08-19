package com.autonomy.launcher.ui.dialogs

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.autonomy.launcher.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class WidgetPickerBottomSheet : BottomSheetDialogFragment() {

    data class WidgetItem(
        val label: String,
        val appName: String,
        val icon: Drawable?,
        val providerInfo: AppWidgetProviderInfo
    )

    private var onWidgetSelectedListener: ((AppWidgetProviderInfo) -> Unit)? = null
    private var allWidgets: List<WidgetItem> = emptyList()
    private var adapter: WidgetPickerAdapter? = null

    fun setOnWidgetSelectedListener(listener: (AppWidgetProviderInfo) -> Unit) {
        this.onWidgetSelectedListener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_widget_picker, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvWidgets = view.findViewById<RecyclerView>(R.id.rvWidgets)
        val etSearch = view.findViewById<EditText>(R.id.etSearchWidget)

        rvWidgets.layoutManager = LinearLayoutManager(requireContext())
        val pickerAdapter = WidgetPickerAdapter { item ->
            dismiss()
            onWidgetSelectedListener?.invoke(item.providerInfo)
        }
        rvWidgets.adapter = pickerAdapter
        adapter = pickerAdapter

        loadWidgets()

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterWidgets(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadWidgets() {
        val context = context ?: return
        val pm = context.packageManager
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val providers = appWidgetManager.installedProviders ?: emptyList()
        val defaultIcon = ContextCompat.getDrawable(context, R.drawable.ic_widgets)

        val list = providers.map { info ->
            val label = info.loadLabel(pm)?.trim() ?: "Widget"
            val appName = try {
                pm.getApplicationLabel(pm.getApplicationInfo(info.provider.packageName, 0)).toString()
            } catch (e: Exception) {
                info.provider.packageName
            }
            val icon = info.loadIcon(context, resources.displayMetrics.densityDpi)
                ?: try {
                    pm.getApplicationIcon(info.provider.packageName)
                } catch (e: Exception) {
                    defaultIcon
                }

            WidgetItem(
                label = label,
                appName = appName,
                icon = icon,
                providerInfo = info
            )
        }.sortedWith(compareBy({ it.appName.lowercase() }, { it.label.lowercase() }))

        allWidgets = list
        adapter?.submitList(list)
    }

    private fun filterWidgets(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            adapter?.submitList(allWidgets)
        } else {
            val filtered = allWidgets.filter {
                it.label.contains(trimmed, ignoreCase = true) || it.appName.contains(trimmed, ignoreCase = true)
            }
            adapter?.submitList(filtered)
        }
    }

    private class WidgetPickerAdapter(
        private val onItemClick: (WidgetItem) -> Unit
    ) : RecyclerView.Adapter<WidgetPickerAdapter.WidgetViewHolder>() {

        private var items: List<WidgetItem> = emptyList()

        fun submitList(newItems: List<WidgetItem>) {
            this.items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WidgetViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_widget_picker, parent, false)
            return WidgetViewHolder(view, onItemClick)
        }

        override fun onBindViewHolder(holder: WidgetViewHolder, position: Int) {
            holder.bind(items[position])
        }

        override fun getItemCount(): Int = items.size

        class WidgetViewHolder(
            itemView: View,
            private val onItemClick: (WidgetItem) -> Unit
        ) : RecyclerView.ViewHolder(itemView) {
            private val ivIcon: ImageView = itemView.findViewById(R.id.ivWidgetIcon)
            private val tvName: TextView = itemView.findViewById(R.id.tvWidgetName)
            private val tvApp: TextView = itemView.findViewById(R.id.tvAppName)

            fun bind(item: WidgetItem) {
                tvName.text = item.label
                tvApp.text = item.appName
                ivIcon.setImageDrawable(item.icon)
                itemView.setOnClickListener {
                    onItemClick(item)
                }
            }
        }
    }

    companion object {
        const val TAG = "WidgetPickerBottomSheet"

        fun newInstance(onWidgetSelected: (AppWidgetProviderInfo) -> Unit): WidgetPickerBottomSheet {
            return WidgetPickerBottomSheet().apply {
                setOnWidgetSelectedListener(onWidgetSelected)
            }
        }
    }
}
