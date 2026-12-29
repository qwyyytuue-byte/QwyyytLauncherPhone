package com.novahome.launcher

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class SettingsActivity : ComponentActivity() {
    private val dp get() = resources.displayMetrics.density
    private fun d(v: Int) = (v * dp).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 19, 34)
        window.navigationBarColor = Color.rgb(18, 19, 34)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(22), d(34), d(22), d(24))
            setBackgroundColor(Color.rgb(18, 19, 34))
            alpha = 0f
            translationY = d(14).toFloat()
        }
        val title = TextView(this).apply {
            text = "NovaHome"
            textSize = 29f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(-1, d(70)))

        val description = TextView(this).apply {
            text = "Настройки запуска"
            textSize = 15f
            setTextColor(0xFFBDB9D2.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(description, LinearLayout.LayoutParams(-1, d(42)))

        fun addAction(label: String, action: () -> Unit) {
            val item = TextView(this).apply {
                text = label
                textSize = 16f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(0xFF292943.toInt())
                    cornerRadius = d(20).toFloat()
                }
                setOnClickListener { action() }
                alpha = 0f
                scaleX = .94f
                scaleY = .94f
            }
            root.addView(item, LinearLayout.LayoutParams(-1, d(58)).apply { topMargin = d(12) })
            item.postDelayed({
                item.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(320)
                    .setInterpolator(OvershootInterpolator(1.1f)).start()
            }, 140L + root.childCount * 55L)
        }

        addAction("Сделать NovaHome главным экраном") {
            try {
                startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
            } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        }
        addAction("Назад") { finish() }

        val note = TextView(this).apply {
            text = "Настройки внешнего вида рабочего стола отключены."
            textSize = 12f
            setTextColor(0xFF89869F.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(note, LinearLayout.LayoutParams(-1, d(56)))
        setContentView(root)
        root.animate().alpha(1f).translationY(0f).setDuration(400)
            .setInterpolator(OvershootInterpolator(1.05f)).start()
    }
}
