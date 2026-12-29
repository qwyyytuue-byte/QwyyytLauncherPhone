package com.novahome.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.animation.DecelerateInterpolator
import android.widget.*
import androidx.core.view.setPadding

class HomeActivity : Activity() {
    private val dp get() = resources.displayMetrics.density
    private fun d(v: Int) = (v * dp).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(23, 23, 42)
        window.navigationBarColor = Color.rgb(23, 23, 42)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(d(18))
            setBackgroundColor(Color.rgb(23, 23, 42))
        }
        val clock = TextView(this).apply {
            text = "13:00"
            textSize = 48f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setPadding(d(8))
        }
        root.addView(clock, LinearLayout.LayoutParams(-1, d(120)))
        val subtitle = TextView(this).apply {
            text = "NovaHome  •  Твой уникальный лаунчер"
            textSize = 16f; setTextColor(0xFFD8CCFF.toInt()); gravity = Gravity.CENTER
        }
        root.addView(subtitle, LinearLayout.LayoutParams(-1, d(48)))

        val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }

        val grid = GridLayout(this).apply { columnCount = 4; useDefaultMargins = true }
        apps.take(40).forEach { app ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(d(5))
            }
            val icon = ImageView(this).apply {
                setImageDrawable(packageManager.getApplicationIcon(app))
                scaleType = ImageView.ScaleType.FIT_CENTER
                background = getDrawable(android.R.drawable.dialog_holo_light_frame)
                setPadding(d(9))
            }
            tile.addView(icon, LinearLayout.LayoutParams(d(58), d(58)))
            val label = TextView(this).apply {
                text = packageManager.getApplicationLabel(app).toString()
                textSize = 11f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
                maxLines = 1
            }
            tile.addView(label, LinearLayout.LayoutParams(d(76), d(28)))
            tile.setOnClickListener {
                it.animate().scaleX(.88f).scaleY(.88f).setDuration(90).withEndAction {
                    it.animate().scaleX(1f).scaleY(1f).setDuration(180).interpolator = DecelerateInterpolator()
                    packageManager.getLaunchIntentForPackage(app.packageName)?.let { launch ->
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(launch)
                    }
                }
            }
            grid.addView(tile, GridLayout.LayoutParams().apply {
                width = d(82); height = d(100); setMargins(d(2), d(6), d(2), d(6))
            })
        }
        val scroll = ScrollView(this).apply { addView(grid) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = Button(this).apply {
            text = "⚙  Настроить лаунчер"
            setOnClickListener { startActivity(Intent(this@HomeActivity, SettingsActivity::class.java)) }
        }
        root.addView(bottom, LinearLayout.LayoutParams(-1, d(58)))
        setContentView(root)
    }
}
