package com.example.questlauncher

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private var tab = 0            // 0 All, 1 Unknown Sources (user-installed), 2 System
    private var query = ""
    private lateinit var grid: GridLayout
    private val tabButtons = mutableListOf<TextView>()
    private val palette = listOf("#2E7D5B", "#1F7A99", "#8E3B6B", "#555A66", "#7A5C1F", "#3B4A8E")

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun bg(color: Int, r: Int = 16) =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(r).toFloat() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#101114"))
            setPadding(dp(24), dp(16), dp(24), dp(12))
        }

        // Header: title + search
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply {
            text = "App Library"; textSize = 20f; setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        val search = EditText(this).apply {
            hint = "Search"; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE)
            textSize = 14f; setSingleLine(); background = bg(Color.parseColor("#22252B"), 20)
            setPadding(dp(16), dp(8), dp(16), dp(8))
            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) { query = s.toString(); refresh() }
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            })
        }
        header.addView(search, LinearLayout.LayoutParams(dp(220), -2))
        root.addView(header)

        // Tabs
        val tabs = LinearLayout(this).apply { setPadding(0, dp(12), 0, dp(12)) }
        listOf("All", "Unknown Sources", "System").forEachIndexed { i, name ->
            val t = TextView(this).apply {
                text = name; textSize = 13f; setTextColor(Color.WHITE)
                setPadding(dp(16), dp(6), dp(16), dp(6))
                setOnClickListener { tab = i; refresh() }
            }
            tabButtons.add(t)
            tabs.addView(t, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8) })
        }
        root.addView(tabs)

        // Grid of apps
        grid = GridLayout(this).apply { columnCount = 4 }
        root.addView(ScrollView(this).apply { addView(grid) }, LinearLayout.LayoutParams(-1, 0, 1f))

        // Dock
        val dock = LinearLayout(this).apply {
            gravity = Gravity.CENTER; background = bg(Color.parseColor("#1A1C21"), 24)
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        dock.addView(dockButton("Settings") {
            try { startActivity(Intent(Settings.ACTION_SETTINGS)) } catch (e: Exception) { toast("Can't open Settings") }
        })
        dock.addView(dockButton("Wi-Fi") {
            try { startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) } catch (e: Exception) { toast("Can't open Wi-Fi") }
        })
        dock.addView(TextClock(this).apply {
            textSize = 16f; setTextColor(Color.WHITE); setPadding(dp(24), 0, 0, 0)
        })
        root.addView(dock, LinearLayout.LayoutParams(-2, -2).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(8) })

        setContentView(root)
    }

    override fun onResume() { super.onResume(); refresh() }

    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_SHORT).show()

    private fun dockButton(label: String, onClick: () -> Unit) = TextView(this).apply {
        text = label; textSize = 14f; setTextColor(Color.WHITE)
        background = bg(Color.parseColor("#2B2F36"), 16)
        setPadding(dp(20), dp(8), dp(20), dp(8))
        setOnClickListener { onClick() }
        layoutParams = LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8) }
    }

    private fun loadApps(): List<ResolveInfo> {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(i, 0)
            .filter { it.activityInfo.packageName != packageName }
            .filter {
                val isSys = it.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0
                when (tab) { 1 -> !isSys; 2 -> isSys; else -> true }
            }
            .filter { query.isBlank() || it.loadLabel(packageManager).toString().contains(query, true) }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
    }

    private fun refresh() {
        tabButtons.forEachIndexed { i, t ->
            t.background = bg(Color.parseColor(if (i == tab) "#3A6EF0" else "#22252B"), 16)
        }
        grid.removeAllViews()
        for (app in loadApps()) {
            val pkg = app.activityInfo.packageName
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                background = bg(Color.parseColor(palette[Math.abs(pkg.hashCode()) % palette.size]))
                setPadding(dp(8), dp(12), dp(8), dp(12))
                setOnClickListener {
                    try {
                        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                            .setComponent(ComponentName(pkg, app.activityInfo.name))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) { toast("Can't launch ${app.loadLabel(packageManager)}") }
                }
            }
            tile.addView(ImageView(this).apply { setImageDrawable(app.loadIcon(packageManager)) },
                LinearLayout.LayoutParams(dp(56), dp(56)))
            tile.addView(TextView(this).apply {
                text = app.loadLabel(packageManager); textSize = 12f; setTextColor(Color.WHITE)
                gravity = Gravity.CENTER; maxLines = 2; setPadding(0, dp(6), 0, 0)
            })
            val lp = GridLayout.LayoutParams(GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f))
            lp.width = 0; lp.height = dp(120); lp.setMargins(dp(6), dp(6), dp(6), dp(6))
            grid.addView(tile, lp)
        }
    }
}
