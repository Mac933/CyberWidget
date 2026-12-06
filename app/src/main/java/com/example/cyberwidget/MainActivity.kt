package com.example.cyberwidget

import android.appwidget.AppWidgetManager
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var editor: EditText
    private lateinit var holder: FrameLayout
    private lateinit var status: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val renderTask = Runnable { render() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val d = resources.displayMetrics.density
        fun dp(v: Int) = (v * d).toInt()

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(12), dp(12), dp(12), dp(12))

        holder = FrameLayout(this)
        holder.setBackgroundColor(Color.parseColor("#33888888"))

        status = TextView(this)
        status.textSize = 12f
        status.setPadding(0, dp(6), 0, dp(6))

        editor = EditText(this)
        editor.typeface = Typeface.MONOSPACE
        editor.textSize = 12f
        editor.gravity = Gravity.TOP or Gravity.START
        editor.inputType = InputType.TYPE_CLASS_TEXT or
            InputType.TYPE_TEXT_FLAG_MULTI_LINE or
            InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        editor.setText(Store.load(this))
        editor.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                handler.removeCallbacks(renderTask)
                handler.postDelayed(renderTask, 400)
            }
        })

        fun btn(label: String, onClick: () -> Unit): Button {
            val b = Button(this)
            b.text = label
            b.textSize = 12f
            b.isAllCaps = false
            b.setOnClickListener { onClick() }
            return b
        }

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        val buttons = listOf(
            btn("Вставить") { pasteFromClipboard() },
            btn("Сохранить") { saveConfig() },
            btn("На экран") { pinWidget() }
        )
        for (b in buttons) {
            row.addView(b, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }

        root.addView(holder, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(150)))
        root.addView(status)
        root.addView(editor, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        root.addView(row)
        setContentView(root)
        render()
    }

    private fun render() {
        try {
            val rv = buildViews(this, editor.text.toString())
            holder.removeAllViews()
            holder.addView(rv.apply(this, holder))
            status.text = "Предпросмотр обновлён"
        } catch (e: Exception) {
            status.text = "Ошибка в коде: " + (e.message ?: e.toString())
        }
    }

    private fun pasteFromClipboard() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val t = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
        if (t.isNullOrBlank()) status.text = "Буфер пуст. Сначала скопируй код." else editor.setText(t)
    }

    private fun saveConfig() {
        try {
            val text = editor.text.toString()
            JSONObject(text)
            Store.save(this, text)
            refreshWidgets(this)
            status.text = "Сохранено. Виджет на рабочем столе обновлён."
        } catch (e: Exception) {
            status.text = "Не сохранено, ошибка в коде: " + (e.message ?: e.toString())
        }
    }

    private fun pinWidget() {
        saveConfig()
        val mgr = AppWidgetManager.getInstance(this)
        if (Build.VERSION.SDK_INT >= 26 && mgr.isRequestPinAppWidgetSupported) {
            mgr.requestPinAppWidget(ComponentName(this, ClockWidgetProvider::class.java), null, null)
        } else {
            status.text = "Добавь вручную: долгое нажатие на рабочем столе, Виджеты, CyberWidget."
        }
    }
}
