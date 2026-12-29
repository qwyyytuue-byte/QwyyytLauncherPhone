package com.novahome.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.*

class HomeActivity : Activity() {
    private val dp get() = resources.displayMetrics.density
    private fun d(v: Int) = (v * dp).toInt()
    private lateinit var grid: GridLayout
    private lateinit var search: EditText
    private lateinit var apps: List<ApplicationInfo>

    private fun panel(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = d(radius).toFloat() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(16, 17, 27)
        window.navigationBarColor = Color.rgb(16, 17, 27)
        window.decorView.systemUiVisibility = 0

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(20), d(18), d(20), d(12))
            setBackgroundColor(Color.rgb(16, 17, 27))
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            alpha = 0f
            translationY = d(16).toFloat()
        }
        val heading = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        val greeting = TextView(this).apply {
            text = "ТВОИ ПРИЛОЖЕНИЯ"
            textSize = 11f
            letterSpacing = .16f
            setTextColor(0xFFAAA7C2.toInt())
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        val clock = TextView(this).apply {
            text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
            textSize = 43f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        }
        heading.addView(greeting)
        heading.addView(clock)
        val mark = TextView(this).apply {
            text = "Q"
            textSize = 25f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF8875F5.toInt(), 0xFF5744B8.toInt())).apply { cornerRadius = d(19).toFloat() }
        }
        top.addView(heading)
        top.addView(mark, LinearLayout.LayoutParams(d(52), d(52)))
        root.addView(top, LinearLayout.LayoutParams(-1, d(92)))

        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = panel(0xFF242538.toInt(), 19)
            setPadding(d(15), 0, d(14), 0)
        }
        val searchIcon = TextView(this).apply {
            text = "⌕"
            textSize = 27f
            setTextColor(0xFFBDB6E8.toInt())
            gravity = Gravity.CENTER
        }
        search = EditText(this).apply {
            hint = "Найти приложение"
            textSize = 15f
            setTextColor(Color.WHITE)
            setHintTextColor(0xFF89879F.toInt())
            setSingleLine(true)
            background = null
            setPadding(d(10), 0, 0, 0)
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
        }
        searchBox.addView(searchIcon, LinearLayout.LayoutParams(d(30), -1))
        searchBox.addView(search, LinearLayout.LayoutParams(0, -1, 1f))
        root.addView(searchBox, LinearLayout.LayoutParams(-1, d(54)).apply { topMargin = d(12); bottomMargin = d(17) })

        val section = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val sectionTitle = TextView(this).apply {
            text = "Все приложения"
            textSize = 18f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        val count = TextView(this).apply {
            textSize = 12f
            setTextColor(0xFF9996B0.toInt())
            gravity = Gravity.CENTER_VERTICAL
            setPadding(d(8), 0, 0, 0)
            tag = "count"
        }
        section.addView(sectionTitle)
        section.addView(count)
        root.addView(section, LinearLayout.LayoutParams(-1, d(34)))

        grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = false
            clipToPadding = false
            setPadding(0, d(8), 0, d(12))
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            addView(grid)
        }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = TextView(this).apply {
            text = "⚙     Настройки лаунчера"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(0xFFE7E3FF.toInt())
            background = panel(0xFF29283F.toInt(), 20)
            setOnClickListener {
                startActivity(Intent(this@HomeActivity, SettingsActivity::class.java))
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }
        root.addView(bottom, LinearLayout.LayoutParams(-1, d(54)).apply { topMargin = d(8) })
        setContentView(root)

        apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { it.packageName != packageName && packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }

        renderApps("")
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { renderApps(s?.toString().orEmpty()) }
            override fun afterTextChanged(s: Editable?) {}
        })
        top.animate().alpha(1f).translationY(0f).setDuration(480).setInterpolator(OvershootInterpolator(1.05f)).start()
    }

    private fun renderApps(query: String) {
        if (!::grid.isInitialized || !::apps.isInitialized) return
        grid.removeAllViews()
        val filtered = apps.filter {
            packageManager.getApplicationLabel(it).toString().contains(query, ignoreCase = true)
        }
        findViewById<View>(android.R.id.content)?.let { root ->
            fun findCount(v: View): TextView? {
                if (v is TextView && v.tag == "count") return v
                if (v is android.view.ViewGroup) for (i in 0 until v.childCount) findCount(v.getChildAt(i))?.let { return it }
                return null
            }
            findCount(root)?.text = filtered.size.toString()
        }
        filtered.forEachIndexed { index, app ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(d(3), d(8), d(3), d(7))
                alpha = 0f
                scaleX = .84f
                scaleY = .84f
                translationY = d(12).toFloat()
                background = panel(0x00242538, 17)
                isClickable = true
                isFocusable = true
            }
            val icon = ImageView(this).apply {
                setImageDrawable(packageManager.getApplicationIcon(app))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            tile.addView(icon, LinearLayout.LayoutParams(d(52), d(52)))
            val label = TextView(this).apply {
                text = packageManager.getApplicationLabel(app).toString()
                textSize = 10.5f
                setTextColor(0xFFF0EFF8.toInt())
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
            tile.addView(label, LinearLayout.LayoutParams(-1, d(25)))
            tile.setOnClickListener { view ->
                view.animate().cancel()
                view.animate().scaleX(.9f).scaleY(.9f).setDuration(75).withEndAction {
                    view.animate().scaleX(1.07f).scaleY(1.07f).setDuration(180)
                        .setInterpolator(OvershootInterpolator(2f)).withEndAction {
                            view.animate().scaleX(1f).scaleY(1f).setDuration(90).start()
                        }.start()
                    packageManager.getLaunchIntentForPackage(app.packageName)?.let { launch ->
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        view.postDelayed({ startActivity(launch); overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out) }, 70)
                    }
                }.start()
            }
            grid.addView(tile, GridLayout.LayoutParams().apply {
                width = 0
                height = d(94)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(d(2), d(2), d(2), d(3))
            })
            tile.postDelayed({
                tile.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                    .setDuration(360).setInterpolator(OvershootInterpolator(1.15f)).start()
            }, 45L + (index % 20) * 22L)
        }
    }
}
