package com.dailywisdom.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DailyWisdomWidget : AppWidgetProvider() {
    companion object {
        const val ACTION_REFRESH = "com.dailywisdom.widget.ACTION_REFRESH"
        private const val PREFS = "daily_wisdom_widget"
        private const val KEY_OFFSET = "manual_offset"

        fun updateAll(context: Context, manager: AppWidgetManager = AppWidgetManager.getInstance(context)) {
            val ids = manager.getAppWidgetIds(ComponentName(context, DailyWisdomWidget::class.java))
            for (id in ids) updateOne(context, manager, id)
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val offset = prefs.getInt(KEY_OFFSET, 0)
            val dayNumber = System.currentTimeMillis() / 86_400_000L
            val dailyIndex = Math.floorMod(dayNumber, Quotes.all.size.toLong()).toInt()
            val quote = Quotes.all[(dailyIndex + offset) % Quotes.all.size]

            val views = RemoteViews(context.packageName, R.layout.widget_daily_wisdom)
            views.setTextViewText(R.id.widget_quote, "“${quote.text}”")
            views.setTextViewText(R.id.widget_author, "— ${quote.author}")
            val date = SimpleDateFormat("EEE · dd MMM", Locale.getDefault()).format(Date())
            views.setTextViewText(R.id.widget_date, date.uppercase(Locale.getDefault()))

            val refreshIntent = Intent(context, DailyWisdomWidget::class.java).apply {
                action = ACTION_REFRESH
            }
            val refreshPending = PendingIntent.getBroadcast(
                context, widgetId, refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_refresh, refreshPending)

            val openIntent = Intent(context, MainActivity::class.java)
            val openPending = PendingIntent.getActivity(
                context, widgetId, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)
            manager.updateAppWidget(widgetId, views)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH -> {
                val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                val current = prefs.getInt(KEY_OFFSET, 0)
                prefs.edit().putInt(KEY_OFFSET, (current + 1) % Quotes.all.size).apply()
                updateAll(context)
            }
            Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> updateAll(context)
        }
    }
}
