package com.dailywisdom.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

class DailyWisdomWidget : AppWidgetProvider() {

    companion object {

        fun updateAll(
            context: Context,
            manager: AppWidgetManager = AppWidgetManager.getInstance(context)
        ) {
            val ids = manager.getAppWidgetIds(
                ComponentName(context, DailyWisdomWidget::class.java)
            )

            ids.forEach { widgetId ->
                updateOne(context, manager, widgetId)
            }
        }

        private fun updateOne(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int
        ) {
            val quotes = QuoteStore.load(context)

            val views = RemoteViews(
                context.packageName,
                R.layout.widget_daily_wisdom
            )

            if (quotes.isEmpty()) {
                views.setTextViewText(
                    R.id.widget_quote,
                    "Your words. Your direction. Add a quote in the app."
                )

                views.setTextViewText(
                    R.id.widget_author,
                    "— Daily Wisdom"
                )

            } else {
                // Select a quote based on today's date.
                // The same quote stays selected throughout the day.
                val day = LocalDate.now().toEpochDay()

                val quoteIndex = Math.floorMod(
                    day,
                    quotes.size.toLong()
                ).toInt()

                val quote = quotes[quoteIndex]

                views.setTextViewText(
                    R.id.widget_quote,
                    "“${quote.text}”"
                )

                views.setTextViewText(
                    R.id.widget_author,
                    "— ${quote.author}"
                )
            }

            // Update the date displayed on the widget.
            val dateFormat = SimpleDateFormat(
                "EEE · dd MMM",
                Locale.getDefault()
            )

            val currentDate = dateFormat.format(Date())
                .uppercase(Locale.getDefault())

            views.setTextViewText(
                R.id.widget_date,
                currentDate
            )

            // Open the main app when the widget is tapped.
            val openAppIntent = Intent(
                context,
                MainActivity::class.java
            )

            val pendingIntent = PendingIntent.getActivity(
                context,
                widgetId,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
            )

            views.setOnClickPendingIntent(
                R.id.widget_root,
                pendingIntent
            )

            // Apply the updated quote and date to the widget.
            manager.updateAppWidget(widgetId, views)
        }
    }

    override fun onUpdate(
        context: Context,
        manager: AppWidgetManager,
        ids: IntArray
    ) {
        ids.forEach { widgetId ->
            updateOne(context, manager, widgetId)
        }
    }

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        super.onReceive(context, intent)

        when (intent.action) {

            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                updateAll(context)
            }
        }
    }
}
