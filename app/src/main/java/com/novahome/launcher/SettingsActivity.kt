package com.novahome.launcher

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity

class SettingsActivity : ComponentActivity() {
    private val dp get() = resources.displayMetrics.density
    private fun d(v: Int) = (v * dp).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(16, 17, 27)
        window.navigationBarColor = Color.rgb(16, 17, 27)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(22), d(34), d(22), d(24))
            setBackgroundColor(Color.rgb(16, 17, 27))
            alpha = 0f
            translationY = d(14).toFloat()
        }
        val title = TextView(this).apply {
            text = "QwyyytLauncher"
            textSize = 27f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(-1, d(70)))

        val description = TextView(this).apply {
            text = "Быстрый доступ к приложениям"
            textSize = 14f
            setTextColor(0xFFAAA7C2.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(description, LinearLayout.LayoutParams(-1, d(42)))

        fun addAction(label: String, action: () -> Unit) {
            val item = TextView(this).apply {
                text = label
                textSize = 15f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = GradientDrawable().apply {
                    setColor(0xFF29283F.toInt())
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

        addAction("Выбрать QwyyytLauncher главным экраном") {
            try { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
            catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        }
        addAction("Назад") { finish() }

        val note = TextView(this).apply {
            text = "Изменение внешнего вида рабочего стола отключено."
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
