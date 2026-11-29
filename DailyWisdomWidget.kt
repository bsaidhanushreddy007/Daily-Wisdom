package com.dailywisdom.widget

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
        fun updateAll(context: Context, manager: AppWidgetManager = AppWidgetManager.getInstance(context)) {
            val ids = manager.getAppWidgetIds(ComponentName(context, DailyWisdomWidget::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val quotes = QuoteStore.load(context)
            val views = RemoteViews(context.packageName, R.layout.widget_daily_wisdom)
            if (quotes.isEmpty()) {
                views.setTextViewText(R.id.widget_quote, "Your words. Your direction. Add a quote in the app.")
                views.setTextViewText(R.id.widget_author, "— Daily Wisdom")
            } else {
                val day = java.time.LocalDate.now().toEpochDay()
                val quote = quotes[Math.floorMod(day, quotes.size.toLong()).toInt()]
                views.setTextViewText(R.id.widget_quote, "“${quote.text}”")
                views.setTextViewText(R.id.widget_author, "— ${quote.author}")
            }
            views.setTextViewText(R.id.widget_date, SimpleDateFormat("EEE · dd MMM", Locale.getDefault()).format(Date()).uppercase(Locale.getDefault()))
            val open = Intent(context, MainActivity::class.java)
            val pending = android.app.PendingIntent.getActivity(context, widgetId, open,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            manager.updateAppWidget(widgetId, views)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_DATE_CHANGED || intent.action == Intent.ACTION_TIMEZONE_CHANGED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            updateAll(context)
        }
    }
}
