package com.example.cyberwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.RemoteViews

private data class BatterySnapshot(val percent: Int, val charging: Boolean)

private fun readBattery(context: Context): BatterySnapshot {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
    val percent = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else 0
    val charging = plugged != 0 && (status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL)
    return BatterySnapshot(percent, charging)
}

fun buildViews(context: Context): RemoteViews {
    val battery = readBattery(context)
    return RemoteViews(context.packageName, R.layout.widget_clock).apply {
        setTextViewText(R.id.battery_percent, "${battery.percent}%")
        setTextViewText(R.id.charge_label, if (battery.charging) "Charging" else "Battery")
        setCharSequence(R.id.date_tv, "setFormat12Hour", "EEE d")
        setCharSequence(R.id.date_tv, "setFormat24Hour", "EEE d")
        setCharSequence(R.id.clock, "setFormat12Hour", "HH:mm")
        setCharSequence(R.id.clock, "setFormat24Hour", "HH:mm")
        setCharSequence(R.id.clock_magenta, "setFormat12Hour", "HH:mm")
        setCharSequence(R.id.clock_magenta, "setFormat24Hour", "HH:mm")
    }
}

fun refreshWidgets(context: Context) {
    val manager = AppWidgetManager.getInstance(context)
    val ids = manager.getAppWidgetIds(ComponentName(context, ClockWidgetProvider::class.java))
    if (ids.isNotEmpty()) manager.updateAppWidget(ids, buildViews(context))
}

class ClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        manager.updateAppWidget(ids, buildViews(context))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_POWER_CONNECTED,
            Intent.ACTION_POWER_DISCONNECTED,
            Intent.ACTION_BATTERY_LOW,
            Intent.ACTION_BATTERY_OKAY,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED -> refreshWidgets(context)
        }
    }
}
