package com.novahome.launcher

import android.app.WallpaperManager
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

class SettingsActivity : ComponentActivity() {
    private val pickWallpaper = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                contentResolver.openInputStream(it)?.use { stream ->
                    WallpaperManager.getInstance(this).setStream(stream)
                    Toast.makeText(this, "Обои применены", Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {
                Toast.makeText(this, "Не удалось применить эти обои", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(23, 23, 42)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(32, 36, 32, 24)
            setBackgroundColor(Color.rgb(23, 23, 42))
        }
        val title = TextView(this).apply {
            text = "NovaHome • Персонализация"; textSize = 25f
            setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }
        root.addView(title)
        fun addButton(label: String, action: () -> Unit) {
            val b = Button(this).apply { text = label; setOnClickListener { action() } }
            root.addView(b, LinearLayout.LayoutParams(-1, 64).apply { topMargin = 14 })
        }
        addButton("Выбрать обои") { pickWallpaper.launch("image/*") }
        addButton("Сделать NovaHome лаунчером по умолчанию") {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS)
            try { startActivity(intent) } catch (_: Exception) {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            }
        }
        addButton("Стиль иконок: круглый / квадратный / скруглённый") {
            Toast.makeText(this, "Настройка формы иконок — следующий этап разработки", Toast.LENGTH_LONG).show()
        }
        addButton("Цвет Material 3") {
            Toast.makeText(this, "Динамические цветовые схемы — следующий этап разработки", Toast.LENGTH_LONG).show()
        }
        addButton("Виджеты") {
            Toast.makeText(this, "Поддержка системных App Widgets — следующий этап разработки", Toast.LENGTH_LONG).show()
        }
        addButton("Назад") { finish() }
        setContentView(root)
    }
}
