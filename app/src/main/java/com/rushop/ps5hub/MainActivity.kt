package com.rushop.ps5hub

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.pm.ResolveInfo

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 13, 26)
    private val panel = Color.rgb(20, 31, 54)
    private val blue = Color.rgb(65, 165, 255)
    private lateinit var root: LinearLayout
    private var editing = false
    private val prefs by lazy { getSharedPreferences("ps5hub", MODE_PRIVATE) }
    private var apps: List<ResolveInfo> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildScreen()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun buildScreen() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(12))
            setBackgroundColor(bg)
        }
        setContentView(root)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "PS5  |  HUB"
            textSize = 23f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        header.addView(brand, LinearLayout.LayoutParams(0, dp(48), 1f))
        val edit = Button(this).apply {
            text = if (editing) "DONE" else "EDIT"
            setTextColor(Color.WHITE)
            setBackgroundColor(blue)
            setOnClickListener { editing = !editing; buildScreen() }
        }
        header.addView(edit)
        root.addView(header)

        val subtitle = TextView(this).apply {
            text = if (editing) "Tap a tile to hide/show it • Long-press to rename" else "WELCOME BACK  •  READY TO PLAY?"
            textSize = 11f
            letterSpacing = 0.12f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(5), 0, dp(16))
        }
        root.addView(subtitle)

        val section = TextView(this).apply {
            text = "YOUR GAMES"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(blue)
            setPadding(0, dp(3), 0, dp(10))
        }
        root.addView(section)

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply { columnCount = 3; useDefaultMargins = false }
        apps = getLaunchableApps()
        val visible = apps.filter {
            prefs.getBoolean("show_${it.activityInfo.packageName}", true)
        }
        visible.forEach { info ->
            val pkg = info.activityInfo.packageName
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(7), dp(12), dp(7), dp(12))
                background = rounded(panel, 18)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    if (editing) {
                        prefs.edit().putBoolean("show_$pkg", false).apply()
                        buildScreen()
                    } else launch(pkg)
                }
                setOnLongClickListener { rename(pkg, info); true }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(info.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            tile.addView(icon, LinearLayout.LayoutParams(dp(66), dp(66)))
            val name = TextView(this).apply {
                text = prefs.getString("name_$pkg", info.loadLabel(packageManager).toString())
                setTextColor(Color.WHITE)
                textSize = 12f
                gravity = Gravity.CENTER
                maxLines = 2
                setPadding(0, dp(9), 0, 0)
            }
            tile.addView(name, LinearLayout.LayoutParams(-1, dp(38)))
            if (editing) {
                val hint = TextView(this).apply {
                    text = "TAP TO HIDE"
                    textSize = 8f
                    setTextColor(blue)
                }
                tile.addView(hint)
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(142)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(4), dp(4), dp(4), dp(4))
            }
            grid.addView(tile, lp)
        }
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = if (editing) "Hidden apps can be restored from EDIT mode's app list soon." else "✦  SELECT A GAME TO LAUNCH  ✦"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.GRAY)
            setPadding(0, dp(12), 0, dp(4))
        }
        root.addView(footer)
        if (editing) addRestoreButton()
    }

    private fun addRestoreButton() {
        val b = Button(this).apply {
            text = "MANAGE / RESTORE APPS"
            setOnClickListener {
                val hidden = apps.filter { !prefs.getBoolean("show_${it.activityInfo.packageName}", true) }
                if (hidden.isEmpty()) {
                    AlertDialog.Builder(this@MainActivity).setMessage("No hidden apps.").setPositiveButton("OK", null).show()
                } else {
                    val labels = hidden.map { it.loadLabel(packageManager).toString() }.toTypedArray()
                    AlertDialog.Builder(this@MainActivity).setTitle("Restore an app")
                        .setItems(labels) { _, which ->
                            val pkg = hidden[which].activityInfo.packageName
                            prefs.edit().putBoolean("show_$pkg", true).apply()
                            buildScreen()
                        }.show()
                }
            }
        }
        root.addView(b)
    }

    private fun getLaunchableApps(): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
    }

    private fun launch(pkg: String) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) startActivity(intent)
        else Toast.makeText(this, "Can't open this app", Toast.LENGTH_SHORT).show()
    }

    private fun rename(pkg: String, info: ResolveInfo) {
        val input = EditText(this).apply {
            setText(prefs.getString("name_$pkg", info.loadLabel(packageManager).toString()))
            setSelection(text.length)
            hint = "Game title"
        }
        AlertDialog.Builder(this).setTitle("Rename game")
            .setView(input)
            .setPositiveButton("SAVE") { _, _ ->
                prefs.edit().putString("name_$pkg", input.text.toString().ifBlank { info.loadLabel(packageManager).toString() }).apply()
                buildScreen()
            }
            .setNegativeButton("CANCEL", null).show()
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat(); setStroke(dp(1), Color.rgb(40, 65, 100)) }
}
