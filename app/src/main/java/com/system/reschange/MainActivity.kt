package com.system.reschange

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.slider.Slider
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.io.DataOutputStream
import java.util.Locale
import androidx.core.content.edit
import androidx.appcompat.widget.SearchView
import androidx.core.view.WindowCompat

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AppListAdapter
    private lateinit var toggleModified: SwitchMaterial

    // Full list of user-installed apps
    private lateinit var allApps: List<AppInfo>

    // Current Filter states
    private var showOnlyModified = false
    private var currentQuery: String = ""

    // Game Mode Interventions allowed scale values
    private val allowedScales = listOf(0.3f, 0.4f, 0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 1.0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_main)
        setSupportActionBar(findViewById(R.id.myToolbar))

        recyclerView = findViewById(R.id.appList)
        toggleModified = findViewById(R.id.toggleModified)
        recyclerView.layoutManager = LinearLayoutManager(this)

        allApps = getUserInstalledApps()
        adapter = AppListAdapter(allApps) { appInfo ->
            showResolutionDialog(appInfo.packageName)
        }
        recyclerView.adapter = adapter

        toggleModified.setOnCheckedChangeListener { _, isChecked ->
            showOnlyModified = isChecked
            filterAppList()
        }

        // Hook up the "Reset All Resolutions" button
        val resetButton = findViewById<Button>(R.id.resetButton)

        resetButton.setOnClickListener {
            MaterialAlertDialogBuilder(this, R.style.MyRoundedDialog)
                .setTitle("確認")
                .setMessage("すべてのアプリの解像度設定をリセットしますか？")
                .setPositiveButton("リセット") { _, _ ->
                    performResetAll()
                }
                .setNegativeButton("キャンセル", null)
                .show()
        }
    }

    private fun performResetAll() {
        val packages = ScalePrefs.getAllPackages(this)

        for (packageName in packages) {
            val command = "cmd game downscale disable $packageName || cmd game set --downscale disable $packageName"
            runAsRoot(command)
            runAsRoot("am force-stop $packageName")
        }

        // Clear saved preferences
        getSharedPreferences("scale_prefs", Context.MODE_PRIVATE)
            .edit { clear() }

        Toast.makeText(this, getString(R.string.toast_all_reset), Toast.LENGTH_SHORT).show()
        
        // Refresh the list
        adapter.notifyDataSetChanged()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem.actionView as SearchView
        searchView.queryHint = getString(R.string.search_hint)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                currentQuery = newText.orEmpty()
                filterAppList()
                return true
            }
        })
        return true
    }

    private fun filterAppList() {
        var tempList = allApps

        // 1) Filter "modified" if the toggle is on
        if (showOnlyModified) {
            tempList = tempList.filter { app ->
                ScalePrefs.getScale(this, app.packageName) != 1.0f
            }
        }

        // 2) Filter by currentQuery (name or package)
        if (currentQuery.isNotEmpty()) {
            val lowerQ = currentQuery.lowercase(Locale.getDefault())
            tempList = tempList.filter { app ->
                app.name.lowercase(Locale.getDefault()).contains(lowerQ)
                        || app.packageName.lowercase(Locale.getDefault()).contains(lowerQ)
            }
        }

        // 3) Sort: Modified apps first, then alphabetically
        tempList = tempList.sortedWith(compareBy<AppInfo> { 
            // Modified apps come first (return 0 for modified, 1 for unmodified)
            if (ScalePrefs.getScale(this, it.packageName) != 1.0f) 0 else 1
        }.thenBy { 
            it.name.lowercase(Locale.getDefault()) 
        })

        // 4) Hand the filtered and sorted list to the adapter
        adapter.submitList(tempList)
    }

    private fun getUserInstalledApps(): List<AppInfo> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val launchableApps = pm.queryIntentActivities(intent, 0)
            .mapNotNull { it.activityInfo?.applicationInfo }
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
            .distinctBy { it.packageName }

        val apps = launchableApps.map {
            AppInfo(
                name = pm.getApplicationLabel(it).toString(),
                packageName = it.packageName,
                icon = pm.getApplicationIcon(it)
            )
        }

        // Sort: Modified apps first, then alphabetically
        return apps.sortedWith(compareBy<AppInfo> { 
            if (ScalePrefs.getScale(this, it.packageName) != 1.0f) 0 else 1
        }.thenBy { 
            it.name.lowercase(Locale.getDefault()) 
        })
    }

    private fun showResolutionDialog(packageName: String) {
        val savedScale = ScalePrefs.getScale(this, packageName)
        
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 40, 60, 20)
        }

        // Current scale display
        val scaleText = TextView(this).apply {
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(getColor(R.color.primary))
            text = "${(savedScale * 100).toInt()}%"
            setPadding(0, 0, 0, 32)
        }

        // Scale description
        val descText = TextView(this).apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(getColor(R.color.text_secondary_light))
            text = "ゲームの描画解像度を調整します\n低い値ほど軽量になります"
            setPadding(0, 0, 0, 24)
        }

        // Chip Group for scale selection
        val chipGroup = ChipGroup(this).apply {
            isSingleSelection = true
            isSelectionRequired = true
            chipSpacingHorizontal = 12
            chipSpacingVertical = 8
        }

        // Create chips for each allowed scale
        allowedScales.reversed().forEach { scale ->
            val percentage = (scale * 100).toInt()
            val chip = Chip(this).apply {
                text = if (scale == 1.0f) "100% (デフォルト)" else "$percentage%"
                isCheckable = true
                isCheckedIconVisible = false
                chipCornerRadius = 12f * resources.displayMetrics.density
                chipBackgroundColor = ColorStateList.valueOf(getColor(R.color.surface_light))
                chipStrokeWidth = 1f * resources.displayMetrics.density
                chipStrokeColor = ColorStateList.valueOf(getColor(R.color.primary))
                setTextColor(getColor(R.color.primary))
                
                if (scale == savedScale) {
                    isChecked = true
                    chipBackgroundColor = ColorStateList.valueOf(getColor(R.color.primary))
                    setTextColor(Color.WHITE)
                }
                
                tag = scale
                
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        chipBackgroundColor = ColorStateList.valueOf(getColor(R.color.primary))
                        setTextColor(Color.WHITE)
                        scaleText.text = "$percentage%"
                    } else {
                        chipBackgroundColor = ColorStateList.valueOf(getColor(R.color.surface_light))
                        setTextColor(getColor(R.color.primary))
                    }
                }
            }
            
            // Set layout params for wider chips
            chip.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            
            chipGroup.addView(chip)
        }

        layout.addView(scaleText)
        layout.addView(descText)
        layout.addView(chipGroup)

        MaterialAlertDialogBuilder(this, R.style.MyRoundedDialog)
            .setTitle(getString(R.string.dialog_title))
            .setView(layout)
            .setPositiveButton(getString(R.string.btn_apply)) { _, _ ->
                val selectedChip = chipGroup.findViewById<Chip>(chipGroup.checkedChipId)
                val scale = (selectedChip?.tag as? Float) ?: 1.0f
                applyScale(packageName, scale)
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .setNeutralButton(getString(R.string.btn_reset)) { _, _ ->
                applyScale(packageName, 1.0f)
            }
            .show()
    }

    private fun applyScale(packageName: String, scale: Float) {
        val percentage = (scale * 100).toInt()

        val command = if (scale == 1.0f) {
            "cmd game downscale disable $packageName || cmd game set --downscale disable $packageName"
        } else {
            "cmd game downscale $scale $packageName || cmd game set --downscale $scale $packageName"
        }

        val message = if (scale == 1.0f) {
            getString(R.string.toast_reset_to_default)
        } else {
            getString(R.string.toast_resolution_changed, percentage)
        }

        ScalePrefs.saveScale(this, packageName, scale)
        
        // Refresh list to update sort order
        allApps = getUserInstalledApps()
        filterAppList()
        
        runAsRoot(command)
        runAsRoot("am force-stop $packageName")
        
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        
        val appName = allApps.find { it.packageName == packageName }?.name ?: packageName
        Toast.makeText(this, getString(R.string.toast_app_stopped, appName), Toast.LENGTH_SHORT).show()
    }

    private fun runAsRoot(command: String) {
        try {
            val process = Runtime.getRuntime().exec("su")
            val os = DataOutputStream(process.outputStream)
            os.writeBytes("$command\n")
            os.writeBytes("exit\n")
            os.flush()
            os.close()
            process.waitFor()
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.toast_root_failed, e.message), Toast.LENGTH_LONG).show()
        }
    }
}
