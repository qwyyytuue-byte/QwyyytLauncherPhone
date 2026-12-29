package com.novahome.launcher

import android.app.Activity
import android.app.AlertDialog
import android.app.WallpaperManager
import android.content.ClipData
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.DragEvent
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.*

class HomeActivity : Activity() {
    private val dp get() = resources.displayMetrics.density
    private fun d(v: Int) = (v * dp).toInt()
    private val prefs by lazy { getSharedPreferences("qwyyyt_home", MODE_PRIVATE) }
    private lateinit var root: LinearLayout
    private lateinit var homeGrid: GridLayout
    private lateinit var dock: LinearLayout
    private lateinit var apps: List<ApplicationInfo>
    private var homeItems = mutableListOf<String>()
    private var dockItems = mutableListOf<String>()
    private var folders = linkedMapOf<String, MutableList<String>>()
    private var columns = 4
    private var iconSize = 54
    private var showLabels = true
    private var wallpaperUri: String? = null

    private fun panel(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = d(radius).toFloat()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = 0xFF11121C.toInt()
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN

        apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { it.packageName != packageName && packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }

        columns = prefs.getInt("columns", 4).coerceIn(3, 6)
        iconSize = prefs.getInt("icon_size", 54).coerceIn(40, 76)
        showLabels = prefs.getBoolean("labels", true)
        wallpaperUri = prefs.getString("wallpaper", null)
        loadLayout()
        buildScreen()
    }

    private fun loadLayout() {
        val savedHome = prefs.getString("home", null)
        homeItems = if (savedHome == null) apps.take(20).map { it.packageName }.toMutableList()
            else savedHome.split("|").filter { it.isNotBlank() }.toMutableList()
        val savedDock = prefs.getString("dock", null)
        dockItems = if (savedDock == null) apps.take(4).map { it.packageName }.toMutableList()
            else savedDock.split("|").filter { it.isNotBlank() }.toMutableList()
        folders.clear()
        val raw = prefs.getString("folders", null)
        if (!raw.isNullOrBlank()) try {
            val obj = org.json.JSONObject(raw)
            obj.keys().forEach { key ->
                val arr = obj.getJSONArray(key)
                folders[key] = MutableList(arr.length()) { i -> arr.getString(i) }
            }
        } catch (_: Exception) {}
        homeItems.removeAll { it.startsWith("@folder:") && !folders.containsKey(it.removePrefix("@folder:")) }
        homeItems.removeAll { key -> !key.startsWith("@folder:") && apps.none { it.packageName == key } }
        dockItems.removeAll { key -> apps.none { it.packageName == key } }
    }

    private fun saveLayout() {
        val obj = org.json.JSONObject()
        folders.forEach { (name, list) ->
            val arr = org.json.JSONArray()
            list.forEach { arr.put(it) }
            obj.put(name, arr)
        }
        prefs.edit().putString("home", homeItems.joinToString("|"))
            .putString("dock", dockItems.joinToString("|")).putString("folders", obj.toString()).apply()
    }

    private fun appInfo(pkg: String) = apps.firstOrNull { it.packageName == pkg }
    private fun label(pkg: String): String = try {
        packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString()
    } catch (_: Exception) { pkg.substringAfterLast('.') }

    private fun icon(pkg: String) = try { packageManager.getApplicationIcon(pkg) } catch (_: Exception) { null }

    private fun buildScreen() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(18), d(42), d(18), d(12))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF171827.toInt(), 0xFF10111B.toInt(), 0xFF211B36.toInt()))
        }

        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; orientation = LinearLayout.HORIZONTAL }
        val clockBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        val time = TextView(this).apply {
            text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
            textSize = 42f; setTextColor(Color.WHITE); typeface = Typeface.create("sans-serif-light", 0)
        }
        val date = TextView(this).apply {
            text = java.text.SimpleDateFormat("EEEE, d MMMM", java.util.Locale.getDefault()).format(java.util.Date())
            textSize = 12f; setTextColor(0xFFB6B2CC.toInt())
        }
        clockBox.addView(time); clockBox.addView(date)
        val settings = TextView(this).apply {
            text = "⚙"; textSize = 25f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            background = panel(0x332D2B48, 22)
            setOnClickListener { startActivity(Intent(this@HomeActivity, SettingsActivity::class.java)) }
        }
        header.addView(clockBox); header.addView(settings, LinearLayout.LayoutParams(d(48), d(48)))
        root.addView(header, LinearLayout.LayoutParams(-1, d(76)))

        val hint = TextView(this).apply {
            text = "Рабочий стол  ·  удерживай и перетаскивай иконки"
            textSize = 11f; setTextColor(0xFF9692AE.toInt()); gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(hint, LinearLayout.LayoutParams(-1, d(34)))

        homeGrid = GridLayout(this).apply {
            columnCount = columns; useDefaultMargins = false
            setPadding(0, d(10), 0, d(10))
            setOnDragListener { _, event ->
                if (event.action == DragEvent.ACTION_DROP) {
                    val pkg = event.clipData?.getItemAt(0)?.text?.toString()
                    if (!pkg.isNullOrBlank()) { homeItems.add(pkg); dockItems.remove(pkg); saveLayout(); renderHome() }
                }
                true
            }
        }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(homeGrid) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val drawerButton = TextView(this).apply {
            text = "⌃     Все приложения"
            textSize = 13f; gravity = Gravity.CENTER; setTextColor(0xFFE9E5FF.toInt())
            background = panel(0x332D2B48, 18)
            setOnClickListener { showDrawer() }
        }
        root.addView(drawerButton, LinearLayout.LayoutParams(-1, d(42)).apply { bottomMargin = d(8) })

        dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            background = panel(0x552D2B48, 25); setPadding(d(6), d(6), d(6), d(6))
            setOnDragListener { _, event ->
                if (event.action == DragEvent.ACTION_DROP) {
                    val pkg = event.clipData?.getItemAt(0)?.text?.toString()
                    if (!pkg.isNullOrBlank() && apps.any { it.packageName == pkg }) {
                        homeItems.remove(pkg); if (!dockItems.contains(pkg) && dockItems.size < 6) dockItems.add(pkg)
                        saveLayout(); renderDock(); renderHome()
                    }
                }
                true
            }
        }
        root.addView(dock, LinearLayout.LayoutParams(-1, d(78)))
        setContentView(root)
        renderHome()
        renderDock()
        root.alpha = 0f
        root.animate().alpha(1f).setDuration(420).setInterpolator(OvershootInterpolator(1.02f)).start()
    }

    private fun makeTile(key: String, inDock: Boolean): View {
        val isFolder = key.startsWith("@folder:")
        val folderName = if (isFolder) key.removePrefix("@folder:") else ""
        val packages = if (isFolder) folders[folderName].orEmpty() else listOf(key)
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(d(3), d(5), d(3), d(5))
            isClickable = true; isFocusable = true
            setOnLongClickListener {
                if (!isFolder) {
                    val clip = ClipData.newPlainText("package", key)
                    if (Build.VERSION.SDK_INT >= 24) startDragAndDrop(clip, View.DragShadowBuilder(this), null, 0)
                    else @Suppress("DEPRECATION") startDrag(clip, View.DragShadowBuilder(this), null, 0)
                    true
                } else { showFolder(folderName); true }
            }
            setOnDragListener { _, event ->
                if (event.action == DragEvent.ACTION_DROP) {
                    val source = event.clipData?.getItemAt(0)?.text?.toString()
                    if (!source.isNullOrBlank() && source != key && apps.any { it.packageName == source }) {
                        if (isFolder) {
                            val list = folders[folderName] ?: mutableListOf()
                            if (!list.contains(source)) list.add(source)
                            homeItems.remove(source); dockItems.remove(source)
                        } else {
                            val index = homeItems.indexOf(key)
                            val folder = "Папка ${folders.size + 1}"
                            folders[folder] = mutableListOf(key, source)
                            if (index >= 0) homeItems[index] = "@folder:$folder"
                            else homeItems.add("@folder:$folder")
                            homeItems.remove(source); dockItems.remove(source); dockItems.remove(key)
                        }
                        saveLayout(); renderHome(); renderDock()
                    }
                }
                true
            }
            setOnClickListener { if (isFolder) showFolder(folderName) else launchApp(key) }
        }
        val iconView = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            if (isFolder) {
                val first = packages.firstOrNull()
                if (first != null) setImageDrawable(icon(first))
                else setImageResource(android.R.drawable.ic_menu_agenda)
            } else setImageDrawable(icon(key))
        }
        val size = if (inDock) 42 else iconSize
        tile.addView(iconView, LinearLayout.LayoutParams(d(size), d(size)))
        if (showLabels && !inDock) {
            val title = TextView(this).apply {
                text = if (isFolder) folderName else label(key)
                textSize = 10.5f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
                maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
            }
            tile.addView(title, LinearLayout.LayoutParams(-1, d(23)))
        }
        tile.setOnTouchListener { v, ev ->
            if (ev.action == android.view.MotionEvent.ACTION_UP) {
                v.animate().cancel(); v.animate().scaleX(1.08f).scaleY(1.08f).setDuration(100)
                    .withEndAction { v.animate().scaleX(1f).scaleY(1f).setDuration(140).start() }.start()
            }
            false
        }
        return tile
    }

    private fun renderHome() {
        if (!::homeGrid.isInitialized) return
        homeGrid.removeAllViews()
        homeGrid.columnCount = columns
        homeItems.forEach { key ->
            val tile = makeTile(key, false)
            homeGrid.addView(tile, GridLayout.LayoutParams().apply {
                width = 0; height = d(104)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(d(2), d(2), d(2), d(2))
            })
        }
    }

    private fun renderDock() {
        if (!::dock.isInitialized) return
        dock.removeAllViews()
        dockItems.forEach { key ->
            val tile = makeTile(key, true)
            dock.addView(tile, LinearLayout.LayoutParams(0, -1, 1f))
        }
        val add = TextView(this).apply {
            text = "+"; textSize = 27f; gravity = Gravity.CENTER; setTextColor(0xFFD8D2F5.toInt())
            setOnClickListener { showDrawer() }
        }
        dock.addView(add, LinearLayout.LayoutParams(0, -1, .7f))
    }

    private fun launchApp(pkg: String) {
        try {
            val intent = packageManager.getLaunchIntentForPackage(pkg) ?: return
            startActivity(intent); overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        } catch (_: Exception) {}
    }

    private fun showDrawer() {
        val names = apps.map { label(it.packageName) }.toTypedArray()
        AlertDialog.Builder(this).setTitle("Все приложения")
            .setItems(names) { _, which -> launchApp(apps[which].packageName) }
            .setNeutralButton("Добавить на рабочий стол") { _, _ -> showAddAppPicker() }
            .show()
    }

    private fun showAddAppPicker() {
        val names = apps.map { label(it.packageName) }.toTypedArray()
        AlertDialog.Builder(this).setTitle("Добавить приложение")
            .setItems(names) { _, which ->
                val pkg = apps[which].packageName
                if (!homeItems.contains(pkg) && !dockItems.contains(pkg)) homeItems.add(pkg)
                saveLayout(); renderHome()
            }.show()
    }

    private fun showFolder(name: String) {
        val contents = folders[name] ?: return
        val names = contents.map { label(it) }.toTypedArray()
        AlertDialog.Builder(this).setTitle(name).setItems(names) { _, which -> launchApp(contents[which]) }
            .setPositiveButton("Добавить приложение") { _, _ ->
                val available = apps.filter { !contents.contains(it.packageName) }
                AlertDialog.Builder(this).setTitle("Выбрать приложение")
                    .setItems(available.map { label(it.packageName) }.toTypedArray()) { _, i ->
                        contents.add(available[i].packageName); homeItems.remove(available[i].packageName)
                        saveLayout(); renderHome()
                    }.show()
            }.setNegativeButton("Удалить папку") { _, _ ->
                homeItems.remove("@folder:$name"); homeItems.addAll(contents); folders.remove(name)
                saveLayout(); renderHome()
            }.show()
    }
}
