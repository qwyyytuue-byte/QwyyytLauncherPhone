package com.novahome.launcher

import android.app.Activity
import android.app.AlertDialog
import android.app.WallpaperManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class SettingsActivity : Activity() {
    private val dp get() = resources.displayMetrics.density
    private fun d(v: Int) = (v * dp).toInt()
    private val prefs by lazy { getSharedPreferences("qwyyyt_home", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF171827.toInt()
        window.navigationBarColor = 0xFF11121C.toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(d(20), d(26), d(20), d(22))
            setBackgroundColor(0xFF171827.toInt())
        }
        val title = TextView(this).apply {
            text = "Настройки рабочего стола"; textSize = 25f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(Color.WHITE)
        }
        root.addView(title, LinearLayout.LayoutParams(-1, d(58)))
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        fun heading(text: String) {
            content.addView(TextView(this).apply {
                this.text = text; textSize = 14f; setTextColor(0xFFB7B1D1.toInt())
                typeface = Typeface.DEFAULT_BOLD
                setPadding(0, d(20), 0, d(8))
            })
        }
        fun button(text: String, action: () -> Unit) {
            content.addView(TextView(this).apply {
                this.text = text; textSize = 14f; setTextColor(Color.WHITE)
                gravity = Gravity.CENTER_VERTICAL; setPadding(d(16), 0, d(16), 0)
                background = GradientDrawable().apply { setColor(0xFF29283F.toInt()); cornerRadius = d(17).toFloat() }
                setOnClickListener { action() }
            }, LinearLayout.LayoutParams(-1, d(52)).apply { bottomMargin = d(8) })
        }

        heading("СЕТКА")
        val currentColumns = prefs.getInt("columns", 4)
        button("Количество столбцов: $currentColumns  ·  Изменить") {
            val choices = arrayOf("3 столбца", "4 столбца", "5 столбцов", "6 столбцов")
            AlertDialog.Builder(this).setTitle("Сетка рабочего стола").setItems(choices) { _, i ->
                prefs.edit().putInt("columns", i + 3).apply()
                recreate()
            }.show()
        }

        heading("РАЗМЕР ИКОНОК")
        val sizeLabel = TextView(this).apply {
            text = "Размер иконок: ${prefs.getInt("icon_size", 54)} dp"
            textSize = 14f; setTextColor(Color.WHITE)
        }
        content.addView(sizeLabel)
        val seek = SeekBar(this).apply {
            max = 36; progress = (prefs.getInt("icon_size", 54) - 40).coerceIn(0, 36)
        }
        content.addView(seek, LinearLayout.LayoutParams(-1, d(48)))
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                sizeLabel.text = "Размер иконок: ${progress + 40} dp"
                if (fromUser) prefs.edit().putInt("icon_size", progress + 40).apply()
            }
            override fun onStartTrackingTouch(bar: SeekBar?) {}
            override fun onStopTrackingTouch(bar: SeekBar?) {}
        })

        heading("ПОДПИСИ")
        val labels = CheckBox(this).apply {
            text = "Показывать названия приложений"
            setTextColor(Color.WHITE); buttonTintList = android.content.res.ColorStateList.valueOf(0xFFB7A7FF.toInt())
            isChecked = prefs.getBoolean("labels", true)
            setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean("labels", checked).apply() }
        }
        content.addView(labels)

        heading("ОБОИ")
        button("Открыть системный выбор обоев") {
            try { startActivity(Intent(WallpaperManager.ACTION_SET_WALLPAPER)) }
            catch (_: Exception) { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) }
        }

        heading("СИСТЕМА")
        button("Сделать QwyyytLauncher главным экраном") {
            try { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
            catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        }
        button("Назад") { finish() }

        setContentView(root)
    }
}