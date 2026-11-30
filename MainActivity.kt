package com.dailywisdom.widget

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var list: LinearLayout
    private lateinit var count: TextView
    private lateinit var search: EditText
    private var allQuotes = mutableListOf<Quote>()
    private val importRequest = 701

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        allQuotes = QuoteStore.load(this).toMutableList()
        if (allQuotes.isEmpty()) { allQuotes = Quotes.defaults.toMutableList(); QuoteStore.save(this, allQuotes) }
        buildScreen()
        render()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun buildScreen() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(20), dp(18), dp(12)); setBackgroundColor(Color.rgb(9, 14, 24)) }
        val title = TextView(this).apply { text = "DAILY WISDOM"; textSize = 22f; typeface = Typeface.create("sans-serif-black", Typeface.NORMAL); setTextColor(Color.WHITE); letterSpacing = .08f }
        val subtitle = TextView(this).apply { text = "400 reminders to think bigger, move with purpose, and keep going."; textSize = 13f; setTextColor(Color.rgb(177,190,210)); setPadding(0, dp(5), 0, dp(16)) }
        count = TextView(this).apply { textSize = 12f; setTextColor(Color.rgb(125,207,255)); setPadding(0,0,0,dp(10)) }
        search = EditText(this).apply { hint = "Search your quote library"; setSingleLine(true); setTextColor(Color.WHITE); setHintTextColor(Color.rgb(130,145,165)); setPadding(dp(12),0,dp(12),0); setBackgroundColor(Color.rgb(24,34,49)); addTextChangedListener(SimpleWatcher { render() }) }
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0,dp(10),0,dp(10)) }
        val add = actionButton("+ Add quote") { editQuote(null) }
        val import = actionButton("Import file") { chooseImport() }
        val export = actionButton("Export JSON") { exportJson() }
        actions.addView(add, LinearLayout.LayoutParams(0,dp(44),1f)); actions.addView(import, LinearLayout.LayoutParams(0,dp(44),1f).apply { leftMargin=dp(6) }); actions.addView(export, LinearLayout.LayoutParams(0,dp(44),1f).apply { leftMargin=dp(6) })
        val scroll = ScrollView(this).apply { isFillViewport = false }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(title); root.addView(subtitle); root.addView(count); root.addView(search, LinearLayout.LayoutParams(-1,dp(48))); root.addView(actions)
        root.addView(scroll, LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
    }

    private fun actionButton(label: String, click: () -> Unit) = TextView(this).apply {
        text=label; gravity=Gravity.CENTER; textSize=12f; typeface=Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(36,75,112)); setOnClickListener { click() }
    }

    private fun render() {
        if (!::list.isInitialized) return
        list.removeAllViews()
        val q = search.text?.toString()?.trim()?.lowercase().orEmpty()
        val filtered = allQuotes.withIndex().filter { (_, item) -> item.text.lowercase().contains(q) || item.category.lowercase().contains(q) }
        count.text = "${allQuotes.size} QUOTES IN YOUR LIBRARY  ·  ${filtered.size} SHOWN"
        filtered.forEach { (index, quote) ->
            val card = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(14),dp(12),dp(14),dp(10)); setBackgroundColor(Color.rgb(20,29,43)) }
            val category = TextView(this).apply { text=quote.category.uppercase(); textSize=9f; letterSpacing=.12f; setTextColor(Color.rgb(105,196,255)) }
            val text = TextView(this).apply { this.text="“${quote.text}”"; textSize=15f; setTextColor(Color.WHITE); setPadding(0,dp(7),0,dp(8)) }
            val footer = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
            val author = TextView(this).apply { this.text="— ${quote.author}"; textSize=10f; setTextColor(Color.rgb(165,180,201)); layoutParams=LinearLayout.LayoutParams(0,-2,1f) }
            val edit = actionButton("EDIT") { editQuote(index) }.apply { setPadding(dp(10),dp(7),dp(10),dp(7)); textSize=10f }
            val delete = actionButton("DELETE") { confirmDelete(index) }.apply { setPadding(dp(10),dp(7),dp(10),dp(7)); textSize=10f; setBackgroundColor(Color.rgb(105,43,54)) }
            footer.addView(author); footer.addView(edit); footer.addView(delete, LinearLayout.LayoutParams(-2,-2).apply { leftMargin=dp(6) })
            card.addView(category); card.addView(text); card.addView(footer)
            list.addView(card, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(9) })
        }
        if (filtered.isEmpty()) list.addView(TextView(this).apply { text="No quotes match that search."; setTextColor(Color.LTGRAY); gravity=Gravity.CENTER; setPadding(0,dp(35),0,dp(35)) })
    }

    private fun editQuote(index: Int?) {
        val old = index?.let { allQuotes[it] }
        val box = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(20),dp(8),dp(20),0) }
        val quoteInput = EditText(this).apply { hint="Write a powerful quote"; setText(old?.text.orEmpty()); minLines=3; gravity=Gravity.TOP; setTextColor(Color.BLACK) }
        val authorInput = EditText(this).apply { hint="Author / Daily Wisdom Original"; setText(old?.author ?: "Daily Wisdom Original"); setTextColor(Color.BLACK) }
        val categoryInput = EditText(this).apply { hint="Category (e.g. DISCIPLINE)"; setText(old?.category ?: "MOTIVATION"); setTextColor(Color.BLACK) }
        box.addView(quoteInput); box.addView(authorInput); box.addView(categoryInput)
        AlertDialog.Builder(this).setTitle(if(index==null) "Add a quote" else "Edit quote").setView(box)
            .setNegativeButton("Cancel",null).setPositiveButton("Save") { _,_ ->
                val text=quoteInput.text.toString().trim(); if(text.isNotEmpty()) {
                    val item=Quote(text,authorInput.text.toString().trim().ifEmpty { "Daily Wisdom Original" },categoryInput.text.toString().trim().ifEmpty { "MOTIVATION" })
                    if(index==null) allQuotes.add(0,item) else allQuotes[index]=item
                    persist(); render()
                }
            }.show()
    }

    private fun confirmDelete(index: Int) {
        AlertDialog.Builder(this).setTitle("Remove this quote?").setMessage("It will be removed from your library and daily rotation.")
            .setNegativeButton("Keep",null).setPositiveButton("Remove") { _,_ -> allQuotes.removeAt(index); persist(); render() }.show()
    }

    private fun chooseImport() {
        val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type="*/*"; putExtra(Intent.EXTRA_MIME_TYPES,arrayOf("application/json","text/json","text/csv","text/plain")) }
        startActivityForResult(i,importRequest)
    }

    @Deprecated("Legacy document picker callback for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if(requestCode==702 && resultCode==RESULT_OK) data?.data?.let { uri ->
            try { contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(exportPayload) }; Toast.makeText(this,"Quote library exported",Toast.LENGTH_LONG).show() }
            catch(e:Exception) { Toast.makeText(this,"Export failed: ${e.message}",Toast.LENGTH_LONG).show() }
        }
        if(requestCode==importRequest && resultCode==RESULT_OK) data?.data?.let { uri ->
            try {
                val content=contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("Could not read file")
                val imported=parseImport(content)
                if(imported.isEmpty()) throw IllegalArgumentException("No valid quotes found. Use JSON or CSV with a text column.")
                AlertDialog.Builder(this).setTitle("Import ${imported.size} quotes?").setMessage("Add these to your existing ${allQuotes.size} quotes?")
                    .setNegativeButton("Cancel",null).setPositiveButton("Import") { _,_ ->
                        val existing=allQuotes.map { it.text.trim().lowercase() }.toMutableSet()
                        imported.forEach { if(existing.add(it.text.trim().lowercase())) allQuotes.add(it) }
                        persist(); render(); Toast.makeText(this,"Imported into your library",Toast.LENGTH_LONG).show()
                    }.show()
            } catch(e:Exception) { Toast.makeText(this,"Import failed: ${e.message}",Toast.LENGTH_LONG).show() }
        }
    }

    private fun parseImport(raw:String):List<Quote> {
        val trimmed=raw.trim(); val out= mutableListOf<Quote>()
        if(trimmed.startsWith("[") || trimmed.startsWith("{")) {
            val arr=if(trimmed.startsWith("[")) JSONArray(trimmed) else JSONObject(trimmed).optJSONArray("quotes") ?: JSONArray()
            for(i in 0 until arr.length()) { val o=arr.optJSONObject(i) ?: continue; val text=o.optString("text",o.optString("quote","" )).trim(); if(text.isNotEmpty()) out.add(Quote(text,o.optString("author","Daily Wisdom Original"),o.optString("category","IMPORTED"))) }
        } else {
            raw.lineSequence().drop(1).forEach { line -> val cols=line.split(','); val text=cols.getOrNull(0)?.trim()?.trim('"').orEmpty(); if(text.isNotEmpty()) out.add(Quote(text,cols.getOrNull(1)?.trim()?.trim('"')?.ifEmpty { "Daily Wisdom Original" } ?: "Daily Wisdom Original",cols.getOrNull(2)?.trim()?.trim('"')?.ifEmpty { "IMPORTED" } ?: "IMPORTED")) }
        }
        return out
    }

    private fun exportJson() {
        val arr=JSONArray(); allQuotes.forEach { q -> arr.put(JSONObject().put("text",q.text).put("author",q.author).put("category",q.category)) }
        val intent=Intent(Intent.ACTION_CREATE_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type="application/json"; putExtra(Intent.EXTRA_TITLE,"daily-wisdom-quotes.json") }
        exportPayload=arr.toString(2); startActivityForResult(intent,702)
    }
    private var exportPayload:String=""

    private fun persist() { QuoteStore.save(this,allQuotes); DailyWisdomWidget.updateAll(this) }
}

private class SimpleWatcher(val changed:()->Unit): android.text.TextWatcher {
    override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int) {}
    override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int) { changed() }
    override fun afterTextChanged(s:android.text.Editable?) {}
}
