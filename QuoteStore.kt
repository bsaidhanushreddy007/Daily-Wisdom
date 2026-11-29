package com.dailywisdom.widget

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object QuoteStore {
    private const val PREFS="daily_wisdom_library"
    private const val KEY="quotes_json"
    fun load(context:Context):List<Quote> {
        val raw=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).getString(KEY,null)
        if(raw.isNullOrBlank()) return Quotes.defaults
        return try {
            val a=JSONArray(raw); buildList { for(i in 0 until a.length()) { val o=a.optJSONObject(i) ?: continue; val t=o.optString("text").trim(); if(t.isNotEmpty()) add(Quote(t,o.optString("author","Daily Wisdom Original"),o.optString("category","MOTIVATION"))) } }
        } catch(_:Exception) { Quotes.defaults }
    }
    fun save(context:Context, quotes:List<Quote>) {
        val a=JSONArray(); quotes.forEach { a.put(JSONObject().put("text",it.text).put("author",it.author).put("category",it.category)) }
        context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().putString(KEY,a.toString()).apply()
    }
}
