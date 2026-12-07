package com.example.cyberwidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        fun text(value: String, size: Float, color: Int = 0xFFFFFFFF.toInt()) = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
        }

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(28), dp(20), dp(20))
            setBackgroundColor(0xFF08091A.toInt())
        }
        page.addView(text("NEON CHARGING CLOCK", 22f, 0xFF9C7CFF.toInt()).apply {
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })
        page.addView(text("Часы и уровень заряда в неоновой рамке — прямо на главном экране.", 15f, 0xFFCFD5F5.toInt()).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(20))
        })

        val preview = FrameLayout(this).apply {
            val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(132))
            params.bottomMargin = dp(20)
            layoutParams = params
        }
        preview.addView(buildViews(this).apply(this, preview))
        page.addView(preview)

        page.addView(text("Как добавить виджет", 18f, 0xFF62E9FF.toInt()).apply {
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        })
        page.addView(text("Нажми кнопку ниже или зажми пустое место на рабочем столе → Виджеты → Neon Charging Clock.", 14f, 0xFFCFD5F5.toInt()).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(18))
        })

        val addButton = Button(this).apply {
            text = "Добавить на экран"
            isAllCaps = false
            setOnClickListener { requestWidgetPin() }
        }
        page.addView(addButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        setContentView(page)
    }

    private fun requestWidgetPin() {
        val manager = AppWidgetManager.getInstance(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.isRequestPinAppWidgetSupported) {
            manager.requestPinAppWidget(ComponentName(this, ClockWidgetProvider::class.java), null, null)
            Toast.makeText(this, "Подтверди добавление на главном экране", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Зажми пустое место на рабочем столе и выбери Виджеты → Neon Charging Clock", Toast.LENGTH_LONG).show()
        }
    }
}
