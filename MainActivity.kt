package com.dailywisdom.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.os.Bundle
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color
import android.graphics.Typeface
import android.widget.LinearLayout

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(Color.rgb(21, 26, 36))
        }
        val title = TextView(this).apply {
            text = "DAILY WISDOM"
            textSize = 14f
            setTextColor(Color.rgb(154, 168, 188))
            letterSpacing = 0.12f
        }
        val body = TextView(this).apply {
            text = "A little wisdom, right where you need it."
            textSize = 24f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            setTextColor(Color.rgb(243, 245, 248))
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 28)
        }
        val hint = TextView(this).apply {
            text = "Add the Daily Wisdom widget from your home screen's Widgets menu."
            textSize = 14f
            setTextColor(Color.rgb(176, 187, 203))
            gravity = Gravity.CENTER
        }
        root.addView(title)
        root.addView(body)
        root.addView(hint)
        setContentView(root)
    }
}
