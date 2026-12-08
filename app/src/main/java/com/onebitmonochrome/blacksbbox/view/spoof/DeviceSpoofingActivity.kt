package com.onebitmonochrome.blacksbbox.view.spoof

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.google.android.material.textfield.TextInputEditText
import com.onebitmonochrome.blacksbbox.R
import com.onebitmonochrome.blacksbbox.databinding.ActivityDeviceSpoofingBinding
import com.onebitmonochrome.blacksbbox.util.inflate
import com.onebitmonochrome.blacksbbox.util.toast
import com.onebitmonochrome.blacksbbox.view.base.BaseActivity
import top.niunaijun.blackbox.fake.device.DeviceCatalog
import top.niunaijun.blackbox.fake.device.DeviceCatalogEntry
import top.niunaijun.blackbox.fake.device.DeviceModelCodeReference
import top.niunaijun.blackbox.fake.device.DeviceRuntimeReportStore
import top.niunaijun.blackbox.fake.device.DeviceSpoofManager
import top.niunaijun.blackbox.fake.device.DeviceSpoofProfile
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date

class DeviceSpoofingActivity : BaseActivity() {

    private val viewBinding: ActivityDeviceSpoofingBinding by inflate()
    private val sessionId: Int by lazy { currentUserID() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(viewBinding.root)
        initToolbar(viewBinding.toolbarLayout.toolbar, R.string.device_spoofing, true)
        bindCurrentProfile()
        initActions()
    }

    private fun bindCurrentProfile() {
        val profile = DeviceSpoofManager.getProfile(sessionId)
        fillFields(profile)
        renderDiagnostics(profile)
    }

    private fun renderDiagnostics(profile: DeviceSpoofProfile) {
        val catalogId = DeviceSpoofManager.getSelectedCatalogId(sessionId)
        viewBinding.diagnosticsProfileValue.text =
            if (catalogId.isNullOrBlank()) getString(R.string.device_diagnostics_custom_profile, sessionId)
            else getString(R.string.device_diagnostics_catalog_profile, catalogId)
        viewBinding.diagnosticsManufacturerValue.text = profile.manufacturer
        viewBinding.diagnosticsModelValue.text = profile.model
        viewBinding.diagnosticsAndroidIdValue.text = profile.androidId

        val report = DeviceRuntimeReportStore.getLatestReport(sessionId)
        if (report == null) {
            viewBinding.diagnosticsRuntimeValue.text = getString(R.string.device_diagnostics_runtime_pending)
        } else {
            val matches = report.snapshot.matches(profile)
            val status = getString(
                if (matches) R.string.device_diagnostics_runtime_verified
                else R.string.device_diagnostics_runtime_mismatch
            )
            viewBinding.diagnosticsManufacturerValue.text = getString(
                R.string.device_diagnostics_value_pair,
                profile.manufacturer,
                report.snapshot.manufacturer.orEmpty()
            )
            viewBinding.diagnosticsModelValue.text = getString(
                R.string.device_diagnostics_value_pair,
                profile.model,
                report.snapshot.model.orEmpty()
            )
            viewBinding.diagnosticsAndroidIdValue.text = getString(
                R.string.device_diagnostics_value_pair,
                profile.androidId,
                report.snapshot.androidId.orEmpty()
            )
            val capturedAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
                .format(Date(report.capturedAtMillis))
            val details = getString(
                R.string.device_diagnostics_report_details,
                report.packageName,
                report.pid,
                capturedAt,
                report.snapshot.sdkInt
            )
            viewBinding.diagnosticsRuntimeValue.text = "$status\n$details"
        }
    }

    override fun onResume() {
        super.onResume()
        bindCurrentProfile()
    }

    private fun initActions() {
        viewBinding.selectDeviceCatalogButton.setOnClickListener { showDeviceCatalog() }
        viewBinding.modelCodeReferenceButton.setOnClickListener { showModelCodeReference() }
        viewBinding.behaviorTestLabButton.setOnClickListener {
            startActivity(Intent(this, AppBehaviorLabActivity::class.java))
        }

        viewBinding.acceptChangeButton.setOnClickListener {
            val manufacturer = viewBinding.deviceManufacturerEdit.text?.toString().orEmpty().trim()
            val model = viewBinding.deviceModelEdit.text?.toString().orEmpty().trim()
            val androidId = viewBinding.androidIdEdit.text?.toString().orEmpty().trim()

            if (manufacturer.isBlank() || model.isBlank()) {
                toast(R.string.device_spoofing_fill_required)
                return@setOnClickListener
            }
            if (!DeviceSpoofManager.isValidAndroidId(androidId)) {
                toast(R.string.device_spoofing_invalid_android_id)
                return@setOnClickListener
            }

            DeviceRuntimeReportStore.clearReport(sessionId)
            DeviceSpoofManager.saveUserProfile(sessionId, manufacturer, model, androidId)
            bindCurrentProfile()
            toast(R.string.device_spoofing_saved)
        }

        viewBinding.regenerateAndroidIdButton.setOnClickListener {
            DeviceRuntimeReportStore.clearReport(sessionId)
            DeviceSpoofManager.regenerateAndroidId(sessionId)
            bindCurrentProfile()
            toast(R.string.device_spoofing_android_id_regenerated)
        }

        viewBinding.resetDefaultsButton.setOnClickListener {
            DeviceRuntimeReportStore.clearReport(sessionId)
            DeviceSpoofManager.resetToDefaults(sessionId)
            bindCurrentProfile()
            toast(R.string.device_spoofing_reset)
        }

        viewBinding.samsungPresetButton.setOnClickListener {
            fillFields(DeviceSpoofManager.getSamsungPreset(sessionId))
            toast(R.string.device_spoofing_samsung_loaded)
        }
    }

    private fun showDeviceCatalog() {
        val allEntries = DeviceCatalog.getAll()
        val brands = listOf(getString(R.string.device_catalog_all_brands)) +
            allEntries.map { it.brand }.distinct().sorted()
        val categories = listOf(getString(R.string.device_catalog_all_categories)) +
            allEntries.map { it.category }.distinct().sorted()

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val search = EditText(this).apply {
            hint = getString(R.string.device_catalog_search_hint)
            isSingleLine = true
            setCompoundDrawablePadding(dp(8))
        }
        val brandFilter = Spinner(this).apply {
            adapter = ArrayAdapter(this@DeviceSpoofingActivity, android.R.layout.simple_spinner_dropdown_item, brands)
        }
        val categoryFilter = Spinner(this).apply {
            adapter = ArrayAdapter(this@DeviceSpoofingActivity, android.R.layout.simple_spinner_dropdown_item, categories)
        }
        val count = TextView(this).apply {
            textSize = 12f
            setPadding(0, dp(8), 0, dp(8))
        }
        val list = ListView(this).apply {
            dividerHeight = dp(1)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(360))
        }
        container.addView(search)
        container.addView(brandFilter)
        container.addView(categoryFilter)
        container.addView(count)
        container.addView(list)

        val adapter = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, mutableListOf())
        list.adapter = adapter
        var filtered = allEntries
        fun refresh() {
            val query = search.text?.toString().orEmpty().trim().lowercase(Locale.ROOT)
            val selectedBrand = brandFilter.selectedItem?.toString().orEmpty()
            val selectedCategory = categoryFilter.selectedItem?.toString().orEmpty()
            filtered = allEntries.filter { entry ->
                val matchesQuery = query.isBlank() ||
                    entry.manufacturer.lowercase(Locale.ROOT).contains(query) ||
                    entry.model.lowercase(Locale.ROOT).contains(query) ||
                    entry.id.lowercase(Locale.ROOT).contains(query) ||
                    entry.brand.lowercase(Locale.ROOT).contains(query)
                val matchesBrand = selectedBrand == brands.first() || entry.brand == selectedBrand
                val matchesCategory = selectedCategory == categories.first() || entry.category == selectedCategory
                matchesQuery && matchesBrand && matchesCategory
            }
            adapter.clear()
            adapter.addAll(filtered.map { "${it.manufacturer} / ${it.brand}  •  ${it.model}\n${it.category} · ${it.id}" })
            count.text = getString(R.string.device_catalog_results_count, filtered.size, allEntries.size)
        }
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = refresh()
            override fun afterTextChanged(s: Editable?) = Unit
        }
        search.addTextChangedListener(watcher)
        val selectionListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = refresh()
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        brandFilter.onItemSelectedListener = selectionListener
        categoryFilter.onItemSelectedListener = selectionListener
        refresh()

        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.device_catalog_title)
            .setView(container)
            .setNegativeButton(R.string.cancel, null)
            .create()
        list.setOnItemClickListener { _, _, position, _ ->
            val selected: DeviceCatalogEntry = filtered[position]
            if (DeviceSpoofManager.assignCatalogProfile(sessionId, selected)) {
                DeviceRuntimeReportStore.clearReport(sessionId)
                bindCurrentProfile()
                toast(getString(R.string.device_catalog_assigned, selected.model))
                dialog.dismiss()
            } else {
                toast(R.string.device_catalog_assign_failed)
            }
        }
        dialog.show()
    }


    /**
     * Manufacturer model-number lookup only. Selecting an entry never changes a session profile.
     */
    private fun showModelCodeReference() {
        val allEntries = DeviceModelCodeReference.getAll()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
        }
        val search = EditText(this).apply {
            hint = getString(R.string.device_model_code_search_hint)
            isSingleLine = true
        }
        val count = TextView(this).apply {
            textSize = 12f
            setPadding(0, dp(8), 0, dp(8))
        }
        val list = ListView(this).apply {
            dividerHeight = dp(1)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(380))
        }
        container.addView(search)
        container.addView(count)
        container.addView(list)
        val adapter = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, mutableListOf())
        list.adapter = adapter
        fun refresh() {
            val query = search.text?.toString().orEmpty().trim()
            val filtered = DeviceModelCodeReference.search(query)
            adapter.clear()
            adapter.addAll(filtered.map {
                "${it.manufacturer} · ${it.marketingName}\nMODEL: ${it.modelNumber} · ${it.region}\nSource: ${it.sourceUrl}"
            })
            count.text = getString(R.string.device_model_code_results_count, filtered.size, allEntries.size)
        }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = refresh()
            override fun afterTextChanged(s: Editable?) = Unit
        })
        refresh()
        AlertDialog.Builder(this)
            .setTitle(R.string.device_model_code_reference_title)
            .setMessage(R.string.device_model_code_reference_read_only)
            .setView(container)
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun fillFields(profile: DeviceSpoofProfile) {
        viewBinding.deviceManufacturerEdit.setText(profile.manufacturer)
        viewBinding.deviceModelEdit.setText(profile.model)
        viewBinding.androidIdEdit.setText(profile.androidId)
    }

    companion object {
        fun start(context: Context, userId: Int) {
            val intent = Intent(context, DeviceSpoofingActivity::class.java)
            intent.putExtra("userID", userId)
            context.startActivity(intent)
        }
    }
}
