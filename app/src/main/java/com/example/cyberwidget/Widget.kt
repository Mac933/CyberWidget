package com.example.cyberwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import android.widget.RemoteViews
import org.json.JSONObject

const val DEFAULT_JSON = """{
  "bg": "#0D0221",
  "border": "#00F0FF",
  "clock_format": "HH:mm:ss",
  "clock_size": 44,
  "clock_color": "#FFFFFF",
  "glitch1": "#FF2A6D",
  "glitch2": "#00F0FF",
  "date_format": "EEEE, dd.MM.yyyy",
  "date_size": 13,
  "date_color": "#F5D300",
  "label": "> SYS_ONLINE",
  "label_size": 11,
  "label_color": "#00F0FF"
}"""

private fun col(o: JSONObject, key: String, def: String): Int {
    val s = o.optString(key, def)
    if (s.equals("none", true)) return Color.TRANSPARENT
    return try { Color.parseColor(s) } catch (e: Exception) { Color.parseColor(def) }
}

private fun size(o: JSONObject, key: String, def: Double): Float =
    o.optDouble(key, def).toFloat().coerceIn(6f, 120f)

fun buildViews(ctx: Context, json: String): RemoteViews {
    val o = JSONObject(json)
    val rv = RemoteViews(ctx.packageName, R.layout.widget_clock)
    rv.setInt(R.id.root, "setBackgroundColor", col(o, "border", "#00F0FF"))
    rv.setInt(R.id.inner, "setBackgroundColor", col(o, "bg", "#0D0221"))

    val cf = o.optString("clock_format", "HH:mm:ss")
    val cs = size(o, "clock_size", 44.0)
    val clocks = listOf(
        R.id.clk_a to col(o, "glitch1", "#FF2A6D"),
        R.id.clk_b to col(o, "glitch2", "#00F0FF"),
        R.id.clk_c to col(o, "clock_color", "#FFFFFF")
    )
    for ((id, color) in clocks) {
        rv.setCharSequence(id, "setFormat24Hour", cf)
        rv.setCharSequence(id, "setFormat12Hour", cf)
        rv.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, cs)
        rv.setTextColor(id, color)
    }

    val df = o.optString("date_format", "EEEE, dd.MM.yyyy")
    rv.setCharSequence(R.id.date_tv, "setFormat24Hour", df)
    rv.setCharSequence(R.id.date_tv, "setFormat12Hour", df)
    rv.setTextViewTextSize(R.id.date_tv, TypedValue.COMPLEX_UNIT_SP, size(o, "date_size", 13.0))
    rv.setTextColor(R.id.date_tv, col(o, "date_color", "#F5D300"))

    rv.setTextViewText(R.id.label_tv, o.optString("label", ""))
    rv.setTextViewTextSize(R.id.label_tv, TypedValue.COMPLEX_UNIT_SP, size(o, "label_size", 11.0))
    rv.setTextColor(R.id.label_tv, col(o, "label_color", "#00F0FF"))
    return rv
}

object Store {
    fun load(ctx: Context): String =
        ctx.getSharedPreferences("cfg", Context.MODE_PRIVATE).getString("json", DEFAULT_JSON) ?: DEFAULT_JSON

    fun save(ctx: Context, json: String) {
        ctx.getSharedPreferences("cfg", Context.MODE_PRIVATE).edit().putString("json", json).apply()
    }
}

fun refreshWidgets(ctx: Context) {
    val mgr = AppWidgetManager.getInstance(ctx)
    val ids = mgr.getAppWidgetIds(ComponentName(ctx, ClockWidgetProvider::class.java))
    if (ids.isEmpty()) return
    val rv = try { buildViews(ctx, Store.load(ctx)) } catch (e: Exception) { buildViews(ctx, DEFAULT_JSON) }
    mgr.updateAppWidget(ids, rv)
}

class ClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        val rv = try { buildViews(context, Store.load(context)) } catch (e: Exception) { buildViews(context, DEFAULT_JSON) }
        mgr.updateAppWidget(ids, rv)
    }
}
