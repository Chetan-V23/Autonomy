package com.autonomy.launcher.ui.dialogs

import android.content.DialogInterface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.autonomy.launcher.R
import com.autonomy.launcher.data.AppInfo
import com.autonomy.launcher.data.AppRepository
import com.autonomy.launcher.data.prefs.SettingsPreferences
import kotlinx.coroutines.launch

class WhitelistPickerDialog : DialogFragment() {

    var onDismissCallback: (() -> Unit)? = null

    private val selectedPackages = mutableSetOf<String>()
    private var allApps: List<AppInfo> = emptyList()
    private var adapter: WhitelistAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_whitelist_picker, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvApps = view.findViewById<RecyclerView>(R.id.rvApps)
        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        val btnDone = view.findViewById<Button>(R.id.btnDone)

        selectedPackages.clear()
        selectedPackages.addAll(SettingsPreferences.getWhitelistedPackages())

        val whitelistAdapter = WhitelistAdapter(emptyList(), selectedPackages) { packageName, isChecked ->
            if (isChecked) {
                selectedPackages.add(packageName)
            } else {
                selectedPackages.remove(packageName)
            }
        }
        adapter = whitelistAdapter
        rvApps.layoutManager = LinearLayoutManager(requireContext())
        rvApps.adapter = whitelistAdapter

        lifecycleScope.launch {
            val repository = AppRepository(requireContext())
            allApps = repository.getInstalledApps()
            filterApps(etSearch.text?.toString() ?: "")
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterApps(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnDone.setOnClickListener {
            SettingsPreferences.setWhitelistedPackages(selectedPackages)
            dismiss()
        }
    }

    private fun filterApps(query: String) {
        val filtered = if (query.isEmpty()) {
            allApps
        } else {
            allApps.filter { it.label.contains(query, ignoreCase = true) }
        }
        adapter?.updateList(filtered)
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismissCallback?.invoke()
    }

    private class WhitelistAdapter(
        private var apps: List<AppInfo>,
        private val selectedPackages: MutableSet<String>,
        private val onItemToggled: (String, Boolean) -> Unit
    ) : RecyclerView.Adapter<WhitelistAdapter.ViewHolder>() {

        fun updateList(newApps: List<AppInfo>) {
            apps = newApps
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_whitelist_app, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val app = apps[position]
            val isChecked = selectedPackages.contains(app.packageName)
            holder.bind(app, isChecked) { checked ->
                if (checked) {
                    selectedPackages.add(app.packageName)
                } else {
                    selectedPackages.remove(app.packageName)
                }
                onItemToggled(app.packageName, checked)
            }
        }

        override fun getItemCount(): Int = apps.size

        class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val ivAppIcon: ImageView = itemView.findViewById(R.id.ivAppIcon)
            private val tvAppName: TextView = itemView.findViewById(R.id.tvAppName)
            private val cbSelected: CheckBox = itemView.findViewById(R.id.cbSelected)

            fun bind(app: AppInfo, isChecked: Boolean, onToggle: (Boolean) -> Unit) {
                ivAppIcon.setImageDrawable(app.icon)
                tvAppName.text = app.label
                cbSelected.isChecked = isChecked

                itemView.setOnClickListener {
                    val newChecked = !cbSelected.isChecked
                    cbSelected.isChecked = newChecked
                    onToggle(newChecked)
                }
            }
        }
    }

    companion object {
        const val TAG = "WhitelistPickerDialog"
        fun newInstance() = WhitelistPickerDialog()
    }
}
