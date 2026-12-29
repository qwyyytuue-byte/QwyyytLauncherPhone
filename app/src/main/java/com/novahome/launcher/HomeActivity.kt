package com.novahome.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.*
import androidx.core.view.setPadding

class HomeActivity : Activity() {
    private val dp get() = resources.displayMetrics.density
    private fun d(v: Int) = (v * dp).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 19, 34)
        window.navigationBarColor = Color.rgb(18, 19, 34)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(d(18))
            setBackgroundColor(Color.rgb(18, 19, 34))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            alpha = 0f
            translationY = d(18).toFloat()
        }
        val clock = TextView(this).apply {
            text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
            textSize = 52f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setPadding(d(8))
        }
        header.addView(clock, LinearLayout.LayoutParams(-1, d(88)))
        val subtitle = TextView(this).apply {
            text = "NovaHome"
            textSize = 17f
            letterSpacing = .08f
            setTextColor(0xFFD8CCFF.toInt())
            gravity = Gravity.CENTER
        }
        header.addView(subtitle, LinearLayout.LayoutParams(-1, d(38)))
        root.addView(header, LinearLayout.LayoutParams(-1, d(132)))

        val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }

        val grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = true
            clipToPadding = false
        }
        apps.forEachIndexed { index, app ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(d(5))
                alpha = 0f
                scaleX = .82f
                scaleY = .82f
                translationY = d(18).toFloat()
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(0x00191930)
                    cornerRadius = d(18).toFloat()
                }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(packageManager.getApplicationIcon(app))
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(d(5))
            }
            tile.addView(icon, LinearLayout.LayoutParams(d(58), d(58)))
            val label = TextView(this).apply {
                text = packageManager.getApplicationLabel(app).toString()
                textSize = 11f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
            tile.addView(label, LinearLayout.LayoutParams(d(76), d(27)))

            tile.setOnClickListener { view ->
                view.animate().cancel()
                view.animate().scaleX(.88f).scaleY(.88f).setDuration(85)
                    .setInterpolator(AccelerateDecelerateInterpolator()).withEndAction {
                        view.animate().scaleX(1.06f).scaleY(1.06f).setDuration(190)
                            .setInterpolator(OvershootInterpolator(2.2f)).withEndAction {
                                view.animate().scaleX(1f).scaleY(1f).setDuration(90).start()
                            }.start()
                        packageManager.getLaunchIntentForPackage(app.packageName)?.let { launch ->
                            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            view.postDelayed({ startActivity(launch); overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out) }, 65)
                        }
                    }.start()
            }
            grid.addView(tile, GridLayout.LayoutParams().apply {
                width = d(82)
                height = d(100)
                setMargins(d(2), d(5), d(2), d(5))
            })
            tile.postDelayed({
                tile.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                    .setDuration(420).setInterpolator(OvershootInterpolator(1.15f)).start()
            }, 110L + index * 24L)
        }

        val scroll = ScrollView(this).apply {
            clipToPadding = false
            isFillViewport = true
            addView(grid)
        }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val settings = TextView(this).apply {
            text = "⚙   Настройки"
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0xFF292943.toInt())
                cornerRadius = d(22).toFloat()
            }
            setOnClickListener { startActivity(Intent(this@HomeActivity, SettingsActivity::class.java)); overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out) }
        }
        root.addView(settings, LinearLayout.LayoutParams(-1, d(54)).apply { topMargin = d(10) })
        setContentView(root)

        header.animate().alpha(1f).translationY(0f).setDuration(520)
            .setInterpolator(OvershootInterpolator(1.1f)).start()
    }
}
